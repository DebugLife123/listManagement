<template>
  <div class="page-container">
    <h2 class="page-title">番茄钟专注</h2>

    <div class="pomodoro-grid">
      <div class="card timer-card">
        <div class="timer-wrapper">
          <div class="timer-ring" @click="openPicker" :class="{ clickable: !isRunning && !isPaused }">
            <svg viewBox="0 0 200 200" class="ring-svg">
              <defs>
                <linearGradient id="ringGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" style="stop-color:#409EFF" />
                  <stop offset="100%" style="stop-color:#a78bfa" />
                </linearGradient>
              </defs>
              <circle cx="100" cy="100" r="90" class="ring-bg" />
              <circle cx="100" cy="100" r="90" class="ring-progress" :style="progressStyle" />
            </svg>
            <div class="timer-display">
              <div class="timer-time">{{ displayTime }}</div>
              <div class="timer-label">{{ timerLabel }}</div>
              <div v-if="!isRunning && !isPaused" class="timer-hint">
                <el-icon><EditPen /></el-icon> 点击设置时间
              </div>
            </div>
          </div>
        </div>

        <div class="selected-duration">
          <span class="duration-value">{{ selectedMinutes }}</span>
          <span class="duration-unit">分钟</span>
        </div>

        <div class="timer-controls">
          <el-button
            v-if="!isRunning && !isPaused"
            type="primary"
            size="large"
            round
            @click="startTimer"
            class="control-btn btn-glow"
          >
            <el-icon><VideoPlay /></el-icon> 开始专注
          </el-button>
          <template v-else>
            <el-button
              type="warning"
              size="large"
              round
              @click="pauseTimer"
              class="control-btn"
            >
              <el-icon><VideoPause /></el-icon> {{ isPaused ? '继续' : '暂停' }}
            </el-button>
            <el-button
              type="danger"
              size="large"
              round
              @click="stopTimer"
              class="control-btn"
            >
              <el-icon><CircleClose /></el-icon> 结束
            </el-button>
          </template>
        </div>

        <div class="task-input">
          <el-input
            v-model="taskName"
            placeholder="正在专注的任务..."
            size="large"
            clearable
            :disabled="isRunning && !isPaused"
          >
            <template #prefix>
              <el-icon><EditPen /></el-icon>
            </template>
          </el-input>
        </div>
      </div>

      <div class="right-panel">
        <div class="stats-grid">
          <div class="stat-card card">
            <div class="stat-icon-wrap" style="background: rgba(64, 158, 255, 0.15)">
              <el-icon :size="22" color="#409EFF"><Timer /></el-icon>
            </div>
            <div>
              <div class="stat-value">{{ stats.todayCount || 0 }}</div>
              <div class="stat-label">今日番茄</div>
            </div>
          </div>
          <div class="stat-card card">
            <div class="stat-icon-wrap" style="background: rgba(103, 194, 58, 0.15)">
              <el-icon :size="22" color="#67C23A"><Clock /></el-icon>
            </div>
            <div>
              <div class="stat-value">{{ stats.todayMinutes || 0 }}</div>
              <div class="stat-label">今日分钟</div>
            </div>
          </div>
          <div class="stat-card card">
            <div class="stat-icon-wrap" style="background: rgba(167, 139, 250, 0.15)">
              <el-icon :size="22" color="#a78bfa"><Calendar /></el-icon>
            </div>
            <div>
              <div class="stat-value">{{ stats.weekCount || 0 }}</div>
              <div class="stat-label">本周番茄</div>
            </div>
          </div>
          <div class="stat-card card">
            <div class="stat-icon-wrap" style="background: rgba(230, 162, 60, 0.15)">
              <el-icon :size="22" color="#E6A23C"><Trophy /></el-icon>
            </div>
            <div>
              <div class="stat-value">{{ stats.totalCount || 0 }}</div>
              <div class="stat-label">累计番茄</div>
            </div>
          </div>
        </div>

        <div class="card records-card">
          <h3 class="section-title">今日记录</h3>
          <div class="record-list">
            <div v-for="record in records" :key="record.id" class="record-item">
              <div class="record-dot" :class="{ completed: record.completed === 1 }"></div>
              <div class="record-info">
                <div class="record-name">{{ record.taskName || '专注时间' }}</div>
                <div class="record-meta">
                  {{ formatTime(record.startTime) }} · {{ record.duration }}分钟
                </div>
              </div>
              <el-tag :type="record.completed === 1 ? 'success' : 'info'" size="small" effect="dark">
                {{ record.completed === 1 ? '完成' : '中断' }}
              </el-tag>
            </div>
            <div v-if="records.length === 0" class="empty-records">
              还没有记录，开始你的第一个番茄吧
            </div>
          </div>
        </div>
      </div>
    </div>

    <Transition name="picker-fade">
      <div v-if="pickerVisible" class="picker-overlay" @click.self="closePicker">
        <div class="picker-panel">
          <div class="picker-header">
            <span>选择专注时长</span>
            <el-button text @click="closePicker">
              <el-icon :size="20"><Close /></el-icon>
            </el-button>
          </div>
          <div class="picker-body">
            <div class="picker-mask-top"></div>
            <div class="picker-mask-bottom"></div>
            <div class="picker-highlight"></div>
            <div
              ref="pickerTrack"
              class="picker-track"
              @touchstart.prevent="onTouchStart"
              @touchmove.prevent="onTouchMove"
              @touchend="onTouchEnd"
              @mousedown.prevent="onMouseDown"
            >
              <div
                v-for="min in minuteOptions"
                :key="min"
                class="picker-item"
                :class="{ active: min === selectedMinutes }"
                :style="{ transform: getItemTransform(min), opacity: getItemOpacity(min) }"
              >
                <span class="picker-num">{{ min }}</span>
                <span class="picker-unit">分钟</span>
              </div>
            </div>
          </div>
          <div class="picker-footer">
            <el-button round @click="closePicker">取消</el-button>
            <el-button type="primary" round @click="confirmPicker" class="btn-glow">确定</el-button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addPomodoroRecord, getPomodoroList, getPomodoroStatistics } from '../api/pomodoro'
