<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-head">
        <span>检测报告</span>
        <div class="head-right">
          <el-select v-model="batchId" placeholder="选择批次" style="width: 220px" @change="load">
            <el-option v-for="b in batches" :key="b.id" :label="b.batchNo" :value="b.id" />
          </el-select>
          <el-button v-if="hasRole('ENTERPRISE')" type="primary" :disabled="!batchId" @click="openCreate">新增检测报告</el-button>
        </div>
      </div>
    </template>

    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="reportNo" label="报告编号" width="150" />
      <el-table-column prop="inspectOrg" label="检测机构" min-width="180" show-overflow-tooltip />
      <el-table-column label="检测时间" width="150">
        <template #default="{ row }">{{ fmt(row.inspectDate) }}</template>
      </el-table-column>
      <el-table-column prop="result" label="结论" width="90">
        <template #default="{ row }">
          <el-tag :type="row.result === '合格' ? 'success' : 'danger'" size="small">{{ row.result }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="报告文件" width="120">
        <template #default="{ row }">
          <a v-if="row.reportUrl" :href="row.reportUrl" target="_blank">查看报告</a>
          <span v-else class="muted">未上传</span>
        </template>
      </el-table-column>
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

    <el-empty v-if="!batchId" description="请先选择一个批次" />
  </el-card>

  <el-dialog v-model="dialog" title="新增检测报告" width="560px">
    <el-form :model="form" label-width="90px">
      <el-form-item label="报告编号">
        <el-input v-model="form.reportNo" placeholder="如 JC20260925-01" />
      </el-form-item>
      <el-form-item label="检测机构">
        <el-input v-model="form.inspectOrg" placeholder="如 安阳市农产品质量检测中心" />
      </el-form-item>
      <el-form-item label="检测时间">
        <el-date-picker v-model="form.inspectDate" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss"
                        placeholder="选择时间" style="width: 100%" />
      </el-form-item>
      <el-form-item label="检测结论">
        <el-select v-model="form.result" style="width: 160px">
          <el-option label="合格" value="合格" />
          <el-option label="不合格" value="不合格" />
        </el-select>
      </el-form-item>
      <el-form-item label="检测项目">
        <el-input v-model="form.itemJson" type="textarea" :rows="2"
                  placeholder='JSON 文本，如 {"农药残留":"未检出"}' />
      </el-form-item>
      <el-form-item label="报告文件">
        <input ref="fileRef" type="file" accept=".pdf,.jpg,.jpeg,.png" @change="onFileChange" />
        <div class="tip">支持 pdf / jpg / png，单文件不超过 10MB</div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="save">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { hasRole } from '../utils/role'

const batches = ref([])
const rows = ref([])
const batchId = ref(null)
const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const form = reactive({})
const fileRef = ref(null)
const selectedFile = ref(null)

const fmt = (t) => (t ? String(t).replace('T', ' ').substring(0, 16) : '-')

async function init() {
  const res = await http.get('/batch/list')
  batches.value = res.data || []
  batchId.value = batches.value.length ? batches.value[0].id : null
  if (batchId.value) await load()
}

async function load() {
  if (!batchId.value) return
  loading.value = true
  try {
    const res = await http.get('/inspection/by-batch/' + batchId.value)
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { result: '合格' })
  selectedFile.value = null
  dialog.value = true
}

function onFileChange(e) {
  selectedFile.value = e.target.files && e.target.files[0] ? e.target.files[0] : null
}

async function save() {
  if (!form.reportNo) {
    ElMessage.warning('请填写报告编号')
    return
  }
  saving.value = true
  try {
    let reportUrl = null
    if (selectedFile.value) {
      const fd = new FormData()
      fd.append('file', selectedFile.value)
      fd.append('batchId', batchId.value)
      const up = await http.post('/inspection/upload', fd, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      reportUrl = up.data.url
    }
    await http.post('/inspection', { ...form, batchId: batchId.value, reportUrl })
    ElMessage.success('已保存检测报告')
    dialog.value = false
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await http.delete('/inspection/' + row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  }
}

onMounted(init)
</script>

<style scoped>
.card-head { display: flex; justify-content: space-between; align-items: center; }
.head-right { display: flex; gap: 10px; align-items: center; }
.tip { font-size: 12px; color: #9aaba2; margin-top: 4px; }
.muted { color: #b0bdb6; }
</style>
