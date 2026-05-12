<template>
  <div class="page-container dashboard">
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="stat in stats" :key="stat.label" :style="{ '--accent': stat.color }">
        <div class="stat-icon">{{ stat.icon }}</div>
        <div class="stat-info">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
          <div class="stat-change" :class="stat.up ? 'up' : 'down'">
            <el-icon><component :is="stat.up ? 'ArrowUp' : 'ArrowDown'" /></el-icon>
            {{ stat.change }} 较昨日
          </div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-grid">
      <!-- 营收趋势 -->
      <div class="chart-card revenue-chart">
        <div class="card-header">
          <h3 class="card-title">近7日营收趋势</h3>
          <el-button-group size="small">
            <el-button :type="period === 'today' ? 'primary' : ''" @click="changePeriod('today')">今日</el-button>
            <el-button :type="period === 'week' ? 'primary' : ''" @click="changePeriod('week')">本周</el-button>
            <el-button :type="period === 'month' ? 'primary' : ''" @click="changePeriod('month')">本月</el-button>
          </el-button-group>
        </div>
        <div ref="revenueChartRef" class="echarts-container"></div>
      </div>

      <!-- 订单类型分布 -->
      <div class="chart-card order-pie">
        <div class="card-header">
          <h3 class="card-title">订单类型分布</h3>
        </div>
        <div ref="orderPieRef" class="echarts-container"></div>
      </div>
    </div>

    <!-- 底部区域 -->
    <div class="bottom-grid">
      <!-- 菜品TOP5 -->
      <div class="chart-card dish-rank">
        <div class="card-header">
          <h3 class="card-title">🔥 热销菜品 TOP5</h3>
        </div>
        <div class="rank-list">
          <div class="rank-item" v-for="(dish, index) in dishRank" :key="dish.name">
            <div class="rank-num" :class="`rank-${index + 1}`">{{ index + 1 }}</div>
            <div class="rank-name">{{ dish.name }}</div>
            <div class="rank-bar-wrap">
              <div class="rank-bar" :style="{ width: dish.ratio + '%' }"></div>
            </div>
            <div class="rank-count">{{ dish.count }}份</div>
          </div>
        </div>
      </div>

      <!-- 快捷操作 -->
      <div class="chart-card quick-actions">
        <div class="card-header">
          <h3 class="card-title">快捷操作</h3>
        </div>
        <div class="actions-grid">
          <RouterLink v-for="action in quickActions" :key="action.title" :to="action.path" class="action-item">
            <span class="action-icon">{{ action.icon }}</span>
            <span class="action-label">{{ action.title }}</span>
          </RouterLink>
        </div>
      </div>

      <!-- 库存预警 -->
      <div class="chart-card inventory-warning">
        <div class="card-header">
          <h3 class="card-title">⚠️ 库存预警</h3>
          <RouterLink to="/inventory" class="view-all">查看全部</RouterLink>
        </div>
        <div v-if="warnings.length === 0" class="empty-tip">暂无库存预警 ✅</div>
        <div class="warning-list" v-else>
          <div class="warning-item" v-for="item in warnings" :key="item.id">
            <span class="w-name">{{ item.name }}</span>
            <span class="w-stock">剩余 {{ item.stockQty }}{{ item.unit }}</span>
            <el-tag type="danger" size="small">低于安全库存</el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { reportApi } from '@/api/report'
import { inventoryApi } from '@/api/inventory'

const period = ref('week')
const revenueChartRef = ref()
const orderPieRef = ref()
let revenueChart = null
let orderPieChart = null

const stats = ref([
  { label: '今日营收(元)', value: '0', icon: '💰', color: '#FF6B35', change: '0%', up: true },
  { label: '今日订单', value: '0', icon: '📋', color: '#409EFF', change: '0%', up: true },
  { label: '会员总数', value: '0', icon: '👥', color: '#67C23A', change: '0%', up: true },
  { label: '待制作订单', value: '0', icon: '⏳', color: '#E6A23C', change: '0%', up: false }
])

const dishRank = ref([
  { name: '宫保鸡丁', count: 128, ratio: 100 },
  { name: '口水鸡', count: 96, ratio: 75 },
  { name: '红烧肉', count: 84, ratio: 66 },
  { name: '鱼香肉丝', count: 72, ratio: 56 },
  { name: '水煮鱼', count: 60, ratio: 47 }
])

const warnings = ref([])

const quickActions = [
  { title: '新增订单', path: '/order', icon: '➕' },
  { title: '菜品管理', path: '/dish', icon: '🍽️' },
  { title: '厨房看板', path: '/kitchen', icon: '👨‍🍳' },
  { title: '会员管理', path: '/member', icon: '👥' },
  { title: '库存管理', path: '/inventory', icon: '📦' },
  { title: '数据报表', path: '/report', icon: '📊' }
]

const initRevenueChart = (dates, revenues) => {
  if (!revenueChart) {
    revenueChart = echarts.init(revenueChartRef.value)
  }
  revenueChart.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br/>营收: ¥{c}'
    },
    grid: { left: 20, right: 20, top: 30, bottom: 30, containLabel: true },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#EBEEF5' } },
      axisLabel: { color: '#909399', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#909399', formatter: '¥{value}' },
      splitLine: { lineStyle: { color: '#F5F7FA' } }
    },
    series: [{
      type: 'line',
      data: revenues,
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: { color: '#FF6B35', width: 3 },
      itemStyle: { color: '#FF6B35' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(255,107,53,0.3)' },
          { offset: 1, color: 'rgba(255,107,53,0.02)' }
        ])
      }
    }]
  })
}

