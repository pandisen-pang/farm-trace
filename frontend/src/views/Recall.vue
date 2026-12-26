<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-head">
        <span>召回管理</span>
        <el-button v-if="hasRole('ENTERPRISE')" type="primary" @click="openCreate">新增召回</el-button>
      </div>
    </template>

    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="recallNo" label="召回单号" width="130" />
      <el-table-column label="批次" width="160">
        <template #default="{ row }">{{ batchNo(row.batchId) }}</template>
      </el-table-column>
      <el-table-column prop="reason" label="召回原因" min-width="220" show-overflow-tooltip />
      <el-table-column label="数量" width="100">
        <template #default="{ row }">{{ row.quantity }} {{ row.unit }}</template>
      </el-table-column>
      <el-table-column label="召回时间" width="150">
        <template #default="{ row }">{{ fmt(row.recallTime) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === '已完成' ? 'success' : 'warning'" size="small">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="operator" label="操作人" width="100" />
      <el-table-column v-if="hasRole('ENTERPRISE')" label="操作" width="90" fixed="right">
        <template #default="{ row }">
          <el-popconfirm title="确定删除？" @confirm="remove(row)">
            <template #reference>
              <el-button link type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="dialog" title="新增召回记录" width="540px">
    <el-form :model="form" label-width="90px">
      <el-form-item label="召回单号">
        <el-input v-model="form.recallNo" placeholder="如 RC2026002" />
      </el-form-item>
      <el-form-item label="批次">
        <el-select v-model="form.batchId" style="width: 100%">
          <el-option v-for="b in batches" :key="b.id" :label="b.batchNo" :value="b.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="召回原因">
        <el-input v-model="form.reason" type="textarea" :rows="2" placeholder="说明召回原因" />
      </el-form-item>
      <el-form-item label="召回数量">
        <el-input-number v-model="form.quantity" :min="0" :precision="2" style="width: 160px" />
        <el-input v-model="form.unit" placeholder="单位" style="width: 90px; margin-left: 10px" />
      </el-form-item>
      <el-form-item label="召回时间">
        <el-date-picker v-model="form.recallTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss"
                        style="width: 100%" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status" style="width: 160px">
          <el-option v-for="d in dict" :key="d.dictCode" :label="d.dictLabel" :value="d.dictCode" />
        </el-select>
      </el-form-item>
      <el-form-item label="操作人">
        <el-input v-model="form.operator" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="2" />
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
import { hasRole } from '../utils/role'

const rows = ref([])
const batches = ref([])
const dict = ref([])
const loading = ref(false)
const dialog = ref(false)
const form = reactive({})

const fmt = (t) => (t ? String(t).replace('T', ' ').substring(0, 16) : '-')
const batchNo = (id) => (batches.value.find((b) => b.id === id) || {}).batchNo || id

async function load() {
  loading.value = true
  try {
    const [r, b, d] = await Promise.all([
      http.get('/recall/list'),
      http.get('/batch/list'),
      http.get('/dict/type/recall_status')
    ])
    rows.value = r.data || []
    batches.value = b.data || []
    dict.value = d.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, {
    batchId: batches.value.length ? batches.value[0].id : null,
    status: '进行中',
    unit: '箱'
  })
  dialog.value = true
}

async function save() {
  if (!form.recallNo) {
    ElMessage.warning('请填写召回单号')
    return
  }
  try {
    await http.post('/recall', form)
    ElMessage.success('已保存')
    dialog.value = false
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  }
}

async function remove(row) {
  try {
    await http.delete('/recall/' + row.id)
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
