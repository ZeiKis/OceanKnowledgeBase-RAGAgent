<template>
  <div class="login-page">
    <el-card class="login-card">
      <div class="login-head">
        <div class="logo">🐠</div>
        <div class="title">用户登录</div>
      </div>

      <el-form :model="form" label-position="left" label-width="0px" @submit.prevent="handleLogin">
        <el-form-item>
          <el-input v-model="form.account" placeholder="账号" autofocus />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" show-password />
        </el-form-item>

        <el-form-item class="actions">
          <el-button type="primary" :loading="loading" native-type="submit">登录</el-button>
          <el-button plain @click="handleRegister">注册</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const form = reactive({ account: '', password: '' })
const loading = ref(false)

const handleLogin = async () => {
  if (!form.account || !form.password) {
    ElMessage.warning('请填写账号和密码')
    return
  }
  loading.value = true
  try {
    await auth.login({ account: form.account, password: form.password })
    ElMessage.success('登录成功')
    router.push({ path: '/' })
  } catch (e) {
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (!form.account || !form.password) {
    ElMessage.warning('请填写账号和密码')
    return
  }
  loading.value = true
  try {
    await auth.register({ account: form.account, password: form.password })
    ElMessage.success('注册并登录成功')
    router.push({ path: '/' })
  } catch (e) {
    ElMessage.error(e.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: fixed;
  inset: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 40;
}
.login-card {
  width: 420px;
  padding: 24px;
}

.login-head { text-align:center; margin-bottom:8px }
.login-head .logo { font-size:36px }
.login-head .title { font-size:18px; font-weight:600; margin-top:6px }
.actions { display:flex; gap:10px }
</style>