const initOrderPieChart = () => {
  if (!orderPieChart) {
    orderPieChart = echarts.init(orderPieRef.value)
  }
  orderPieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: {
      bottom: 10,
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { color: '#606266', fontSize: 12 }
    },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['50%', '45%'],
      data: [
        { value: 45, name: '堂食', itemStyle: { color: '#FF6B35' } },
        { value: 35, name: '外卖', itemStyle: { color: '#409EFF' } },
        { value: 20, name: '外带', itemStyle: { color: '#67C23A' } }
      ],
      label: { show: false },
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.2)'
        }
      }
    }]
  })
}

const changePeriod = async (p) => {
  period.value = p
  await loadOverview()
}

const loadOverview = async () => {
  try {
    const data = await reportApi.overview(period.value)
    stats.value[0].value = `¥${(data.totalRevenue || 0).toFixed(2)}`
    stats.value[1].value = String(data.totalOrders || 0)
    stats.value[2].value = String(data.memberCount || 0)
    stats.value[3].value = String(data.completedOrders || 0)
  } catch { /* 使用默认值 */ }
}

const loadRevenueTrend = async () => {
  try {
    const data = await reportApi.revenueTrend()
    initRevenueChart(data.dates || [], data.revenues || [])
  } catch {
    initRevenueChart(
      ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
      [1200, 1800, 1400, 2200, 2800, 3200, 2600]
    )
  }
}

const loadWarnings = async () => {
  try {
    warnings.value = await inventoryApi.warning() || []
  } catch { warnings.value = [] }
}

onMounted(async () => {
  await nextTick()
  await Promise.all([loadOverview(), loadRevenueTrend(), loadWarnings()])
  initOrderPieChart()

  // 响应窗口变化
  window.addEventListener('resize', () => {
    revenueChart?.resize()
    orderPieChart?.resize()
  })
})
</script>

<style scoped lang="scss">
.dashboard { padding: 20px; }

/* ===== 统计卡片 ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;

  @media (max-width: 1200px) { grid-template-columns: repeat(2, 1fr); }
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 22px 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  transition: transform 0.2s, box-shadow 0.2s;
  border-left: 4px solid var(--accent);

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(0,0,0,0.1);
  }
}

.stat-icon {
  font-size: 36px;
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, color-mix(in srgb, var(--accent) 15%, white), color-mix(in srgb, var(--accent) 5%, white));
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #1E2235;
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 6px;
}

.stat-change {
  display: flex;
  align-items: center;
  gap: 3px;
  font-size: 12px;

  &.up { color: #67C23A; }
  &.down { color: #F56C6C; }
}

/* ===== 图表区域 ===== */
.charts-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 16px;
  margin-bottom: 16px;
}

.chart-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.echarts-container {
  height: 240px;
}

/* ===== 底部区域 ===== */
.bottom-grid {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 16px;
}

/* 排行榜 */
.rank-list { display: flex; flex-direction: column; gap: 12px; }

.rank-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rank-num {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
  background: #F5F7FA;
  color: #909399;

  &.rank-1 { background: linear-gradient(135deg, #FFD700, #FFA500); color: white; }
  &.rank-2 { background: linear-gradient(135deg, #C0C0C0, #A8A8A8); color: white; }
  &.rank-3 { background: linear-gradient(135deg, #CD7F32, #A06020); color: white; }
}

.rank-name { font-size: 13px; color: #303133; width: 90px; flex-shrink: 0; }

.rank-bar-wrap {
  flex: 1;
  height: 6px;
  background: #F5F7FA;
  border-radius: 3px;
  overflow: hidden;
}

.rank-bar {
  height: 100%;
  background: linear-gradient(90deg, #FF6B35, #FFA07A);
  border-radius: 3px;
  transition: width 0.8s ease;
}

.rank-count { font-size: 12px; color: #909399; width: 40px; text-align: right; flex-shrink: 0; }

/* 快捷操作 */
.actions-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 14px 8px;
  border-radius: 10px;
  background: #F5F6F8;
  text-decoration: none;
  transition: all 0.2s;
  cursor: pointer;

  &:hover {
    background: rgba(255,107,53,0.1);
    transform: translateY(-2px);
  }
}

.action-icon { font-size: 22px; }
.action-label { font-size: 12px; color: #606266; font-weight: 500; }

/* 库存预警 */
.warning-list { display: flex; flex-direction: column; gap: 10px; }

.warning-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  background: #FFF5F5;
  border-radius: 8px;
  border-left: 3px solid #F56C6C;
}

.w-name { font-size: 13px; font-weight: 500; flex: 1; }
.w-stock { font-size: 12px; color: #F56C6C; }

.view-all {
  font-size: 12px;
  color: #FF6B35;
  text-decoration: none;

  &:hover { text-decoration: underline; }
}

.empty-tip {
  text-align: center;
  padding: 30px;
  color: #909399;
  font-size: 14px;
}
</style>
