<template>
  <div class="kitchen-board">
    <!-- 顶部状态栏 -->
    <div class="kitchen-header">
      <div class="header-left">
        <span class="kitchen-logo">👨‍🍳</span>
        <div>
          <div class="kitchen-title">厨房出餐看板</div>
          <div class="kitchen-time">{{ currentTime }}</div>
        </div>
      </div>
      <div class="header-center">
        <div class="count-badges">
          <div class="count-badge waiting">
            <span class="cb-num">{{ waitingCount }}</span>
            <span class="cb-label">待制作</span>
          </div>
          <div class="count-badge making">
            <span class="cb-num">{{ makingCount }}</span>
            <span class="cb-label">制作中</span>
          </div>
        </div>
      </div>
      <div class="header-right">
        <el-tag :type="autoRefresh ? 'success' : 'info'" effect="dark">
          {{ autoRefresh ? '🟢 自动刷新' : '⏸ 已暂停' }}
        </el-tag>
        <el-button @click="toggleAutoRefresh" size="small" :type="autoRefresh ? 'warning' : 'success'">
          {{ autoRefresh ? '暂停刷新' : '开始刷新' }}
        </el-button>
        <el-button @click="loadOrders" size="small" type="primary" :icon="Refresh">手动刷新</el-button>
      </div>
    </div>

    <!-- 看板内容 -->
    <div class="board-content" v-loading="loading" element-loading-background="rgba(22,25,42,0.7)">
      <div v-if="orders.length === 0" class="board-empty">
        <span class="empty-icon">✨</span>
        <p>暂无待制作订单</p>
      </div>

      <div class="orders-scroll">
        <div
          v-for="order in orders"
          :key="order.id"
          class="order-tile"
          :class="getOrderClass(order)"
        >
          <!-- 订单头部 -->
          <div class="tile-header">
            <div class="tile-tag">
              <span class="tag-type">{{ getTypeName(order.orderType) }}</span>
              <span class="tag-table" v-if="order.orderType === 1">{{ order.tableId }}号桌</span>
              <span class="tag-table" v-if="order.orderType === 3">取餐码: {{ order.pickupCode }}</span>
            </div>
            <div class="tile-timer">
              <span class="timer-icon">⏱</span>
              <span>{{ getElapsed(order.createTime) }}</span>
            </div>
          </div>

          <!-- 菜品列表 -->
          <div class="tile-dishes">
            <div v-for="d in order.details" :key="d.id" class="dish-row">
              <span class="dish-name">{{ d.dishName }}</span>
              <span class="dish-qty">× {{ d.quantity }}</span>
            </div>
          </div>

          <!-- 订单操作 -->
          <div class="tile-footer">
            <div class="tile-status" :class="getStatusClass(order.status)">
              {{ getStatusName(order.status) }}
            </div>
            <div class="tile-btns">
              <button
                v-if="order.status === 1 || order.status === 2"
                class="tile-btn start"
                @click="startMake(order)"
              >
                开始制作
              </button>
              <button
                v-if="order.status === 3"
                class="tile-btn finish"
                @click="finishMake(order)"
              >
                完成出餐 ✓
              </button>
            </div>
          </div>

          <!-- 超时警告 -->
          <div v-if="isOvertime(order)" class="overtime-badge">⚠️ 超时</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'
import dayjs from 'dayjs'

const loading = ref(false)
const orders = ref([])
const autoRefresh = ref(true)
const currentTime = ref(dayjs().format('YYYY-MM-DD HH:mm:ss'))
let refreshTimer = null
let clockTimer = null

const waitingCount = computed(() => orders.value.filter(o => o.status <= 2).length)
const makingCount = computed(() => orders.value.filter(o => o.status === 3).length)

const getTypeName = (t) => ['','堂食','外卖','外带'][t] || '-'
const getStatusName = (s) => ['待支付','待接单','已接单','制作中','已完成','已取消'][s] || '-'

const getStatusClass = (s) => {
  if (s <= 2) return 'st-waiting'
  if (s === 3) return 'st-making'
  return 'st-done'
}

const getOrderClass = (order) => {
  const classes = []
  if (order.status === 3) classes.push('is-making')
  if (isOvertime(order)) classes.push('is-overtime')
  return classes.join(' ')
}

const isOvertime = (order) => {
  if (order.status >= 4) return false
  return dayjs().diff(dayjs(order.createTime), 'minute') > 30
}

const getElapsed = (time) => {
  const diff = dayjs().diff(dayjs(time), 'minute')
  if (diff < 1) return '刚刚下单'
  if (diff < 60) return `${diff}分钟前`
  return `${Math.floor(diff / 60)}小时前`
}

const loadOrders = async () => {
  loading.value = true
  try {
    orders.value = await request.get('/kitchen/pending') || []
  } catch {
    orders.value = []
  } finally {
    loading.value = false
  }
}

const startMake = async (order) => {
  await request.put(`/kitchen/${order.id}/start`)
  ElMessage.success('已开始制作')
  await loadOrders()
}

const finishMake = async (order) => {
  await request.put(`/kitchen/${order.id}/finish`)
  ElMessage.success('出餐完成！')
  await loadOrders()
}

