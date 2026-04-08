<template>
  <div class="message" :class="role">
    <div class="avatar">
      {{ role === "user" ? "👤" : "🐬" }}
    </div>
    <div class="content-wrapper">
      <div class="message-header">
        <span class="name">{{ role === "user" ? "我" : "海洋助手" }}</span>
        <span class="time">{{ formatTime(timestamp) }}</span>
      </div>
      <div class="message-content">
        <div class="text" v-html="formattedContent"></div>
        <div v-if="isStreaming" class="typing-indicator">
          <span class="typing-dot"></span>
          <span class="typing-dot"></span>
          <span class="typing-dot"></span>
          <span class="typing-text">正在思考</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
  import { computed } from "vue";

  const props = defineProps({
    role: {
      type: String,
      required: true,
      validator: (value) => ["user", "assistant"].includes(value),
    },
    content: {
      type: String,
      default: "",
    },
    timestamp: {
      type: [Date, Number],
      default: () => new Date(),
    },
    isStreaming: {
      type: Boolean,
      default: false,
    },
  });

  // 简单的 Markdown 渲染
  const formattedContent = computed(() => {
    if (!props.content) return "";

    let text = props.content
      .replace(/\*\*(.*?)\*\*/g, "<strong>$1</strong>")
      .replace(/\*(.*?)\*/g, "<em>$1</em>")
      .replace(/`(.*?)`/g, "<code>$1</code>")
      .replace(/\n/g, "<br>");

    return text;
  });

  const formatTime = (timestamp) => {
    const date = new Date(timestamp);
    return `${date.getHours().toString().padStart(2, "0")}:${date.getMinutes().toString().padStart(2, "0")}`;
  };
</script>

<style scoped>
  .message {
    display: flex;
    gap: 12px;
    margin-bottom: 24px;
    animation: fadeIn 0.3s ease;
  }

  .message.user {
    flex-direction: row-reverse;
  }

  .avatar {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background: #f0f2f5;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;
    flex-shrink: 0;
  }

  .content-wrapper {
    max-width: 70%;
    flex: 1;
  }

  .message.user .content-wrapper {
    text-align: right;
  }

  .message-header {
    display: flex;
    gap: 12px;
    margin-bottom: 8px;
    font-size: 12px;
    color: #909399;
  }

  .message.user .message-header {
    justify-content: flex-end;
  }

  .name {
    font-weight: 500;
    color: #606266;
  }

  .message-content {
    background: #f5f7fa;
    border-radius: 12px;
    padding: 12px 16px;
  }

  .message.user .message-content {
    background: #ecf5ff;
  }

  .text {
    line-height: 1.6;
    word-break: break-word;
  }

  .text :deep(code) {
    background: #e4e7ed;
    padding: 2px 6px;
    border-radius: 4px;
    font-family: monospace;
    font-size: 13px;
  }

  .text :deep(strong) {
    color: #409eff;
  }

  .typing-indicator {
    display: flex;
    align-items: center;
    gap: 6px;
    margin-top: 8px;
    width: fit-content;
    padding: 6px 10px;
    border-radius: 999px;
    background: rgba(144, 147, 153, 0.08);
  }

  .typing-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: #909399;
    animation: bounce 1.4s infinite ease-in-out;
  }

  .typing-dot:nth-of-type(1) {
    animation-delay: -0.32s;
  }
  .typing-dot:nth-of-type(2) {
    animation-delay: -0.16s;
  }
  .typing-dot:nth-of-type(3) {
    animation-delay: 0s;
  }

  .typing-text {
    font-size: 12px;
    color: #909399;
    margin-left: 4px;
    white-space: nowrap;
    line-height: 1;
    animation: none;
  }

  @keyframes bounce {
    0%,
    80%,
    100% {
      transform: scale(0);
    }
    40% {
      transform: scale(1);
    }
  }

  @keyframes fadeIn {
    from {
      opacity: 0;
      transform: translateY(10px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }
</style>
