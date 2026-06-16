import { ref, onMounted, onBeforeUnmount } from 'vue'

/**
 * 当前时间（每秒刷新）
 */
export function useClock() {
  const now = ref(formatNow())
  let timer = null

  function formatNow() {
    const d = new Date()
    const p = (n) => String(n).padStart(2, '0')
    return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
  }

  onMounted(() => {
    timer = setInterval(() => { now.value = formatNow() }, 1000)
  })
  onBeforeUnmount(() => {
    if (timer) clearInterval(timer)
  })

  return { now }
}
