<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">学习数据仪表盘</h2>
      <span class="update-hint">数据实时同步</span>
    </div>

    <div class="stats-cards" v-if="stats">
      <div class="stat-card card" v-for="item in statCards" :key="item.key">
        <div class="stat-icon" :style="{ background: item.iconBg }">
          <el-icon :size="28" :color="item.iconColor">
            <component :is="item.icon" />
          </el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">
            <span class="stat-number">{{ item.value }}</span>
            <span class="stat-unit">{{ item.unit }}</span>
          </div>
          <div class="stat-label">{{ item.label }}</div>
          <div class="stat-sub" v-if="item.sub">{{ item.sub }}</div>
        </div>
        <div class="stat-glow" :style="{ background: item.glowColor }"></div>
      </div>
    </div>

    <div class="charts-row" v-if="stats">
      <div class="chart-card card">
        <div class="chart-header">
          <h3 class="chart-title">近7天专注时长</h3>
          <span class="chart-subtitle">每日专注分布</span>
        </div>
        <div class="chart-body">
          <div ref="barChartRef" class="chart-container"></div>
        </div>
      </div>

      <div class="chart-card card">
        <div class="chart-header">
          <h3 class="chart-title">课程活跃率</h3>
          <span class="chart-subtitle">本周课程占比</span>
        </div>
        <div class="chart-body pie-body">
          <div ref="pieChartRef" class="chart-container"></div>
          <div class="pie-center-info">
            <div class="pie-percent">{{ stats.courseRate }}<span class="pie-percent-unit">%</span></div>
            <div class="pie-desc">活跃率</div>
          </div>
        </div>
      </div>
    </div>

    <div class="detail-section" v-if="stats && stats.dailyFocus">
      <div class="detail-card card">
        <div class="chart-header">
          <h3 class="chart-title">每日专注详情</h3>
          <span class="chart-subtitle">近7天数据明细</span>
        </div>
        <div class="detail-grid">
          <div
            v-for="(day, idx) in stats.dailyFocus"
            :key="day.date"
            class="detail-item"
            :class="{ 'detail-today': idx === stats.dailyFocus.length - 1 }"
          >
            <div class="detail-date">{{ day.label }}</div>
            <div class="detail-bar-wrap">
              <div
                class="detail-bar"
                :style="{
                  width: getBarWidth(day.minutes) + '%',
                  background: getBarGradient(idx),
                }"
              ></div>
            </div>
            <div class="detail-value">
              {{ day.minutes >= 60 ? day.hours + 'h' : day.minutes + 'min' }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="!stats" class="empty-state">
      <el-icon :size="56" color="var(--text-secondary)"><DataAnalysis /></el-icon>
      <p>正在加载数据...</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { getDashboardStats } from '../api/dashboard'
import { useThemeStore } from '../store/theme'
import * as echarts from 'echarts'

const themeStore = useThemeStore()

const stats = ref(null)
const barChartRef = ref(null)
const pieChartRef = ref(null)
let barChart = null
let pieChart = null

const statCards = computed(() => {
  if (!stats.value) return []
  const s = stats.value
  return [
    {
      key: 'focus',
      label: '本周专注时长',
      value: s.weekFocusMinutes >= 60 ? s.weekFocusHours : s.weekFocusMinutes,
      unit: s.weekFocusMinutes >= 60 ? '小时' : '分钟',
      sub: `共 ${s.weekFocusMinutes} 分钟`,
      icon: 'Timer',
      iconBg: 'rgba(64, 158, 255, 0.15)',
      iconColor: '#409EFF',
      glowColor: 'radial-gradient(circle, rgba(64,158,255,0.08) 0%, transparent 70%)',
    },
    {
      key: 'notes',
      label: '累计笔记数',
      value: s.totalNotes,
      unit: '篇',
      sub: `本周新增 ${s.weekNewNotes} 篇`,
      icon: 'Document',
      iconBg: 'rgba(103, 194, 58, 0.15)',
      iconColor: '#67C23A',
      glowColor: 'radial-gradient(circle, rgba(103,194,58,0.08) 0%, transparent 70%)',
    },
    {
      key: 'courses',
      label: '课程总数',
      value: s.totalCourses,
      unit: '门',
      sub: `本周 ${s.weekCourses} 门`,
      icon: 'Grid',
      iconBg: 'rgba(167, 139, 250, 0.15)',
      iconColor: '#a78bfa',
      glowColor: 'radial-gradient(circle, rgba(167,139,250,0.08) 0%, transparent 70%)',
    },
    {
      key: 'rate',
      label: '课程活跃率',
      value: s.courseRate,
      unit: '%',
      sub: s.totalCourses > 0 ? `${s.weekCourses} / ${s.totalCourses} 门` : '暂无课程',
      icon: 'TrendCharts',
      iconBg: 'rgba(230, 162, 60, 0.15)',
      iconColor: '#E6A23C',
      glowColor: 'radial-gradient(circle, rgba(230,162,60,0.08) 0%, transparent 70%)',
    },
  ]
})

const getBarWidth = (minutes) => {
  if (!stats.value || !stats.value.dailyFocus) return 0
  const max = Math.max(...stats.value.dailyFocus.map(d => d.minutes), 1)
  return Math.round((minutes / max) * 100)
}

const getBarGradient = (idx) => {
  const colors = [
    'linear-gradient(90deg, #409EFF, #66b1ff)',
    'linear-gradient(90deg, #67C23A, #85ce61)',
    'linear-gradient(90deg, #a78bfa, #c4b5fd)',
    'linear-gradient(90deg, #E6A23C, #ebb563)',
    'linear-gradient(90deg, #f56c6c, #f89898)',
    'linear-gradient(90deg, #00d2db, #4de8ef)',
    'linear-gradient(90deg, #409EFF, #a78bfa)',
  ]
  return colors[idx % colors.length]
}

const fetchStats = async () => {
  try {
    const res = await getDashboardStats()
    stats.value = res.data
    await nextTick()
    renderCharts()
  } catch (e) {}
}

const isDark = computed(() => themeStore.theme === 'dark')

watch(isDark, () => {
  nextTick(() => renderCharts())
})

const renderCharts = () => {
  if (!stats.value) return
  renderBarChart()
  renderPieChart()
}

const renderBarChart = () => {
  if (!barChartRef.value) return
  if (barChart) barChart.dispose()
  barChart = echarts.init(barChartRef.value)

  const dark = isDark.value
  const dailyFocus = stats.value.dailyFocus || []
  const labels = dailyFocus.map(d => d.label)
  const minutes = dailyFocus.map(d => d.minutes)

  barChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: dark ? 'rgba(30, 45, 61, 0.95)' : 'rgba(255, 255, 255, 0.95)',
      borderColor: dark ? '#2c3e50' : '#e5e6eb',
      textStyle: { color: dark ? '#e8edf2' : '#1d2129', fontSize: 13 },
      formatter: (params) => {
        const p = params[0]
        const h = Math.round(p.value / 60 * 10) / 10
        return `${p.name}<br/>专注 <b>${p.value}</b> 分钟（${h}h）`
      },
    },
    grid: { top: 20, right: 20, bottom: 30, left: 45 },
    xAxis: {
      type: 'category',
      data: labels,
      axisLine: { lineStyle: { color: dark ? '#2c3e50' : '#e5e6eb' } },
      axisLabel: { color: dark ? '#8899aa' : '#86909c', fontSize: 12 },
      axisTick: { show: false },
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: dark ? '#8899aa' : '#86909c', fontSize: 12, formatter: '{value}min' },
      splitLine: { lineStyle: { color: dark ? 'rgba(44,62,80,0.5)' : 'rgba(220,225,230,0.5)', type: 'dashed' } },
    },
    series: [
      {
        type: 'bar',
        data: minutes,
        barWidth: '40%',
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#409EFF' },
            { offset: 1, color: dark ? 'rgba(64,158,255,0.3)' : 'rgba(64,158,255,0.15)' },
          ]),
        },
        emphasis: {
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#66b1ff' },
              { offset: 1, color: dark ? 'rgba(102,177,255,0.5)' : 'rgba(102,177,255,0.25)' },
            ]),
          },
        },
        animationDuration: 1200,
        animationEasing: 'cubicOut',
      },
    ],
  })
}

