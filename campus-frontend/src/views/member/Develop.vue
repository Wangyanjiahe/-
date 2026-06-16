<template>
  <div>
    <PageHeader title="发展成员" subtitle="发展并管理你的下级成员" />
    <el-card>
      <template #header>
        <span>发展成员 —— {{ targetRoleDesc }}</span>
      </template>
      <el-alert
        :title="`您的角色为「${user?.roleDesc}」，可发展下级「${targetRoleDesc}」`"
        type="info"
        :closable="false"
        style="margin-bottom: 16px"
      />
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" style="max-width: 480px">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" placeholder="登录账号" />
        </el-form-item>
        <el-form-item label="初始密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="初始登录密码" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit">确认发展</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 16px">
      <template #header>我发展的下级成员</template>
      <el-table :data="children" border stripe v-loading="loading">
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="username" label="账号" />
        <el-table-column prop="roleDesc" label="角色" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { userApi } from '@/api'

const userStore = useUserStore()
const user = computed(() => userStore.user)
const targetRoleDesc = computed(() => (userStore.role === 'PRESIDENT' ? '队长' : '队员'))

const formRef = ref()
const form = reactive({ username: '', password: '', realName: '', phone: '' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

const loading = ref(false)
const children = ref([])

function submit() {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    await userApi.develop(form)
    ElMessage.success('发展成功')
    resetForm()
    loadChildren()
  })
}

function resetForm() {
  formRef.value?.resetFields()
}

async function loadChildren() {
  loading.value = true
  try {
    const res = await userApi.tree()
    // tree 返回当前用户的直接下级（含其子树），这里展示直接下级
    children.value = flattenDirect(res.data)
  } finally {
    loading.value = false
  }
}

function flattenDirect(tree) {
  // 直接下级即树的第一层
  return tree.map((n) => ({
    id: n.id,
    realName: n.realName,
    username: n.username,
    roleDesc: n.roleDesc,
    phone: n.phone,
    status: n.status
  }))
}

onMounted(loadChildren)
</script>
