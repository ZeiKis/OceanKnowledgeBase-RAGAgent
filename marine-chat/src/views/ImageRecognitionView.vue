<template>
  <div class="image-qa-page">
    <Sidebar />

    <div class="main-content">
      <div class="page-header">
        <div class="header-left">
          <div class="eyebrow">Vision Center</div>
          <h2>🖼️ 图片识别问答</h2>
          <p class="header-desc">
            上传海洋生物图片，识别后自动检索知识库返回结果
          </p>
        </div>

        <div class="header-actions">
          <el-button type="info" plain @click="resetAll">清空结果</el-button>
        </div>
      </div>

      <el-row :gutter="20" class="qa-grid">
        <el-col :xs="24" :lg="10">
          <el-card class="panel-card upload-card" shadow="hover">
            <template #header>
              <div class="card-title">
                <span>📤 上传图片</span>
                <span class="card-subtitle">支持 JPG / PNG / WEBP</span>
              </div>
            </template>

            <div class="upload-zone" :class="{ active: vision.hasFile }">
              <input
                ref="fileInput"
                type="file"
                accept="image/*"
                class="file-input"
                @change="handleFileChange" />

              <div class="upload-placeholder" v-if="!vision.hasFile">
                <div class="upload-icon">🐬</div>
                <div class="upload-text">点击选择图片，或拖拽图片到此处</div>
                <div class="upload-tip">
                  图片会先经过视觉模型识别，再查询知识库
                </div>
              </div>

              <div v-else class="selected-file">
                <div class="selected-file-name">
                  {{ vision.selectedFile.name }}
                </div>
                <div class="selected-file-size">
                  {{ formatSize(vision.selectedFile.size) }}
                </div>
              </div>
            </div>

            <div class="action-row">
              <el-button type="primary" plain @click="triggerPick"
                >选择图片</el-button
              >
              <el-button
                type="success"
                :disabled="!vision.hasFile || vision.loading"
                :loading="vision.loading"
                @click="handleAnalyze">
                开始识别
              </el-button>
            </div>

            <div
              v-if="vision.previewUrl"
              class="preview-box upload-preview-box">
              <img
                :src="vision.previewUrl"
                alt="预览图片"
                class="preview-image" />
            </div>

            <el-alert
              v-if="vision.error"
              class="error-alert"
              type="error"
              :title="vision.error"
              :closable="false" />
          </el-card>
        </el-col>

        <el-col :xs="24" :lg="14">
          <el-card class="panel-card result-card" shadow="hover">
            <template #header>
              <div class="card-title">
                <span>🧩 识别与知识结果</span>
                <span class="card-subtitle">结构化输出 + 知识摘要</span>
              </div>
            </template>

            <div v-if="vision.result" class="result-section">
              <el-descriptions :column="1" border>
                <el-descriptions-item label="识别名称">
                  {{
                    vision.result.speciesNameZh ||
                    vision.result.speciesName ||
                    "未识别"
                  }}
                </el-descriptions-item>
                <el-descriptions-item label="置信度">
                  {{ formatConfidence(vision.result.confidence) }}
                </el-descriptions-item>
                <el-descriptions-item label="候选列表">
                  {{ formatCandidates(vision.result.candidates) }}
                </el-descriptions-item>
                <el-descriptions-item label="识别依据">
                  {{ vision.result.reason || "暂无" }}
                </el-descriptions-item>
                <el-descriptions-item label="知识摘要">
                  <div
                    class="summary-markdown"
                    v-html="
                      formatKnowledgeSummary(vision.result.knowledgeSummary)
                    "></div>
                </el-descriptions-item>
                <el-descriptions-item label="兜底提示">
                  {{ vision.result.fallbackMessage || "已命中知识库内容" }}
                </el-descriptions-item>
              </el-descriptions>
            </div>

            <el-empty v-else description="上传图片后开始识别" />
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
  import { ref } from "vue";
  import { ElMessage } from "element-plus";
  import Sidebar from "@/components/Sidebar.vue";
  import { useVisionStore } from "@/stores/vision";

  const vision = useVisionStore();
  const fileInput = ref(null);

  const triggerPick = () => {
    if (fileInput.value) {
      fileInput.value.click();
    }
  };

  const validateFile = (file) => {
    if (!file) {
      return "请选择图片";
    }
    if (!file.type.startsWith("image/")) {
      return "请选择图片文件";
    }
    const maxSize = 10 * 1024 * 1024;
    if (file.size > maxSize) {
      return "图片大小不能超过 10MB";
    }
    return "";
  };

  const handleFileChange = (event) => {
    const file = event.target.files && event.target.files[0];
    const message = validateFile(file);
    if (message) {
      ElMessage.error(message);
      event.target.value = "";
      return;
    }
    vision.setFile(file);
  };

  const handleAnalyze = async () => {
    try {
      await vision.analyze();
      if (vision.result && vision.result.fallbackMessage) {
        ElMessage.warning("识别完成，但知识库命中有限");
      } else {
        ElMessage.success("识别成功");
      }
    } catch (error) {
      ElMessage.error(error.message || "识别失败");
    }
  };

  const resetAll = () => {
    vision.clear();
    if (fileInput.value) {
      fileInput.value.value = "";
    }
  };

  const formatSize = (size) => {
    if (!size) return "0 B";
    const units = ["B", "KB", "MB", "GB"];
    const index = Math.min(
      Math.floor(Math.log(size) / Math.log(1024)),
      units.length - 1,
    );
    return `${(size / Math.pow(1024, index)).toFixed(2)} ${units[index]}`;
  };

  const formatConfidence = (confidence) => {
    if (
      confidence === null ||
      confidence === undefined ||
      Number.isNaN(Number(confidence))
    ) {
      return "未知";
    }
    return `${(Number(confidence) * 100).toFixed(1)}%`;
  };

  const formatCandidates = (candidates) => {
    if (!Array.isArray(candidates) || !candidates.length) {
      return "暂无候选";
    }
    return candidates.join("、");
  };

  const escapeHtml = (value) => {
    if (!value) return "";
    return value
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  };

  const applyInlineMarkdown = (text) => {
    if (!text) return "";
    return text
      .replace(/\*\*(.+?)\*\*/g, "<strong>$1</strong>")
      .replace(/`(.+?)`/g, '<code class="inline-code">$1</code>');
  };

  const formatKnowledgeSummary = (summary) => {
    if (!summary || !summary.trim()) {
      return '<p class="summary-paragraph">暂无知识摘要</p>';
    }

    const normalized = summary.replace(/\r\n/g, "\n").trim();
    const lines = normalized.split("\n");
    const htmlParts = [];
    let inList = false;

    const closeList = () => {
      if (inList) {
        htmlParts.push("</ul>");
        inList = false;
      }
    };

    for (const rawLine of lines) {
      const line = rawLine.trim();
      if (!line) {
        closeList();
        continue;
      }

      const safeLine = escapeHtml(line);

      if (/^#{1,3}\s+/.test(line)) {
        closeList();
        const title = safeLine.replace(/^#{1,3}\s+/, "");
        htmlParts.push(
          `<h4 class="summary-heading">${applyInlineMarkdown(title)}</h4>`,
        );
        continue;
      }

      if (/^[-*]\s+/.test(line)) {
        if (!inList) {
          htmlParts.push('<ul class="summary-list">');
          inList = true;
        }
        const item = safeLine.replace(/^[-*]\s+/, "");
        htmlParts.push(`<li>${applyInlineMarkdown(item)}</li>`);
        continue;
      }

      if (/^\d+\.\s+/.test(line)) {
        if (!inList) {
          htmlParts.push('<ul class="summary-list">');
          inList = true;
        }
        const item = safeLine.replace(/^\d+\.\s+/, "");
        htmlParts.push(`<li>${applyInlineMarkdown(item)}</li>`);
        continue;
      }

      closeList();
      htmlParts.push(
        `<p class="summary-paragraph">${applyInlineMarkdown(safeLine)}</p>`,
      );
    }

    closeList();
    return htmlParts.join("");
  };
</script>

<style scoped>
  .image-qa-page {
    display: flex;
    min-height: 100vh;
    background: linear-gradient(180deg, #f7fbff 0%, #eef6ff 100%);
  }

  .main-content {
    flex: 1;
    margin-left: 280px;
    padding: 24px;
  }

  .page-header {
    display: flex;
    align-items: flex-end;
    justify-content: space-between;
    gap: 16px;
    margin-bottom: 24px;
  }

  .eyebrow {
    color: #409eff;
    font-size: 13px;
    font-weight: 600;
    letter-spacing: 0.08em;
    text-transform: uppercase;
  }

  .header-desc {
    color: #606266;
    margin-top: 8px;
  }

  .qa-grid {
    align-items: stretch;
  }

  .panel-card {
    height: 100%;
    border-radius: 18px;
  }

  .result-card :deep(.el-card__body) {
    max-height: calc(100vh - 170px);
    overflow-y: auto;
    padding-right: 10px;
  }

  .result-card :deep(.el-card__body::-webkit-scrollbar) {
    width: 8px;
  }

  .result-card :deep(.el-card__body::-webkit-scrollbar-thumb) {
    background: #c7d7f6;
    border-radius: 999px;
  }

  .result-card :deep(.el-card__body::-webkit-scrollbar-track) {
    background: #f1f5ff;
    border-radius: 999px;
  }

  .card-title {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
    font-weight: 600;
  }

  .card-subtitle {
    font-size: 12px;
    color: #909399;
    font-weight: 400;
  }

  .upload-zone {
    position: relative;
    min-height: 260px;
    border: 1px dashed #c0c4cc;
    border-radius: 18px;
    background: #fff;
    overflow: hidden;
  }

  .upload-zone.active {
    border-color: #409eff;
  }

  .file-input {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    opacity: 0;
    cursor: pointer;
  }

  .upload-placeholder,
  .selected-file {
    min-height: 260px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    text-align: center;
    padding: 24px;
  }

  .upload-icon {
    font-size: 64px;
    margin-bottom: 12px;
  }

  .upload-text {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }

  .upload-tip {
    margin-top: 8px;
    color: #909399;
    font-size: 13px;
  }

  .selected-file-name {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    word-break: break-word;
  }

  .selected-file-size {
    margin-top: 8px;
    color: #909399;
  }

  .action-row {
    display: flex;
    gap: 12px;
    margin-top: 16px;
  }

  .error-alert {
    margin-top: 16px;
  }

  .preview-box {
    margin-bottom: 20px;
    border-radius: 16px;
    overflow: hidden;
    border: 1px solid #e4e7ed;
    background: #f6f8fb;
  }

  .upload-preview-box {
    margin-top: 16px;
    margin-bottom: 0;
  }

  .preview-image {
    display: block;
    width: 100%;
    max-height: 320px;
    object-fit: contain;
    background: #f6f8fb;
  }

  .result-section {
    display: grid;
    gap: 20px;
  }

  .summary-markdown {
    color: #303133;
    line-height: 1.8;
    background: #f7fbff;
    border: 1px solid #e5eefc;
    border-radius: 12px;
    padding: 12px 14px;
  }

  .summary-markdown :deep(.summary-heading) {
    margin: 0 0 8px;
    font-size: 15px;
    color: #1f2d3d;
  }

  .summary-markdown :deep(.summary-paragraph) {
    margin: 0 0 8px;
  }

  .summary-markdown :deep(.summary-paragraph:last-child) {
    margin-bottom: 0;
  }

  .summary-markdown :deep(.summary-list) {
    margin: 0 0 8px;
    padding-left: 18px;
  }

  .summary-markdown :deep(.summary-list li) {
    margin-bottom: 6px;
  }

  .summary-markdown :deep(.inline-code) {
    background: #eef3fb;
    padding: 2px 6px;
    border-radius: 6px;
    font-size: 12px;
    font-family: "Consolas", "Monaco", monospace;
  }

  @media (max-width: 992px) {
    .main-content {
      margin-left: 0;
    }

    .page-header {
      flex-direction: column;
      align-items: flex-start;
    }

    .result-card :deep(.el-card__body) {
      max-height: none;
      overflow-y: visible;
      padding-right: 20px;
    }
  }
</style>
