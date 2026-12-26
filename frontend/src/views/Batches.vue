<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-head">
        <span>批次管理</span>
        <el-button v-if="hasRole('ENTERPRISE')" type="primary" @click="openCreate">新增批次</el-button>
      </div>
    </template>

    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="batchNo" label="批次号" width="150" />
      <el-table-column label="产品" min-width="160">
        <template #default="{ row }">{{ productName(row.productId) }}</template>
      </el-table-column>
      <el-table-column label="基地" min-width="160">
        <template #default="{ row }">{{ baseName(row.baseId) }}</template>
      </el-table-column>
      <el-table-column label="种植时间" width="150">
        <template #default="{ row }">{{ fmt(row.plantDate) }}</template>
      </el-table-column>
      <el-table-column label="采收时间" width="150">
        <template #default="{ row }">{{ fmt(row.harvestDate) }}</template>
      </el-table-column>
      <el-table-column label="产量" width="110">
        <template #default="{ row }">{{ row.quantity }} {{ row.unit }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === '已加工' ? 'success' : 'info'" size="small">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="hasRole('ENTERPRISE')" label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除该批次？" @confirm="remove(row)">
            <template #reference>
              <el-button link type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="dialog" :title="form.id ? '编辑批次' : '新增批次'" width="560px">
    <el-form :model="form" label-width="90px">
      <el-form-item label="批次号">
        <el-input v-model="form.batchNo" placeholder="如 BATCH2026002" />
      </el-form-item>
      <el-form-item label="产品">
        <el-select v-model="form.productId" placeholder="请选择" style="width: 100%">
          <el-option v-for="p in products" :key="p.id" :label="p.productName" :value="p.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="基地">
        <el-select v-model="form.baseId" placeholder="请选择" style="width: 100%">
          <el-option v-for="b in bases" :key="b.id" :label="b.baseName" :value="b.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="农户">
        <el-select v-model="form.farmerId" placeholder="请选择" style="width: 100%">
          <el-option v-for="f in farmers" :key="f.id" :label="f.farmerName" :value="f.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="种植时间">
        <el-date-picker v-model="form.plantDate" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss"
                        placeholder="选择时间" style="width: 100%" />
      </el-form-item>
      <el-form-item label="采收时间">
        <el-date-picker v-model="form.harvestDate" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss"
                        placeholder="选择时间" style="width: 100%" />
      </el-form-item>
      <el-form-item label="产量">
        <el-input-number v-model="form.quantity" :min="0" :precision="2" style="width: 180px" />
        <el-input v-model="form.unit" placeholder="单位" style="width: 100px; margin-left: 10px" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status" style="width: 180px">
          <el-option label="种植中" value="种植中" />
          <el-option label="已采收" value="已采收" />
          <el-option label="已加工" value="已加工" />
        </el-select>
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
const products = ref([])
const bases = ref([])
const farmers = ref([])
const loading = ref(false)
const dialog = ref(false)
const form = reactive({})

const fmt = (t) => (t ? String(t).replace('T', ' ').substring(0, 16) : '-')
const productName = (id) => (products.value.find((x) => x.id === id) || {}).productName || id
const baseName = (id) => (bases.value.find((x) => x.id === id) || {}).baseName || id

async function load() {
  loading.value = true
  try {
    const [b, p, bs, f] = await Promise.all([
      http.get('/batch/list'),
      http.get('/product/list'),
      http.get('/base/list'),
      http.get('/farmer/list')
    ])
    rows.value = b.data || []
    products.value = p.data || []
    bases.value = bs.data || []
    farmers.value = f.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { status: '种植中', unit: 'kg' })
  dialog.value = true
}

function openEdit(row) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row)
  dialog.value = true
}

async function save() {
  if (!form.batchNo) {
    ElMessage.warning('请填写批次号')
    return
  }
  try {
    if (form.id) {
      await http.put('/batch', form)
    } else {
      await http.post('/batch', form)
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
    await http.delete('/batch/' + row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  }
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
