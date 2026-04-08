<template>
  <div class="knowledge-manage">
    <Sidebar />
    <div class="main-content">
      <div class="page-header">
          <h2>📚 知识库管理</h2>
          <div>
            <el-upload
              ref="uploader"
              :auto-upload="false"
              :before-upload="beforeUpload"
              :on-change="handleChange"
              :file-list="fileList"
              :multiple="false"
              :limit="1"
              style="display:inline-block; margin-right:12px"
            >
              <el-button size="small" type="primary">选择文件</el-button>
            </el-upload>
            <el-button type="success" size="small" @click="doUpload">上传文档</el-button>
          </div>
        </div>

        <el-row :gutter="20" class="stats-cards">
        <el-col :span="8">
          <el-card shadow="hover">
            <div class="stat-card">
              <div class="stat-emoji">📄</div>
              <div class="stat-info">
                <div class="stat-number">{{ totalDocs }}</div>
                <div class="stat-label">文档数量</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover">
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
          <el-card shadow="hover">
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
          <div style="margin-top:8px">
            <el-button size="small" @click="fetchDocuments">刷新文档列表</el-button>

            <div class="doc-grid">
              <el-empty v-if="!documents.length && !loading" description="暂无文档，点击上传添加" />
              <el-row v-else :gutter="16" style="margin-top:8px">
              <el-col v-for="doc in documents" :key="doc.id" :span="8">
                <el-card class="doc-card" shadow="hover">
                  <div class="doc-header">
                    <div class="doc-emoji">📄</div>
                    <div class="doc-title">{{ doc.fileName || '未命名' }}</div>
                  </div>
                  <div class="doc-meta">
                    <div>大小：{{ formatSize(doc.size) }}</div>
                    <div v-if="doc.createdAt">上传：{{ formatDate(doc.createdAt) }}</div>
                  </div>
                  <div class="doc-actions">
                    <el-button size="mini" @click="downloadDoc(doc)" :disabled="!doc.url">下载</el-button>
                    <el-button size="mini" type="primary" @click="editDoc(doc)">编辑</el-button>
                    <el-button size="mini" type="danger" @click="removeDoc(doc.id)">删除</el-button>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api/knowledge'
import Sidebar from '@/components/Sidebar.vue'

const loading = ref(false)

const totalDocs = computed(() => documents.value.length)
const totalSize = computed(() => {
  const bytes = documents.value.reduce((s, d) => s + (d.size || 0), 0)
  if (bytes === 0) return '0 B'
  return formatBytes(bytes)
})

const avgSize = computed(() => {
  if (!documents.value.length) return '0 B'
  const avg = documents.value.reduce((s, d) => s + (d.size || 0), 0) / documents.value.length
  return formatBytes(avg)
})

function formatBytes(bytes) {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

function formatSize(size) { return size ? formatBytes(size) : '—' }

function formatDate(ts) {
  try {
    const d = new Date(ts)
    return d.toLocaleString()
  } catch { return '' }
}

const downloadDoc = (doc) => {
  if (doc.url) window.open(doc.url, '_blank')
  else ElMessage.info('无可下载链接')
}

const editDoc = (doc) => {
  ElMessage.info('编辑功能待实现')
}

const fileList = ref([])
const uploader = ref(null)
const documents = ref([])

const beforeUpload = (file) => {
  // accept basic types only
  const allowed = ['application/pdf', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'text/plain']
  if (!allowed.includes(file.type) && file.type !== '') {
    ElMessage.error('只支持 PDF / DOCX / TXT 文件')
    return false
  }
  fileList.value = [file]
  return false // prevent auto upload
}

const handleChange = (file, fileListArg) => {
  fileList.value = fileListArg.slice(-1)
}

const doUpload = async () => {
  if (!fileList.value.length) {
    ElMessage.warning('请选择要上传的文件')
    return
  }
  const f = fileList.value[0]
  const fd = new FormData()
  fd.append('file', f.raw || f)
  try {
    const res = await api.upload(fd)
    if (res && res.code === 200) {
      ElMessage.success('上传成功')
      fetchDocuments()
      // clear file list
      fileList.value = []
      if (uploader.value && uploader.value.clearFiles) uploader.value.clearFiles()
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (e) {
    ElMessage.error('请求失败：' + (e.message || e))
  }
}

const fetchDocuments = async () => {
  loading.value = true
  try {
    const res = await api.getDocuments()
    if (res && res.code === 200) {
      documents.value = res.data || []
    } else {
      ElMessage.error(res.message || '获取失败')
    }
  } catch (e) {
    ElMessage.error('请求失败：' + (e.message || e))
  } finally {
    loading.value = false
  }
}

const removeDoc = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该文档吗？', '提示', { type: 'warning' })
    const res = await api.delete(id)
    if (res && res.code === 200) {
      ElMessage.success('删除成功')
      fetchDocuments()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (e) {
    // 取消或失败
  }
}

onMounted(() => {
  fetchDocuments()
})
</script>

<style scoped>
.knowledge-manage .main-content { padding: 24px 320px 24px 320px; }
.page-header { display:flex; justify-content:space-between; align-items:center }
.page-header h2 { margin: 0 }

.el-card { min-height: 320px }
.stats-cards { margin-bottom: 16px }
.stat-card { display:flex; gap:12px; align-items:center }
.stat-emoji { font-size:28px }
.stat-info .stat-number { font-size:20px; font-weight:600 }
.stat-info .stat-label { color:#909399 }

.action-row { display:flex; gap:12px; align-items:center }

.doc-grid { margin-top:12px }
.doc-card { min-height:140px; display:flex; flex-direction:column; justify-content:space-between }
.doc-header { display:flex; align-items:center; gap:12px }
.doc-emoji { font-size:26px }
.doc-title { font-weight:600 }
.doc-meta { color:#909399; font-size:13px; margin-top:8px }
.doc-actions { margin-top:12px; display:flex; gap:8px }

</style>
