<template>
  <el-card class="search-bar" shadow="never">
    <div class="sb-header" v-if="collapsible" @click="collapsed = !collapsed">
      <span><el-icon><Search /></el-icon> {{ title }}</span>
      <el-icon class="sb-arrow" :class="{ open: !collapsed }"><ArrowDown /></el-icon>
    </div>
    <el-collapse-transition>
      <div v-show="!collapsed">
        <el-form :inline="true" class="sb-form">
          <slot />
        </el-form>
      </div>
    </el-collapse-transition>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
  title: { type: String, default: '筛选条件' },
  collapsible: { type: Boolean, default: false }
})

const collapsed = ref(false)
</script>

<style scoped>
.sb-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 12px;
}
.sb-arrow { transition: transform 0.2s; }
.sb-arrow.open { transform: rotate(180deg); }
.sb-form :deep(.el-form-item) { margin-bottom: 0; }
</style>