const toggleAutoRefresh = () => {
  autoRefresh.value = !autoRefresh.value
  if (autoRefresh.value) {
    startRefreshTimer()
  } else {
    clearInterval(refreshTimer)
  }
}

const startRefreshTimer = () => {
  refreshTimer = setInterval(() => {
    if (autoRefresh.value) loadOrders()
  }, 15000) // 15秒刷新一次
}

onMounted(() => {
  loadOrders()
  startRefreshTimer()
  clockTimer = setInterval(() => {
    currentTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss')
  }, 1000)
})

onUnmounted(() => {
  clearInterval(refreshTimer)
  clearInterval(clockTimer)
})
</script>

<style scoped lang="scss">
.kitchen-board {
  min-height: 100vh;
  background: linear-gradient(135deg, #0A0E1A 0%, #16192A 50%, #1E0A0A 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* ===== 顶部 ===== */
.kitchen-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  background: rgba(255,255,255,0.05);
  border-bottom: 1px solid rgba(255,255,255,0.1);
  backdrop-filter: blur(10px);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.kitchen-logo { font-size: 36px; }
.kitchen-title {
  font-size: 20px;
  font-weight: 700;
  color: white;
  background: linear-gradient(135deg, #FF6B35, #FFA07A);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.kitchen-time { font-size: 13px; color: rgba(255,255,255,0.5); margin-top: 2px; }

.count-badges { display: flex; gap: 20px; }

.count-badge {
  text-align: center;
  padding: 8px 20px;
  border-radius: 10px;

  &.waiting {
    background: rgba(230,162,60,0.2);
    border: 1px solid rgba(230,162,60,0.4);
  }
  &.making {
    background: rgba(64,158,255,0.2);
    border: 1px solid rgba(64,158,255,0.4);
  }
}

.cb-num { font-size: 28px; font-weight: 800; color: white; display: block; }
.cb-label { font-size: 12px; color: rgba(255,255,255,0.6); }

.header-right { display: flex; align-items: center; gap: 10px; }

/* ===== 看板内容 ===== */
.board-content {
  flex: 1;
  padding: 20px 24px;
  overflow: hidden;
}

.board-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  color: rgba(255,255,255,0.3);

  .empty-icon { font-size: 64px; margin-bottom: 16px; }
  p { font-size: 18px; }
}

.orders-scroll {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 16px;
  max-height: calc(100vh - 140px);
  overflow-y: auto;
  padding-bottom: 20px;
}

/* ===== 订单卡片 ===== */
.order-tile {
  background: rgba(255,255,255,0.06);
  border: 1px solid rgba(255,255,255,0.1);
  border-radius: 12px;
  padding: 16px;
  position: relative;
  transition: all 0.3s;

  &.is-making {
    background: rgba(64,158,255,0.12);
    border-color: rgba(64,158,255,0.4);
    box-shadow: 0 0 20px rgba(64,158,255,0.15);
  }

  &.is-overtime {
    background: rgba(245,108,108,0.12);
    border-color: rgba(245,108,108,0.5);
    animation: pulse 2s infinite;
  }
}

@keyframes pulse {
  0%, 100% { box-shadow: 0 0 10px rgba(245,108,108,0.2); }
  50% { box-shadow: 0 0 25px rgba(245,108,108,0.5); }
}

.tile-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.tile-tag { display: flex; align-items: center; gap: 6px; }

.tag-type {
  background: rgba(255,107,53,0.25);
  color: #FF8C5A;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: 600;
}

.tag-table {
  background: rgba(255,255,255,0.1);
  color: rgba(255,255,255,0.8);
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
}

.tile-timer {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: rgba(255,255,255,0.5);
}

.tile-dishes {
  min-height: 80px;
  margin-bottom: 14px;
}

.dish-row {
  display: flex;
  justify-content: space-between;
  padding: 5px 0;
  border-bottom: 1px solid rgba(255,255,255,0.06);
  font-size: 14px;
  color: rgba(255,255,255,0.85);

  &:last-child { border-bottom: none; }
}

.dish-qty { color: #FF8C5A; font-weight: 600; }

.tile-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(255,255,255,0.08);
}

.tile-status {
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 100px;
  font-weight: 600;

  &.st-waiting { background: rgba(230,162,60,0.2); color: #E6A23C; }
  &.st-making { background: rgba(64,158,255,0.2); color: #79BBFF; }
  &.st-done { background: rgba(103,194,58,0.2); color: #95D475; }
}

.tile-btn {
  padding: 7px 16px;
  border-radius: 8px;
  border: none;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;

  &.start {
    background: linear-gradient(135deg, #E6A23C, #D08C2A);
    color: white;

    &:hover { transform: translateY(-1px); box-shadow: 0 4px 12px rgba(230,162,60,0.4); }
  }

  &.finish {
    background: linear-gradient(135deg, #67C23A, #529B2E);
    color: white;

    &:hover { transform: translateY(-1px); box-shadow: 0 4px 12px rgba(103,194,58,0.4); }
  }
}

.overtime-badge {
  position: absolute;
  top: -8px;
  right: 12px;
  background: #F56C6C;
  color: white;
  font-size: 11px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 10px;
}
</style>
