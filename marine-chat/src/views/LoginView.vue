<template>
  <div class="login-page">
    <div class="login-orb orb-one"></div>
    <div class="login-orb orb-two"></div>
    <div class="login-orb orb-three"></div>

    <el-card class="login-card">
      <div class="login-layout">
        <section class="hero-panel">
          <div class="hero-badge">Ocean Knowledge Base</div>
          <div class="hero-icon">🐠</div>
          <h1>欢迎回来</h1>
          <p>
            在这里登录或注册，同一页面完成账号进入，继续探索海洋知识与智能问答。
          </p>

          <div class="hero-points">
            <div class="hero-point">
              <span class="dot"></span>
              <span>统一入口，登录注册不切页</span>
            </div>
            <div class="hero-point">
              <span class="dot"></span>
              <span>更清晰的视觉层级</span>
            </div>
            <div class="hero-point">
              <span class="dot"></span>
              <span>适配桌面和移动端</span>
            </div>
          </div>
        </section>

        <section class="form-panel">
          <div class="login-head">
            <div class="logo">🐚</div>
            <div class="title">用户登录 / 注册</div>
            <div class="subtitle">输入账号和密码后，可直接登录或注册</div>
          </div>

          <el-form
            :model="form"
            label-position="left"
            label-width="0px"
            @submit.prevent="handleLogin">
            <el-form-item>
              <el-input v-model="form.account" placeholder="账号" autofocus />
            </el-form-item>
            <el-form-item>
              <el-input
                v-model="form.password"
                type="password"
                placeholder="密码"
                show-password />
            </el-form-item>

            <el-form-item class="actions">
              <el-button type="primary" :loading="loading" native-type="submit"
                >登录</el-button
              >
              <el-button plain @click="handleRegister">注册</el-button>
            </el-form-item>
          </el-form>
        </section>
      </div>
    </el-card>
  </div>
</template>

<script setup>
  import { reactive, ref } from "vue";
  import { useRouter } from "vue-router";
  import { ElMessage } from "element-plus";
  import { useAuthStore } from "@/stores/auth";

  const router = useRouter();
  const auth = useAuthStore();

  const form = reactive({ account: "", password: "" });
  const loading = ref(false);

  const handleLogin = async () => {
    if (!form.account || !form.password) {
      ElMessage.warning("请填写账号和密码");
      return;
    }
    loading.value = true;
    try {
      await auth.login({ account: form.account, password: form.password });
      ElMessage.success("登录成功");
      router.push({ path: "/" });
    } catch (e) {
      ElMessage.error(e.message || "登录失败");
    } finally {
      loading.value = false;
    }
  };

  const handleRegister = async () => {
    if (!form.account || !form.password) {
      ElMessage.warning("请填写账号和密码");
      return;
    }
    loading.value = true;
    try {
      await auth.register({ account: form.account, password: form.password });
      ElMessage.success("注册并登录成功");
      router.push({ path: "/" });
    } catch (e) {
      ElMessage.error(e.message || "注册失败");
    } finally {
      loading.value = false;
    }
  };
</script>

