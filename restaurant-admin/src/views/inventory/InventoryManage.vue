<template>
  <div class="page-container">
    <div class="page-header flex-between">
      <div>
        <h2 class="page-title">库存管理</h2>
        <p class="page-desc">管理原料库存，追踪进出库记录</p>
      </div>
      <el-badge :value="warningCount" :hidden="!warningCount">
        <el-button type="warning" :icon="Warning" @click="showWarnings = !showWarnings">
          库存预警
        </el-button>
      </el-badge>
    </div>

    <!-- 预警提示 -->
    <Transition name="slide-fade">
      <div v-if="showWarnings && warningItems.length" class="warning-banner card">
        <div class="warning-banner-header">
          <el-icon color="#E6A23C"><Warning /></el-icon>
          <span>以下原料库存不足，请及时补货</span>
        </div>
        <div class="warning-items">
          <el-tag
            v-for="item in warningItems"
            :key="item.id"
            type="warning"
            class="warning-tag"
            closable
          >
            {{ item.name }}: {{ item.stockQty }}{{ item.unit }}
          </el-tag>
        </div>
      </div>
    </Transition>

    <!-- 工具栏 -->
    <div class="card toolbar">
      <div class="flex gap-12">
        <el-input v-model="searchName" placeholder="搜索原料名称..." :prefix-icon="Search"
          clearable style="width: 220px" @keyup.enter="loadIngredients" />
        <el-button @click="loadIngredients">搜索</el-button>
      </div>
      <div class="flex gap-8">
        <el-button @click="openStockDialog('purchase')" type="success" :icon="Download">入库</el-button>
        <el-button @click="openStockDialog('consume')" type="warning" :icon="Upload">出库</el-button>
        <el-button type="primary" :icon="Plus" @click="openIngredientDialog()">添加原料</el-button>
      </div>
    </div>

    <!-- 库存表格 -->
    <div class="card" style="margin-top: 12px">
      <el-table :data="ingredients" v-loading="loading" stripe>
        <el-table-column prop="name" label="原料名称" min-width="130" />
        <el-table-column prop="specification" label="规格" min-width="120" />
        <el-table-column prop="unit" label="单位" width="70" align="center" />
        <el-table-column label="当前库存" width="130">
          <template #default="{ row }">
            <div class="stock-cell">
              <div class="stock-bar-wrap">
                <div class="stock-bar"
                  :class="getStockClass(row)"
                  :style="{ width: getStockRatio(row) + '%' }"
                ></div>
              </div>
              <span :class="['stock-num', getStockClass(row)]">{{ row.stockQty }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="安全库存" width="100" align="center">
          <template #default="{ row }">
            <span class="text-secondary">{{ row.safetyStock }}{{ row.unit }}</span>
          </template>
        </el-table-column>
        <el-table-column label="参考单价" width="100">
          <template #default="{ row }">
            <span>¥{{ row.purchasePrice || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="库存状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="isLowStock(row) ? 'danger' : 'success'" size="small">
              {{ isLowStock(row) ? '⚠️ 不足' : '✅ 正常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="openIngredientDialog(row)">编辑</el-button>
            <el-button text type="success" size="small" @click="quickPurchase(row)">快速入库</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, prev, pager, next"
          @change="loadIngredients"
        />
      </div>
    </div>

    <!-- 原料编辑弹窗 -->
    <el-dialog v-model="ingredientDialogVisible" :title="editingIngredient?.id ? '编辑原料' : '添加原料'" width="480px">
      <el-form :model="ingredientForm" label-width="90px">
        <el-form-item label="原料名称" required>
          <el-input v-model="ingredientForm.name" placeholder="原料名称" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="单位" required>
              <el-input v-model="ingredientForm.unit" placeholder="如：千克、个、升" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格">
              <el-input v-model="ingredientForm.specification" placeholder="规格描述" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="当前库存">
              <el-input-number v-model="ingredientForm.stockQty" :min="0" :precision="3" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="安全库存">
              <el-input-number v-model="ingredientForm.safetyStock" :min="0" :precision="3" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="参考单价(元)">
          <el-input-number v-model="ingredientForm.purchasePrice" :min="0" :precision="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ingredientDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveIngredient" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 入库/出库弹窗 -->
    <el-dialog v-model="stockDialogVisible" :title="stockType === 'purchase' ? '📦 采购入库' : '📤 领用出库'" width="440px">
      <el-form :model="stockForm" label-width="90px">
        <el-form-item label="选择原料" required>
          <el-select v-model="stockForm.ingredientId" placeholder="请选择原料" style="width: 100%" filterable>
            <el-option v-for="item in ingredients" :key="item.id" :label="`${item.name}（当前: ${item.stockQty}${item.unit}）`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item :label="stockType === 'purchase' ? '入库数量' : '出库数量'" required>
          <el-input-number v-model="stockForm.qty" :min="0.001" :precision="3" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="stockType === 'purchase'" label="入库单价">
          <el-input-number v-model="stockForm.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="stockForm.remark" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockDialogVisible = false">取消</el-button>
        <el-button :type="stockType === 'purchase' ? 'success' : 'warning'" @click="confirmStock" :loading="saveLoading">
          确认{{ stockType === 'purchase' ? '入库' : '出库' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search, Warning, Download, Upload } from '@element-plus/icons-vue'
import { inventoryApi } from '@/api/inventory'

const loading = ref(false)
const saveLoading = ref(false)
const ingredients = ref([])
const warningItems = ref([])
const searchName = ref('')
const showWarnings = ref(false)
const pagination = reactive({ current: 1, size: 10, total: 0 })

const warningCount = computed(() => warningItems.value.length)

const ingredientDialogVisible = ref(false)
const editingIngredient = ref(null)
const ingredientForm = reactive({ name: '', unit: '', specification: '', stockQty: 0, safetyStock: 0, purchasePrice: 0 })

const stockDialogVisible = ref(false)
const stockType = ref('purchase')
const stockForm = reactive({ ingredientId: null, qty: 1, price: 0, remark: '' })

const isLowStock = (row) => parseFloat(row.stockQty) <= parseFloat(row.safetyStock)

const getStockRatio = (row) => {
  if (!row.safetyStock || row.safetyStock === 0) return 80
  const ratio = (row.stockQty / (row.safetyStock * 3)) * 100
  return Math.min(100, Math.max(5, ratio))
}

const getStockClass = (row) => isLowStock(row) ? 'low' : 'normal'

const loadIngredients = async () => {
  loading.value = true
  try {
    const res = await inventoryApi.list({
      current: pagination.current,
      size: pagination.size,
      name: searchName.value || undefined
    })
    ingredients.value = res.records || []
    pagination.total = res.total || 0
  } finally {
    loading.value = false
  }
}

const loadWarnings = async () => {
  warningItems.value = await inventoryApi.warning() || []
  if (warningItems.value.length > 0) showWarnings.value = true
}

const openIngredientDialog = (item = null) => {
  editingIngredient.value = item
  Object.assign(ingredientForm, item ? { ...item } : { name: '', unit: '', specification: '', stockQty: 0, safetyStock: 0, purchasePrice: 0 })
  ingredientDialogVisible.value = true
}

const saveIngredient = async () => {
  saveLoading.value = true
  try {
    if (editingIngredient.value?.id) {
      await inventoryApi.update(editingIngredient.value.id, ingredientForm)
    } else {
      await inventoryApi.add(ingredientForm)
    }
    ElMessage.success('保存成功')
    ingredientDialogVisible.value = false
    await loadIngredients()
    await loadWarnings()
  } finally {
    saveLoading.value = false
  }
}

const openStockDialog = (type) => {
  stockType.value = type
  Object.assign(stockForm, { ingredientId: null, qty: 1, price: 0, remark: '' })
  stockDialogVisible.value = true
}

const quickPurchase = (item) => {
  stockType.value = 'purchase'
  Object.assign(stockForm, { ingredientId: item.id, qty: 1, price: item.purchasePrice || 0, remark: '' })
  stockDialogVisible.value = true
}

const confirmStock = async () => {
  if (!stockForm.ingredientId) return ElMessage.warning('请选择原料')
  saveLoading.value = true
  try {
    if (stockType.value === 'purchase') {
      await inventoryApi.purchase(stockForm)
      ElMessage.success('入库成功')
    } else {
      await inventoryApi.consume(stockForm)
      ElMessage.success('出库成功')
    }
    stockDialogVisible.value = false
    await loadIngredients()
    await loadWarnings()
  } finally {
    saveLoading.value = false
  }
}

onMounted(() => {
  loadIngredients()
  loadWarnings()
})
</script>

<style scoped lang="scss">
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
}

.warning-banner {
  margin-bottom: 12px;
  padding: 14px 16px;
  background: #FFF8E6;
  border: 1px solid #F5C518;
}

.warning-banner-header {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  margin-bottom: 10px;
}

.warning-items { display: flex; flex-wrap: wrap; gap: 8px; }
.warning-tag { cursor: default; }

.stock-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stock-bar-wrap {
  flex: 1;
  height: 6px;
  background: #F5F7FA;
  border-radius: 3px;
  overflow: hidden;
}

.stock-bar {
  height: 100%;
  border-radius: 3px;
  transition: width 0.5s ease;

  &.normal { background: linear-gradient(90deg, #67C23A, #95D475); }
  &.low { background: linear-gradient(90deg, #F56C6C, #FF8080); }
}

.stock-num {
  font-weight: 600;
  font-size: 13px;
  min-width: 40px;

  &.low { color: #F56C6C; }
  &.normal { color: #303133; }
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
