<template>
  <div v-loading="loading">
    <PageHeader title="数据概览" subtitle="渠道发展与佣金核心指标一览" />
    <!-- KPI 卡片 -->
    <el-row :gutter="16">
      <el-col :span="6" v-for="kpi in kpis" :key="kpi.label">
        <div class="kpi-card" :class="kpi.theme">
          <div class="kpi-icon"><el-icon><component :is="kpi.icon" /></el-icon></div>
          <div class="kpi-body">
            <div class="kpi-label">{{ kpi.label }}</div>
            <div class="kpi-num">
              <CountUp :value="kpi.num" :decimals="kpi.decimals" :prefix="kpi.prefix" />
            </div>
            <div class="kpi-foot" v-if="kpi.delta !== undefined">
              较上月
              <span :class="kpi.delta >= 0 ? 'up' : 'down'">
                <el-icon><component :is="kpi.delta >= 0 ? 'Top' : 'Bottom'" /></el-icon>
                {{ kpi.deltaText }}
              </span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="15">
        <el-card class="rounded-card">
          <template #header><span class="card-title">近30天发展量趋势</span></template>
          <div ref="lineRef" style="height: 320px"></div>
        </el-card>
      </el-col>
      <el-col :span="9">
        <el-card class="rounded-card">
          <template #header><span class="card-title">业务类型占比</span></template>
          <div ref="pieRef" style="height: 320px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 待审核快捷区 -->
    <el-card class="rounded-card" style="margin-top: 16px">
      <template #header>
        <div class="card-header">
          <span class="card-title">最近待审核业务</span>
          <el-button text type="primary" @click="$router.push('/admin/audit')">查看全部</el-button>
        </div>
      </template>
      <el-table :data="pendingList" v-if="pendingList.length">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="submitterName" label="提交人" width="110" />
        <el-table-column prop="businessTypeDesc" label="业务类型" width="120" />
        <el-table-column prop="customerName" label="客户" width="110" />
        <el-table-column prop="customerPhone" label="客户手机" width="140" />
        <el-table-column prop="createTime" label="提交时间" />
        <el-table-column label="操作" width="170">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="approve(row)">通过</el-button>
            <el-button size="small" type="danger" @click="reject(row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无待审核业务，一切都处理完啦~" :image-size="90" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick, computed } from 'vue'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'
import { statsApi, businessApi } from '@/api'
import { formatMoney } from '@/utils/format'
import CountUp from '@/components/CountUp.vue'

const loading = ref(false)
const data = ref({})
const pendingList = ref([])
const pieRef = ref()
const lineRef = ref()
let pieChart = null
let lineChart = null

const kpis = computed(() => {
  const d = data.value
  return [
    { label: '总发展量', num: Number(d.totalBusiness ?? 0), decimals: 0, prefix: '', icon: 'Document', theme: 'red' },
    {
      label: '本月发展量', num: Number(d.monthBusiness ?? 0), decimals: 0, prefix: '',
      icon: 'TrendCharts', theme: 'blue',
      delta: d.businessDelta ?? 0, deltaText: `${Math.abs(d.businessDelta ?? 0)} 笔`
    },
    { label: '累计佣金(元)', num: Number(d.totalCommission ?? 0), decimals: 2, prefix: '¥', icon: 'Wallet', theme: 'green' },
    {
      label: '本月佣金(元)', num: Number(d.monthCommission ?? 0), decimals: 2, prefix: '¥',
      icon: 'Money', theme: 'orange',
      delta: Number(d.commissionDelta ?? 0), deltaText: `¥${formatMoney(Math.abs(Number(d.commissionDelta ?? 0)))}`
    }
  ]
})

async function load() {
  loading.value = true
  try {
    const res = await statsApi.overview()
    data.value = res.data
    const p = await businessApi.pending({ pageNum: 1, pageSize: 10 })
    pendingList.value = p.data.records
    await nextTick()
    renderLine(res.data.trend || [])
    renderPie(res.data.byType || [])
  } finally {
    loading.value = false
  }
}

