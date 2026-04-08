<template>
  <div class="sidebar">
    <div class="logo">
      <div class="logo-emoji">🐠</div>
      <h2>海洋生物知识库</h2>
      <p>智能问答助手</p>
    </div>

    <div class="stats">
      <div class="stat-item">
        <div class="stat-label">💬 对话轮次</div>
        <div class="stat-value">{{ chatStore.messageCount }}</div>
      </div>
      <div class="stat-item">
        <div class="stat-label">⚡ 状态</div>
        <div class="stat-value" :class="{ active: !chatStore.isLoading }">
          {{ chatStore.isLoading ? '🤔 思考中...' : '✅ 就绪' }}
        </div>
      </div>
    </div>

    
    <div class="user-info">
      <el-input
        v-model="localUserId"
        type="number"
        :min="1"
        @change="handleUserIdChange"
      >
        <template #prepend>🧠 记忆ID</template>
      </el-input>
      <el-alert
        title="💡 不同ID对应独立对话记忆"
        type="info"
        :closable="false"
        show-icon
        style="margin-top: 12px"
      />

      <div style="margin-top: 8px; display:flex; align-items:center; gap:8px">
        <template v-if="auth.isLoggedIn">
          <el-tag type="success" effect="plain">已登录: {{ displayAccount }}</el-tag>
          <el-button size="mini" @click="handleLogout">登出</el-button>
        </template>
        <template v-else>
          <el-button type="primary" size="mini" @click="goLogin">登录</el-button>
        </template>
      </div>
    </div>

    <!-- 主要导航 -->
    <div class="nav-links">
      <router-link to="/" class="nav-link">
        <span class="nav-emoji">💬</span>
        <span>对话助手</span>
      </router-link>
      <router-link to="/books" class="nav-link">
        <span class="nav-emoji">📚</span>
        <span>电子书管理</span>
      </router-link>
      <router-link to="/knowledge" class="nav-link">
        <span class="nav-emoji">🗂️</span>
        <span>知识库管理</span>
      </router-link>
      <router-link to="/categories" class="nav-link">
        <span class="nav-emoji">🏷️</span>
        <span>分类管理</span>
      </router-link>
      <router-link to="/about" class="nav-link">
        <span class="nav-emoji">ℹ️</span>
        <span>关于</span>
      </router-link>
    </div>

    <el-divider />


    <div class="actions">
      <el-button type="danger" plain @click="handleClear">
        🗑️ 清空对话
      </el-button>
    </div>

  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useChatStore } from '@/stores/chat'
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'

const chatStore = useChatStore()
const auth = useAuthStore()
const router = useRouter()

// 本地输入的记忆ID（与 chatStore.userId 保持同步）
const localUserId = ref(chatStore.userId)

// 当 chatStore.userId 变化时同步到输入框
watch(() => chatStore.userId, (v) => { localUserId.value = v }, { immediate: true })

// 当用户登录后，如果后端返回了用户信息（包含 id），将记忆 id 切换为该用户 id
watch(() => auth.user, async (u) => {
  if (u) {
    const gotId = u.id || u.userId || u.uid || null
    if (gotId) {
      chatStore.setUserId(gotId)
      localUserId.value = gotId
      // 尝试加载该用户的历史
      if (typeof chatStore.setCurrentSession === 'function') {
        try { await chatStore.setCurrentSession(gotId) } catch {}
      }
    } else if (u.account) {
      // 如果用户对象没有 id，向后端查询账号对应的用户信息
      try {
        const res = await fetch(`/api/auth/account/${encodeURIComponent(u.account)}`)
        const data = await res.json().catch(() => ({}))
        if (res.ok && data && data.code === 200 && data.data) {
          const idFromSrv = data.data.id || data.data.userId || data.data.uid
          if (idFromSrv) {
            chatStore.setUserId(idFromSrv)
            localUserId.value = idFromSrv
            if (typeof chatStore.setCurrentSession === 'function') {
              try { await chatStore.setCurrentSession(idFromSrv) } catch {}
            }
          }
        }
      } catch (e) {
        // 忽略查询失败
        console.error('fetch account failed', e)
      }
    }
  }
}, { immediate: true })

const handleUserIdChange = () => {
  const newId = parseInt(localUserId.value)
  if (!isNaN(newId) && newId > 0) {
    chatStore.setUserId(newId)
    // 同时切换当前会话/记忆 id，并加载对应历史
    if (typeof chatStore.setCurrentSession === 'function') {
      chatStore.setCurrentSession(newId).catch(() => {})
    }
    ElMessage.success(`✅ 已切换至记忆ID: ${newId}`)
  }
}

const handleClear = async () => {
  try {
    await ElMessageBox.confirm(
      '清空对话后无法恢复，确定要清空吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    chatStore.clearMessages()
    ElMessage.success('🗑️ 对话已清空')
  } catch {
    // 取消清空
  }
}

const goLogin = () => {
  router.push({ path: '/login' })
}

const handleLogout = () => {
  auth.logout()
  // 登出后恢复为默认记忆 id
  chatStore.setUserId(null)
  localUserId.value = null
  ElMessage.success('已登出')
}

const displayAccount = computed(() => {
  if (!auth.user) return ''
  return auth.user.account || auth.user.username || auth.user.name || String(auth.user.id || '')
})
</script>

<style scoped>
.sidebar {
  width: 280px;
  height: 100vh;
  background: #f5f7fa;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  padding: 24px 20px;
  position: fixed;
  left: 0;
  top: 0;
  overflow-y: auto;
}

.logo {
  text-align: center;
  margin-bottom: 20px;
}

.logo-emoji {
  font-size: 48px;
  margin-bottom: 12px;
}

.logo h2 {
  margin: 8px 0;
  font-size: 20px;
  color: #303133;
}

.logo p {
  color: #909399;
  font-size: 14px;
}

.user-info {
  margin: 20px 0;
}

.stats {
  margin: 20px 0;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #e4e7ed;
}

.stat-item:last-child {
  border-bottom: none;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

.stat-value {
  font-size: 14px;
  font-weight: 500;
  color: #409EFF;
}

.stat-value.active {
  color: #67C23A;
}

.actions {
  margin: 20px 0;
}

.actions .el-button {
  width: 100%;
}

.nav-links {
  margin-top: auto;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  margin: 8px 0;
  border-radius: 8px;
  color: #606266;
  text-decoration: none;
  transition: all 0.3s;
}

.nav-link:hover {
  background: #ecf5ff;
  color: #409EFF;
}

.nav-emoji {
  font-size: 18px;
}

.router-link-active {
  background: #ecf5ff;
  color: #409EFF;
}
</style>