import { usePomodoroStore } from '../store/pomodoro'
import dayjs from 'dayjs'

const pomodoroStore = usePomodoroStore()

const minuteOptions = [25, 30, 35, 40, 45, 50, 55, 60]
const ITEM_HEIGHT = 56
const VISIBLE_COUNT = 5

const stats = ref({})
const records = ref([])
const pickerVisible = ref(false)
const pickerTrack = ref(null)
const tempMinutes = ref(25)

let timer = null
let startY = 0
let startOffset = 0
let currentOffset = 0
let velocity = 0
let lastY = 0
let lastTime = 0
let animFrameId = null

const selectedMinutes = computed(() => pomodoroStore.selectedMinutes)
const remainingSeconds = computed(() => pomodoroStore.remainingSeconds)
const isRunning = computed(() => pomodoroStore.isRunning)
const isPaused = computed(() => pomodoroStore.isPaused)
const taskName = computed({
  get: () => pomodoroStore.taskName,
  set: (val) => { pomodoroStore.taskName = val },
})
const totalSeconds = computed(() => pomodoroStore.totalSeconds)
const displayTime = computed(() => pomodoroStore.displayTime)
const timerLabel = computed(() => pomodoroStore.timerLabel)
const progress = computed(() => pomodoroStore.progress)

const progressStyle = computed(() => {
  const circumference = 2 * Math.PI * 90
  const offset = circumference * (1 - progress.value)
  return {
    strokeDasharray: `${circumference} ${circumference}`,
    strokeDashoffset: offset,
  }
})

const getBaseOffset = () => {
  const idx = minuteOptions.indexOf(tempMinutes.value)
  return -idx * ITEM_HEIGHT
}

const getItemTransform = (min) => {
  const idx = minuteOptions.indexOf(min)
  const base = getBaseOffset()
  const y = idx * ITEM_HEIGHT + base + (ITEM_HEIGHT * 2)
  return `translateY(${y}px)`
}

