<template>
  <div class="page-header">
    <div class="ph-left">
      <div class="ph-bar-wrap">
        <span class="ph-bar"></span>
        <span class="ph-bar-accent"></span>
      </div>
      <div>
        <div class="ph-title">{{ title }}</div>
        <div v-if="subtitle" class="ph-sub">{{ subtitle }}</div>
      </div>
    </div>
    <div class="ph-actions">
      <slot name="actions" />
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' }
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05), 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(0, 0, 0, 0.04);
}
.ph-left {
  display: flex;
  align-items: center;
  gap: 14px;
}
.ph-bar-wrap {
  display: flex;
  flex-direction: column;
  gap: 3px;
  align-items: center;
}
.ph-bar {
  width: 4px;
  height: 20px;
  background: linear-gradient(180deg, #E5202E, #ff6a6a);
  border-radius: 2px;
}
.ph-bar-accent {
  width: 4px;
  height: 8px;
  background: linear-gradient(180deg, rgba(229, 32, 46, 0.35), transparent);
  border-radius: 2px;
}
.ph-title {
  font-size: 17px;
  font-weight: 700;
  color: #1a1a2e;
  letter-spacing: 0.3px;
}
.ph-sub {
  font-size: 12px;
  color: #909399;
  margin-top: 3px;
  letter-spacing: 0.2px;
}
</style>
