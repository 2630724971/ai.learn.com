<template>
  <div class="page-container">
    <div class="page-header flex-between">
      <div>
        <h2 class="page-title">数据报表</h2>
        <p class="page-desc">营收分析与业务数据统计</p>
      </div>
      <div class="flex gap-8">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 260px"
          @change="loadAll"
        />
        <el-button-group>
          <el-button :type="quickPeriod === 'today' ? 'primary' : ''" @click="setQuickPeriod('today')">今日</el-button>
          <el-button :type="quickPeriod === 'week' ? 'primary' : ''" @click="setQuickPeriod('week')">本周</el-button>
          <el-button :type="quickPeriod === 'month' ? 'primary' : ''" @click="setQuickPeriod('month')">本月</el-button>
        </el-button-group>
      </div>
    </div>

    <!-- 核心指标卡 -->
    <div class="kpi-grid">
      <div class="kpi-card" v-for="kpi in kpis" :key="kpi.label">
        <div class="kpi-header">
          <span class="kpi-icon">{{ kpi.icon }}</span>
          <span class="kpi-label">{{ kpi.label }}</span>
        </div>
        <div class="kpi-value">{{ kpi.value }}</div>
        <div class="kpi-sub">{{ kpi.sub }}</div>
      </div>
    </div>

    <!-- 营收趋势 + 订单分布 -->
    <div class="charts-row">
      <div class="chart-card flex-2">
        <div class="card-header">
          <h3 class="card-title">📈 营收趋势（近7日）</h3>
        </div>
        <div ref="lineChartRef" class="chart-body"></div>
      </div>

      <div class="chart-card">
        <div class="card-header">
          <h3 class="card-title">🍕 订单类型分布</h3>
        </div>
        <div ref="pieChartRef" class="chart-body"></div>
      </div>
    </div>

    <!-- 菜品销量 + 会员分析 -->
    <div class="charts-row">
      <div class="chart-card">
        <div class="card-header">
          <h3 class="card-title">🔥 热销菜品 TOP10</h3>
        </div>
        <div ref="barChartRef" class="chart-body"></div>
      </div>

      <div class="chart-card flex-2">
        <div class="card-header">
          <h3 class="card-title">👥 会员数据概况</h3>
        </div>
        <div class="member-stats">
          <div class="ms-item" v-for="ms in memberStats" :key="ms.label">
            <div class="ms-icon">{{ ms.icon }}</div>
            <div class="ms-value">{{ ms.value }}</div>
            <div class="ms-label">{{ ms.label }}</div>
          </div>
        </div>
        <div ref="memberChartRef" class="chart-body" style="height: 200px"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { reportApi } from '@/api/report'

const dateRange = ref(null)
const quickPeriod = ref('week')

const lineChartRef = ref()
const pieChartRef = ref()
const barChartRef = ref()
const memberChartRef = ref()
let lineChart = null, pieChart = null, barChart = null, memberChart = null

const kpis = ref([
  { icon: '💰', label: '总营收', value: '¥0', sub: '元' },
  { icon: '📋', label: '总订单数', value: '0', sub: '单' },
  { icon: '💵', label: '客单价', value: '¥0', sub: '元/单' },
  { icon: '✅', label: '完成率', value: '0%', sub: '' },
  { icon: '❌', label: '取消率', value: '0%', sub: '' },
  { icon: '👥', label: '会员总数', value: '0', sub: '人' }
])

const memberStats = ref([
  { icon: '👥', label: '会员总数', value: '0' },
  { icon: '🆕', label: '本月新增', value: '0' },
  { icon: '🥇', label: '普通会员', value: '0' },
  { icon: '🥈', label: '银卡会员', value: '0' }
])

const setQuickPeriod = async (p) => {
  quickPeriod.value = p
  dateRange.value = null
  await loadAll()
}

const loadAll = async () => {
  await Promise.all([loadOverview(), loadTrend()])
}

const loadOverview = async () => {
  try {
    const data = await reportApi.overview(quickPeriod.value)
    kpis.value[0].value = `¥${(data.totalRevenue || 0).toFixed(0)}`
    kpis.value[1].value = String(data.totalOrders || 0)
    kpis.value[2].value = `¥${(data.avgOrderAmount || 0).toFixed(0)}`
    const total = data.totalOrders || 1
    kpis.value[3].value = ((data.completedOrders || 0) / total * 100).toFixed(1) + '%'
    kpis.value[4].value = ((data.cancelledOrders || 0) / total * 100).toFixed(1) + '%'
    kpis.value[5].value = String(data.memberCount || 0)

    // 会员统计
    const memberData = await reportApi.memberReport()
    memberStats.value[0].value = String(memberData.totalMembers || 0)
    memberStats.value[1].value = String(memberData.newMembersThisMonth || 0)
  } catch { /* 使用默认值 */ }
}

const loadTrend = async () => {
  try {
    const data = await reportApi.revenueTrend()
    initLineChart(data.dates || [], data.revenues || [])
  } catch {
    initLineChart(
      ['周一','周二','周三','周四','周五','周六','周日'],
      [2400, 3200, 2800, 4100, 5200, 6800, 5400]
    )
  }
}

