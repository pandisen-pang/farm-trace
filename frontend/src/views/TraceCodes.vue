<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-head">
        <span>溯源码管理</span>
        <el-button type="primary" @click="openCreate">生成溯源码</el-button>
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
      <el-table-column prop="scanCount" label="扫码次数" width="100" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="showQr(row)">二维码</el-button>
          <el-button link type="primary" @click="goScan(row)">扫码预览</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="qrcodeDialog" title="溯源码二维码" width="360px">
    <div class="qr-box" v-if="current">
      <img :src="qrUrl(current.traceCode)" alt="二维码" />
      <div class="qr-code">{{ current.traceCode }}</div>
      <div class="qr-tip">打印后贴在包装上，消费者扫码即可查询溯源信息</div>
      <el-button type="primary" @click="printQr">打印二维码</el-button>
    </div>
  </el-dialog>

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

const rows = ref([])
const batches = ref([])
const loading = ref(false)
const dialog = ref(false)
const qrcodeDialog = ref(false)
const current = ref(null)
const form = reactive({ batchId: null, packageId: 1 })

const qrUrl = (code) => '/api/trace/qr/' + encodeURIComponent(code)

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
    current.value = res.data
    qrcodeDialog.value = true
  } catch (e) {
    /* 拦截器已提示 */
  }
}

function showQr(row) {
  current.value = row
  qrcodeDialog.value = true
}

function goScan(row) {
  window.open('/index.html?code=' + encodeURIComponent(row.traceCode), '_blank')
}

function printQr() {
  const code = current.value.traceCode
  const w = window.open('', '_blank', 'width=420,height=520')
  w.document.write(
    '<html><head><title>溯源码 ' + code + '</title></head><body style="text-align:center;font-family:sans-serif;">' +
      '<h3>农产品溯源标签</h3>' +
      '<img src="' + window.location.origin + qrUrl(code) + '" width="260" height="260" />' +
      '<div style="font-size:18px;letter-spacing:1px;margin-top:8px;">' + code + '</div>' +
      '<div style="font-size:12px;color:#777;margin-top:6px;">扫码查询产地、农事、检测与流通信息</div>' +
      '</body></html>'
  )
  w.document.close()
  w.focus()
  setTimeout(() => w.print(), 300)
}

onMounted(load)
</script>

<style scoped>
.card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.qr-box {
  text-align: center;
}
.qr-box img {
  width: 240px;
  height: 240px;
  border: 1px solid #e6ece8;
  border-radius: 8px;
}
.qr-code {
  font-size: 16px;
  letter-spacing: 1px;
  margin-top: 8px;
}
.qr-tip {
  font-size: 12px;
  color: #8b9c93;
  margin: 8px 0 14px;
}
</style>