<style scoped>
  .login-page {
    position: fixed;
    inset: 0;
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 24px;
    overflow: hidden;
    z-index: 40;
    background:
      radial-gradient(
        circle at top left,
        rgba(94, 234, 212, 0.35),
        transparent 30%
      ),
      radial-gradient(
        circle at bottom right,
        rgba(56, 189, 248, 0.28),
        transparent 32%
      ),
      linear-gradient(135deg, #07111f 0%, #0b1d33 45%, #102845 100%);
  }

  .login-orb {
    position: absolute;
    border-radius: 50%;
    filter: blur(4px);
    pointer-events: none;
    opacity: 0.8;
  }

  .orb-one {
    top: 8%;
    left: 10%;
    width: 180px;
    height: 180px;
    background: rgba(71, 209, 226, 0.18);
  }

  .orb-two {
    right: 10%;
    top: 16%;
    width: 240px;
    height: 240px;
    background: rgba(99, 179, 237, 0.16);
  }

  .orb-three {
    bottom: 8%;
    left: 22%;
    width: 140px;
    height: 140px;
    background: rgba(34, 211, 238, 0.14);
  }

  .login-card {
    width: min(980px, 100%);
    border: 1px solid rgba(255, 255, 255, 0.12);
    border-radius: 28px;
    background: rgba(9, 18, 32, 0.72);
    box-shadow: 0 28px 80px rgba(0, 0, 0, 0.35);
    backdrop-filter: blur(20px);
    -webkit-backdrop-filter: blur(20px);
  }

  .login-card :deep(.el-card__body) {
    padding: 0;
  }

  .login-layout {
    display: grid;
    grid-template-columns: 1.05fr 0.95fr;
    min-height: 540px;
  }

  .hero-panel {
    position: relative;
    padding: 52px 48px;
    color: #eaf6ff;
    background: linear-gradient(
      160deg,
      rgba(14, 116, 144, 0.92) 0%,
      rgba(15, 23, 42, 0.78) 100%
    );
    overflow: hidden;
  }

  .hero-panel::after {
    content: "";
    position: absolute;
    inset: auto -80px -120px auto;
    width: 260px;
    height: 260px;
    border-radius: 50%;
    background: radial-gradient(
      circle,
      rgba(103, 232, 249, 0.32),
      transparent 65%
    );
  }

  .hero-badge {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 8px 14px;
    border-radius: 999px;
    background: rgba(255, 255, 255, 0.12);
    border: 1px solid rgba(255, 255, 255, 0.14);
    font-size: 13px;
    letter-spacing: 0.04em;
    backdrop-filter: blur(8px);
  }

  .hero-icon {
    margin-top: 36px;
    font-size: 56px;
    line-height: 1;
    filter: drop-shadow(0 10px 20px rgba(0, 0, 0, 0.2));
  }

  .hero-panel h1 {
    margin: 18px 0 12px;
    font-size: clamp(32px, 4vw, 46px);
    line-height: 1.1;
  }

  .hero-panel p {
    max-width: 26em;
    margin: 0;
    color: rgba(234, 246, 255, 0.8);
    font-size: 16px;
    line-height: 1.8;
  }

  .hero-points {
    margin-top: 36px;
    display: grid;
    gap: 14px;
  }

  .hero-point {
    display: flex;
    align-items: center;
    gap: 12px;
    font-size: 14px;
    color: rgba(234, 246, 255, 0.9);
  }

  .hero-point .dot {
    width: 10px;
    height: 10px;
    border-radius: 50%;
    background: linear-gradient(135deg, #67e8f9, #38bdf8);
    box-shadow: 0 0 0 6px rgba(103, 232, 249, 0.12);
  }

  .form-panel {
    padding: 54px 44px;
    background: linear-gradient(
      180deg,
      rgba(255, 255, 255, 0.98),
      rgba(245, 250, 255, 0.96)
    );
  }

  .login-head {
    text-align: left;
    margin-bottom: 26px;
  }

  .login-head .logo {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 58px;
    height: 58px;
    border-radius: 18px;
    font-size: 30px;
    background: linear-gradient(135deg, #dff8ff, #b9ecff);
    box-shadow: 0 14px 30px rgba(56, 189, 248, 0.18);
  }

  .login-head .title {
    margin-top: 16px;
    font-size: 28px;
    font-weight: 700;
    color: #102238;
  }

  .login-head .subtitle {
    margin-top: 8px;
    color: #64748b;
    font-size: 14px;
    line-height: 1.7;
  }

  .form-panel :deep(.el-form-item) {
    margin-bottom: 18px;
  }

  .form-panel :deep(.el-input__wrapper) {
    height: 50px;
    border-radius: 14px;
    padding: 0 16px;
    background: #f8fbff;
    box-shadow: inset 0 0 0 1px rgba(148, 163, 184, 0.18);
  }

  .form-panel :deep(.el-input__wrapper.is-focus) {
    box-shadow:
      inset 0 0 0 1px rgba(56, 189, 248, 0.8),
      0 0 0 4px rgba(56, 189, 248, 0.12);
  }

  .form-panel :deep(.el-input__inner) {
    color: #0f172a;
    font-size: 15px;
  }

  .actions {
    margin-top: 8px;
  }

  .actions :deep(.el-form-item__content) {
    display: flex;
    gap: 12px;
    width: 100%;
  }

  .actions :deep(.el-button) {
    flex: 1;
    height: 48px;
    border-radius: 14px;
    font-weight: 600;
  }

  .actions :deep(.el-button--primary) {
    background: linear-gradient(135deg, #0ea5e9, #2563eb);
    border: none;
    box-shadow: 0 14px 28px rgba(37, 99, 235, 0.24);
  }

  .actions :deep(.el-button--default) {
    border-color: rgba(37, 99, 235, 0.18);
    color: #1d4ed8;
  }

  @media (max-width: 860px) {
    .login-page {
      padding: 16px;
    }

    .login-layout {
      grid-template-columns: 1fr;
      min-height: auto;
    }

    .hero-panel,
    .form-panel {
      padding: 32px 24px;
    }

    .hero-panel {
      border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    }
  }

  @media (max-width: 520px) {
    .login-card {
      border-radius: 22px;
    }

    .hero-panel h1 {
      font-size: 28px;
    }

    .hero-panel p,
    .login-head .subtitle {
      font-size: 13px;
    }

    .actions :deep(.el-form-item__content) {
      flex-direction: column;
    }
  }
</style>
