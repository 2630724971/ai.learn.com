<template>
  <div class="page-container">
    <div class="page-header flex-between">
      <div>
        <h2 class="page-title">订单管理</h2>
        <p class="page-desc">管理所有订单，处理接单、结账、退款等操作</p>
      </div>
    </div>

    <!-- 状态标签页 -->
    <div class="card status-tabs">
      <div
        v-for="tab in statusTabs"
        :key="tab.value"
        class="status-tab"
        :class="{ active: activeStatus === tab.value }"
        @click="changeStatus(tab.value)"
      >
        <span class="tab-icon">{{ tab.icon }}</span>
        <span class="tab-label">{{ tab.label }}</span>
        <span class="tab-count" v-if="tab.count">{{ tab.count }}</span>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="card toolbar">
      <div class="flex gap-12">
        <el-input v-model="searchOrderNo" placeholder="搜索订单号..." :prefix-icon="Search"
          clearable style="width: 220px" @keyup.enter="loadOrders" />
        <el-select v-model="filterType" placeholder="订单类型" clearable style="width: 130px" @change="loadOrders">
          <el-option label="堂食" :value="1" />
          <el-option label="外卖" :value="2" />
          <el-option label="外带" :value="3" />
        </el-select>
        <el-date-picker v-model="dateRange" type="daterange" start-placeholder="开始日期"
          end-placeholder="结束日期" style="width: 260px" value-format="YYYY-MM-DD" @change="loadOrders" />
      </div>
      <el-button @click="loadOrders">刷新</el-button>
    </div>

    <!-- 订单卡片列表 -->
    <div class="orders-grid" v-loading="loading">
      <div class="order-card card" v-for="order in orders" :key="order.id">
        <div class="order-card-header">
          <div class="order-info">
            <span class="order-no">{{ order.orderNo }}</span>
            <el-tag :type="getTypeTagType(order.orderType)" size="small" class="order-type">
              {{ getTypeName(order.orderType) }}
            </el-tag>
          </div>
          <div :class="['status-badge', getStatusClass(order.status)]">
            {{ getStatusName(order.status) }}
          </div>
        </div>

        <div class="order-card-body">
          <div class="order-meta">
            <span>🕐 {{ formatTime(order.createTime) }}</span>
            <span v-if="order.tableId">🪑 {{ order.tableId }}号桌</span>
            <span v-if="order.pickupCode">🎫 取餐码: {{ order.pickupCode }}</span>
          </div>
          <div class="order-dishes" v-if="order.details?.length">
            <span class="dish-summary">{{ summarizeDishes(order.details) }}</span>
          </div>
        </div>

        <div class="order-card-footer">
          <div class="order-amount">
            <span class="amount-label">实付</span>
            <span class="amount-value">¥{{ order.payAmount || order.totalAmount || 0 }}</span>
          </div>
          <div class="order-actions">
            <el-button size="small" text @click="viewDetail(order)">详情</el-button>
            <el-button v-if="order.status === 0" size="small" type="primary"
              @click="handlePay(order)">收款</el-button>
            <el-button v-if="order.status === 1" size="small" type="success"
              @click="handleAccept(order)">接单</el-button>
            <el-button v-if="[0, 1].includes(order.status)" size="small" type="danger" text
              @click="handleCancel(order)">取消</el-button>
            <el-button v-if="[1, 2, 3].includes(order.status)" size="small" type="warning" text
              @click="handleRefund(order)">退款</el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && orders.length === 0" description="暂无订单" :image-size="80" />
    </div>

    <!-- 分页 -->
    <div class="pagination-wrap card" v-if="pagination.total > 0">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @change="loadOrders"
      />
    </div>

    <!-- 订单详情抽屉 -->
    <el-drawer v-model="detailVisible" title="订单详情" size="420px">
      <div v-if="currentOrder" class="order-detail">
        <div class="detail-section">
          <div class="detail-row">
            <span class="dr-label">订单号</span>
            <span class="dr-value mono">{{ currentOrder.orderNo }}</span>
          </div>
          <div class="detail-row">
            <span class="dr-label">订单类型</span>
            <span>{{ getTypeName(currentOrder.orderType) }}</span>
          </div>
          <div class="detail-row">
            <span class="dr-label">订单状态</span>
            <div :class="['status-badge', getStatusClass(currentOrder.status)]">
              {{ getStatusName(currentOrder.status) }}
            </div>
          </div>
          <div class="detail-row">
            <span class="dr-label">下单时间</span>
            <span>{{ formatTime(currentOrder.createTime) }}</span>
          </div>
          <div class="detail-row" v-if="currentOrder.remark">
            <span class="dr-label">备注</span>
            <span>{{ currentOrder.remark }}</span>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">菜品明细</div>
          <div class="dish-list">
            <div class="dish-row" v-for="d in currentOrder.details" :key="d.id">
              <span class="d-name">{{ d.dishName }}</span>
              <span class="d-qty">× {{ d.quantity }}</span>
              <span class="d-price">¥{{ d.subtotal }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section amount-section">
          <div class="amount-row">
            <span>商品合计</span>
            <span>¥{{ currentOrder.totalAmount }}</span>
          </div>
          <div class="amount-row discount" v-if="currentOrder.discountAmount > 0">
            <span>优惠减免</span>
            <span>-¥{{ currentOrder.discountAmount }}</span>
          </div>
          <div class="amount-row total">
            <span>实付金额</span>
            <span>¥{{ currentOrder.payAmount || currentOrder.totalAmount }}</span>
          </div>
        </div>
      </div>
    </el-drawer>

    <!-- 收款弹窗 -->
    <el-dialog v-model="payDialogVisible" title="收款" width="360px">
      <div class="pay-amount">
        ¥{{ payingOrder?.totalAmount || 0 }}
      </div>
      <el-form label-width="80px">
        <el-form-item label="支付方式">
          <el-radio-group v-model="payType">
            <el-radio :label="1">现金</el-radio>
            <el-radio :label="2">微信</el-radio>
            <el-radio :label="3">支付宝</el-radio>
            <el-radio :label="4">会员余额</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPay" :loading="actionLoading">确认收款</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { orderApi } from '@/api/order'
import dayjs from 'dayjs'

const loading = ref(false)
const actionLoading = ref(false)
const orders = ref([])
const activeStatus = ref(null)
const searchOrderNo = ref('')
const filterType = ref(null)
const dateRange = ref(null)
const detailVisible = ref(false)
const currentOrder = ref(null)
const payDialogVisible = ref(false)
const payingOrder = ref(null)
const payType = ref(1)
const pagination = reactive({ current: 1, size: 12, total: 0 })

const statusTabs = [
  { value: null, label: '全部', icon: '📋', count: null },
  { value: 0, label: '待支付', icon: '⏳', count: null },
  { value: 1, label: '已支付', icon: '💳', count: null },
  { value: 2, label: '已接单', icon: '✅', count: null },
  { value: 3, label: '制作中', icon: '👨‍🍳', count: null },
  { value: 4, label: '已完成', icon: '🎉', count: null },
  { value: 5, label: '已取消', icon: '❌', count: null }
]

const getStatusName = (s) => ['待支付','已支付','已接单','制作中','已完成','已取消','已退款'][s] || '-'
const getStatusClass = (s) => ['pending','paid','accepted','making','completed','cancelled','refunded'][s] || ''
const getTypeName = (t) => ['','堂食','外卖','外带'][t] || '-'
const getTypeTagType = (t) => ['','','warning','success'][t] || ''

const summarizeDishes = (details) => {
  if (!details?.length) return ''
  const names = details.slice(0, 3).map(d => `${d.dishName}×${d.quantity}`)
  return names.join('、') + (details.length > 3 ? `等${details.length}样` : '')
}

const formatTime = (t) => t ? dayjs(t).format('MM-DD HH:mm') : '-'

const changeStatus = (status) => {
  activeStatus.value = status
  pagination.current = 1
  loadOrders()
}

const loadOrders = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      status: activeStatus.value,
      orderType: filterType.value,
      orderNo: searchOrderNo.value || undefined,
      startTime: dateRange.value?.[0],
      endTime: dateRange.value?.[1]
    }
    const res = await orderApi.list(params)
    orders.value = res.records || []
    pagination.total = res.total || 0
  } finally {
    loading.value = false
  }
}

