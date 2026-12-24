<template>
  <div class="login-wrap">
    <el-card class="login-card" shadow="always">
      <div class="brand">
        <div class="logo">🌾</div>
        <h2>农产品溯源系统</h2>
        <p>管理端 · Spring Cloud 微服务</p>
      </div>

      <el-form :model="form" @keyup.enter="submit" label-position="top">
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="请输入账号" size="large" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" @click="submit" style="width:100%">
          登 录
        </el-button>
      </el-form>

      <div class="switch-line">
        还没有账号？
        <el-button link type="primary" @click="openRegister">立即注册</el-button>
      </div>

      <div class="hint">演示账号：admin / 123456（管理员）　lvyuan / 123456（企业）</div>
    </el-card>
  </div>

  <el-dialog v-model="regDialog" title="注册账号" width="420px">
    <el-form :model="regForm" label-width="90px">
      <el-form-item label="账号">
        <el-input v-model="regForm.username" placeholder="3~30 位登录账号" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="regForm.password" type="password" show-password placeholder="至少 6 位" />
      </el-form-item>
      <el-form-item label="确认密码">
        <el-input v-model="regForm.confirm" type="password" show-password placeholder="再输入一次密码" />
      </el-form-item>
      <el-form-item label="姓名">
        <el-input v-model="regForm.realName" placeholder="可空，默认同账号" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="regForm.phone" placeholder="可空" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="regDialog = false">取消</el-button>
      <el-button type="primary" :loading="regLoading" @click="register">注册</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api/http'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const regLoading = ref(false)
const regDialog = ref(false)
const form = reactive({ username: '', password: '' })
const regForm = reactive({ username: '', password: '', confirm: '', realName: '', phone: '' })

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const res = await http.post('/auth/login', form)
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('user', JSON.stringify(res.data))
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}

function openRegister() {
  Object.assign(regForm, { username: '', password: '', confirm: '', realName: '', phone: '' })
  regDialog.value = true
}

async function register() {
  if (!regForm.username || !regForm.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  if (regForm.password.length < 6) {
    ElMessage.warning('密码长度不能少于 6 位')
    return
  }
  if (regForm.password !== regForm.confirm) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  regLoading.value = true
  try {
    await http.post('/auth/register', {
      username: regForm.username.trim(),
      password: regForm.password,
      realName: regForm.realName,
      phone: regForm.phone
    })
    ElMessage.success('注册成功，请登录')
    regDialog.value = false
    form.username = regForm.username.trim()
    form.password = ''
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    regLoading.value = false
  }
}

onMounted(() => {
  // 消费者首页点“注册”会带 ?register=1 进来
  if (route.query.register) {
    openRegister()
  }
})
</script>

<style scoped>
.login-wrap {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(160deg, #eaf6ee 0%, #e8f0fb 100%);
}
.login-card {
  width: 380px;
  border-radius: 14px;
}
.brand {
  text-align: center;
  margin-bottom: 18px;
}
.logo {
  font-size: 34px;
}
.brand h2 {
  margin: 6px 0 2px;
  font-size: 19px;
  letter-spacing: 1px;
}
.brand p {
  margin: 0;
  color: #8b9c93;
  font-size: 12px;
}
.switch-line {
  margin-top: 12px;
  text-align: center;
  font-size: 13px;
  color: #6b7c72;
}
.hint {
  margin-top: 14px;
  font-size: 12px;
  color: #93a29b;
  line-height: 1.6;
}
</style>
