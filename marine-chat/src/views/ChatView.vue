<template>
  <div class="chat-view">
    <Sidebar />
    <div class="chat-main">
      <div class="messages-container" ref="messagesRef">
        <div v-if="chatStore.messages.length === 0" class="empty-state">
          <div class="empty-emoji">🐠</div>
          <h3>开始探索海洋世界</h3>
          <p>向我提问任何关于海洋生物的问题，我会为你解答</p>
          <el-button type="primary" @click="showSuggestions">
            💡 查看示例问题
          </el-button>
        </div>

        <ChatMessage
          v-for="msg in chatStore.messages"
          :key="msg.id"
          :role="msg.role"
          :content="msg.content"
          :timestamp="msg.timestamp"
          :is-streaming="msg.isStreaming" />
      </div>

      <ChatInput :disabled="chatStore.isLoading" @send="handleSend" />
    </div>

    <!-- 示例问题对话框 -->
    <el-dialog v-model="suggestionsVisible" title="💡 示例问题" width="500px">
      <div class="suggestions-list">
        <el-tag
          v-for="question in suggestions"
          :key="question"
          class="suggestion-tag"
          @click="sendSuggestion(question)">
          {{ question }}
        </el-tag>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
  import { ref, watch, nextTick } from "vue";
  import { useChatStore } from "@/stores/chat";
  import Sidebar from "@/components/Sidebar.vue";
  import ChatMessage from "@/components/ChatMessage.vue";
  import ChatInput from "@/components/ChatInput.vue";

  const chatStore = useChatStore();
  const messagesRef = ref(null);
  const suggestionsVisible = ref(false);

  // 加载后端历史并开启本地自动保存（不修改已有逻辑）
  (async () => {
    try {
      await chatStore.loadMessagesNew({
        userId: chatStore.userId,
        limit: 50,
        merge: false,
      });
      chatStore.initHistorySync({ userId: chatStore.userId });
    } catch (e) {
      console.error("history init error", e);
    }
  })();

  const suggestions = [
    "🐠 小丑鱼有什么特点？",
    "🐋 鲸鱼是鱼吗？",
    "🪸 珊瑚是怎么形成的？",
    "🐬 海豚为什么那么聪明？",
    "🌊 深海鱼有哪些特殊适应能力？",
    "🐙 章鱼和鱿鱼有什么区别？",
    "🐢 海龟能活多久？",
    "🦈 鲨鱼会主动攻击人类吗？",
  ];

  // 自动滚动到底部
  watch(
    () => chatStore.messages.length,
    async () => {
      await nextTick();
      if (messagesRef.value) {
        messagesRef.value.scrollTop = messagesRef.value.scrollHeight;
      }
    },
    { deep: true },
  );

  const handleSend = async (message) => {
    await chatStore.sendMessage(message);
  };

  const showSuggestions = () => {
    suggestionsVisible.value = true;
  };

  const sendSuggestion = (question) => {
    suggestionsVisible.value = false;
    // 移除问题前面的表情符号
    const cleanQuestion = question.replace(/^[🐠🐋🪸🐬🌊🐙🐢🦈]\s/, "");
    handleSend(cleanQuestion);
  };
</script>

<style scoped>
  .chat-view {
    display: flex;
    height: 100vh;
    overflow: hidden;
  }

  .chat-main {
    flex: 1;
    margin-left: 280px;
    display: flex;
    flex-direction: column;
    height: 100vh;
    background: white;
  }

  .messages-container {
    flex: 1;
    overflow-y: auto;
    padding: 24px;
  }

  .empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100%;
    text-align: center;
  }

  .empty-emoji {
    font-size: 80px;
    margin-bottom: 24px;
    animation: float 3s ease-in-out infinite;
  }

  .empty-state h3 {
    font-size: 24px;
    margin-bottom: 12px;
    color: #303133;
  }

  .empty-state p {
    color: #909399;
    margin-bottom: 24px;
  }

  .suggestions-list {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    padding: 12px 0;
  }

  .suggestion-tag {
    cursor: pointer;
    transition: all 0.2s;
    font-size: 14px;
  }

  .suggestion-tag:hover {
    transform: translateY(-2px);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }

  @keyframes float {
    0%,
    100% {
      transform: translateY(0px);
    }
    50% {
      transform: translateY(-10px);
    }
  }
</style>
