import { useUserStore } from '@/stores/user'

/**
 * v-permission 指令：根据当前用户角色控制元素显隐
 * 用法：<el-button v-permission="['PROVINCE_ADMIN', 'CITY_ADMIN']">审核</el-button>
 * 当前用户角色不在允许列表内时，移除该元素。
 */
function check(el, binding) {
  const { value } = binding
  if (!Array.isArray(value) || value.length === 0) {
    return
  }
  const role = useUserStore().role
  if (!value.includes(role)) {
    el.parentNode && el.parentNode.removeChild(el)
  }
}

export const permission = {
  mounted(el, binding) {
    check(el, binding)
  }
}

export default {
  install(app) {
    app.directive('permission', permission)
  }
}
