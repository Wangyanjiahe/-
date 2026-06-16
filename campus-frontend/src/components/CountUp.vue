<template>
  <span>{{ prefix }}{{ display }}{{ suffix }}</span>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'

const props = defineProps({
  value: { type: Number, default: 0 },
  duration: { type: Number, default: 1000 },
  decimals: { type: Number, default: 0 },
  prefix: { type: String, default: '' },
  suffix: { type: String, default: '' },
  // 是否千分位
  separator: { type: Boolean, default: true }
})

const display = ref(format(0))
let rafId = null

function format(num) {
  const fixed = Number(num).toFixed(props.decimals)
  if (!props.separator) return fixed
  const [int, dec] = fixed.split('.')
  const withSep = int.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
  return dec !== undefined ? `${withSep}.${dec}` : withSep
}

// easeOutQuad 缓动
function ease(t) {
  return t * (2 - t)
}

function run(to) {
  cancelAnimationFrame(rafId)
  const from = 0
  const start = performance.now()
  const step = (now) => {
    const progress = Math.min((now - start) / props.duration, 1)
    const current = from + (to - from) * ease(progress)
    display.value = format(current)
    if (progress < 1) {
      rafId = requestAnimationFrame(step)
    } else {
      display.value = format(to)
    }
  }
  rafId = requestAnimationFrame(step)
}

onMounted(() => run(props.value))
watch(() => props.value, (v) => run(v))
</script>
