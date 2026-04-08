<template>
  <div class="knowledge-manage">
    <Sidebar />

    <div class="main-content">
      <div class="page-header">
        <div class="header-left">
          <div class="eyebrow">Knowledge Center</div>
          <h2>📚 知识库管理</h2>
          <p class="header-desc">上传、管理和查看您的文档资源</p>
        </div>

        <div class="header-actions">
          <div class="upload-wrapper">
            <el-upload
              ref="uploader"
              :auto-upload="false"
              :before-upload="beforeUpload"
              :on-change="handleChange"
              :file-list="fileList"
              :multiple="false"
              :limit="1"
              class="upload-input">
              <template #trigger>
                <el-button type="primary" size="large" round plain>
                  📁 选择文件
                </el-button>
              </template>
            </el-upload>

            <div v-if="fileList.length > 0" class="file-display">
              <span class="file-name">{{
                (fileList[0].raw || fileList[0]).name
              }}</span>
              <el-icon class="clear-btn" @click="clearSelectedFile">
                <Close />
              </el-icon>
            </div>
          </div>

          <el-button
            type="success"
            size="large"
            round
            :disabled="!fileList.length"
            @click="doUpload">
            📤 上传文档
          </el-button>
        </div>
      </div>

      <el-row :gutter="20" class="stats-cards">
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card-item">
            <div class="stat-card">
              <div class="stat-emoji">📄</div>
              <div class="stat-info">
                <div class="stat-number">{{ totalDocs }}</div>
                <div class="stat-label">文档总数</div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card shadow="hover" class="stat-card-item">
            <div class="stat-card">
              <div class="stat-emoji">💾</div>
              <div class="stat-info">
                <div class="stat-number">{{ totalSize }}</div>
                <div class="stat-label">总大小</div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card shadow="hover" class="stat-card-item">
            <div class="stat-card">
              <div class="stat-emoji">⭐</div>
              <div class="stat-info">
                <div class="stat-number">{{ avgSize }}</div>
                <div class="stat-label">平均大小</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-card class="content-card" v-loading="loading">
        <template #header>
          <div class="card-header">
            <span>📑 文档列表</span>
            <el-button type="info" size="small" text @click="fetchDocuments">
              🔄 刷新
            </el-button>
          </div>
        </template>

        <div class="doc-grid">
          <el-empty
            v-if="!documents.length && !loading"
            description="还没有上传文档" />

          <el-row v-else :gutter="20">
            <el-col v-for="doc in documents" :key="doc.id" :span="8">
              <el-card class="doc-card" shadow="hover">
                <div class="doc-header">
                  <div class="doc-emoji">📄</div>
                  <div class="doc-title-wrap">
                    <div class="doc-title">{{ doc.fileName || "未命名" }}</div>
                    <div class="doc-subtitle">
                      {{ doc.fileType || "未知类型" }}
                    </div>
                  </div>
                </div>

                <div class="doc-meta">
                  <div class="meta-item">
                    <span class="meta-label">大小</span>
                    <span>{{ formatSize(getDocSize(doc)) }}</span>
                  </div>
                  <div class="meta-item" v-if="doc.fileType">
                    <span class="meta-label">类型</span>
                    <span>{{ doc.fileType }}</span>
                  </div>
                  <div
                    class="meta-item"
                    v-if="
                      doc.chunkCount !== undefined && doc.chunkCount !== null
                    ">
                    <span class="meta-label">分块数</span>
                    <span>{{ doc.chunkCount }}</span>
                  </div>
                  <div class="meta-item">
                    <span class="meta-label">状态</span>
                    <span
                      class="status-pill"
                      :class="getStatusClass(doc.status)">
                      {{ formatStatus(doc.status) }}
                    </span>
                  </div>
                  <div class="meta-item" v-if="doc.createdAt">
                    <span class="meta-label">创建</span>
                    <span>{{ formatDate(doc.createdAt) }}</span>
                  </div>
                  <div class="meta-item" v-if="doc.updatedAt">
                    <span class="meta-label">更新</span>
                    <span>{{ formatDate(doc.updatedAt) }}</span>
                  </div>
                  <div class="meta-item" v-if="doc.errorMsg">
                    <span class="meta-label">错误</span>
                    <span class="error-text">{{ doc.errorMsg }}</span>
                  </div>
                </div>

                <div class="doc-actions">
                  <el-button
                    size="small"
                    link
                    type="primary"
                    :disabled="!getDocUrl(doc)"
                    @click="downloadDoc(doc)">
                    ⬇️ 下载
                  </el-button>
                  <el-button
                    size="small"
                    link
                    type="success"
                    @click="editDoc(doc)">
                    ✏️ 编辑
                  </el-button>
                  <el-button
                    size="small"
                    link
                    type="danger"
                    @click="removeDoc(doc.id)">
                    🗑️ 删除
                  </el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
  import { ref, onMounted, computed } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";
  import { Close } from "@element-plus/icons-vue";
  import api from "@/api/knowledge";
  import Sidebar from "@/components/Sidebar.vue";

  const loading = ref(false);
  const fileList = ref([]);
  const uploader = ref(null);
  const documents = ref([]);

  const totalDocs = computed(() => documents.value.length);
  const totalSize = computed(() => {
    const bytes = documents.value.reduce(
      (sum, doc) => sum + getDocSize(doc),
      0,
    );
    return bytes === 0 ? "0 B" : formatBytes(bytes);
  });

  const avgSize = computed(() => {
    if (!documents.value.length) return "0 B";
    const bytes = documents.value.reduce(
      (sum, doc) => sum + getDocSize(doc),
      0,
    );
    return formatBytes(bytes / documents.value.length);
  });

  function formatBytes(bytes) {
    if (!bytes) return "0 B";
    const units = ["B", "KB", "MB", "GB"];
    const index = Math.min(
      Math.floor(Math.log(bytes) / Math.log(1024)),
      units.length - 1,
    );
    return `${(bytes / Math.pow(1024, index)).toFixed(2)} ${units[index]}`;
  }

  function formatSize(size) {
    return size || size === 0 ? formatBytes(size) : "—";
  }

  function getDocSize(doc) {
    return doc?.fileSize ?? doc?.size ?? 0;
  }

  function getDocUrl(doc) {
    return doc?.filePath || doc?.url || doc?.downloadUrl || "";
  }

  function formatStatus(status) {
    const statusMap = {
      0: "上传中",
      1: "上传成功",
      2: "上传失败",
    };

    if (status === null || status === undefined || status === "") {
      return "—";
    }

    return statusMap[status] || String(status);
  }

  function getStatusClass(status) {
    if (status === 1) return "is-success";
    if (status === 2) return "is-danger";
    if (status === 0) return "is-waiting";
    return "is-neutral";
  }

  function formatDate(ts) {
    try {
      return new Date(ts).toLocaleString();
    } catch {
      return "";
    }
  }

  function clearSelectedFile() {
    fileList.value = [];
    if (uploader.value && uploader.value.clearFiles) {
      uploader.value.clearFiles();
    }
  }

  const beforeUpload = (file) => {
    const allowed = [
      "application/pdf",
      "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
      "text/plain",
    ];

    if (!allowed.includes(file.type) && file.type !== "") {
      ElMessage.error("只支持 PDF / DOCX / TXT 文件");
      return false;
    }

    fileList.value = [file];
    return false;
  };

  const handleChange = (file, fileListArg) => {
    fileList.value = fileListArg.slice(-1);
  };

  const doUpload = async () => {
    if (!fileList.value.length) {
      ElMessage.warning("请选择要上传的文件");
      return;
    }

    const file = fileList.value[0];
    const formData = new FormData();
    formData.append("file", file.raw || file);

    try {
      const res = await api.upload(formData);
      console.log("Upload response:", res);

      if (res && res.code === 200) {
        ElMessage.success("上传成功");
        clearSelectedFile();
        fetchDocuments();
      } else {
        ElMessage.error(res && res.message ? res.message : "上传失败");
      }
    } catch (error) {
      ElMessage.error(
        "请求失败：" + (error && error.message ? error.message : error),
      );
    }
  };

  const fetchDocuments = async () => {
    loading.value = true;
    try {
      const res = await api.getDocuments();
      console.log("GetDocuments response:", res);
      if (res && res.code === 200) {
        documents.value = res.data || [];
      } else {
        ElMessage.error(res && res.message ? res.message : "获取失败");
      }
    } catch (error) {
      ElMessage.error(
        "请求失败：" + (error && error.message ? error.message : error),
      );
    } finally {
      loading.value = false;
    }
  };

  const downloadDoc = (doc) => {
    const url = getDocUrl(doc);
    if (url) {
      window.open(url, "_blank");
      return;
    }
    ElMessage.info("无可下载链接");
  };

  const editDoc = () => {
    ElMessage.info("编辑功能待实现");
  };

  const removeDoc = async (id) => {
    try {
      await ElMessageBox.confirm("确定删除该文档吗？", "提示", {
        type: "warning",
      });
      const res = await api.delete(id);
      console.log("Delete response:", res);
      if (res && res.code === 200) {
        ElMessage.success("删除成功");
        fetchDocuments();
      } else {
        ElMessage.error(res && res.message ? res.message : "删除失败");
      }
    } catch {
      // 用户取消
    }
  };

  onMounted(() => {
    fetchDocuments();
  });
