<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-head">
        <span>用户管理</span>
        <el-button type="primary" @click="openCreate">新增用户</el-button>
      </div>
    </template>

    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="账号" width="140" />
      <el-table-column prop="realName" label="姓名" width="120" />
      <el-table-column prop="phone" label="手机号" width="140" />
      <el-table-column prop="roleCode" label="角色" width="120">
        <template #default="{ row }">
          <el-tag size="small" :type="row.roleCode === 'ADMIN' ? 'danger' : 'primary'">{{ row.roleCode }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除该用户？" @confirm="remove(row)">
            <template #reference>
              <el-button link type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="dialog" :title="form.id ? '编辑用户' : '新增用户'" width="500px">
    <el-form :model="form" label-width="80px">
      <el-form-item label="账号">
        <el-input v-model="form.username" :disabled="!!form.id" placeholder="登录账号" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="form.password" type="password" show-password
                  :placeholder="form.id ? '留空表示不修改' : '留空默认 123456'" />
      </el-form-item>
      <el-form-item label="姓名">
        <el-input v-model="form.realName" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="form.phone" />
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="form.roleCode" style="width: 180px">
          <el-option v-for="r in roles" :key="r.id" :label="r.roleName + '（' + r.roleCode + '）'" :value="r.roleCode" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog = false">取消</el-button>
      <el-button type="primary" @click="save">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api/http'

const rows = ref([])
const roles = ref([])
const loading = ref(false)
const dialog = ref(false)
const form = reactive({})

async function load() {
  loading.value = true
  try {
    const [u, r] = await Promise.all([http.get('/auth/users'), http.get('/auth/roles')])
    rows.value = u.data || []
    roles.value = r.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { roleCode: 'FARMER', status: 1 })
  dialog.value = true
}

function openEdit(row) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row)
  form.password = ''
  dialog.value = true
}

async function save() {
  if (!form.username && !form.id) {
    ElMessage.warning('请填写账号')
    return
  }
  const payload = { ...form }
  if (!payload.password) delete payload.password
  try {
    if (form.id) {
      await http.put('/auth/users', payload)
    } else {
      await http.post('/auth/users', payload)
    }
    ElMessage.success('保存成功')
    dialog.value = false
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  }
}

async function remove(row) {
  try {
    await http.delete('/auth/users/' + row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  }
}

onMounted(load)
</script>

<style scoped>
.card-head { display: flex; justify-content: space-between; align-items: center; }
</style>