function renderPie(byType) {
  pieChart = echarts.init(pieRef.value)
  pieChart.setOption({
    color: ['#E5202E', '#1890ff', '#52C41A'],
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: ['45%', '70%'],
        avoidLabelOverlap: true,
        label: { formatter: '{b}\n{d}%' },
        data: byType.map((i) => ({ name: i.name, value: i.count })),
        emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.3)' } }
      }
    ]
  })
}

function renderLine(trend) {
  lineChart = echarts.init(lineRef.value)
  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', boundaryGap: false, data: trend.map((i) => i.date.slice(5)) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        name: '发展量',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        itemStyle: { color: '#E5202E' },
        lineStyle: { color: '#E5202E', width: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(229,32,46,0.35)' },
            { offset: 1, color: 'rgba(229,32,46,0.02)' }
          ])
        },
        data: trend.map((i) => i.count)
      }
    ]
  })
}

function approve(row) {
  ElMessageBox.confirm(`确认通过「${row.customerName}」的${row.businessTypeDesc}？通过后将计算佣金。`,
    '审核确认', { type: 'success' }).then(async () => {
    await businessApi.approve(row.id)
    ElMessage.success('审核通过，佣金已结算')
    load()
  })
}

function reject(row) {
  ElMessageBox.prompt('请输入拒绝原因', `拒绝「${row.customerName}」的业务`, {
    inputPattern: /\S+/,
    inputErrorMessage: '拒绝原因不能为空',
    type: 'warning'
  }).then(async ({ value }) => {
    await businessApi.reject(row.id, { rejectReason: value })
    ElMessage.success('已拒绝')
    load()
  }).catch(() => {})
}

function handleResize() {
  pieChart?.resize()
  lineChart?.resize()
}

onMounted(() => {
  load()
  window.addEventListener('resize', handleResize)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  pieChart?.dispose()
  lineChart?.dispose()
})
</script>

<style scoped>
/* KPI 卡片 */
.kpi-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 22px 20px;
  border-radius: 16px;
  color: #fff;
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.14);
  cursor: default;
  position: relative;
  overflow: hidden;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.kpi-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 14px 36px rgba(0, 0, 0, 0.2);
}
/* 光泽扫过动效 */
.kpi-card::after {
  content: '';
  position: absolute;
  top: -60%;
  left: -80%;
  width: 60%;
  height: 220%;
  background: linear-gradient(105deg, transparent 30%, rgba(255,255,255,0.18) 50%, transparent 70%);
  transform: skewX(-20deg);
  transition: left 0.6s ease;
}
.kpi-card:hover::after {
  left: 130%;
}

.kpi-card.red    { background: linear-gradient(135deg, #E5202E 0%, #c41c29 50%, #ff5060 100%); }
.kpi-card.blue   { background: linear-gradient(135deg, #1890ff 0%, #096dd9 50%, #36c5f0 100%); }
.kpi-card.green  { background: linear-gradient(135deg, #52C41A 0%, #389e0d 50%, #73d13d 100%); }
.kpi-card.orange { background: linear-gradient(135deg, #fa8c16 0%, #d46b08 50%, #ffa940 100%); }

.kpi-icon {
  width: 60px;
  height: 60px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}
.kpi-label {
  font-size: 13px;
  opacity: 0.88;
  font-weight: 500;
  letter-spacing: 0.3px;
}
.kpi-num {
  font-size: 30px;
  font-weight: 700;
  margin: 5px 0;
  letter-spacing: -0.5px;
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
}
.kpi-foot {
  font-size: 12px;
  opacity: 0.85;
  display: flex;
  align-items: center;
  gap: 4px;
}
.kpi-foot .up,
.kpi-foot .down {
  display: inline-flex;
  align-items: center;
  font-weight: 600;
}

/* 图表卡片 */
.rounded-card { border-radius: 12px; box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08); }
.card-title {
  font-weight: 600;
  font-size: 15px;
  color: #1a1a2e;
  display: flex;
  align-items: center;
  gap: 8px;
}
.card-title::before {
  content: '';
  display: inline-block;
  width: 4px;
  height: 16px;
  background: linear-gradient(180deg, #e5202e, #ff6a6a);
  border-radius: 2px;
}
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