const renderPieChart = () => {
  if (!pieChartRef.value) return
  if (pieChart) pieChart.dispose()
  pieChart = echarts.init(pieChartRef.value)

  const dark = isDark.value
  const rate = stats.value.courseRate || 0
  const remaining = 100 - rate

  pieChart.setOption({
    tooltip: {
      trigger: 'item',
      backgroundColor: dark ? 'rgba(30, 45, 61, 0.95)' : 'rgba(255, 255, 255, 0.95)',
      borderColor: dark ? '#2c3e50' : '#e5e6eb',
      textStyle: { color: dark ? '#e8edf2' : '#1d2129', fontSize: 13 },
      formatter: (p) => `${p.name}: ${p.value}%`,
    },
    series: [
      {
        type: 'pie',
        radius: ['65%', '85%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        label: { show: false },
        labelLine: { show: false },
        data: [
          {
            value: rate,
            name: '活跃课程',
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 1, 1, [
                { offset: 0, color: '#409EFF' },
                { offset: 1, color: '#a78bfa' },
              ]),
            },
          },
          {
            value: remaining,
            name: '非活跃',
            itemStyle: { color: dark ? 'rgba(44, 62, 80, 0.6)' : 'rgba(220, 225, 230, 0.6)' },
          },
        ],
        emphasis: {
          scale: true,
          scaleSize: 6,
        },
        animationDuration: 1500,
        animationEasing: 'cubicOut',
      },
    ],
  })
}