const viewDetail = async (order) => {
  currentOrder.value = await orderApi.detail(order.id)
  detailVisible.value = true
}

const handlePay = (order) => {
  payingOrder.value = order
  payType.value = 1
  payDialogVisible.value = true
}

const confirmPay = async () => {
  actionLoading.value = true
  try {
    await orderApi.pay(payingOrder.value.id, payType.value)
    ElMessage.success('收款成功')
    payDialogVisible.value = false
    await loadOrders()
  } finally {
    actionLoading.value = false
  }
}

const handleAccept = async (order) => {
  await orderApi.accept(order.id)
  ElMessage.success('已接单')
  await loadOrders()
}

const handleCancel = async (order) => {
  await ElMessageBox.confirm('确定取消此订单吗？', '提示', { type: 'warning' })
  await orderApi.cancel(order.id)
  ElMessage.success('已取消')
  await loadOrders()
}

const handleRefund = async (order) => {
  await ElMessageBox.confirm('确定对此订单进行退款吗？', '退款确认', { type: 'warning' })
  await orderApi.refund(order.id)
  ElMessage.success('退款成功')
  await loadOrders()
}

onMounted(loadOrders)
</script>

<style scoped lang="scss">
.status-tabs {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}

.status-tab {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 20px;
  cursor: pointer;
  font-size: 13px;
  color: #606266;
  transition: all 0.2s;
  background: #F5F6F8;

  &:hover { background: #FFF0E8; color: #FF6B35; }

  &.active {
    background: linear-gradient(135deg, #FF6B35, #E55A25);
    color: white;
    font-weight: 500;
    box-shadow: 0 3px 10px rgba(255,107,53,0.35);
  }
}

.tab-count {
  background: rgba(255,255,255,0.3);
  padding: 1px 6px;
  border-radius: 10px;
  font-size: 11px;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  margin-bottom: 12px;
}

.orders-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 12px;
  min-height: 200px;
}

.order-card {
  padding: 16px;
  border-radius: 10px;
  transition: all 0.2s;
  border: 1px solid transparent;

  &:hover {
    border-color: rgba(255,107,53,0.2);
    box-shadow: 0 4px 16px rgba(255,107,53,0.1);
    transform: translateY(-2px);
  }
}

.order-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.order-info { display: flex; align-items: center; gap: 8px; }

.order-no {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  font-family: monospace;
}

.order-card-body {
  margin-bottom: 12px;
}

.order-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}

