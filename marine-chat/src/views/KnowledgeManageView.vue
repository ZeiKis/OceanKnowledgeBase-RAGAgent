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

      <el-card class="content-card">
        <el-tabs v-model="activeTab" class="content-tabs">
          <el-tab-pane lazy>
            <template #label>
              <span class="tab-label">📑 文档列表</span>
            </template>

            <div class="tab-toolbar">
              <el-button type="info" size="small" text @click="fetchDocuments">
                🔄 刷新
              </el-button>
            </div>

            <div class="doc-grid" v-loading="loading">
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
                    type="danger"
                    @click="removeDoc(doc.id)">
                    🗑️ 删除
                  </el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
            </div>
          </el-tab-pane>

          <el-tab-pane v-if="isAdmin" lazy>
            <template #label>
              <span class="tab-label">🔍 RAG召回测评</span>
            </template>

            <!-- 向量检索测试 -->
            <div class="rag-section">
              <div class="section-title">🔎 向量检索测试</div>
              <div class="search-bar">
                <el-input
                  v-model="searchQuery"
                  placeholder="输入查询关键词，测试向量召回效果..."
                  size="large"
                  clearable
                  @keyup.enter="doSearch"
                  class="search-input"
                />
                <span class="topk-label">TopK</span>
                <div class="topk-pills">
                  <button
                    v-for="k in [3, 5, 10, 15, 20]"
                    :key="k"
                    class="topk-pill"
                    :class="{ active: searchTopK === k }"
                    @click="searchTopK = k"
                  >{{ k }}</button>
                </div>
                <el-button type="primary" size="large" @click="doSearch" :loading="searching">
                  搜索
                </el-button>
              </div>

              <div v-if="searchResults !== null" class="search-results">
                <div class="results-header">
                  <span>检索结果（{{ searchResults.length }} 条）</span>
                </div>
                <el-empty v-if="!searchResults.length" description="未找到相关结果" />
                <div v-else class="results-list">
                  <el-card
                    v-for="(item, idx) in searchResults"
                    :key="idx"
                    shadow="hover"
                    class="result-card"
                  >
                    <div class="result-rank">#{{ idx + 1 }}</div>
                    <div class="result-body">
                      <div class="result-content">{{ item.content || '（无内容）' }}</div>
                      <div class="result-meta">
                        <el-tag size="small" type="warning" effect="plain">
                          相似度 {{ (item.score || 0).toFixed(4) }}
                        </el-tag>
                        <span v-if="item.fileName" class="result-source">
                          📄 {{ item.fileName }}
                        </span>
                      </div>
                    </div>
                  </el-card>
                </div>
              </div>
            </div>

            <el-divider />

            <!-- 批量评估 -->
            <div class="rag-section">
              <div class="section-title">📊 批量评估</div>
              <div class="eval-controls">
                <div class="eval-info">
                  <el-tag type="info" size="large" effect="plain">
                    测试数据 {{ evalTestData.length }} 条
                  </el-tag>
                  <span class="topk-label">TopK</span>
                  <div class="topk-pills topk-pills-sm">
                    <button
                      v-for="k in [3, 5, 10, 15, 20]"
                      :key="k"
                      class="topk-pill"
                      :class="{ active: evalTopK === k }"
                      @click="evalTopK = k"
                    >{{ k }}</button>
                  </div>
                </div>
                <el-button
                  type="success"
                  size="large"
                  @click="doEvaluation"
                  :loading="evalLoading"
                >
                  🚀 运行评估
                </el-button>
              </div>

              <div v-if="evalResult" class="eval-results">
                <el-row :gutter="16" class="eval-metrics">
                  <el-col :span="8">
                    <el-card shadow="hover" class="metric-card">
                      <div class="metric-emoji">🎯</div>
                      <div class="metric-value">{{ (evalResult.hitRate * 100).toFixed(1) }}%</div>
                      <div class="metric-label">命中率（Hit Rate）</div>
                    </el-card>
                  </el-col>
                  <el-col :span="8">
                    <el-card shadow="hover" class="metric-card">
                      <div class="metric-emoji">📈</div>
                      <div class="metric-value">{{ evalResult.mrr.toFixed(4) }}</div>
                      <div class="metric-label">平均倒数排名（MRR）</div>
                    </el-card>
                  </el-col>
                  <el-col :span="8">
                    <el-card shadow="hover" class="metric-card">
                      <div class="metric-emoji">📐</div>
                      <div class="metric-value">{{ evalResult.avgPrecisionAtK.toFixed(4) }}</div>
                      <div class="metric-label">Precision@{{ evalResult.topK }}</div>
                    </el-card>
                  </el-col>
                </el-row>

                <div class="eval-summary">
                  <span>共 {{ evalResult.totalQuestions }} 题</span>
                  <span class="sep">|</span>
                  <span>命中 {{ evalResult.totalHits }} 题</span>
                </div>

                <div class="eval-details">
                  <div class="details-title">📋 逐题详情</div>
                  <el-card
                    v-for="(item, idx) in evalResult.details"
                    :key="idx"
                    shadow="hover"
                    class="detail-card"
                  >
                    <div class="detail-header">
                      <span class="detail-index">#{{ idx + 1 }}</span>
                      <span class="detail-question">{{ item.question }}</span>
                      <el-tag
                        :type="item.hit ? 'success' : 'danger'"
                        size="small"
                        effect="plain"
                      >
                        {{ item.hit ? '命中' : '未命中' }}
                      </el-tag>
                      <el-tag v-if="item.category" size="small" type="info" effect="plain">
                        {{ item.category }}
                      </el-tag>
                    </div>
                    <div class="detail-body">
                      <div class="detail-row">
                        <span class="detail-label">期望关键词：</span>
                        <span>
                          <el-tag
                            v-for="kw in item.expectedKeywords"
                            :key="kw"
                            size="small"
                            class="kw-tag"
                          >{{ kw }}</el-tag>
                        </span>
                      </div>
                      <div v-if="item.hit" class="detail-row">
                        <span class="detail-label">首次命中排名：</span>
                        <span class="detail-value">第 {{ item.rankOfFirstHit }} 位</span>
                      </div>
                      <div v-if="item.matchedKeywords && item.matchedKeywords.length" class="detail-row">
                        <span class="detail-label">匹配关键词：</span>
                        <span>
                          <el-tag
                            v-for="kw in item.matchedKeywords"
                            :key="kw"
                            size="small"
                            type="success"
                            class="kw-tag"
                          >{{ kw }}</el-tag>
                        </span>
                      </div>
                    </div>
                  </el-card>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>
  </div>
