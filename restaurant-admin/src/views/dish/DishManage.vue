<template>
  <div class="page-container">
    <div class="page-header flex-between">
      <div>
        <h2 class="page-title">菜品管理</h2>
        <p class="page-desc">管理菜品分类和菜品信息</p>
      </div>
    </div>

    <div class="dish-layout">
      <!-- 左侧分类树 -->
      <div class="category-panel card">
        <div class="panel-header flex-between">
          <span class="panel-title">菜品分类</span>
          <el-button type="primary" size="small" :icon="Plus" circle @click="openCategoryDialog()" />
        </div>
        <div class="category-list">
          <div
            class="category-item"
            :class="{ active: selectedCategoryId === null }"
            @click="selectCategory(null)"
          >
            <el-icon><Grid /></el-icon>
            <span>全部分类</span>
            <span class="cat-count">{{ totalDishes }}</span>
          </div>
          <div
            v-for="cat in categories"
            :key="cat.id"
            class="category-item"
            :class="{ active: selectedCategoryId === cat.id }"
            @click="selectCategory(cat.id)"
          >
            <el-icon><ForkSpoon /></el-icon>
            <span>{{ cat.name }}</span>
            <div class="cat-actions">
              <el-icon class="cat-edit" @click.stop="openCategoryDialog(cat)"><Edit /></el-icon>
              <el-icon class="cat-delete" @click.stop="deleteCategory(cat)"><Delete /></el-icon>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧菜品列表 -->
      <div class="dish-panel">
        <!-- 搜索栏 -->
        <div class="toolbar card">
          <div class="flex gap-12">
            <el-input
              v-model="searchName"
              placeholder="搜索菜品名称..."
              :prefix-icon="Search"
              clearable
              style="width: 240px"
              @clear="loadDishes"
              @keyup.enter="loadDishes"
            />
            <el-select v-model="filterStatus" placeholder="上架状态" clearable style="width: 130px" @change="loadDishes">
              <el-option label="已上架" :value="1" />
              <el-option label="已下架" :value="0" />
            </el-select>
            <el-button @click="loadDishes">搜索</el-button>
          </div>
          <el-button type="primary" :icon="Plus" @click="openDishDialog()">添加菜品</el-button>
        </div>

        <!-- 菜品表格 -->
        <div class="card" style="margin-top: 12px">
          <el-table :data="dishes" v-loading="loading" row-key="id" stripe>
            <el-table-column label="菜品图片" width="80">
              <template #default="{ row }">
                <el-image
                  :src="row.image || '/placeholder.png'"
                  style="width: 52px; height: 52px; border-radius: 6px;"
                  fit="cover"
                >
                  <template #error>
                    <div class="img-placeholder">🍽️</div>
                  </template>
                </el-image>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="菜品名称" min-width="140" />
            <el-table-column label="分类" width="100">
              <template #default="{ row }">
                <el-tag size="small" type="info">{{ getCategoryName(row.categoryId) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="price" label="售价(元)" width="110">
              <template #default="{ row }">
                <span class="price">¥{{ row.price }}</span>
              </template>
            </el-table-column>
            <el-table-column label="推荐" width="80" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.recommended" type="warning" size="small">推荐</el-tag>
                <span v-else class="text-secondary">-</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-switch
                  :model-value="row.status === 1"
                  @change="toggleStatus(row)"
                  active-color="#FF6B35"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button text type="primary" size="small" @click="openDishDialog(row)">编辑</el-button>
                <el-button text type="danger" size="small" @click="deleteDish(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="pagination.current"
              v-model:page-size="pagination.size"
              :total="pagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @change="loadDishes"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 分类编辑弹窗 -->
    <el-dialog v-model="categoryDialogVisible" :title="editingCategory?.id ? '编辑分类' : '添加分类'" width="400px">
      <el-form :model="categoryForm" label-width="70px">
        <el-form-item label="分类名称" required>
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="categoryForm.sortOrder" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCategory" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 菜品编辑弹窗 -->
    <el-dialog v-model="dishDialogVisible" :title="editingDish?.id ? '编辑菜品' : '添加菜品'" width="600px">
      <el-form :model="dishForm" label-width="80px" :rules="dishRules" ref="dishFormRef">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="菜品名称" prop="name">
              <el-input v-model="dishForm.name" placeholder="请输入菜品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属分类" prop="categoryId">
              <el-select v-model="dishForm.categoryId" placeholder="选择分类" style="width: 100%">
                <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="售价(元)" prop="price">
              <el-input-number v-model="dishForm.price" :precision="2" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="成本价(元)">
              <el-input-number v-model="dishForm.costPrice" :precision="2" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="图片URL">
          <el-input v-model="dishForm.image" placeholder="请输入图片URL" />
        </el-form-item>
        <el-form-item label="菜品描述">
          <el-input v-model="dishForm.description" type="textarea" :rows="2" placeholder="简介描述" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="排序">
              <el-input-number v-model="dishForm.sortOrder" :min="0" :max="999" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="是否推荐">
              <el-switch v-model="dishForm.recommended" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="上架状态">
              <el-switch v-model="dishForm.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dishDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveDish" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete, Grid } from '@element-plus/icons-vue'
import { dishApi } from '@/api/dish'

const loading = ref(false)
const saveLoading = ref(false)
const dishes = ref([])
const categories = ref([])
const selectedCategoryId = ref(null)
const searchName = ref('')
const filterStatus = ref(null)
const totalDishes = ref(0)
const dishFormRef = ref()

const pagination = reactive({ current: 1, size: 10, total: 0 })

// 分类弹窗
const categoryDialogVisible = ref(false)
const editingCategory = ref(null)
const categoryForm = reactive({ name: '', sortOrder: 0 })

// 菜品弹窗
const dishDialogVisible = ref(false)
const editingDish = ref(null)
const dishForm = reactive({
  name: '', categoryId: null, price: 0, costPrice: 0,
  image: '', description: '', sortOrder: 0, recommended: 0, status: 1
})
const dishRules = {
  name: [{ required: true, message: '请输入菜品名称' }],
  categoryId: [{ required: true, message: '请选择分类' }],
  price: [{ required: true, message: '请输入售价' }]
}

const getCategoryName = (id) => categories.value.find(c => c.id === id)?.name || '-'

const selectCategory = (id) => {
  selectedCategoryId.value = id
  pagination.current = 1
  loadDishes()
}

const loadCategories = async () => {
  categories.value = await dishApi.categoryList() || []
}

const loadDishes = async () => {
  loading.value = true
  try {
    const res = await dishApi.list({
      current: pagination.current,
      size: pagination.size,
      categoryId: selectedCategoryId.value,
      name: searchName.value || undefined,
      status: filterStatus.value
    })
    dishes.value = res.records || []
    pagination.total = res.total || 0
    totalDishes.value = res.total || 0
  } finally {
    loading.value = false
  }
}

const toggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  await dishApi.updateStatus(row.id, newStatus)
  row.status = newStatus
  ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
}

