<template>
  <div>
    <PageHeader title="业务审核" subtitle="审核成员提交的业务发展记录" />
    <SearchBar>
      <el-form-item label="业务类型">
        <el-select v-model="query.businessType" clearable placeholder="全部" style="width: 150px">
          <el-option label="移网业务" value="MOBILE" />
          <el-option label="宽带业务" value="BROADBAND" />
          <el-option label="二次业务" value="SECONDARY" />
        </el-select>
      </el-form-item>
      <el-form-item label="客户姓名">
        <el-input v-model="query.customerName" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </SearchBar>

    <el-card>
      <el-skeleton v-if="loading" :rows="6" animated />
      <el-empty v-else-if="!list.length" description="暂无待审核业务，一切都处理完啦~" :image-size="90" />
      <el-table v-else :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="submitterName" label="提交人" width="100" />
        <el-table-column prop="businessTypeDesc" label="业务类型" width="110" />
        <el-table-column prop="customerName" label="客户姓名" width="100" />
        <el-table-column prop="customerPhone" label="客户手机" width="130" />
        <el-table-column prop="customerIdCard" label="身份证号" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="approve(row)">通过</el-button>
            <el-button size="small" type="danger" @click="openReject(row)">拒绝</el-button>
          </template>
        </el-table-column>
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

    <!-- 拒绝原因 -->
    <el-dialog v-model="rejectVisible" title="审核拒绝" width="440px">
      <el-form ref="rejectRef" :model="rejectForm" :rules="rejectRules" label-width="90px">
        <el-form-item label="拒绝原因" prop="rejectReason">
          <el-input v-model="rejectForm.rejectReason" type="textarea" :rows="3"
            placeholder="请输入拒绝原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="submitReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { businessApi } from '@/api'
import SearchBar from '@/components/SearchBar.vue'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, businessType: '', customerName: '' })

const rejectVisible = ref(false)
const rejectRef = ref()
const rejectForm = reactive({ id: null, rejectReason: '' })
const rejectRules = {
  rejectReason: [{ required: true, message: '请输入拒绝原因', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await businessApi.pending(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function reset() {
  query.businessType = ''
  query.customerName = ''
  query.pageNum = 1
  loadData()
}

function approve(row) {
  ElMessageBox.confirm(`确认通过「${row.customerName}」的${row.businessTypeDesc}？通过后将计算佣金。`,
    '审核确认', { type: 'success' }).then(async () => {
    await businessApi.approve(row.id)
    ElMessage.success('审核通过，佣金已结算')
    loadData()
  })
}

function openReject(row) {
  rejectForm.id = row.id
  rejectForm.rejectReason = ''
  rejectVisible.value = true
}

function submitReject() {
  rejectRef.value.validate(async (valid) => {
    if (!valid) return
    await businessApi.reject(rejectForm.id, { rejectReason: rejectForm.rejectReason })
    ElMessage.success('已拒绝')
    rejectVisible.value = false
    loadData()
  })
}

onMounted(loadData)
</script>
