<template>
  <div>
    <PageHeader title="我的业绩" subtitle="已通过的发展记录与实得佣金" />
    <SearchBar>
      <el-form-item label="业务类型">
        <el-select v-model="query.businessType" clearable placeholder="全部" style="width: 150px">
          <el-option label="移网业务" value="MOBILE" />
          <el-option label="宽带业务" value="BROADBAND" />
          <el-option label="二次业务" value="SECONDARY" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </SearchBar>

    <el-card>
      <template #header>
        <span>已审核通过的发展记录</span>
      </template>
      <el-skeleton v-if="loading" :rows="5" animated />
      <el-empty v-else-if="!list.length" description="暂无已通过的业绩记录" :image-size="90" />
      <el-table v-else :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="businessTypeDesc" label="业务类型" width="120" />
        <el-table-column prop="customerName" label="客户姓名" />
        <el-table-column prop="customerPhone" label="客户手机" width="140" />
        <el-table-column label="实得佣金" width="130">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold">¥{{ row.myCommission ?? 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170" />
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
import { businessApi } from '@/api'
import SearchBar from '@/components/SearchBar.vue'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, businessType: '', status: 'APPROVED' })

async function loadData() {
  loading.value = true
  try {
    const res = await businessApi.myList(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function reset() {
  query.businessType = ''
  query.pageNum = 1
  loadData()
}

onMounted(loadData)
</script>
