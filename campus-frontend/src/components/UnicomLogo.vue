<template>
  <!-- 优先使用 public/ 下的官方 logo 图片；加载失败时回退到内置 SVG -->
  <img
    v-if="!failed"
    :src="src"
    alt="中国联通"
    class="unicom-logo"
    :style="boxStyle"
    @error="failed = true"
  />
  <svg v-else :width="px" :height="px" viewBox="0 0 48 48" class="unicom-logo">
    <circle cx="24" cy="24" r="23" :fill="bg" />
    <path
      d="M15 13 C7 18 7 30 15 35 M33 13 C41 18 41 30 33 35 M24 11 C16 19 16 29 24 37 C32 29 32 19 24 11"
      fill="none"
      :stroke="color"
      stroke-width="2.8"
      stroke-linecap="round"
      stroke-linejoin="round"
    />
  </svg>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  size: { type: [Number, String], default: 32 },
  // 官方 logo 图片路径（放在 public/ 下）
  src: { type: String, default: '/unicom-logo.png' },
  // SVG 回退用色
  bg: { type: String, default: '#E5202E' },
  color: { type: String, default: '#fff' }
})

const failed = ref(false)
const px = computed(() => (typeof props.size === 'number' ? `${props.size}px` : props.size))
const boxStyle = computed(() => ({
  width: px.value,
  height: px.value,
  objectFit: 'contain'
}))
</script>

<style scoped>
.unicom-logo {
  display: block;
  flex-shrink: 0;
}
</style>
