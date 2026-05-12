<template>
  <div class="login-page">
    <!-- 左侧装饰区 -->
    <div class="login-banner">
      <div class="banner-content">
        <div class="banner-logo">🍜</div>
        <h1 class="banner-title">餐饮管理系统</h1>
        <p class="banner-subtitle">智能化餐饮管理，让经营更简单</p>
        <div class="banner-features">
          <div class="feature-item" v-for="f in features" :key="f.title">
            <span class="feature-icon">{{ f.icon }}</span>
            <div>
              <div class="feature-title">{{ f.title }}</div>
              <div class="feature-desc">{{ f.desc }}</div>
            </div>
          </div>
        </div>
      </div>
      <div class="banner-bg-circles">
        <div class="circle c1"></div>
        <div class="circle c2"></div>
        <div class="circle c3"></div>
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="login-form-area">
      <div class="login-card">
        <div class="login-header">
          <h2>欢迎回来</h2>
          <p>请登录您的管理账号</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          @submit.prevent="handleLogin"
          class="login-form"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              size="large"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              placeholder="请输入密码"
              size="large"
              type="password"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <div class="login-options">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
            <a href="#" class="forgot-link">忘记密码？</a>
          </div>

          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            <span>{{ loading ? '登录中...' : '立即登录' }}</span>
          </el-button>
        </el-form>

        <div class="login-footer">
          <p>演示账号: admin &nbsp;|&nbsp; 密码: admin123</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref()
const loading = ref(false)
const rememberMe = ref(false)

const form = reactive({
  username: 'admin',
  password: 'admin123'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const features = [
  { icon: '📋', title: '智能点餐', desc: '扫码点餐，堂食外卖外带全覆盖' },
  { icon: '👨‍🍳', title: '厨房管理', desc: '实时出餐看板，高效协同' },
  { icon: '📊', title: '数据报表', desc: '营收分析一目了然' },
  { icon: '👥', title: '会员体系', desc: '积分优惠，留住回头客' }
]

const handleLogin = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await authStore.login(form)
      ElMessage.success('登录成功！')
      router.push('/dashboard')
    } catch {
      // 错误已在请求拦截器中处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.login-page {
  min-height: 100vh;
  display: flex;
  overflow: hidden;
}

/* ===== 左侧Banner ===== */
.login-banner {
  flex: 1;
  background: linear-gradient(135deg, #1E2235 0%, #16192A 40%, #FF6B35 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;

  @media (max-width: 768px) { display: none; }
}

.banner-content {
  position: relative;
  z-index: 2;
  color: white;
  padding: 60px;
  max-width: 480px;
}

.banner-logo {
  font-size: 64px;
  margin-bottom: 20px;
  filter: drop-shadow(0 4px 12px rgba(0,0,0,0.3));
}

.banner-title {
  font-size: 36px;
  font-weight: 800;
  margin: 0 0 12px;
  background: linear-gradient(135deg, #fff, #FFD4BE);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.banner-subtitle {
  font-size: 16px;
  color: rgba(255,255,255,0.75);
  margin: 0 0 40px;
  line-height: 1.6;
}

.banner-features {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}

.feature-icon {
  font-size: 24px;
  width: 40px;
  height: 40px;
  background: rgba(255,255,255,0.15);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.feature-title {
  font-weight: 600;
  color: white;
  margin-bottom: 2px;
}

.feature-desc {
  font-size: 13px;
  color: rgba(255,255,255,0.65);
}

.banner-bg-circles {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255,255,255,0.04);

  &.c1 { width: 400px; height: 400px; top: -100px; right: -100px; }
  &.c2 { width: 300px; height: 300px; bottom: -80px; left: -80px; }
  &.c3 { width: 200px; height: 200px; top: 50%; left: 50%; transform: translate(-50%, -50%); background: rgba(255,107,53,0.08); }
}

/* ===== 右侧表单 ===== */
.login-form-area {
  width: 480px;
  background: #F5F6F8;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;

  @media (max-width: 768px) {
    width: 100%;
    background: linear-gradient(135deg, #1E2235, #16192A);
  }
}

.login-card {
  width: 100%;
  max-width: 380px;
  background: white;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 8px 40px rgba(0,0,0,0.12);
}

.login-header {
  margin-bottom: 32px;

  h2 {
    font-size: 26px;
    font-weight: 700;
    color: #1E2235;
    margin: 0 0 8px;
  }

  p {
    color: #909399;
    font-size: 14px;
    margin: 0;
  }
}

.login-form {
  :deep(.el-input__wrapper) {
    border-radius: 8px;
    padding: 4px 12px;
    box-shadow: 0 0 0 1px #DCDFE6;
    transition: box-shadow 0.2s;

    &:hover { box-shadow: 0 0 0 1px #FF6B35; }
    &.is-focus { box-shadow: 0 0 0 2px rgba(255,107,53,0.25), 0 0 0 1px #FF6B35; }
  }
}

.login-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.forgot-link {
  font-size: 13px;
  color: #FF6B35;
  text-decoration: none;

  &:hover { text-decoration: underline; }
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #FF6B35, #E55A25);
  border: none;
  border-radius: 8px;
  letter-spacing: 1px;
  transition: all 0.2s;

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 6px 20px rgba(255,107,53,0.4);
  }

  &:active { transform: translateY(0); }
}

.login-footer {
  margin-top: 24px;
  text-align: center;

  p {
    font-size: 12px;
    color: #C0C4CC;
    margin: 0;
    padding: 12px 16px;
    background: #F5F6F8;
    border-radius: 6px;
  }
}
</style>
