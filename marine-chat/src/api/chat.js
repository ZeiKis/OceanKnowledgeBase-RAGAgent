import axios from "axios";

// 创建 axios 实例
const request = axios.create({
  baseURL: "", // 使用相对路径，代理会处理
  timeout: 30000,
});

// 流式聊天接口
export const streamChat = (message, userId) => {
  const url = `/ai/memoryId_stream_chat?message=${encodeURIComponent(message)}&userId=${userId}`;
  const headers = { Accept: "text/stream, application/json" };
  try {
    const tok = localStorage.getItem("auth_token");
    if (tok) headers["Authorization"] = `Bearer ${tok}`;
  } catch (e) {}
  return fetch(url, { method: "GET", headers });
};

// 从后端拉取历史记录（优先用后端历史）
export async function getChatHistory(userId, limit = 50) {
  try {
    if (
      userId === null ||
      userId === undefined ||
      String(userId).trim() === ""
    ) {
      return [];
    }
    const url = `/api/history/getChatHistory?userId=${encodeURIComponent(userId)}&limit=${encodeURIComponent(limit)}`;
    const headers = { Accept: "application/json" };
    try {
      const tok = localStorage.getItem("auth_token");
      if (tok) headers["Authorization"] = `Bearer ${tok}`;
    } catch (e) {}
    const res = await fetch(url, { method: "GET", headers });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    // 后端可能直接返回数组，也可能返回包装对象 { code, data }
    if (Array.isArray(data)) return data;
    if (data && Array.isArray(data.data)) return data.data;
    // 有些后端把数组放在 data.data 或 data.items
    if (data && Array.isArray(data.items)) return data.items;
    console.debug("getChatHistory: unexpected response shape", data);
    return [];
  } catch (e) {
    console.error("getChatHistory failed", e);
    throw e;
  }
}
export default {
  streamChat,
  getChatHistory,
};
