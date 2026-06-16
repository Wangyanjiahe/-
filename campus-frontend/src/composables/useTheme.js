import { ref } from 'vue'

const STORAGE_KEY = 'theme-dark'
const isDark = ref(localStorage.getItem(STORAGE_KEY) === '1')

function apply() {
  const root = document.documentElement
  if (isDark.value) {
    root.classList.add('dark')
  } else {
    root.classList.remove('dark')
  }
}

// 初始化（模块加载即应用）
apply()

export function useTheme() {
  function toggle() {
    isDark.value = !isDark.value
    localStorage.setItem(STORAGE_KEY, isDark.value ? '1' : '0')
    apply()
  }
  return { isDark, toggle }
}