.order-dishes {
  font-size: 13px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-top: 1px solid #F0F0F0;
  padding-top: 10px;
}

.amount-label { font-size: 12px; color: #909399; margin-right: 4px; }
.amount-value { font-size: 18px; font-weight: 700; color: #FF6B35; }

.pagination-wrap {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
  padding: 12px 20px;
}

/* 详情抽屉 */
.order-detail { padding: 4px; }

.detail-section {
  margin-bottom: 20px;
  padding: 16px;
  background: #F8F9FA;
  border-radius: 8px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-size: 14px;

  &:last-child { margin-bottom: 0; }
}

.dr-label { color: #909399; }
.dr-value { color: #303133; }
.mono { font-family: monospace; }

.section-title { font-weight: 600; margin-bottom: 10px; }

.dish-row {
  display: flex;
  align-items: center;
  padding: 6px 0;
  border-bottom: 1px dashed #EBEEF5;
  font-size: 13px;

  &:last-child { border-bottom: none; }
}

.d-name { flex: 1; }
.d-qty { color: #909399; margin: 0 16px; }
.d-price { color: #FF6B35; font-weight: 500; }

.amount-section {
  background: white;
  border: 1px solid #EBEEF5;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 14px;
  color: #606266;

  &.discount { color: #67C23A; }
  &.total {
    font-size: 16px;
    font-weight: 700;
    color: #FF6B35;
    border-top: 1px solid #EBEEF5;
    margin-top: 8px;
    padding-top: 12px;
  }
}

.pay-amount {
  text-align: center;
  font-size: 40px;
  font-weight: 800;
  color: #FF6B35;
  padding: 20px 0;
}
</style>
