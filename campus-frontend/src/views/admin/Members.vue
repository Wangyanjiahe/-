<template>
  <div>
    <PageHeader title="青创人员管理" subtitle="社长 / 队长 / 队员层级管理与调整" />
    <el-row :gutter="16">
      <!-- 层级树 -->
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="tree-header">
              <span>组织层级树</span>
              <div>
                <el-button text size="small" @click="toggleAll(true)">
                  <el-icon><Expand /></el-icon>展开
                </el-button>
                <el-button text size="small" @click="toggleAll(false)">
                  <el-icon><Fold /></el-icon>折叠
                </el-button>
              </div>
            </div>
          </template>
          <div class="tree-scroll">
            <el-tree
              ref="treeRef"
              :data="tree"
              :props="{ label: 'realName', children: 'children' }"
              :default-expand-all="expandAll"
              node-key="id"
              :expand-on-click-node="false"
              class="org-tree"
            >
              <template #default="{ data }">
                <div class="tree-node">
                  <span class="node-avatar" :style="{ background: roleColor(data.role) }">
                    {{ (data.realName || '?').charAt(0) }}
                  </span>
                  <span class="node-name">{{ data.realName }}</span>
                  <span class="node-account">@{{ data.username }}</span>
                  <el-tag size="small" :type="roleTag(data.role)" effect="light">{{ data.roleDesc }}</el-tag>
                  <el-tag v-if="data.status === 0" size="small" type="danger">禁用</el-tag>
                </div>
              </template>
            </el-tree>
            <el-empty v-if="!tree.length" description="暂无下级人员" :image-size="70" />
          </div>
        </el-card>
      </el-col>

      <!-- 人员列表 -->
      <el-col :span="16">
        <SearchBar>
          <el-form-item label="姓名">
            <el-input v-model="query.realName" clearable />
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="query.role" clearable placeholder="全部" style="width: 140px">
              <el-option label="社长" value="PRESIDENT" />
              <el-option label="队长" value="CAPTAIN" />
              <el-option label="队员" value="MEMBER" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadList">查询</el-button>
            <el-button @click="reset">重置</el-button>
          </el-form-item>
        </SearchBar>

        <el-card>
          <el-skeleton v-if="loading" :rows="5" animated />
          <el-empty v-else-if="!list.length" description="暂无人员数据" :image-size="80" />
          <el-table v-else :data="list" border stripe>
            <el-table-column prop="realName" label="姓名" />
            <el-table-column prop="username" label="账号" />
            <el-table-column prop="roleDesc" label="角色" width="90" />
            <el-table-column prop="parentName" label="上级" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <StatusTag :status="row.status" category="user" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="openEdit(row)">调整</el-button>
                <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'"
                  @click="toggleStatus(row)">
                  {{ row.status === 1 ? '禁用' : '启用' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-bar">
            <el-pagination
              v-model:current-page="query.pageNum"
              v-model:page-size="query.pageSize"
              :total="total"
              layout="total, prev, pager, next"
              @current-change="loadList"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 调整角色/层级 -->
    <el-dialog v-model="dialogVisible" title="调整角色 / 层级" width="460px">
      <el-form ref="formRef" :model="form" label-width="90px">
        <el-form-item label="姓名">
          <el-input v-model="form.realName" disabled />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width: 100%">
            <el-option label="社长" value="PRESIDENT" />
            <el-option label="队长" value="CAPTAIN" />
            <el-option label="队员" value="MEMBER" />
          </el-select>
        </el-form-item>
        <el-form-item label="上级">
          <el-select v-model="form.parentId" clearable filterable style="width: 100%">
            <el-option v-for="u in parentOptions" :key="u.id"
              :label="`${u.realName}（${u.roleDesc}）`" :value="u.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api'
import StatusTag from '@/components/StatusTag.vue'
import SearchBar from '@/components/SearchBar.vue'

const loading = ref(false)
const tree = ref([])
const treeRef = ref()
const expandAll = ref(true)
const list = ref([])
const allUsers = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, realName: '', role: '' })

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, username: '', realName: '', role: '', parentId: null, campusId: null, status: 1 })

const parentOptions = computed(() => allUsers.value.filter((u) => u.id !== form.id))

function roleTag(role) {
  return { PRESIDENT: 'danger', CAPTAIN: 'warning', MEMBER: 'info' }[role] || ''
}
function roleColor(role) {
  return { PRESIDENT: '#E5202E', CAPTAIN: '#fa8c16', MEMBER: '#1890ff' }[role] || '#909399'
}
function toggleAll(expand) {
  expandAll.value = expand
  const nodes = treeRef.value?.store?.nodesMap || {}
  Object.values(nodes).forEach((node) => { node.expanded = expand })
}

async function loadTree() {
  const res = await userApi.tree()
  tree.value = res.data
}

async function loadList() {
  loading.value = true
  try {
    const res = await userApi.list(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function loadAllUsers() {
  const res = await userApi.list({ pageNum: 1, pageSize: 1000 })
  allUsers.value = res.data.records
}

function reset() {
  query.realName = ''
  query.role = ''
  query.pageNum = 1
  loadList()
}

function openEdit(row) {
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

function submit() {
  userApi.update(form.id, form).then(() => {
    ElMessage.success('调整成功')
    dialogVisible.value = false
    refresh()
  })
}

function toggleStatus(row) {
  userApi.changeStatus(row.id, row.status === 1 ? 0 : 1).then(() => {
    ElMessage.success('操作成功')
    refresh()
  })
}

function refresh() {
  loadTree()
  loadList()
  loadAllUsers()
}

onMounted(() => {
  // 默认只看青创人员
  query.role = ''
  refresh()
})
</script>

<style scoped>
.tree-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 树容器固定高度，内部滚动 */
.tree-scroll {
  height: calc(100vh - 220px);
  min-height: 300px;
  overflow-y: auto;
  overflow-x: hidden;
}

.org-tree :deep(.el-tree-node__content) {
  height: 36px;
  border-radius: 6px;
  transition: background 0.15s;
}
.org-tree :deep(.el-tree-node__content:hover) {
  background: #fef0f1;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 7px;
  flex: 1;
  min-width: 0;
}
.node-avatar {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  color: #fff;
  font-size: 12px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.node-name {
  font-weight: 500;
  color: #303133;
  font-size: 13px;
  white-space: nowrap;
}
.node-account {
  font-size: 11px;
  color: #c0c4cc;
  white-space: nowrap;
}
</style>