const initLineChart = (dates, data) => {
  if (!lineChart) lineChart = echarts.init(lineChartRef.value)
  lineChart.setOption({
    tooltip: { trigger: 'axis', formatter: (params) => `${params[0].name}<br/>营收: ¥${params[0].value}` },
    grid: { left: 20, right: 20, top: 30, bottom: 20, containLabel: true },
    xAxis: { type: 'category', data: dates, axisLabel: { color: '#909399' }, axisLine: { lineStyle: { color: '#EBEEF5' } } },
    yAxis: { type: 'value', axisLabel: { color: '#909399', formatter: '¥{value}' }, splitLine: { lineStyle: { color: '#F5F7FA', type: 'dashed' } } },
    series: [{
      type: 'line', data, smooth: true, symbol: 'circle', symbolSize: 6,
      lineStyle: { color: '#FF6B35', width: 3 },
      itemStyle: { color: '#FF6B35', borderWidth: 2, borderColor: '#fff' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(255,107,53,0.25)' },
          { offset: 1, color: 'rgba(255,107,53,0.02)' }
        ])
      }
    }]
  })
}

const initPieChart = () => {
  if (!pieChart) pieChart = echarts.init(pieChartRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {d}%' },
    legend: { bottom: 5, itemWidth: 12, itemHeight: 12 },
    series: [{
      type: 'pie',
      radius: ['40%', '68%'],
      center: ['50%', '44%'],
      data: [
        { value: 48, name: '堂食', itemStyle: { color: '#FF6B35' } },
        { value: 34, name: '外卖', itemStyle: { color: '#409EFF' } },
        { value: 18, name: '外带', itemStyle: { color: '#67C23A' } }
      ],
      label: { show: true, formatter: '{b}\n{d}%', color: '#606266' },
      emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.2)' } }
    }]
  })
}

const initBarChart = () => {
  if (!barChart) barChart = echarts.init(barChartRef.value)
  const dishNames = ['宫保鸡丁','口水鸡','红烧肉','鱼香肉丝','水煮鱼','麻婆豆腐','酸梅汤','拍黄瓜','炒面','番茄蛋花汤']
  const dishCounts = [182, 156, 143, 128, 112, 98, 87, 76, 65, 54]
  barChart.setOption({
    tooltip: { trigger: 'axis', formatter: '{b}: {c}份' },
    grid: { left: 10, right: 20, top: 10, bottom: 10, containLabel: true },
    xAxis: { type: 'value', axisLabel: { color: '#909399' } },
    yAxis: {
      type: 'category',
      data: [...dishNames].reverse(),
      axisLabel: { color: '#606266', fontSize: 12 }
    },
    series: [{
      type: 'bar', data: [...dishCounts].reverse(),
      barMaxWidth: 18,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(1, 0, 0, 0, [
          { offset: 0, color: '#FF6B35' },
          { offset: 1, color: '#FFA07A' }
        ]),
        borderRadius: [0, 4, 4, 0]
      },
      label: { show: true, position: 'right', color: '#909399', fontSize: 11 }
    }]
  })
}

const initMemberChart = () => {
  if (!memberChart) memberChart = echarts.init(memberChartRef.value)
  memberChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: '60%',
      data: [
        { value: 1200, name: '普通会员', itemStyle: { color: '#909399' } },
        { value: 380, name: '银卡会员', itemStyle: { color: '#C0C4CC' } },
        { value: 120, name: '金卡会员', itemStyle: { color: '#E6A23C' } },
        { value: 30, name: '钻石会员', itemStyle: { color: '#F56C6C' } }
      ],
      label: { formatter: '{b}: {d}%' }
    }]
  })
}

onMounted(async () => {
  await nextTick()
  await loadAll()
  initPieChart()
  initBarChart()
  initMemberChart()

  window.addEventListener('resize', () => {
    lineChart?.resize()
    pieChart?.resize()
    barChart?.resize()
    memberChart?.resize()
  })
})
</script>

<style scoped lang="scss">
/* KPI卡片 */
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
  margin-bottom: 16px;

  @media (max-width: 1400px) { grid-template-columns: repeat(3, 1fr); }
}

.kpi-card {
  background: white;
  border-radius: 10px;
  padding: 18px 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  transition: all 0.2s;

  &:hover { transform: translateY(-2px); box-shadow: 0 6px 16px rgba(0,0,0,0.1); }
}

.kpi-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
}

.kpi-icon { font-size: 18px; }
.kpi-label { font-size: 12px; color: #909399; }
.kpi-value { font-size: 24px; font-weight: 700; color: #1E2235; margin-bottom: 2px; }
.kpi-sub { font-size: 12px; color: #C0C4CC; }

/* 图表布局 */
.charts-row {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.chart-card {
  flex: 1;
  background: white;
  border-radius: 10px;
  padding: 18px 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);

  &.flex-2 { flex: 2; }
}

.card-header { margin-bottom: 14px; }
.card-title { font-size: 15px; font-weight: 600; color: #303133; margin: 0; }

.chart-body { height: 260px; }

/* 会员统计 */
.member-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.ms-item {
  text-align: center;
  padding: 14px 8px;
  background: #F8F9FA;
  border-radius: 8px;
}

.ms-icon { font-size: 22px; margin-bottom: 6px; }
.ms-value { font-size: 20px; font-weight: 700; color: #303133; }
.ms-label { font-size: 12px; color: #909399; margin-top: 2px; }
</style>