const openCategoryDialog = (cat = null) => {
  editingCategory.value = cat
  Object.assign(categoryForm, cat ? { name: cat.name, sortOrder: cat.sortOrder || 0 } : { name: '', sortOrder: 0 })
  categoryDialogVisible.value = true
}

const saveCategory = async () => {
  if (!categoryForm.name) return ElMessage.warning('请输入分类名称')
  saveLoading.value = true
  try {
    if (editingCategory.value?.id) {
      await dishApi.updateCategory(editingCategory.value.id, categoryForm)
    } else {
      await dishApi.addCategory({ ...categoryForm, parentId: 0, status: 1 })
    }
    ElMessage.success('保存成功')
    categoryDialogVisible.value = false
    await loadCategories()
  } finally {
    saveLoading.value = false
  }
}

const deleteCategory = async (cat) => {
  await ElMessageBox.confirm(`确定删除分类"${cat.name}"吗？`, '提示', { type: 'warning' })
  await dishApi.deleteCategory(cat.id)
  ElMessage.success('删除成功')
  await loadCategories()
}

const openDishDialog = (dish = null) => {
  editingDish.value = dish
  Object.assign(dishForm, dish
    ? { ...dish }
    : { name: '', categoryId: selectedCategoryId.value, price: 0, costPrice: 0, image: '', description: '', sortOrder: 0, recommended: 0, status: 1 }
  )
  dishDialogVisible.value = true
}

const saveDish = async () => {
  await dishFormRef.value?.validate(async (valid) => {
    if (!valid) return
    saveLoading.value = true
    try {
      if (editingDish.value?.id) {
        await dishApi.update(editingDish.value.id, dishForm)
      } else {
        await dishApi.add(dishForm)
      }
      ElMessage.success('保存成功')
      dishDialogVisible.value = false
      await loadDishes()
    } finally {
      saveLoading.value = false
    }
  })
}

const deleteDish = async (row) => {
  await ElMessageBox.confirm(`确定删除菜品"${row.name}"吗？`, '提示', { type: 'warning' })
  await dishApi.delete(row.id)
  ElMessage.success('删除成功')
  await loadDishes()
}

onMounted(() => {
  loadCategories()
  loadDishes()
})
</script>

<style scoped lang="scss">
.dish-layout {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.category-panel {
  width: 200px;
  flex-shrink: 0;
  padding: 16px;
}

.panel-header { margin-bottom: 12px; }
.panel-title { font-weight: 600; color: #303133; }

.category-list { display: flex; flex-direction: column; gap: 4px; }

.category-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 10px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #606266;
  transition: all 0.2s;
  position: relative;

  &:hover {
    background: #FFF5F0;
    color: #FF6B35;

    .cat-actions { opacity: 1; }
  }

  &.active {
    background: linear-gradient(135deg, rgba(255,107,53,0.12), rgba(255,107,53,0.06));
    color: #FF6B35;
    font-weight: 500;
  }
}

.cat-count {
  margin-left: auto;
  font-size: 11px;
  color: #C0C4CC;
}

.cat-actions {
  margin-left: auto;
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s;

  .cat-edit, .cat-delete {
    padding: 2px;
    border-radius: 4px;
    transition: all 0.15s;
  }

  .cat-edit:hover { color: #409EFF; background: rgba(64,158,255,0.1); }
  .cat-delete:hover { color: #F56C6C; background: rgba(245,108,108,0.1); }
}

.dish-panel { flex: 1; min-width: 0; }

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
}

.price {
  color: #FF6B35;
  font-weight: 600;
}

.img-placeholder {
  width: 52px;
  height: 52px;
  border-radius: 6px;
  background: #F5F6F8;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
