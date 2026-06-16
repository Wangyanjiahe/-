import { ref, onMounted, onBeforeUnmount } from 'vue'
import { noticeApi } from '@/api'

/**
 * 消息通知轮询（每60秒一次）
 */
export function useNotice() {
  const notices = ref([])
  const unreadCount = ref(0)
  let timer = null

  async function fetchNotices() {
    try {
      const res = await noticeApi.unread()
      notices.value = res.data || []
      unreadCount.value = notices.value.length
    } catch (e) {
      // 静默失败，不打断页面
    }
  }

  onMounted(() => {
    fetchNotices()
    timer = setInterval(fetchNotices, 60000)
  })
  onBeforeUnmount(() => {
    if (timer) clearInterval(timer)
  })

  return { notices, unreadCount, fetchNotices }
}