const handleResize = () => {
  barChart && barChart.resize()
  pieChart && pieChart.resize()
}

onMounted(() => {
  fetchStats()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  barChart && barChart.dispose()
  pieChart && pieChart.dispose()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
}

.page-header .page-title {
  margin-bottom: 0;
}

.update-hint {
  font-size: 13px;
  color: var(--text-secondary);
  background: var(--update-hint-bg);
  padding: 6px 14px;
  border-radius: 20px;
  border: 1px solid var(--update-hint-border);
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
  overflow: hidden;
}

.stat-glow {
  position: absolute;
  top: -30px;
  right: -30px;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  pointer-events: none;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-value {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.stat-number {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1;
}

.stat-unit {
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 400;
}

.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
  margin-top: 6px;
}

.stat-sub {
  font-size: 12px;
  color: var(--accent);
  margin-top: 4px;
  opacity: 0.8;
}

.charts-row {
  display: grid;
  grid-template-columns: 1.6fr 1fr;
  gap: 16px;
  margin-bottom: 24px;
}

.chart-card {
  padding: 0;
  overflow: hidden;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px 0;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.chart-subtitle {
  font-size: 12px;
  color: var(--text-secondary);
}

.chart-body {
  padding: 12px 16px 16px;
}

.chart-container {
  width: 100%;
  height: 280px;
}

.pie-body {
  position: relative;
}

.pie-center-info {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  pointer-events: none;
  margin-top: -6px;
}

.pie-percent {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1;
}

.pie-percent-unit {
  font-size: 16px;
  font-weight: 400;
  color: var(--text-secondary);
  margin-left: 2px;
}

.pie-desc {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 6px;
}

.detail-section {
  margin-bottom: 24px;
}

.detail-card {
  padding: 0;
}

.detail-grid {
  padding: 16px 24px 24px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.detail-item {
  display: grid;
  grid-template-columns: 50px 1fr 70px;
  align-items: center;
  gap: 16px;
  padding: 8px 12px;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.detail-item:hover {
  background: var(--hover-bg);
}

.detail-today {
  background: var(--today-bg);
  border: 1px solid var(--today-border);
}

.detail-today .detail-date {
  color: var(--accent);
  font-weight: 600;
}

.detail-date {
  font-size: 13px;
  color: var(--text-secondary);
  text-align: center;
}

.detail-bar-wrap {
  height: 10px;
  background: var(--detail-bar-bg);
  border-radius: 5px;
  overflow: hidden;
}

.detail-bar {
  height: 100%;
  border-radius: 5px;
  transition: width 1s cubic-bezier(0.4, 0, 0.2, 1);
  min-width: 2px;
}

.detail-value {
  font-size: 13px;
  color: var(--text-primary);
  font-weight: 500;
  text-align: right;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
  color: var(--text-secondary);
  gap: 16px;
}

.empty-state p {
  font-size: 15px;
}

@media (max-width: 1200px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
  .charts-row {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }
}
</style>
