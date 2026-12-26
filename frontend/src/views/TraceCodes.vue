<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-head">
        <span>溯源码管理</span>
        <el-button v-if="hasRole('ENTERPRISE')" type="primary" @click="openCreate">生成溯源码</el-button>
      </div>
    </template>

    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="traceCode" label="溯源码" width="180" />
      <el-table-column prop="batchId" label="批次ID" width="80" />
      <el-table-column prop="packageId" label="包装ID" width="80" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag size="small" type="success">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="scanCount" label="查询次数" width="100" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openTrace(row)">查看溯源页</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="dialog" title="生成溯源码" width="460px">
    <el-form :model="form" label-width="90px">
      <el-form-item label="批次">
        <el-select v-model="form.batchId" placeholder="选择批次" style="width: 100%">
          <el-option v-for="b in batches" :key="b.id" :label="b.batchNo" :value="b.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="包装ID">
        <el-input-number v-model="form.packageId" :min="1" style="width: 180px" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog = false">取消</el-button>
      <el-button type="primary" @click="generate">生成</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { hasRole } from '../utils/role'

const rows = ref([])
const batches = ref([])
const loading = ref(false)
const dialog = ref(false)
const form = reactive({ batchId: null, packageId: 1 })

async function load() {
  loading.value = true
  try {
    const [t, b] = await Promise.all([http.get('/trace/list'), http.get('/batch/list')])
    rows.value = t.data || []
    batches.value = b.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  form.batchId = batches.value.length ? batches.value[0].id : null
  form.packageId = 1
  dialog.value = true
}

async function generate() {
  if (!form.batchId) {
    ElMessage.warning('请选择批次')
    return
  }
  try {
    const res = await http.post('/trace/generate', null, {
      params: { batchId: form.batchId, packageId: form.packageId }
    })
    ElMessage.success('已生成溯源码：' + res.data.traceCode)
    dialog.value = false
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  }
}

function openTrace(row) {
  window.open('/index.html?code=' + encodeURIComponent(row.traceCode), '_blank')
}

onMounted(load)
</script>

<style scoped>
.card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
