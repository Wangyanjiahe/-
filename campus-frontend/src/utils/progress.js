/**
 * 零依赖顶部路由进度条（类 NProgress）
 */
let bar = null
let timer = null
let progress = 0

function ensureBar() {
  if (bar) return bar
  bar = document.createElement('div')
  bar.className = 'route-progress-bar'
  document.body.appendChild(bar)
  return bar
}

export function startProgress() {
  const el = ensureBar()
  progress = 0
  el.style.opacity = '1'
  el.style.width = '0%'
  clearInterval(timer)
  timer = setInterval(() => {
    // 缓慢逼近 90%
    progress += (90 - progress) * 0.12
    el.style.width = progress + '%'
  }, 120)
}

export function doneProgress() {
  const el = ensureBar()
  clearInterval(timer)
  el.style.width = '100%'
  setTimeout(() => {
    el.style.opacity = '0'
    setTimeout(() => { el.style.width = '0%' }, 250)
  }, 200)
}
