<template>
  <div>
    <PageHeader title="佣金查询" subtitle="佣金明细与月度汇总统计" />
    <!-- 统计卡片 -->
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-label">累计佣金（元）</div>
          <div class="stat-num red">
            <CountUp :value="Number(stats.totalAmount || 0)" :decimals="2" prefix="¥" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-label">本月佣金（元）</div>
          <div class="stat-num green">
            <CountUp :value="Number(stats.monthAmount || 0)" :decimals="2" prefix="¥" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-label">结算笔数</div>
          <div class="stat-num blue">
            <CountUp :value="Number(stats.totalCount || 0)" :decimals="0" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 明细 -->
    <el-card style="margin-top: 16px">
      <template #header>
        <div class="card-header">
          <span>佣金明细</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            @change="onDateChange"
          />
        </div>
      </template>
      <el-skeleton v-if="loading" :rows="5" animated />
      <el-empty v-else-if="!list.length" description="暂无佣金明细" :image-size="90" />
      <el-table v-else :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="businessTypeDesc" label="业务类型" width="120" />
        <el-table-column prop="customerName" label="客户" />
        <el-table-column prop="roleDesc" label="我的角色" width="110" />
        <el-table-column label="佣金金额" width="130">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <StatusTag :status="row.status" category="commission" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="结算时间" width="170" />
      </el-table>
      <div class="pagination-bar">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { commissionApi } from '@/api'
import StatusTag from '@/components/StatusTag.vue'
import CountUp from '@/components/CountUp.vue'

const stats = ref({})
const loading = ref(false)
const list = ref([])
const total = ref(0)
const dateRange = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, startDate: '', endDate: '' })

async function loadStats() {
  const res = await commissionApi.myStats()
  stats.value = res.data
}

async function loadData() {
  loading.value = true
  try {
    const res = await commissionApi.my(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function onDateChange(val) {
  query.startDate = val?.[0] || ''
  query.endDate = val?.[1] || ''
  query.pageNum = 1
  loadData()
}

onMounted(() => {
  loadStats()
  loadData()
})
</script>

<style scoped>
.stat-card { text-align: center; }
.stat-label { color: #909399; font-size: 14px; }
.stat-num { font-size: 30px; font-weight: bold; margin-top: 8px; }
.stat-num.red { color: #f56c6c; }
.stat-num.green { color: #67c23a; }
.stat-num.blue { color: #409eff; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
