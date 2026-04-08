<template>
  <div class="chat-input">
    <el-input
      v-model="inputText"
      type="textarea"
      :rows="3"
      :placeholder="placeholder"
      :disabled="disabled"
      @keydown.enter.exact.prevent="handleSend"
      @keydown.enter.shift.exact="addNewLine"
      resize="none" />
    <div class="input-actions">
      <div class="tips">
        <span class="tip-emoji">⌨️</span>
        <span class="tip-text">Enter 发送，Shift+Enter 换行</span>
      </div>
      <el-button
        type="primary"
        :disabled="!inputText.trim() || disabled"
        :loading="disabled"
        @click="handleSend">
        <span v-if="!disabled">📤 发送</span>
        <span v-else>⏳ 发送中...</span>
      </el-button>
    </div>
  </div>
</template>

<script setup>
  import { ref } from "vue";

  const props = defineProps({
    placeholder: {
      type: String,
      default: "向海洋助手提问...",
    },
    disabled: {
      type: Boolean,
      default: false,
    },
  });

  const emit = defineEmits(["send"]);

  const inputText = ref("");

  const handleSend = () => {
    if (!inputText.value.trim() || props.disabled) return;
    emit("send", inputText.value);
    inputText.value = "";
  };

  const addNewLine = () => {
    inputText.value += "\n";
  };
</script>

<style scoped>
  .chat-input {
    padding: 20px 24px;
    background: white;
    border-top: 1px solid #e4e7ed;
  }

  .chat-input :deep(.el-textarea__inner) {
    border-radius: 12px;
    font-family: inherit;
    line-height: 1.5;
  }

  .input-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 12px;
  }

  .tips {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: #909399;
  }

  .tip-emoji {
    font-size: 14px;
  }

  .tip-text {
    font-size: 12px;
  }
</style>
