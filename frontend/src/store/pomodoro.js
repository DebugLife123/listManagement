import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const usePomodoroStore = defineStore('pomodoro', () => {
  const selectedMinutes = ref(25)
  const remainingSeconds = ref(25 * 60)
  const isRunning = ref(false)
  const isPaused = ref(false)
  const taskName = ref('')
  const elapsedSeconds = ref(0)
  const lastActiveTimestamp = ref(null)

  const totalSeconds = computed(() => selectedMinutes.value * 60)

  const progress = computed(() => {
    return (totalSeconds.value - remainingSeconds.value) / totalSeconds.value
  })

  const displayTime = computed(() => {
    const m = Math.floor(remainingSeconds.value / 60)
    const s = remainingSeconds.value % 60
    return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
  })

  const timerLabel = computed(() => {
    if (!isRunning.value && !isPaused.value) return '准备开始'
    if (isPaused.value) return '已暂停'
    return '专注中...'
  })

  function syncRemainingTime() {
    if (isRunning.value && !isPaused.value && lastActiveTimestamp.value) {
      const now = Date.now()
      const diff = Math.floor((now - lastActiveTimestamp.value) / 1000)
      const newRemaining = remainingSeconds.value - diff
      const newElapsed = elapsedSeconds.value + diff
      if (newRemaining <= 0) {
        remainingSeconds.value = 0
        elapsedSeconds.value = elapsedSeconds.value + remainingSeconds.value
      } else {
        remainingSeconds.value = newRemaining
        elapsedSeconds.value = newElapsed
      }
      lastActiveTimestamp.value = now
    }
  }

  function startTimer() {
    isRunning.value = true
    isPaused.value = false
    elapsedSeconds.value = 0
    remainingSeconds.value = selectedMinutes.value * 60
    lastActiveTimestamp.value = Date.now()
  }

  function pauseTimer() {
    if (isPaused.value) {
      isPaused.value = false
      lastActiveTimestamp.value = Date.now()
    } else {
      syncRemainingTime()
      isPaused.value = true
      lastActiveTimestamp.value = null
    }
  }

  function stopTimer() {
    syncRemainingTime()
    const duration = Math.floor(elapsedSeconds.value / 60)
    isRunning.value = false
    isPaused.value = false
    remainingSeconds.value = selectedMinutes.value * 60
    elapsedSeconds.value = 0
    lastActiveTimestamp.value = null
    return duration
  }

  function completeTimer() {
    isRunning.value = false
    isPaused.value = false
    remainingSeconds.value = selectedMinutes.value * 60
    elapsedSeconds.value = 0
    lastActiveTimestamp.value = null
  }

  function tick() {
    if (isRunning.value && !isPaused.value) {
      if (remainingSeconds.value > 0) {
        remainingSeconds.value--
        elapsedSeconds.value++
        lastActiveTimestamp.value = Date.now()
      }
      return remainingSeconds.value <= 0
    }
    return false
  }

  function setSelectedMinutes(min) {
    selectedMinutes.value = min
    if (!isRunning.value && !isPaused.value) {
      remainingSeconds.value = min * 60
    }
  }

  return {
    selectedMinutes,
    remainingSeconds,
    isRunning,
    isPaused,
    taskName,
    elapsedSeconds,
    lastActiveTimestamp,
    totalSeconds,
    progress,
    displayTime,
    timerLabel,
    syncRemainingTime,
    startTimer,
    pauseTimer,
    stopTimer,
    completeTimer,
    tick,
    setSelectedMinutes,
  }
})
