<template>
  <el-tag :type="config.type" effect="light">{{ config.text }}</el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  // 状态值
  status: { type: [String, Number], required: true },
  // 类别：business（业务）/ user（用户启禁用）/ commission（佣金）
  category: { type: String, default: 'business' }
})

const MAP = {
  business: {
    PENDING: { text: '待审核', type: 'primary' },
    APPROVED: { text: '已通过', type: 'success' },
    REJECTED: { text: '已拒绝', type: 'danger' }
  },
  user: {
    1: { text: '启用', type: 'success' },
    0: { text: '禁用', type: 'danger' }
  },
  commission: {
    SETTLED: { text: '已结算', type: 'success' },
    PENDING: { text: '待结算', type: 'warning' }
  }
}

const config = computed(() => {
  const group = MAP[props.category] || {}
  return group[props.status] || { text: props.status, type: 'info' }
})
</script>