</script>

<style scoped>
  .knowledge-manage {
    display: flex;
    min-height: 100vh;
    width: 100%;
    background:
      radial-gradient(
        circle at top right,
        rgba(118, 75, 162, 0.12),
        transparent 28%
      ),
      linear-gradient(180deg, #f7f9fc 0%, #eef3fb 100%);
  }

  .knowledge-manage .main-content {
    margin-left: 280px;
    width: calc(100vw - 280px);
    min-height: 100vh;
    padding: 28px;
    background: transparent;
  }

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    gap: 20px;
    margin-bottom: 24px;
    padding: 24px 26px;
    background:
      linear-gradient(
        135deg,
        rgba(34, 76, 140, 0.94),
        rgba(70, 110, 184, 0.92)
      ),
      #244c8c;
    border-radius: 20px;
    border: 1px solid rgba(255, 255, 255, 0.1);
    box-shadow: 0 16px 30px rgba(29, 58, 105, 0.16);
    backdrop-filter: blur(10px);
  }

  .header-left {
    flex: 1;
  }

  .eyebrow {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 10px;
    padding: 6px 12px;
    border-radius: 999px;
    background: rgba(255, 255, 255, 0.14);
    color: rgba(255, 255, 255, 0.92);
    font-size: 12px;
    letter-spacing: 0.12em;
    text-transform: uppercase;
  }

  .page-header h2 {
    margin: 0 0 8px;
    color: #fff;
    font-size: 30px;
    line-height: 1.1;
  }

  .header-desc {
    margin: 0;
    max-width: 520px;
    color: rgba(255, 255, 255, 0.84);
    font-size: 14px;
  }

  .header-actions {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 14px;
    flex-wrap: wrap;
  }

  .upload-wrapper {
    display: flex;
    align-items: center;
    gap: 12px;
    min-width: min(100%, 540px);
    padding: 12px 14px;
    background: rgba(255, 255, 255, 0.12);
    border-radius: 18px;
    border: 1px solid rgba(255, 255, 255, 0.12);
    backdrop-filter: blur(12px);
    box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.1);
  }

  .upload-input {
    display: inline-block;
    flex-shrink: 0;
  }

  .file-display {
    display: flex;
    align-items: center;
    gap: 10px;
    flex: 1;
    min-width: 0;
    height: 44px;
    padding: 10px 12px;
    background: rgba(255, 255, 255, 0.16);
    border-radius: 14px;
    border: 1px solid rgba(255, 255, 255, 0.08);
  }

  .file-name {
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
    font-size: 13px;
    font-weight: 500;
    color: #fff;
  }

  .clear-btn {
    flex-shrink: 0;
    cursor: pointer;
    color: rgba(255, 255, 255, 0.75);
    transition: color 0.2s;
  }

  .clear-btn:hover {
    color: #fff;
  }

  :deep(.el-upload-list),
  :deep(.el-upload__text) {
    display: none !important;
  }

  .stats-cards {
    margin-bottom: 24px;
  }

  .stat-card-item {
    overflow: hidden;
    background: rgba(255, 255, 255, 0.92);
    border: 1px solid rgba(148, 163, 184, 0.12);
    border-radius: 16px;
    box-shadow: 0 8px 24px rgba(31, 47, 86, 0.05);
    transition:
      transform 0.3s ease,
      box-shadow 0.3s ease;
  }

  .stat-card-item:hover {
    transform: translateY(-4px);
    box-shadow: 0 16px 28px rgba(31, 47, 86, 0.12) !important;
  }

  .stat-card {
    display: flex;
    gap: 16px;
    align-items: flex-start;
    padding: 20px;
  }

  .stat-emoji {
    font-size: 40px;
    line-height: 1;
  }

  .stat-info {
    flex: 1;
  }

  .stat-number {
    margin-bottom: 4px;
    font-size: 28px;
    font-weight: 700;
    color: #172033;
  }

  .stat-label {
    font-size: 14px;
    color: #74839a;
  }

  .content-card {
    border: none;
    border-radius: 20px;
    background: rgba(255, 255, 255, 0.78);
    box-shadow: 0 14px 40px rgba(31, 47, 86, 0.08);
    backdrop-filter: blur(8px);
  }

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-size: 16px;
    font-weight: 600;
  }

  .doc-grid {
    margin-top: 8px;
  }

  .doc-card {
    display: flex;
    flex-direction: column;
    height: 100%;
    overflow: hidden;
    border: 1px solid rgba(148, 163, 184, 0.16);
    border-radius: 18px;
    background: rgba(255, 255, 255, 0.95);
    box-shadow: 0 8px 24px rgba(31, 47, 86, 0.06);
    transition:
      transform 0.3s ease,
      box-shadow 0.3s ease;
  }

  .doc-card:hover {
    transform: translateY(-6px);
    box-shadow: 0 18px 32px rgba(31, 47, 86, 0.12) !important;
  }

  .doc-header {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 18px 18px 14px;
    border-bottom: 1px solid #eef2f7;
  }

  .doc-emoji {
    flex-shrink: 0;
    font-size: 30px;
  }

  .doc-title-wrap {
    flex: 1;
    min-width: 0;
    overflow: hidden;
  }

  .doc-title {
    display: -webkit-box;
    overflow: hidden;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    line-clamp: 2;
    word-break: break-all;
    font-size: 15px;
    font-weight: 600;
    color: #172033;
  }

  .doc-subtitle {
    margin-top: 6px;
    font-size: 12px;
    color: #74839a;
  }

  .doc-meta {
    flex: 1;
    padding: 14px 18px;
    background: linear-gradient(180deg, #fbfcfe 0%, #f6f9ff 100%);
  }

  .meta-item {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #51607a;
    font-size: 12px;
    line-height: 1.75;
  }

  .meta-label {
    min-width: 54px;
    color: #74839a;
    font-weight: 600;
  }

  .status-pill {
    display: inline-flex;
    align-items: center;
    padding: 3px 10px;
    border: 1px solid transparent;
    border-radius: 999px;
    font-size: 12px;
    font-weight: 600;
    letter-spacing: 0.02em;
  }

  .status-pill.is-success {
    color: #137f44;
    background: rgba(19, 127, 68, 0.1);
    border-color: rgba(19, 127, 68, 0.16);
  }

  .status-pill.is-danger {
    color: #b42318;
    background: rgba(180, 35, 24, 0.1);
    border-color: rgba(180, 35, 24, 0.16);
  }

  .status-pill.is-waiting {
    color: #925c00;
    background: rgba(250, 173, 20, 0.14);
    border-color: rgba(250, 173, 20, 0.18);
  }

  .status-pill.is-neutral {
    color: #51607a;
    background: rgba(81, 96, 122, 0.08);
    border-color: rgba(81, 96, 122, 0.12);
  }

  .error-text {
    color: #b42318;
  }

  .doc-actions {
    display: flex;
    gap: 10px;
    padding: 14px 18px 18px;
    background: #fff;
    border-top: 1px solid #eef2f7;
  }

  .doc-actions :deep(.el-button) {
    flex: 1;
    border-radius: 12px;
    font-size: 12px;
  }

  .upload-wrapper :deep(.el-button) {
    box-shadow: 0 8px 18px rgba(0, 0, 0, 0.12);
  }

  @media (max-width: 1400px) {
    .knowledge-manage .main-content {
      width: calc(100vw - 280px);
      padding: 22px;
    }

    .upload-wrapper {
      min-width: 100%;
    }
  }

  @media (max-width: 1024px) {
    .knowledge-manage {
      display: block;
    }

    .knowledge-manage .main-content {
      margin-left: 0;
      width: 100%;
      padding: 18px;
    }

    .page-header {
      flex-direction: column;
      align-items: stretch;
    }

    .header-actions {
      justify-content: flex-start;
    }
  }
</style>
