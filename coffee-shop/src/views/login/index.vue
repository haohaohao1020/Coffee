<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <div class="logo">
          <el-icon :size="48" color="#8B4513"><CoffeeCup /></el-icon>
        </div>
        <h1 class="title">咖啡店管理系统</h1>
        <p class="subtitle">Coffee Shop Management System</p>
      </div>
      
      <el-form 
        ref="formRef" 
        :model="loginForm" 
        :rules="loginRules" 
        class="login-form"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input 
            v-model="loginForm.username"
            placeholder="请输入用户名"
            size="large"
            prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item prop="code" v-if="showCode">
          <div class="code-row">
            <el-input 
              v-model="loginForm.code"
              placeholder="验证码"
              size="large"
              prefix-icon="Key"
              :maxlength="6"
            />
            <el-button 
              class="code-btn"
              :disabled="countdown > 0"
              @click="sendCode"
            >
              {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
        
        <el-form-item>
          <el-checkbox v-model="loginForm.rememberMe">记住账号</el-checkbox>
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-footer">
        <p>© 2026 咖啡店管理系统 | 专业的门店管理解决方案</p>
      </div>
    </div>
    
    <div class="login-bg">
      <div class="bg-shape shape-1"></div>
      <div class="bg-shape shape-2"></div>
      <div class="bg-shape shape-3"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/modules/user'
import { login, getUserInfo, getMenus } from '@/api/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const showCode = ref(false)
const countdown = ref(0)

const loginForm = reactive({
  username: 'admin',
  password: '123456',
  code: '',
  rememberMe: true
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

const sendCode = () => {
  if (!loginForm.username) {
    ElMessage.warning('请先输入用户名')
    return
  }
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
}

const handleLogin = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    
    try {
      const loginResult = await login({
        username: loginForm.username,
        password: loginForm.password
      })
      
      const token = loginResult.token
      const userInfo = loginResult.userInfo
      
      userStore.login(token, userInfo)
      
      if (loginForm.rememberMe) {
        localStorage.setItem('remember_username', loginForm.username)
      } else {
        localStorage.removeItem('remember_username')
      }
      
      ElMessage.success('登录成功')
      
      const redirect = route.query.redirect || '/'
      router.push(redirect)
    } catch (error) {
      console.error('登录失败:', error)
      ElMessage.error(error.message || '登录失败，请检查用户名和密码')
    } finally {
      loading.value = false
    }
  })
}

onMounted(() => {
  const savedUsername = localStorage.getItem('remember_username')
  if (savedUsername) {
    loginForm.username = savedUsername
    loginForm.rememberMe = true
  }
})
</script>

<style lang="scss" scoped>
.login-container {
  width: 100%;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  position: relative;
  overflow: hidden;
}

.login-box {
  width: 420px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  position: relative;
  z-index: 10;
  backdrop-filter: blur(10px);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
  
  .logo {
    display: flex;
    justify-content: center;
    margin-bottom: 16px;
  }
  
  .title {
    font-size: 28px;
    font-weight: 600;
    color: #8B4513;
    margin: 0 0 8px 0;
  }
  
  .subtitle {
    font-size: 14px;
    color: #909399;
    margin: 0;
  }
}

.login-form {
  .el-form-item {
    margin-bottom: 24px;
  }
  
  :deep(.el-input__wrapper) {
    padding: 8px 15px;
    box-shadow: 0 0 0 1px #dcdfe6 inset;
    border-radius: 8px;
    
    &.is-focus {
      box-shadow: 0 0 0 1px #8B4513 inset;
    }
  }
  
  .code-row {
    display: flex;
    gap: 12px;
    
    .el-input {
      flex: 1;
    }
  }
  
  .code-btn {
    width: 120px;
    border-radius: 8px;
  }
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 8px;
  background: linear-gradient(135deg, #8B4513 0%, #A0522D 100%);
  border: none;
  
  &:hover {
    background: linear-gradient(135deg, #A0522D 0%, #8B4513 100%);
  }
}

.login-footer {
  margin-top: 30px;
  text-align: center;
  
  p {
    font-size: 12px;
    color: #c0c4cc;
    margin: 0;
  }
}

.login-bg {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  overflow: hidden;
  
  .bg-shape {
    position: absolute;
    border-radius: 50%;
    opacity: 0.1;
  }
  
  .shape-1 {
    width: 400px;
    height: 400px;
    background: #8B4513;
    top: -100px;
    left: -100px;
  }
  
  .shape-2 {
    width: 300px;
    height: 300px;
    background: #D2B48C;
    bottom: -50px;
    right: -50px;
  }
  
  .shape-3 {
    width: 200px;
    height: 200px;
    background: #A0522D;
    top: 50%;
    left: 60%;
    transform: translate(-50%, -50%);
  }
}
</style>
