<template>
  <div>
    <PageHeader title="账号管理" subtitle="管理省分 / 地市 / 校园经理等后台账号" />
    <SearchBar>
      <el-form-item label="姓名">
        <el-input v-model="query.realName" placeholder="姓名" clearable />
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="query.role" placeholder="全部" clearable style="width: 160px">
          <el-option v-for="r in roleOptions" :key="r.value" :label="r.label" :value="r.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <el-button type="success" @click="openCreate">新增账号</el-button>
      </el-form-item>
    </SearchBar>

    <el-card>
      <el-skeleton v-if="loading" :rows="6" animated />
      <el-empty v-else-if="!list.length" description="暂无账号数据" :image-size="90" />
      <el-table v-else :data="list" border stripe>
        <el-table-column type="index" label="#" width="55" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="roleDesc" label="角色" />
        <el-table-column prop="parentName" label="上级" />
        <el-table-column prop="campusName" label="所属校园" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <StatusTag :status="row.status" category="user" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button
              size="small"
              :type="row.status === 1 ? 'warning' : 'success'"
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-bar">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @current-change="loadData"
          @size-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑账号' : '新增账号'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="密码" :prop="form.id ? '' : 'password'">
          <el-input v-model="form.password" type="password" show-password
            :placeholder="form.id ? '留空表示不修改' : '请输入密码'" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" style="width: 100%">
            <el-option v-for="r in roleOptions" :key="r.value" :label="r.label" :value="r.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属校园" prop="campusId">
          <el-select v-model="form.campusId" clearable style="width: 100%">
            <el-option v-for="c in campusList" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userApi, systemApi } from '@/api'
import StatusTag from '@/components/StatusTag.vue'
import SearchBar from '@/components/SearchBar.vue'

const roleOptions = [
  { value: 'PROVINCE_ADMIN', label: '省分管理员' },
  { value: 'CITY_ADMIN', label: '地市管理员' },
  { value: 'CAMPUS_MANAGER', label: '校园经理' }
]

const loading = ref(false)
const list = ref([])
const total = ref(0)
const campusList = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, realName: '', role: '', status: null })

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  id: null, username: '', password: '', realName: '', phone: '', role: '', campusId: null, status: 1
})
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  phone: [{ pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await userApi.list(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function reset() {
  query.realName = ''
  query.role = ''
  query.status = null
  query.pageNum = 1
  loadData()
}

function openCreate() {
  Object.assign(form, { id: null, username: '', password: '', realName: '', phone: '', role: '', campusId: null, status: 1 })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { ...row, password: '' })
  dialogVisible.value = true
}

function submit() {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.id) {
      await userApi.update(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await userApi.create(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  })
}

function toggleStatus(row) {
  const status = row.status === 1 ? 0 : 1
  userApi.changeStatus(row.id, status).then(() => {
    ElMessage.success('操作成功')
    loadData()
  })
}

function remove(row) {
  ElMessageBox.confirm(`确认删除账号「${row.username}」？`, '提示', { type: 'warning' }).then(async () => {
    await userApi.remove(row.id)
    ElMessage.success('删除成功')
    loadData()
  })
}

onMounted(async () => {
  const res = await systemApi.campusList()
  campusList.value = res.data
  loadData()
})
</script>