const getItemOpacity = (min) => {
  const idx = minuteOptions.indexOf(min)
  const centerIdx = minuteOptions.indexOf(tempMinutes.value)
  const dist = Math.abs(idx - centerIdx)
  if (dist === 0) return 1
  if (dist === 1) return 0.5
  if (dist === 2) return 0.2
  return 0
}

const openPicker = () => {
  if (isRunning.value || isPaused.value) return
  tempMinutes.value = selectedMinutes.value
  currentOffset = 0
  pickerVisible.value = true
}

const closePicker = () => {
  pickerVisible.value = false
  if (animFrameId) {
    cancelAnimationFrame(animFrameId)
    animFrameId = null
  }
}

const confirmPicker = () => {
  pomodoroStore.setSelectedMinutes(tempMinutes.value)
  closePicker()
}

const clampIndex = (offset) => {
  const minIdx = 0
  const maxIdx = minuteOptions.length - 1
  let idx = Math.round(-offset / ITEM_HEIGHT)
  idx = Math.max(minIdx, Math.min(maxIdx, idx))
  return idx
}

const snapToNearest = (offset) => {
  const idx = clampIndex(offset)
  tempMinutes.value = minuteOptions[idx]
  return -idx * ITEM_HEIGHT
}

const applyOffset = (offset) => {
  currentOffset = offset
  const idx = clampIndex(offset)
  tempMinutes.value = minuteOptions[idx]
  if (pickerTrack.value) {
    const items = pickerTrack.value.querySelectorAll('.picker-item')
    items.forEach((el, i) => {
      const min = minuteOptions[i]
      const y = i * ITEM_HEIGHT + offset + (ITEM_HEIGHT * 2)
      const centerIdx = idx
      const dist = Math.abs(i - centerIdx)
      let opacity = 1
      let scale = 1
      if (dist === 0) { opacity = 1; scale = 1.15 }
      else if (dist === 1) { opacity = 0.5; scale = 0.95 }
      else if (dist === 2) { opacity = 0.2; scale = 0.85 }
      else { opacity = 0; scale = 0.8 }
      el.style.transform = `translateY(${y}px) scale(${scale})`
      el.style.opacity = opacity
    })
  }
}

const animateTo = (targetOffset) => {
  const start = currentOffset
  const diff = targetOffset - start
  const duration = 300
  const startTime = performance.now()

  const animate = (now) => {
    const elapsed = now - startTime
    const t = Math.min(elapsed / duration, 1)
    const ease = 1 - Math.pow(1 - t, 3)
    applyOffset(start + diff * ease)
    if (t < 1) {
      animFrameId = requestAnimationFrame(animate)
    } else {
      animFrameId = null
    }
  }
  if (animFrameId) cancelAnimationFrame(animFrameId)
  animFrameId = requestAnimationFrame(animate)
}

const onTouchStart = (e) => {
  if (animFrameId) { cancelAnimationFrame(animFrameId); animFrameId = null }
  const touch = e.touches[0]
  startY = touch.clientY
  lastY = touch.clientY
  lastTime = Date.now()
  velocity = 0
  startOffset = currentOffset
}

const onTouchMove = (e) => {
  const touch = e.touches[0]
  const deltaY = touch.clientY - startY
  const now = Date.now()
  const dt = now - lastTime
  if (dt > 0) {
    velocity = (touch.clientY - lastY) / dt
  }
  lastY = touch.clientY
  lastTime = now
  applyOffset(startOffset + deltaY)
}

const onTouchEnd = () => {
  const inertia = velocity * 150
  const target = snapToNearest(currentOffset + inertia)
  animateTo(target)
}

const onMouseDown = (e) => {
  if (animFrameId) { cancelAnimationFrame(animFrameId); animFrameId = null }
  startY = e.clientY
  lastY = e.clientY
  lastTime = Date.now()
  velocity = 0
  startOffset = currentOffset

  const onMouseMove = (ev) => {
    const deltaY = ev.clientY - startY
    const now = Date.now()
    const dt = now - lastTime
    if (dt > 0) {
      velocity = (ev.clientY - lastY) / dt
    }
    lastY = ev.clientY
    lastTime = now
    applyOffset(startOffset + deltaY)
  }

  const onMouseUp = () => {
    document.removeEventListener('mousemove', onMouseMove)
    document.removeEventListener('mouseup', onMouseUp)
    const inertia = velocity * 150
    const target = snapToNearest(currentOffset + inertia)
    animateTo(target)
  }

  document.addEventListener('mousemove', onMouseMove)
  document.addEventListener('mouseup', onMouseUp)
}

