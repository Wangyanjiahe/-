<template>
  <div>
    <PageHeader title="个人中心" subtitle="查看个人信息与组织层级" />
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <template #header>个人信息</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="姓名">{{ user?.realName }}</el-descriptions-item>
            <el-descriptions-item label="账号">{{ user?.username }}</el-descriptions-item>
            <el-descriptions-item label="角色">
              <el-tag>{{ user?.roleDesc }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="手机号">{{ user?.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="所属校园">{{ user?.campusName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="直属上级">{{ user?.parentName || '-' }}</el-descriptions-item>
          </el-descriptions>
          <el-button type="primary" style="margin-top: 16px" @click="pwdVisible = true">
            修改密码
          </el-button>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>我的层级链路（自下而上）</template>
          <el-timeline>
            <el-timeline-item color="#1890ff" :timestamp="user?.roleDesc" placement="top">
              <strong>{{ user?.realName }}（我）</strong>
            </el-timeline-item>
            <el-timeline-item
              v-for="item in chain"
              :key="item.id"
              :timestamp="item.roleDesc"
              placement="top"
            >
              {{ item.realName }}
              <span v-if="item.campusName" style="color: #909399">· {{ item.campusName }}</span>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-if="chain.length === 0" description="暂无上级" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 修改密码 -->
    <el-dialog v-model="pwdVisible" title="修改密码" width="420px">
      <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="90px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirm">
          <el-input v-model="pwdForm.confirm" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPwd">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { authApi, userApi } from '@/api'

const router = useRouter()
const userStore = useUserStore()
const user = computed(() => userStore.user)
const chain = ref([])

const pwdVisible = ref(false)
const pwdRef = ref()
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, max: 32, message: '新密码6-32位', trigger: 'blur' }],
  confirm: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (r, v, cb) => (v === pwdForm.newPassword ? cb() : cb(new Error('两次密码不一致'))),
      trigger: 'blur'
    }
  ]
}

function submitPwd() {
  pwdRef.value.validate(async (valid) => {
    if (!valid) return
    await authApi.changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    pwdVisible.value = false
    userStore.clear()
    router.replace('/login')
  })
}

onMounted(async () => {
  // 刷新最新用户信息
  try {
    const me = await authApi.me()
    userStore.setUser(me.data)
  } catch (e) { /* ignore */ }
  const res = await userApi.myChain()
  chain.value = res.data
})
</script>
