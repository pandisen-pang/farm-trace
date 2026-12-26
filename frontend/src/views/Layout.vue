<template>
  <el-container class="layout">
    <el-aside width="210px" class="aside">
      <div class="logo">🌾 农产品溯源</div>
      <el-menu :default-active="route.path" router background-color="#ffffff" text-color="#33443b"
               active-text-color="#2f8f5b">
        <el-menu-item index="/dashboard">数据看板</el-menu-item>
        <el-menu-item index="/batches">批次管理</el-menu-item>
        <el-menu-item index="/farming">农事记录</el-menu-item>
        <el-menu-item index="/inspection">检测报告</el-menu-item>
        <el-menu-item index="/trace">溯源码</el-menu-item>
        <el-menu-item index="/recall">召回管理</el-menu-item>
        <el-menu-item v-if="isAdmin()" index="/users">用户管理</el-menu-item>
      </el-menu>
      <div class="aside-tip">溯源查询页：<br><a href="/" target="_blank">打开消费者端</a></div>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="title">农产品溯源系统 · 管理端</div>
        <div class="user">
          <span>{{ user.realName || user.username }}（{{ user.roleCode }}）</span>
          <el-button link type="primary" @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { isAdmin } from '../utils/role'

const route = useRoute()
const router = useRouter()
const user = computed(() => {
  try {
    return JSON.parse(localStorage.getItem('user') || '{}')
  } catch (e) {
    return {}
  }
})

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100%;
}
.aside {
  background: #fff;
  border-right: 1px solid #e6ece8;
  display: flex;
  flex-direction: column;
}
.logo {
  height: 58px;
  line-height: 58px;
  text-align: center;
  font-weight: 700;
  font-size: 16px;
  color: #2f8f5b;
  border-bottom: 1px solid #eef2ef;
}
.aside-tip {
  margin-top: auto;
  padding: 14px 18px;
  font-size: 12px;
  color: #8b9c93;
  line-height: 1.8;
  border-top: 1px solid #eef2ef;
}
.aside-tip a {
  color: #2f8f5b;
}
.header {
  height: 58px;
  background: #fff;
  border-bottom: 1px solid #e6ece8;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.title {
  font-weight: 600;
  font-size: 15px;
}
.user {
  font-size: 13px;
  color: #55655d;
  display: flex;
  align-items: center;
  gap: 10px;
}
.main {
  background: #f5f7f6;
  padding: 18px;
}
</style>
