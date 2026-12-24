<template>
  <div>
    <el-row :gutter="12">
      <el-col :span="6">
        <el-card shadow="never"><div class="stat"><div class="num">{{ stats.traceCodeCount ?? '-' }}</div><div class="label">溯源码数量</div></div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never"><div class="stat"><div class="num">{{ stats.batchCount ?? '-' }}</div><div class="label">生产批次</div></div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never"><div class="stat"><div class="num">{{ stats.scanTotal ?? '-' }}</div><div class="label">累计查询次数</div></div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never"><div class="stat"><div class="num">{{ stats.eventCount ?? '-' }}</div><div class="label">溯源事件数</div></div></el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top: 12px">
      <template #header>最近 7 天查询量</template>
      <div ref="trendRef" class="chart"></div>
    </el-card>

    <el-row :gutter="12" style="margin-top: 12px">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>各环节事件数量</template>
          <div ref="eventRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>查询最多的溯源码 Top10</template>
          <div ref="topRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import * as echarts from 'echarts'
import http from '../api/http'

const stats = reactive({})
const trendRef = ref(null)
const eventRef = ref(null)
const topRef = ref(null)
const charts = []

function initChart(el, option) {
  const chart = echarts.init(el)
  chart.setOption(option)
  charts.push(chart)
  return chart
}

async function load() {
  const res = await http.get('/trace/stats')
  Object.assign(stats, res.data || {})
  await nextTick()

  const daily = res.data.dailyScans || []
  initChart(trendRef.value, {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: daily.map((d) => d.day) },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: daily.map((d) => d.cnt),
      itemStyle: { color: '#3f9c6b', borderRadius: [4, 4, 0, 0] },
      barMaxWidth: 36
    }]
  })

  const types = res.data.eventTypes || []
  initChart(eventRef.value, {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, type: 'scroll' },
    series: [{
      type: 'pie',
      radius: ['38%', '65%'],
      center: ['50%', '45%'],
      data: types.map((t) => ({ name: t.type, value: t.cnt })),
      label: { formatter: '{b} {c}' }
    }]
  })

  const tops = res.data.topCodes || []
  initChart(topRef.value, {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 120, right: 30, top: 10, bottom: 20 },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: tops.map((t) => t.code).reverse() },
    series: [{
      type: 'bar',
      data: tops.map((t) => t.cnt).reverse(),
      itemStyle: { color: '#5aa9e6' },
      barMaxWidth: 18
    }]
  })
}

function onResize() {
  charts.forEach((c) => c.resize())
}

onMounted(() => {
  load()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  charts.forEach((c) => c.dispose())
})
</script>

<style scoped>
.stat { text-align: center; padding: 6px 0; }
.stat .num { font-size: 26px; font-weight: 700; color: #2f8f5b; }
.stat .label { font-size: 12px; color: #8b9c93; margin-top: 4px; }
.chart { height: 260px; }
</style>
