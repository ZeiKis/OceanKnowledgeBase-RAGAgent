import { defineStore } from "pinia";
import { ref, computed, watch } from "vue";
import { streamChat } from "@/api/chat";

export const useChatStore = defineStore("chat", () => {
  // 状态
  const messages = ref([]);
  const userId = ref(null);
  const isLoading = ref(false);
  const currentSessionId = ref(Date.now());

  // 计算属性
  const messageCount = computed(() => messages.value.length);
  const lastMessage = computed(() => messages.value[messages.value.length - 1]);

  // 添加消息
  const addMessage = (role, content, isStreaming = false) => {
    const message = {
      id: Date.now() + Math.random(),
      role, // 'user' 或 'assistant'
      content,
      timestamp: new Date(),
      isStreaming,
    };
    messages.value.push(message);
    return message;
  };

  // 发送消息（流式）
  const sendMessage = async (userMessage) => {
    if (!userMessage.trim() || isLoading.value) return;

    try {
      isLoading.value = true;

      // 添加用户消息
      addMessage("user", userMessage);

      // 添加助手消息占位
      const assistantMsg = addMessage("assistant", "", true);

      // 调用流式接口
      const response = await streamChat(userMessage, userId.value);

      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`);
      }

      const reader = response.body.getReader();
      const decoder = new TextDecoder("utf-8");
      let fullText = "";

      while (true) {
        const { done, value } = await reader.read();
        if (done) break;

        fullText += decoder.decode(value, { stream: true });
        // 更新消息内容
        assistantMsg.content = fullText;
        // 触发响应式更新
        messages.value = [...messages.value];
      }

      assistantMsg.isStreaming = false;
    } catch (error) {
      console.error("发送失败:", error);
      const lastMsg = messages.value[messages.value.length - 1];
      if (lastMsg && lastMsg.isStreaming) {
        lastMsg.content = "❌ 发送失败，请检查后端服务是否启动";
        lastMsg.isStreaming = false;
      }
    } finally {
      isLoading.value = false;
    }
  };

  // 清空对话
  const clearMessages = () => {
    messages.value = [];
    currentSessionId.value = Date.now();
  };

  // 切换用户ID
  const setUserId = (id) => {
    userId.value = id;
  };

  const ensureUserId = (candidateId = null) => {
    if (
      candidateId !== null &&
      candidateId !== undefined &&
      String(candidateId).trim() !== ""
    ) {
      userId.value = candidateId;
      return candidateId;
    }
    if (
      userId.value !== null &&
      userId.value !== undefined &&
      String(userId.value).trim() !== ""
    ) {
      return userId.value;
    }
    try {
      const rawUser = localStorage.getItem("auth_user");
      if (rawUser) {
        const parsed = JSON.parse(rawUser);
        const localId = parsed && (parsed.id ?? parsed.userId ?? parsed.uid);
        if (
          localId !== null &&
          localId !== undefined &&
          String(localId).trim() !== ""
        ) {
          userId.value = localId;
          return localId;
        }
      }
    } catch (e) {
      // ignore parse error
    }
    return null;
  };

  /* -------------------- 新增：历史相关方法（仅新增，不改现有逻辑） -------------------- */
  const normalizeHistoryItem = (serverItem, currentUserId) => {
    if (!serverItem) return null;
    const id = serverItem.id ?? Date.now() + Math.random();
    const role =
      serverItem.role ??
      (serverItem.userId === currentUserId ? "user" : "assistant");
    const content = serverItem.content ?? "";
    const timestamp = serverItem.createdAt
      ? new Date(serverItem.createdAt).getTime()
      : serverItem.timestamp
        ? new Date(serverItem.timestamp).getTime()
        : Date.now();
    const session = serverItem.sessionId ?? serverItem.memoryId ?? null;
    return {
      id,
      role,
      content,
      timestamp,
      isStreaming: false,
      sessionId: session,
    };
  };

  const loadHistoryFromLocal = (userIdParam, sessionIdParam) => {
    try {
      const keyUser = `chat_history_${userIdParam}`;
      let raw = localStorage.getItem(keyUser);
      if (!raw && sessionIdParam)
        raw = localStorage.getItem(`chat_history_${sessionIdParam}`);
      if (!raw) return [];
      const arr = JSON.parse(raw);
      const msgs = arr.map((item) => {
        if (item && item.timestamp && typeof item.timestamp === "string")
          item.timestamp = new Date(item.timestamp).getTime();
        return item;
      });
      messages.value = msgs;
      return msgs;
    } catch (e) {
      console.error("loadHistoryFromLocal failed", e);
      return [];
    }
  };

  const saveHistoryToLocal = (userIdParam) => {
    try {
      const key = `chat_history_${userIdParam}`;
      const toSave = messages.value.slice(-1000).map((m) => ({ ...m }));
      localStorage.setItem(key, JSON.stringify(toSave));
    } catch (e) {
      console.error("saveHistoryToLocal failed", e);
    }
  };

  const loadHistoryFromServer = async (
    userIdParam,
    limit = 50,
    merge = false,
    sessionIdParam = null,
  ) => {
    try {
      if (
        userIdParam === null ||
        userIdParam === undefined ||
        String(userIdParam).trim() === ""
      ) {
        return [];
      }
      const mod = await import("@/api/chat");
      let serverItems = await mod.getChatHistory(userIdParam, limit);
      if (!Array.isArray(serverItems)) return null;
      if (sessionIdParam) {
        serverItems = serverItems.filter(
          (si) =>
            (si.sessionId && String(si.sessionId) === String(sessionIdParam)) ||
            (si.memoryId && String(si.memoryId) === String(sessionIdParam)),
        );
      }
      const serverMsgs = serverItems
        .map((i) => normalizeHistoryItem(i, userIdParam))
        .filter(Boolean);
      if (!merge) {
        messages.value = serverMsgs;
      } else {
        const map = new Map();
        serverMsgs.concat(messages.value).forEach((m) => map.set(m.id, m));
        messages.value = Array.from(map.values()).sort(
          (a, b) => a.timestamp - b.timestamp,
        );
      }
      return serverMsgs;
    } catch (e) {
      console.error("loadHistoryFromServer failed", e);
      return null;
    }
  };

  // 高阶入口：优先后端，失败回退 localStorage，最后保存本地缓存
  const loadMessagesNew = async ({
    userId: uid = userId.value,
    limit = 50,
    merge = false,
    sessionId: sessionIdParam = null,
  } = {}) => {
    const resolvedUserId = ensureUserId(uid);// 确保用户 ID
    const server = await loadHistoryFromServer(
      resolvedUserId,
      limit,
      merge,
      sessionIdParam,
    );
    // 如果 server 为 null 表示请求失败，回退到 localStorage
    if (server === null) {
      loadHistoryFromLocal(resolvedUserId, currentSessionId.value);
    } else if (Array.isArray(server) && server.length === 0) {
      // 后端返回明确的空历史：不要回退到其他 user 的本地缓存，保持为空
      messages.value = [];
    }
    // 正常情况下（server 为数组且有内容），loadHistoryFromServer 已经设置了 messages
    // 保存当前 messages 到 localStorage（允许覆盖之前的缓存）
    if (
      resolvedUserId !== null &&
      resolvedUserId !== undefined &&
      String(resolvedUserId).trim() !== ""
    ) {
      saveHistoryToLocal(resolvedUserId);
    }
  };

  // 切换当前会话/记忆 id（这里 memoryId 等同于 userId），并加载对应历史
  const setCurrentSession = async (sessionId) => {
    currentSessionId.value = sessionId;
    userId.value = sessionId;
    // 在切换会话时立即清空当前对话，避免短暂显示上一个用户的消息
    messages.value = [];
    // 后端历史按 userId 查询，传入 userId 即可
    await loadMessagesNew({ userId: sessionId, limit: 50, merge: false });
  };

  // 初始化历史自动保存（防抖），返回可取消函数（不自动运行，需在视图中显式调用）
  const initHistorySync = ({
    userId: uid = userId.value,
    saveDebounceMs = 500,
  } = {}) => {
    let timeout = null;
    const scheduleSave = () => {
      if (timeout) clearTimeout(timeout);
      timeout = setTimeout(() => saveHistoryToLocal(uid), saveDebounceMs);
    };
    const stop = watch(messages, scheduleSave, { deep: true });
    return () => {
      if (timeout) clearTimeout(timeout);
      stop();
    };
  };

  return {
    messages,
    userId,
    isLoading,
    messageCount,
    lastMessage,
    sendMessage,
    clearMessages,
    setUserId,
    currentSessionId,
    setCurrentSession,
    loadMessagesNew,
    initHistorySync,
    saveHistoryToLocal,
  };
});