const startTimer = () => {
  pomodoroStore.startTimer()
  startInterval()
}

const pauseTimer = () => {
  if (isPaused.value) {
    pomodoroStore.pauseTimer()
    startInterval()
  } else {
    pomodoroStore.pauseTimer()
    clearInterval(timer)
    timer = null
  }
}

const stopTimer = async () => {
  try {
    await ElMessageBox.confirm('确定要结束本次专注吗？', '提示', { type: 'warning' })
    clearInterval(timer)
    timer = null
    const duration = pomodoroStore.stopTimer()
    if (duration > 0) {
      await saveRecord(duration, 0)
    }
  } catch {}
}

const completeTimer = async () => {
  clearInterval(timer)
  timer = null
  const minutes = selectedMinutes.value
  pomodoroStore.completeTimer()
  ElMessage.success('🎉 专注完成！太棒了！')
  await saveRecord(minutes, 1)
}

const startInterval = () => {
  if (timer) clearInterval(timer)
  timer = setInterval(() => {
    const completed = pomodoroStore.tick()
    if (completed) {
      clearInterval(timer)
      timer = null
      completeTimer()
    }
  }, 1000)
}

const saveRecord = async (duration, completed) => {
  try {
    await addPomodoroRecord({
      startTime: dayjs().subtract(duration, 'minute').format('YYYY-MM-DD HH:mm:ss'),
      endTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
      duration,
      taskName: taskName.value || null,
      completed,
    })
    fetchRecords()
    fetchStats()
  } catch (e) {}
}

const fetchStats = async () => {
  try {
    const res = await getPomodoroStatistics()
    stats.value = res.data
  } catch (e) {}
}

const fetchRecords = async () => {
  try {
    const res = await getPomodoroList(dayjs().format('YYYY-MM-DD'))
    records.value = res.data
  } catch (e) {}
}

const formatTime = (time) => {
  return dayjs(time).format('HH:mm')
}

onMounted(() => {
  fetchStats()
  fetchRecords()
  if (isRunning.value && !isPaused.value) {
    pomodoroStore.syncRemainingTime()
    if (remainingSeconds.value <= 0) {
      completeTimer()
    } else {
      startInterval()
    }
  }
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  if (animFrameId) cancelAnimationFrame(animFrameId)
})
</script>

<style scoped>
.pomodoro-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  max-width: 1200px;
}

.timer-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 32px;
}

.timer-wrapper {
  position: relative;
  margin-bottom: 12px;
}

.timer-ring {
  position: relative;
  width: 260px;
  height: 260px;
  user-select: none;
}

.timer-ring.clickable {
  cursor: pointer;
}

.timer-ring.clickable:hover .timer-time {
  color: var(--accent);
}

.timer-ring.clickable:hover .ring-svg {
  filter: drop-shadow(0 0 12px rgba(64, 158, 255, 0.3));
}

.ring-svg {
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
  transition: filter 0.3s;
}

.ring-bg {
  fill: none;
  stroke: var(--border-color);
  stroke-width: 6;
}

.ring-progress {
  fill: none;
  stroke: url(#ringGrad);
  stroke-width: 6;
  stroke-linecap: round;
  transition: stroke-dashoffset 1s linear;
  filter: drop-shadow(0 0 8px rgba(64, 158, 255, 0.4));
}

.timer-display {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
}

.timer-time {
  font-size: 52px;
  font-weight: 700;
  color: var(--text-primary);
  font-variant-numeric: tabular-nums;
  letter-spacing: 2px;
  transition: color 0.3s;
}

.timer-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-top: 4px;
}

.timer-hint {
  font-size: 12px;
  color: var(--accent);
  margin-top: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  opacity: 0.8;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 0.8; }
  50% { opacity: 0.4; }
}

