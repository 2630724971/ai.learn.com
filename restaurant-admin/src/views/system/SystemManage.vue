<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">系统管理</h2>
      <p class="page-desc">管理系统用户和配置信息</p>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="用户管理" name="users">
        <div class="card toolbar">
          <el-input v-model="searchUser" placeholder="搜索用户名/姓名..." :prefix-icon="Search"
            style="width: 220px" clearable @keyup.enter="loadUsers" />
          <el-button type="primary" :icon="Plus" @click="openUserDialog()">添加用户</el-button>
        </div>

        <div class="card" style="margin-top: 12px">
          <el-table :data="users" v-loading="loading" stripe>
            <el-table-column label="用户" min-width="160">
              <template #default="{ row }">
                <div class="user-info">
                  <el-avatar :size="34" style="background: linear-gradient(135deg, #FF6B35, #E55A25); color: white; font-weight: 700">
                    {{ row.realName?.charAt(0) || row.username?.charAt(0) }}
                  </el-avatar>
                  <div>
                    <div style="font-weight: 500">{{ row.realName || row.username }}</div>
                    <div style="font-size: 12px; color: #909399">@{{ row.username }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="手机号" width="140" />
            <el-table-column label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ row.status === 1 ? '正常' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="160">
              <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button text type="primary" size="small" @click="openUserDialog(row)">编辑</el-button>
                <el-button text type="danger" size="small" @click="deleteUser(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <el-tab-pane label="关于系统" name="about">
        <div class="about-card card">
          <div class="about-logo">🍜</div>
          <h2 class="about-name">餐饮管理系统</h2>
          <p class="about-version">版本 v1.0.0</p>
          <div class="about-stack">
            <div class="stack-item" v-for="s in techStack" :key="s.name">
              <span class="stack-icon">{{ s.icon }}</span>
              <div>
                <div class="stack-name">{{ s.name }}</div>
                <div class="stack-ver">{{ s.version }}</div>
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 用户弹窗 -->
    <el-dialog v-model="userDialogVisible" :title="editingUser?.id ? '编辑用户' : '添加用户'" width="440px">
      <el-form :model="userForm" label-width="80px">
        <el-form-item label="用户名" required>
          <el-input v-model="userForm.username" :disabled="!!editingUser?.id" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="userForm.realName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userForm.phone" />
        </el-form-item>
        <el-form-item v-if="!editingUser?.id" label="密码" required>
          <el-input v-model="userForm.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="userForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveUser" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import request from '@/utils/request'
import dayjs from 'dayjs'

const loading = ref(false)
const saveLoading = ref(false)
const activeTab = ref('users')
const users = ref([])
const searchUser = ref('')
const userDialogVisible = ref(false)
const editingUser = ref(null)
const userForm = reactive({ username: '', realName: '', phone: '', password: '', status: 1 })

const formatDate = (t) => t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '-'

const techStack = [
  { icon: '🍃', name: 'Spring Boot', version: '3.2.5' },
  { icon: '🗄️', name: 'MySQL', version: '8.0' },
  { icon: '⚡', name: 'MyBatis-Plus', version: '3.5.7' },
  { icon: '🖼️', name: 'Vue 3', version: '3.4.x' },
  { icon: '⚡', name: 'Vite', version: '5.x' },
  { icon: '🎨', name: 'Element Plus', version: '2.6.x' }
]

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await request.get('/system/user/list', { params: { keyword: searchUser.value } })
    users.value = res?.records || []
  } catch {
    users.value = []
  } finally {
    loading.value = false
  }
}

const openUserDialog = (user = null) => {
  editingUser.value = user
  Object.assign(userForm, user
    ? { username: user.username, realName: user.realName, phone: user.phone, password: '', status: user.status }
    : { username: '', realName: '', phone: '', password: '', status: 1 }
  )
  userDialogVisible.value = true
}

const saveUser = async () => {
  saveLoading.value = true
  try {
    if (editingUser.value?.id) {
      await request.put(`/system/user/${editingUser.value.id}`, userForm)
    } else {
      await request.post('/system/user', userForm)
    }
    ElMessage.success('保存成功')
    userDialogVisible.value = false
    await loadUsers()
  } finally {
    saveLoading.value = false
  }
}

const deleteUser = async (user) => {
  await ElMessageBox.confirm(`确定删除用户"${user.realName || user.username}"吗？`, '提示', { type: 'warning' })
  await request.delete(`/system/user/${user.id}`)
  ElMessage.success('删除成功')
  await loadUsers()
}

onMounted(loadUsers)
</script>

<style scoped lang="scss">
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
}

.user-info { display: flex; align-items: center; gap: 10px; }

.about-card {
  max-width: 600px;
  text-align: center;
  padding: 48px;
}

.about-logo { font-size: 64px; margin-bottom: 12px; }
.about-name { font-size: 24px; font-weight: 700; margin: 0 0 8px; color: #1E2235; }
.about-version { font-size: 14px; color: #909399; margin: 0 0 32px; }

.about-stack {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
}

.stack-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  background: #F5F6F8;
  border-radius: 8px;
  text-align: left;
}

.stack-icon { font-size: 22px; }
.stack-name { font-size: 13px; font-weight: 600; }
.stack-ver { font-size: 11px; color: #909399; }
</style>
