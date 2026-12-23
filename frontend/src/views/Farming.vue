<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-head">
        <span>农事记录</span>
        <div class="head-right">
          <el-select v-model="batchId" placeholder="选择批次" style="width: 220px" @change="load">
            <el-option v-for="b in batches" :key="b.id" :label="b.batchNo" :value="b.id" />
          </el-select>
          <el-button type="primary" :disabled="!batchId" @click="openCreate">新增记录</el-button>
        </div>
      </div>
    </template>

    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column label="时间" width="150">
        <template #default="{ row }">{{ fmt(row.operationDate) }}</template>
      </el-table-column>
      <el-table-column prop="recordType" label="类型" width="90">
        <template #default="{ row }">
          <el-tag size="small" effect="plain">{{ row.recordType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="operator" label="操作人" width="100" />
      <el-table-column prop="content" label="操作内容" min-width="220" show-overflow-tooltip />
      <el-table-column prop="materialName" label="使用物料" width="140" />
      <el-table-column prop="dosage" label="用量" width="110" />
      <el-table-column label="操作" width="90" fixed="right">
        <template #default="{ row }">
          <el-popconfirm title="确定删除？" @confirm="remove(row)">
            <template #reference>
              <el-button link type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!batchId" description="请先选择一个批次" />
  </el-card>

  <el-dialog v-model="dialog" title="新增农事记录" width="520px">
    <el-form :model="form" label-width="90px">
      <el-form-item label="类型">
        <el-select v-model="form.recordType" style="width: 100%">
          <el-option v-for="d in dict" :key="d.dictCode" :label="d.dictLabel" :value="d.dictCode" />
        </el-select>
      </el-form-item>
      <el-form-item label="操作时间">
        <el-date-picker v-model="form.operationDate" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss"
                        placeholder="选择时间" style="width: 100%" />
      </el-form-item>
      <el-form-item label="操作人">
        <el-input v-model="form.operator" placeholder="如 张大山" />
      </el-form-item>
      <el-form-item label="操作内容">
        <el-input v-model="form.content" type="textarea" :rows="2" placeholder="如 春季萌芽前施基肥" />
      </el-form-item>
      <el-form-item label="使用物料">
        <el-input v-model="form.materialName" placeholder="如 商品有机肥（可空）" />
      </el-form-item>
      <el-form-item label="用量">
        <el-input v-model="form.dosage" placeholder="如 每株 5kg（可空）" />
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

const batches = ref([])
const rows = ref([])
const dict = ref([])
const batchId = ref(null)
const loading = ref(false)
const dialog = ref(false)
const form = reactive({})

const fmt = (t) => (t ? String(t).replace('T', ' ').substring(0, 16) : '-')

async function init() {
  const [b, d] = await Promise.all([http.get('/batch/list'), http.get('/dict/type/record_type')])
  batches.value = b.data || []
  dict.value = d.data || []
  batchId.value = batches.value.length ? batches.value[0].id : null
  if (batchId.value) await load()
}

async function load() {
  if (!batchId.value) {
    rows.value = []
    return
  }
  loading.value = true
  try {
    const res = await http.get('/farming/by-batch/' + batchId.value)
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { recordType: '施肥', operator: '张大山' })
  dialog.value = true
}

async function save() {
  if (!form.recordType) {
    ElMessage.warning('请选择记录类型')
    return
  }
  try {
    await http.post('/farming', { ...form, batchId: batchId.value })
    ElMessage.success('已保存')
    dialog.value = false
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  }
}

async function remove(row) {
  try {
    await http.delete('/farming/' + row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  }
}

onMounted(init)
</script>

<style scoped>
.card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.head-right {
  display: flex;
  gap: 10px;
  align-items: center;
}
</style>