.selected-duration {
  display: flex;
  align-items: baseline;
  gap: 4px;
  margin-bottom: 24px;
  padding: 6px 16px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 20px;
}

.duration-value {
  font-size: 22px;
  font-weight: 700;
  color: var(--accent);
}

.duration-unit {
  font-size: 13px;
  color: var(--text-secondary);
}

.timer-controls {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.control-btn {
  min-width: 120px;
  height: 44px;
  font-size: 15px;
}

.task-input {
  width: 100%;
  max-width: 320px;
}

.right-panel {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
}

.stat-icon-wrap {
  width: 42px;
  height: 42px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-label {
  font-size: 12px;
  color: var(--text-secondary);
}

.records-card {
  flex: 1;
  max-height: 360px;
  overflow-y: auto;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.record-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 10px;
  background: var(--bg-primary);
  transition: var(--transition);
}

.record-item:hover {
  background: var(--bg-hover);
}

.record-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--text-secondary);
  flex-shrink: 0;
}

.record-dot.completed {
  background: var(--success);
  box-shadow: 0 0 8px rgba(103, 194, 58, 0.4);
}

.record-info {
  flex: 1;
  min-width: 0;
}

.record-name {
  font-size: 14px;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.record-meta {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 2px;
}

.empty-records {
  text-align: center;
  color: var(--text-secondary);
  font-size: 14px;
  padding: 30px 0;
}

.picker-overlay {
  position: fixed;
  inset: 0;
  background: var(--picker-overlay);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 1000;
}

.picker-panel {
  width: 100%;
  max-width: 440px;
  background: var(--bg-card);
  border-radius: 24px 24px 0 0;
  border: 1px solid var(--border-color);
  border-bottom: none;
  padding: 0 24px 32px;
  animation: slideUp 0.35s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes slideUp {
  from { transform: translateY(100%); }
  to { transform: translateY(0); }
}

.picker-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0 16px;
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
}

.picker-body {
  position: relative;
  height: 280px;
  overflow: hidden;
  margin: 8px 0 20px;
}

.picker-mask-top {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 112px;
  background: linear-gradient(to bottom, var(--bg-card), transparent);
  z-index: 2;
  pointer-events: none;
}

.picker-mask-bottom {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 112px;
  background: linear-gradient(to top, var(--bg-card), transparent);
  z-index: 2;
  pointer-events: none;
}

.picker-highlight {
  position: absolute;
  top: 50%;
  left: 12px;
  right: 12px;
  height: 56px;
  transform: translateY(-50%);
  border-radius: 12px;
  background: var(--picker-highlight-bg);
  border: 1px solid var(--picker-highlight-border);
  z-index: 1;
  pointer-events: none;
}

.picker-track {
  position: relative;
  height: 100%;
  z-index: 3;
  touch-action: none;
  cursor: grab;
}

.picker-track:active {
  cursor: grabbing;
}

.picker-item {
  position: absolute;
  left: 0;
  right: 0;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  transition: transform 0.05s linear, opacity 0.05s linear;
  will-change: transform, opacity;
}

.picker-item.active {
  color: var(--accent);
}

.picker-num {
  font-size: 28px;
  font-weight: 700;
  color: inherit;
}

.picker-unit {
  font-size: 14px;
  color: var(--text-secondary);
}

.picker-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.picker-footer .el-button {
  min-width: 80px;
}

.picker-fade-enter-active {
  transition: opacity 0.3s ease;
}

.picker-fade-leave-active {
  transition: opacity 0.25s ease;
}

.picker-fade-enter-from,
.picker-fade-leave-to {
  opacity: 0;
}

:deep(.el-input__wrapper) {
  background: var(--bg-primary);
  border: 1px solid var(--border-color);
  border-radius: 10px;
  box-shadow: none;
}

:deep(.el-input__wrapper:hover),
:deep(.el-input__wrapper.is-focus) {
  border-color: var(--accent);
}

:deep(.el-input__inner) {
  color: var(--text-primary);
}

@media (max-width: 900px) {
  .pomodoro-grid {
    grid-template-columns: 1fr;
  }
}
</style>
