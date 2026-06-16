<template>
  <div>
    <PageHeader title="统计报表" subtitle="多维度统计分析与数据导出" />
    <el-card>
      <el-tabs v-model="activeTab" @tab-change="onTabChange">
      <!-- 按校园 -->
      <el-tab-pane label="按校园统计" name="campus">
        <div class="toolbar">
          <el-dropdown trigger="click" @command="(r) => exportFile('business', r)">
            <el-button type="success" :icon="Download" :loading="exporting">
              导出业务记录<el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="month">本月数据</el-dropdown-item>
                <el-dropdown-item command="quarter">本季度数据</el-dropdown-item>
                <el-dropdown-item command="all">全部数据</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        <el-table :data="campusData" border stripe v-loading="loading">
          <el-table-column type="index" label="排名" width="70" />
          <el-table-column prop="campusName" label="校园" />
          <el-table-column prop="total" label="发展总量" />
          <el-table-column prop="approved" label="已通过" />
        </el-table>
      </el-tab-pane>

      <!-- 按时间 -->
      <el-tab-pane label="按时间统计" name="time">
        <div class="toolbar">
          <el-radio-group v-model="granularity" @change="loadTime">
            <el-radio-button value="day">按天</el-radio-button>
            <el-radio-button value="week">按周</el-radio-button>
            <el-radio-button value="month">按月</el-radio-button>
          </el-radio-group>
        </div>
        <el-table :data="timeData" border stripe v-loading="loading">
          <el-table-column prop="time" label="时间" />
          <el-table-column prop="total" label="发展总量" />
          <el-table-column prop="approved" label="已通过" />
        </el-table>
      </el-tab-pane>

      <!-- 按人员 -->
      <el-tab-pane label="按人员统计" name="person">
        <div class="toolbar">
          <el-dropdown trigger="click" @command="(r) => exportFile('commission', r)">
            <el-button type="success" :icon="Download" :loading="exporting">
              导出佣金明细<el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="month">本月数据</el-dropdown-item>
                <el-dropdown-item command="quarter">本季度数据</el-dropdown-item>
                <el-dropdown-item command="all">全部数据</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        <el-table :data="personData" border stripe v-loading="loading">
          <el-table-column type="index" label="排名" width="70" />
          <el-table-column prop="userName" label="姓名" />
          <el-table-column prop="total" label="发展总量" />
          <el-table-column prop="approved" label="已通过" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElLoading, ElMessageBox } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { statsApi } from '@/api'

const activeTab = ref('campus')
const loading = ref(false)
const exporting = ref(false)
const granularity = ref('day')
const campusData = ref([])
const timeData = ref([])
const personData = ref([])

async function loadCampus() {
  loading.value = true
  try { campusData.value = (await statsApi.byCampus()).data } finally { loading.value = false }
}
async function loadTime() {
  loading.value = true
  try { timeData.value = (await statsApi.byTime(granularity.value)).data } finally { loading.value = false }
}
async function loadPerson() {
  loading.value = true
  try { personData.value = (await statsApi.byPerson()).data } finally { loading.value = false }
}

function onTabChange(name) {
  if (name === 'campus') loadCampus()
  else if (name === 'time') loadTime()
  else if (name === 'person') loadPerson()
}

function downloadBlob(res, filename) {
  const url = window.URL.createObjectURL(new Blob([res.data]))
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  a.click()
  window.URL.revokeObjectURL(url)
}

const RANGE_LABEL = { month: '本月', quarter: '本季度', all: '全部' }

async function exportFile(type, range) {
  if (exporting.value) return
  const typeLabel = type === 'business' ? '业务发展记录' : '佣金结算明细'
  try {
    await ElMessageBox.confirm(
      `确认导出【${RANGE_LABEL[range]}】的${typeLabel}为 Excel 文件？`,
      '导出确认',
      { type: 'info', confirmButtonText: '确认导出', cancelButtonText: '取消' }
    )
  } catch (e) {
    return // 用户取消
  }
  exporting.value = true
  const loadingInstance = ElLoading.service({
    lock: true,
    text: `正在导出${RANGE_LABEL[range]}数据，请稍候...`,
    background: 'rgba(0,0,0,0.5)'
  })
  try {
    const isBusiness = type === 'business'
    const res = isBusiness
      ? await statsApi.exportBusiness({ range })
      : await statsApi.exportCommission({ range })
    const baseName = isBusiness ? '业务发展记录' : '佣金结算明细'
    downloadBlob(res, `${baseName}_${RANGE_LABEL[range]}.xlsx`)
    ElMessage.success(`已导出${RANGE_LABEL[range]}数据`)
  } catch (e) {
    ElMessage.error('导出失败，请重试')
  } finally {
    loadingInstance.close()
    exporting.value = false
  }
}

onMounted(loadCampus)
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
</style>
