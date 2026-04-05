<template>
  <div id="app">
    <el-container>
      <el-header class="header">
        <div class="logo">🎬 DokiTV</div>
        <el-menu mode="horizontal" router :default-active="$route.path" class="nav-menu">
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/category">分类</el-menu-item>
          <el-menu-item index="/search">搜索</el-menu-item>
        </el-menu>
        <div class="user-area">
          <template v-if="!token">
            <el-button type="primary" @click="showLogin = true">登录</el-button>
            <el-button @click="showRegister = true">注册</el-button>
          </template>
          <template v-else>
            <el-button type="primary" @click="$router.push('/upload')">
              📹 投稿
            </el-button>
            <el-dropdown @command="handleUserCommand">
              <span class="user-info-btn">
                <el-avatar :size="32">{{ userInfo?.nickname?.[0] }}</el-avatar>
                {{ userInfo?.nickname }}
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>

    <!-- 登录弹窗 -->
    <el-dialog v-model="showLogin" title="登录" width="400px">
      <el-form :model="loginForm" label-width="80px">
        <el-form-item label="邮箱">
          <el-input v-model="loginForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLogin = false">取消</el-button>
        <el-button type="primary" @click="handleLogin">登录</el-button>
      </template>
    </el-dialog>

    <!-- 注册弹窗 -->
    <el-dialog v-model="showRegister" title="注册" width="400px">
      <el-form :model="registerForm" label-width="80px">
        <el-form-item label="邮箱">
          <el-input v-model="registerForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="验证码">
          <el-input v-model="registerForm.code" placeholder="请输入验证码" style="width: 60%" />
          <el-button @click="handleSendCode" :disabled="countdown > 0" style="margin-left: 10px">
            {{ countdown > 0 ? `${countdown}s` : '发送验证码' }}
          </el-button>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="registerForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRegister = false">取消</el-button>
        <el-button type="primary" @click="handleRegister">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register, sendCode } from './api/user'

const router = useRouter()

const token = ref(localStorage.getItem('token') || '')
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
const showLogin = ref(false)
const showRegister = ref(false)
const countdown = ref(0)

const loginForm = ref({ email: '', password: '' })
const registerForm = ref({ email: '', password: '', nickname: '', code: '' })

const handleSendCode = async () => {
  if (!registerForm.value.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }
  try {
    const res = await sendCode(registerForm.value.email)
    if (res.code === 200) {
      ElMessage.success('验证码已发送，请查看后端控制台')
      countdown.value = 60
      const timer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) clearInterval(timer)
      }, 1000)
    } else {
      ElMessage.error(res.message || '发送失败')
    }
  } catch (e) {
    ElMessage.error('发送失败')
  }
}

const handleLogin = async () => {
  try {
    const res = await login(loginForm.value)
    if (res.code === 200) {
      token.value = res.data.token
      userInfo.value = res.data
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      showLogin.value = false
      ElMessage.success('登录成功')
    } else {
      ElMessage.error(res.message || '登录失败')
    }
  } catch (e) {
    ElMessage.error('登录失败')
  }
}

const handleRegister = async () => {
  try {
    const res = await register(registerForm.value)
    if (res.code === 200) {
      showRegister.value = false
      showLogin.value = true
      ElMessage.success('注册成功，请登录')
    } else {
      ElMessage.error(res.message || '注册失败')
    }
  } catch (e) {
    ElMessage.error('注册失败')
  }
}

const logout = () => {
  token.value = ''
  userInfo.value = null
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  ElMessage.success('已退出')
  router.push('/')
}

const handleUserCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    logout()
  }
}
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; }
.header {
  display: flex;
  align-items: center;
  background: #fff;
  border-bottom: 1px solid #eee;
  padding: 0 20px;
}
.logo {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  margin-right: 40px;
}
.nav-menu { flex: 1; border: none; }
.user-area { display: flex; gap: 10px; align-items: center; }
.user-info-btn { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.el-main { background: #f5f5f5; min-height: calc(100vh - 60px); }
</style>
