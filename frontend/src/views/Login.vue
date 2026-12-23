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

      <div class="hint">演示账号：admin / 123456（管理员）　lvyuan / 123456（企业）</div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api/http'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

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
    router.push('/batches')
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}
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
.hint {
  margin-top: 16px;
  font-size: 12px;
  color: #93a29b;
  line-height: 1.6;
}
</style>
