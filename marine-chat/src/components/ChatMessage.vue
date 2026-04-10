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
    gap: 14px;
    margin-bottom: 22px;
    align-items: flex-start;
    animation: fadeIn 0.28s ease-out;
  }

  .message.user {
    flex-direction: row-reverse;
  }

  .avatar {
    width: 44px;
    height: 44px;
    border-radius: 50%;
    background: linear-gradient(135deg, #dff6ff 0%, #bfe8ff 100%);
    border: 1px solid rgba(64, 158, 255, 0.12);
    box-shadow: 0 10px 24px rgba(64, 158, 255, 0.12);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 23px;
    flex-shrink: 0;
    user-select: none;
  }

  .content-wrapper {
    display: inline-flex;
    flex-direction: column;
    align-items: flex-start;
    max-width: min(72%, 760px);
    flex: 0 1 auto;
    width: fit-content;
  }

  .message.user .content-wrapper {
    align-items: flex-end;
    text-align: right;
  }

  .message-header {
    display: flex;
    gap: 12px;
    margin-bottom: 10px;
    align-items: center;
    font-size: 12px;
    color: #8a8f98;
  }

  .message.user .message-header {
    justify-content: flex-end;
  }

  .name {
    font-weight: 700;
    color: #3b4453;
    letter-spacing: 0.02em;
  }

  .time {
    padding: 2px 8px;
    border-radius: 999px;
    background: rgba(143, 155, 179, 0.12);
    color: #7d8794;
    font-size: 11px;
    line-height: 1.4;
  }

  .message-content {
    position: relative;
    overflow: hidden;
    width: fit-content;
    max-width: 100%;
    background: linear-gradient(180deg, #ffffff 0%, #f7fbff 100%);
    border: 1px solid rgba(64, 158, 255, 0.1);
    border-radius: 18px;
    padding: 14px 18px;
    box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
    backdrop-filter: blur(8px);
  }

  .message.user .message-content {
    background: linear-gradient(
      180deg,
      rgba(236, 245, 255, 0.98) 0%,
      rgba(226, 239, 255, 0.98) 100%
    );
    border-color: rgba(64, 158, 255, 0.18);
  }

  .text {
    display: inline-block;
    max-width: 100%;
    line-height: 1.78;
    font-size: 14px;
    color: #2f3a4a;
    word-break: break-word;
  }

  .text :deep(p) {
    margin: 0 0 0.7em;
  }

  .text :deep(p:last-child) {
    margin-bottom: 0;
  }

  .text :deep(ul),
  .text :deep(ol) {
    margin: 0.55em 0;
    padding-left: 1.35em;
  }

  .text :deep(li + li) {
    margin-top: 0.35em;
  }

  .text :deep(code) {
    background: rgba(64, 158, 255, 0.1);
    color: #1f5f9c;
    padding: 2px 6px;
    border-radius: 6px;
    font-family:
      ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono",
      monospace;
    font-size: 0.92em;
  }

  .text :deep(strong) {
    color: #1f5f9c;
    font-weight: 700;
  }

  .text :deep(a) {
    color: #1f8cff;
    text-decoration: none;
    border-bottom: 1px solid rgba(31, 140, 255, 0.28);
  }

  .text :deep(a:hover) {
    border-bottom-color: currentColor;
  }

  .typing-indicator {
    display: flex;
    align-items: center;
    gap: 7px;
    margin-top: 10px;
    width: fit-content;
    padding: 7px 11px;
    border-radius: 999px;
    background: rgba(64, 158, 255, 0.08);
    border: 1px solid rgba(64, 158, 255, 0.08);
  }

  .typing-dot {
    width: 7px;
    height: 7px;
    border-radius: 50%;
    background: #4b87c6;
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
    color: #5f748e;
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
      transform: translateY(8px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }

  @media (max-width: 768px) {
    .message {
      gap: 10px;
      margin-bottom: 18px;
    }

    .avatar {
      width: 38px;
      height: 38px;
      font-size: 20px;
    }

    .content-wrapper {
      max-width: 86%;
    }

    .message-content {
      padding: 12px 14px;
      border-radius: 16px;
    }

    .text {
      font-size: 13.5px;
      line-height: 1.72;
    }
  }
</style>