</template>

<script setup>
  import { ref, onMounted, computed } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";
  import { Close } from "@element-plus/icons-vue";
  import api from "@/api/knowledge";
  import evalApi from "@/api/evaluation";
  import { useAuthStore } from "@/stores/auth";
  import Sidebar from "@/components/Sidebar.vue";

  const authStore = useAuthStore();
  const isAdmin = computed(() => authStore.user?.role === 1);

  const activeTab = ref("docs");
  const loading = ref(false);
  const fileList = ref([]);
  const uploader = ref(null);
  const documents = ref([]);

  // RAG 检索
  const searchQuery = ref("");
  const searchTopK = ref(5);
  const searchResults = ref(null);
  const searching = ref(false);

  // RAG 评估
  const evalTestData = ref([]);
  const evalTopK = ref(5);
  const evalResult = ref(null);
  const evalLoading = ref(false);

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

  // ========== RAG 检索 ==========
  const doSearch = async () => {
    if (!searchQuery.value.trim()) {
      ElMessage.warning("请输入查询内容");
      return;
    }
    searching.value = true;
    try {
      const res = await api.search(searchQuery.value.trim(), searchTopK.value);
      if (res && res.code === 200) {
        searchResults.value = res.results || [];
      } else {
        ElMessage.error(res?.message || "搜索失败");
      }
    } catch (e) {
      ElMessage.error("请求失败：" + (e?.message || e));
    } finally {
      searching.value = false;
    }
  };

  // ========== RAG 评估 ==========
  const fetchTestData = async () => {
    try {
      const res = await evalApi.getTestData();
      if (res && res.code === 200) {
        evalTestData.value = res.data || [];
      }
    } catch {
      // 静默失败
    }
  };

  const doEvaluation = async () => {
    evalLoading.value = true;
    evalResult.value = null;
    try {
      const res = await evalApi.runEvaluation(evalTopK.value);
      if (res && res.code === 200) {
        evalResult.value = res.data;
        ElMessage.success("评估完成");
      } else {
        ElMessage.error(res?.message || "评估失败");
      }
    } catch (e) {
      ElMessage.error("请求失败：" + (e?.message || e));
    } finally {
      evalLoading.value = false;
    }
  };

  onMounted(() => {
    fetchDocuments();
    fetchTestData();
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
    height: 100vh;
    overflow-y: auto;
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

  /* ========== Tabs ========== */
  .content-tabs :deep(.el-tabs__header) {
    margin-bottom: 0;
    padding: 0 8px;
  }

  .content-tabs :deep(.el-tabs__nav-wrap::after) {
    height: 1px;
  }

  .tab-label {
    font-size: 15px;
    font-weight: 600;
  }

  .tab-toolbar {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 12px;
  }

  /* ========== RAG 检索 ========== */
  .rag-section {
    padding: 4px 0;
  }

  .rag-section:first-of-type {
    padding-top: 14px;
  }

  .section-title {
    margin-bottom: 16px;
    font-size: 16px;
    font-weight: 700;
    color: #172033;
  }

  .search-bar {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .search-input {
    flex: 1;
    min-width: 0;
  }

  .topk-label {
    flex-shrink: 0;
    font-size: 13px;
    font-weight: 600;
    color: #51607a;
  }

  .topk-pills {
    display: flex;
    gap: 6px;
    flex-shrink: 0;
  }

  .topk-pill {
    width: 38px;
    height: 38px;
    display: flex;
    align-items: center;
    justify-content: center;
    border: 1.5px solid #d0d7e2;
    border-radius: 10px;
    background: rgba(255, 255, 255, 0.75);
    color: #51607a;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.2s ease;
    padding: 0;
    outline: none;
  }

  .topk-pill:hover {
    border-color: #3b5998;
    color: #3b5998;
    background: rgba(59, 89, 152, 0.06);
    transform: translateY(-1px);
  }

  .topk-pill.active {
    border-color: #3b5998;
    background: linear-gradient(135deg, #3b5998, #5779b5);
    color: #fff;
    box-shadow: 0 4px 12px rgba(59, 89, 152, 0.25);
  }

  .topk-pills-sm .topk-pill {
    width: 32px;
    height: 32px;
    border-radius: 8px;
    font-size: 12px;
  }

  .search-results {
    margin-top: 20px;
  }

  .results-header {
    margin-bottom: 12px;
    font-size: 14px;
    font-weight: 600;
    color: #51607a;
  }

  .results-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .result-card {
    border-radius: 14px;
    border: 1px solid rgba(148, 163, 184, 0.14);
    background: rgba(255, 255, 255, 0.96);
  }

  .result-card :deep(.el-card__body) {
    display: flex;
    gap: 14px;
    padding: 16px 18px;
  }

  .result-rank {
    flex-shrink: 0;
    width: 34px;
    height: 34px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 10px;
    background: linear-gradient(135deg, #3b5998, #5779b5);
    color: #fff;
    font-size: 13px;
    font-weight: 700;
  }

  .result-body {
    flex: 1;
    min-width: 0;
  }

  .result-content {
    margin-bottom: 10px;
    font-size: 13px;
    color: #334155;
    line-height: 1.6;
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  .result-meta {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
  }

  .result-source {
    font-size: 12px;
    color: #74839a;
  }

  /* ========== RAG 评估 ========== */
  .eval-controls {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
    margin-bottom: 20px;
    flex-wrap: wrap;
  }

  .eval-info {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .eval-metrics {
    margin-bottom: 16px;
  }

  .metric-card {
    text-align: center;
    border-radius: 16px;
    border: 1px solid rgba(148, 163, 184, 0.12);
    background: rgba(255, 255, 255, 0.92);
    box-shadow: 0 8px 24px rgba(31, 47, 86, 0.05);
    transition: transform 0.3s ease, box-shadow 0.3s ease;
  }

  .metric-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 16px 28px rgba(31, 47, 86, 0.12) !important;
  }

  .metric-emoji {
    font-size: 32px;
    margin-bottom: 8px;
  }

  .metric-value {
    font-size: 28px;
    font-weight: 700;
    color: #172033;
    margin-bottom: 4px;
  }

  .metric-label {
    font-size: 12px;
    color: #74839a;
  }

  .eval-summary {
    text-align: center;
    padding: 12px;
    margin-bottom: 20px;
    font-size: 14px;
    color: #51607a;
    background: rgba(59, 89, 152, 0.06);
    border-radius: 12px;
  }

  .eval-summary .sep {
    margin: 0 12px;
    color: #cbd5e1;
  }

  .details-title {
    margin-bottom: 14px;
    font-size: 15px;
    font-weight: 700;
    color: #172033;
  }

  .eval-details {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .detail-card {
    border-radius: 14px;
    border: 1px solid rgba(148, 163, 184, 0.12);
    background: rgba(255, 255, 255, 0.95);
  }

  .detail-card :deep(.el-card__body) {
    padding: 14px 18px;
  }

  .detail-header {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 10px;
    flex-wrap: wrap;
  }

  .detail-index {
    width: 28px;
    height: 28px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 8px;
    background: #eef3fb;
    color: #3b5998;
    font-size: 12px;
    font-weight: 700;
    flex-shrink: 0;
  }

  .detail-question {
    flex: 1;
    font-size: 14px;
    font-weight: 600;
    color: #172033;
  }

  .detail-body {
    padding-left: 38px;
  }

  .detail-row {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 6px;
    font-size: 13px;
    color: #51607a;
    flex-wrap: wrap;
  }

  .detail-label {
    font-weight: 600;
    flex-shrink: 0;
  }

  .detail-value {
    color: #172033;
  }

  .kw-tag {
    margin-right: 4px;
    margin-bottom: 2px;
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
