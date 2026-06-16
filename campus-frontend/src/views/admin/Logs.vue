<template>
  <div>
    <PageHeader title="操作日志" subtitle="系统操作行为审计记录" />
    <SearchBar>
      <el-form-item label="操作人">
        <el-input v-model="query.username" clearable />
      </el-form-item>
      <el-form-item label="操作类型">
        <el-input v-model="query.action" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </SearchBar>

    <el-card>
      <el-skeleton v-if="loading" :rows="6" animated />
      <el-empty v-else-if="!list.length" description="暂无操作日志" :image-size="90" />
      <el-table v-else :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="操作人" width="120" />
        <el-table-column prop="action" label="操作" width="130" />
        <el-table-column prop="detail" label="详情" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP" width="150" />
        <el-table-column prop="createTime" label="时间" width="180" />
      </el-table>
      <div class="pagination-bar">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @current-change="loadData"
          @size-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { systemApi } from '@/api'
import SearchBar from '@/components/SearchBar.vue'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, username: '', action: '' })

async function loadData() {
  loading.value = true
  try {
    const res = await systemApi.logs(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function reset() {
  query.username = ''
  query.action = ''
  query.pageNum = 1
  loadData()
}

onMounted(loadData)
</script>
