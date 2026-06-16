/**
 * 金额千分位格式化：1234.5 -> "1,234.50"
 */
export function formatMoney(value) {
  const num = Number(value || 0)
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

/**
 * 整数千分位：1234 -> "1,234"
 */
export function formatNumber(value) {
  return Number(value || 0).toLocaleString('zh-CN')
}

/**
 * 取姓名/账号首字符作为头像文字
 */
export function avatarText(name) {
  return (name || '?').charAt(0)
}
