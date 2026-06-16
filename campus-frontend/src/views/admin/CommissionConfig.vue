<template>
  <div>
    <PageHeader title="佣金配置" subtitle="维护三类业务的基础佣金与分成比例" />
    <el-card>
      <template #header>
        <div class="card-header">
          <span>佣金规则配置</span>
          <el-tag type="info">比例以小数表示，如 0.85 = 85%</el-tag>
        </div>
      </template>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="businessType" label="业务类型" width="140">
          <template #default="{ row }">{{ typeName(row.businessType) }}</template>
        </el-table-column>
        <el-table-column label="基础佣金(元)">
          <template #default="{ row }">¥{{ row.baseAmount }}</template>
        </el-table-column>
        <el-table-column label="社长比例">
          <template #default="{ row }">{{ percent(row.presidentRatio) }}</template>
        </el-table-column>
        <el-table-column label="队长比例">
          <template #default="{ row }">{{ percent(row.captainRatio) }}</template>
        </el-table-column>
        <el-table-column label="队员比例">
          <template #default="{ row }">{{ percent(row.memberRatio) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button
              size="small"
              type="primary"
              v-permission="['PROVINCE_ADMIN']"
              @click="openEdit(row)"
            >编辑</el-button>
            <span v-if="!isProvinceAdmin" style="color: #c0c4cc; font-size: 12px">仅省分可改</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="编辑佣金规则" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="业务类型">
          <el-input :value="typeName(form.businessType)" disabled />
        </el-form-item>
        <el-form-item label="基础佣金(元)" prop="baseAmount">
          <el-input-number v-model="form.baseAmount" :min="0" :precision="2" :step="10" />
        </el-form-item>
        <el-form-item label="社长比例" prop="presidentRatio">
          <el-input-number v-model="form.presidentRatio" :min="0" :max="1" :precision="4" :step="0.01" />
        </el-form-item>
        <el-form-item label="队长比例" prop="captainRatio">
          <el-input-number v-model="form.captainRatio" :min="0" :max="1" :precision="4" :step="0.01" />
        </el-form-item>
        <el-form-item label="队员比例" prop="memberRatio">
          <el-input-number v-model="form.memberRatio" :min="0" :max="1" :precision="4" :step="0.01" />
        </el-form-item>
        <el-alert
          v-if="ratioSum !== 1"
          :title="`当前三项比例之和为 ${ratioSum.toFixed(4)}，建议等于 1`"
          type="warning"
          :closable="false"
        />
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { commissionApi } from '@/api'
import { useUserStore } from '@/stores/user'

const isProvinceAdmin = computed(() => useUserStore().role === 'PROVINCE_ADMIN')

const loading = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  id: null, businessType: '', baseAmount: 0,
  presidentRatio: 0, captainRatio: 0, memberRatio: 0
})
const rules = {
  baseAmount: [{ required: true, message: '请输入基础佣金', trigger: 'blur' }],
  presidentRatio: [{ required: true, message: '请输入社长比例', trigger: 'blur' }],
  captainRatio: [{ required: true, message: '请输入队长比例', trigger: 'blur' }],
  memberRatio: [{ required: true, message: '请输入队员比例', trigger: 'blur' }]
}

const ratioSum = computed(() =>
  (form.presidentRatio || 0) + (form.captainRatio || 0) + (form.memberRatio || 0)
)

function typeName(t) {
  return { MOBILE: '移网业务', BROADBAND: '宽带业务', SECONDARY: '二次业务' }[t] || t
}
function percent(r) {
  return (r * 100).toFixed(2) + '%'
}

async function loadData() {
  loading.value = true
  try {
    const res = await commissionApi.config()
    list.value = res.data
  } finally {
    loading.value = false
  }
}

function openEdit(row) {
  Object.assign(form, {
    ...row,
    baseAmount: Number(row.baseAmount),
    presidentRatio: Number(row.presidentRatio),
    captainRatio: Number(row.captainRatio),
    memberRatio: Number(row.memberRatio)
  })
  dialogVisible.value = true
}

function submit() {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    await commissionApi.updateConfig(form.id, form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  })
}

onMounted(loadData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
