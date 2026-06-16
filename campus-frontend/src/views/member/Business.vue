<template>
  <div>
    <PageHeader title="业务发展登记" subtitle="登记客户业务并查看审核进度" />
    <el-card>
      <template #header>业务发展登记</template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 540px">
        <el-form-item label="业务类型" prop="businessType">
          <el-radio-group v-model="form.businessType">
            <el-radio-button value="MOBILE">移网业务</el-radio-button>
            <el-radio-button value="BROADBAND">宽带业务</el-radio-button>
            <el-radio-button value="SECONDARY">二次业务</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <!-- 佣金预览 -->
        <el-form-item label=" ">
          <div class="commission-preview" v-if="preview">
            <div class="cp-header">
              <div class="cp-title">
                <el-icon><Wallet /></el-icon>
                <span>预计佣金明细</span>
              </div>
              <div class="cp-base">基础佣金 <b>¥{{ preview.base }}</b></div>
            </div>
            <div class="cp-body">
              <div class="cp-row highlight">
                <span class="cp-label"><i class="cp-dot"></i>您（提交人 · 队员份额）</span>
                <span class="cp-amount">¥{{ preview.member }}</span>
              </div>
              <div class="cp-row">
                <span class="cp-label"><i class="cp-dot c"></i>队长分成</span>
                <span class="cp-amount">¥{{ preview.captain }}</span>
              </div>
              <div class="cp-row">
                <span class="cp-label"><i class="cp-dot p"></i>社长分成</span>
                <span class="cp-amount">¥{{ preview.president }}</span>
              </div>
            </div>
            <div class="cp-tip">实际佣金以审核通过后系统结算为准</div>
          </div>
          <el-skeleton v-else :rows="2" animated style="width: 320px" />
        </el-form-item>
        <el-form-item label="客户姓名" prop="customerName">
          <el-input v-model="form.customerName" />
        </el-form-item>
        <el-form-item label="客户手机号" prop="customerPhone">
          <el-input v-model="form.customerPhone" />
        </el-form-item>
        <el-form-item label="客户身份证" prop="customerIdCard">
          <el-input v-model="form.customerIdCard" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit">提交登记</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 16px">
      <template #header>我的登记记录（审核进度）</template>
      <el-skeleton v-if="loading" :rows="5" animated />
      <el-empty v-else-if="!list.length" description="暂无登记记录，快去提交第一条吧~" :image-size="90" />
      <el-table v-else :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="businessTypeDesc" label="业务类型" width="110" />
        <el-table-column prop="customerName" label="客户" width="100" />
        <el-table-column prop="customerPhone" label="客户手机" width="130" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <StatusTag :status="row.status" category="business" />
          </template>
        </el-table-column>
        <el-table-column prop="rejectReason" label="拒绝原因" show-overflow-tooltip />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Wallet } from '@element-plus/icons-vue'
import { businessApi, commissionApi } from '@/api'
import StatusTag from '@/components/StatusTag.vue'

// 佣金配置 { MOBILE: {...}, ... }
const configMap = ref({})
const preview = computed(() => {
  const c = configMap.value[form.businessType]
  if (!c) return null
  const base = Number(c.baseAmount)
  return {
    base: base.toFixed(2),
    member: (base * Number(c.memberRatio)).toFixed(2),
    captain: (base * Number(c.captainRatio)).toFixed(2),
    president: (base * Number(c.presidentRatio)).toFixed(2)
  }
})

async function loadConfig() {
  const res = await commissionApi.config()
  const map = {}
  res.data.forEach((c) => { map[c.businessType] = c })
  configMap.value = map
}

const formRef = ref()
const form = reactive({
  businessType: 'MOBILE', customerName: '', customerPhone: '', customerIdCard: '', remark: ''
})
const rules = {
  businessType: [{ required: true, message: '请选择业务类型', trigger: 'change' }],
  customerName: [{ required: true, message: '请输入客户姓名', trigger: 'blur' }],
  customerPhone: [
    { required: true, message: '请输入客户手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  customerIdCard: [
    { pattern: /(^\d{15}$)|(^\d{17}(\d|X|x)$)/, message: '身份证格式不正确', trigger: 'blur' }
  ]
}

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })

function submit() {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    await businessApi.submit(form)
    ElMessage.success('提交成功，等待审核')
    resetForm()
    loadData()
  })
}

function resetForm() {
  formRef.value?.resetFields()
  form.businessType = 'MOBILE'
}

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

onMounted(() => {
  loadConfig()
  loadData()
})
</script>

<style scoped>
.commission-preview {
  width: 380px;
  background: #fff;
  border: 1px solid #f0e0e1;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(229, 32, 46, 0.08);
}
.cp-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: linear-gradient(135deg, #e5202e, #ff5a5f);
  color: #fff;
}
.cp-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  font-size: 15px;
}
.cp-base {
  font-size: 12px;
  opacity: 0.95;
  background: rgba(255, 255, 255, 0.18);
  padding: 3px 10px;
  border-radius: 20px;
}
.cp-base b { font-size: 14px; margin-left: 2px; }
.cp-body { padding: 6px 16px; }
.cp-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 11px 0;
  color: #606266;
  font-size: 14px;
  border-bottom: 1px dashed #f0f0f0;
}
.cp-row:last-child { border-bottom: none; }
.cp-label { display: flex; align-items: center; gap: 8px; }
.cp-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #e5202e;
  display: inline-block;
}
.cp-dot.c { background: #faad14; }
.cp-dot.p { background: #1890ff; }
.cp-row.highlight {
  color: #1a1a2e;
  font-weight: 600;
  background: #fff5f5;
  margin: 0 -16px;
  padding-left: 16px;
  padding-right: 16px;
}
.cp-amount { color: #e5202e; font-weight: 700; font-size: 15px; }
.cp-tip {
  padding: 9px 16px;
  font-size: 12px;
  color: #b0b3bb;
  background: #fafafa;
  border-top: 1px solid #f5f5f5;
}
.cp-tip::before { content: '* '; }
</style>
