<template>
  <div class="music-player" :class="{ expanded: isExpanded, collapsed: !isExpanded }">
    <audio
      ref="audioRef"
      :src="musicStore.currentSong?.url || ''"
      @timeupdate="onTimeUpdate"
      @loadedmetadata="onLoadedMetadata"
      @ended="onEnded"
      @error="onError"
    />

    <div class="player-bar" @click.self="toggleExpand">
      <div class="bar-left" @click="toggleExpand">
        <div class="song-info" v-if="musicStore.currentSong">
          <div class="song-name">{{ musicStore.currentSong.originalName }}</div>
          <div class="song-progress-mini">
            <div class="mini-bar" :style="{ width: progressPercent + '%' }"></div>
          </div>
        </div>
        <div class="no-song" v-else>未在播放</div>
      </div>

      <div class="bar-controls">
        <button class="ctrl-btn" @click.stop="musicStore.prevSong()" title="上一首">
          <el-icon :size="14"><DArrowLeft /></el-icon>
        </button>
        <button class="ctrl-btn play-btn" @click.stop="togglePlay" :title="musicStore.isPlaying ? '暂停' : '播放'">
          <el-icon :size="16">
            <VideoPause v-if="musicStore.isPlaying" />
            <VideoPlay v-else />
          </el-icon>
        </button>
        <button class="ctrl-btn" @click.stop="musicStore.nextSong()" title="下一首">
          <el-icon :size="14"><DArrowRight /></el-icon>
        </button>
      </div>

      <div class="bar-right">
        <button class="ctrl-btn mode-btn" @click.stop="musicStore.togglePlayMode()" :title="modeLabel">
          <el-icon :size="14">
            <Sort v-if="musicStore.playMode === 'sequence'" />
            <Refresh v-else-if="musicStore.playMode === 'loop'" />
            <Switch v-else />
          </el-icon>
        </button>
        <el-popover
          placement="top"
          :width="36"
          trigger="click"
          :show-after="0"
          :hide-after="0"
        >
          <template #reference>
            <button class="ctrl-btn" @click.stop title="音量">
              <el-icon :size="14">
                <Microphone v-if="musicStore.volume > 0" />
                <Mute v-else />
              </el-icon>
            </button>
          </template>
          <div class="volume-slider-vertical">
            <el-slider
              vertical
              height="100px"
              v-model="volumeVal"
              :show-tooltip="false"
              @input="onVolumeChange"
            />
          </div>
        </el-popover>
        <button class="ctrl-btn" @click.stop="toggleExpand" :title="isExpanded ? '收起' : '展开'">
          <el-icon :size="14">
            <ArrowUp v-if="!isExpanded" />
            <ArrowDown v-else />
          </el-icon>
        </button>
      </div>
    </div>

    <Transition name="panel-slide">
      <div v-if="isExpanded" class="player-panel">
        <div class="progress-section">
          <span class="time-label">{{ formatTime(musicStore.currentTime) }}</span>
          <div class="progress-bar-wrap" ref="progressBarRef" @click="onProgressClick" @mousedown="onProgressMouseDown">
            <div class="progress-bar-bg">
              <div class="progress-bar-fill" :style="{ width: progressPercent + '%' }"></div>
              <div class="progress-bar-thumb" :style="{ left: progressPercent + '%' }"></div>
            </div>
          </div>
          <span class="time-label">{{ formatTime(musicStore.duration) }}</span>
        </div>

        <div class="panel-body">
          <div class="music-list-section">
            <div class="list-header">
              <span class="list-title">播放列表</span>
              <span class="list-count">{{ musicStore.playlist.length }} 首</span>
            </div>
            <div class="music-list">
              <div
                v-for="(song, idx) in musicStore.playlist"
                :key="song.id"
                class="music-item"
                :class="{ active: idx === musicStore.currentIndex }"
                @click="musicStore.playByIndex(idx)"
              >
                <div class="music-item-index">
                  <span v-if="idx === musicStore.currentIndex && musicStore.isPlaying" class="playing-icon">
                    <span class="bar-anim"></span>
                    <span class="bar-anim"></span>
                    <span class="bar-anim"></span>
                  </span>
                  <span v-else>{{ idx + 1 }}</span>
                </div>
                <div class="music-item-name">{{ song.originalName }}</div>
                <button class="music-item-del" @click.stop="handleDelete(song)">
                  <el-icon :size="12"><Close /></el-icon>
                </button>
              </div>
              <div v-if="musicStore.playlist.length === 0" class="list-empty">
                暂无音乐，点击上传添加
              </div>
            </div>
          </div>

          <div class="upload-section">
            <el-upload
              :show-file-list="false"
              :before-upload="beforeUpload"
              :http-request="handleUpload"
              accept=".mp3,.wav"
            >
              <el-button type="primary" round size="small" class="upload-btn">
                <el-icon><Upload /></el-icon> 上传音乐
              </el-button>
            </el-upload>
            <div class="upload-hint">支持 MP3 / WAV，最大 30MB</div>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useMusicStore } from '../store/music'
import { getMusicList, uploadMusic, deleteMusic } from '../api/music'

const musicStore = useMusicStore()

const audioRef = ref(null)
const isExpanded = ref(false)
const volumeVal = ref(70)
const progressBarRef = ref(null)
let isDraggingProgress = false

const progressPercent = computed(() => {
  if (musicStore.duration <= 0) return 0
  return (musicStore.currentTime / musicStore.duration) * 100
})

const modeLabel = computed(() => {
  const map = { sequence: '顺序播放', loop: '单曲循环', random: '随机播放' }
  return map[musicStore.playMode] || '顺序播放'
})

watch(() => musicStore.isPlaying, (val) => {
  nextTick(() => {
    if (!audioRef.value) return
    if (val) {
      audioRef.value.play().catch(() => {})
    } else {
      audioRef.value.pause()
    }
  })
})

watch(() => musicStore.currentSong, (newSong, oldSong) => {
  if (newSong && newSong?.id !== oldSong?.id) {
    nextTick(() => {
      if (!audioRef.value) return
      audioRef.value.load()
      if (musicStore.isPlaying) {
        audioRef.value.play().catch(() => {})
      }
    })
  }
})

watch(() => musicStore.volume, (val) => {
  if (audioRef.value) {
    audioRef.value.volume = val
  }
  volumeVal.value = Math.round(val * 100)
}, { immediate: true })

const toggleExpand = () => {
  isExpanded.value = !isExpanded.value
}

const togglePlay = () => {
  if (!musicStore.currentSong && musicStore.playlist.length > 0) {
    musicStore.playByIndex(0)
  } else {
    musicStore.togglePlay()
  }
}

const onTimeUpdate = () => {
  if (!isDraggingProgress && audioRef.value) {
    musicStore.setCurrentTime(audioRef.value.currentTime)
  }
}

const onLoadedMetadata = () => {
  if (audioRef.value) {
    musicStore.setDuration(audioRef.value.duration)
  }
}

const onEnded = () => {
  musicStore.onSongEnd()
}

const onError = () => {
  if (!musicStore.currentSong) return
  ElMessage.error('播放失败，文件可能已损坏')
  musicStore.isPlaying = false
}

const onVolumeChange = (val) => {
  musicStore.setVolume(val / 100)
}

const onProgressClick = (e) => {
  seekToPosition(e)
}

const onProgressMouseDown = (e) => {
  isDraggingProgress = true
  seekToPosition(e)
  const onMouseMove = (ev) => {
    seekToPosition(ev)
  }
  const onMouseUp = () => {
    isDraggingProgress = false
    document.removeEventListener('mousemove', onMouseMove)
    document.removeEventListener('mouseup', onMouseUp)
  }
  document.addEventListener('mousemove', onMouseMove)
  document.addEventListener('mouseup', onMouseUp)
}

const seekToPosition = (e) => {
  if (!progressBarRef.value || !audioRef.value || musicStore.duration <= 0) return
  const rect = progressBarRef.value.getBoundingClientRect()
  const x = Math.max(0, Math.min(e.clientX - rect.left, rect.width))
  const percent = x / rect.width
  const newTime = percent * musicStore.duration
  audioRef.value.currentTime = newTime
  musicStore.setCurrentTime(newTime)
}

const beforeUpload = (file) => {
  const ext = file.name.substring(file.name.lastIndexOf('.')).toLowerCase()
  if (ext !== '.mp3' && ext !== '.wav') {
    ElMessage.error('仅支持 MP3 和 WAV 格式')
    return false
  }
  if (file.size > 30 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过30MB')
    return false
  }
  return true
}

const handleUpload = async ({ file }) => {
  const formData = new FormData()
  formData.append('file', file)
  try {
    const res = await uploadMusic(formData)
    ElMessage.success('上传成功')
    const wasPlaying = musicStore.isPlaying
    const currentId = musicStore.currentSong?.id
    await fetchMusicList()
    if (!wasPlaying && currentId == null && musicStore.playlist.length === 1) {
      musicStore.playByIndex(0)
    }
  } catch (e) {
    ElMessage.error('上传失败')
  }
}

const handleDelete = async (song) => {
  try {
    await ElMessageBox.confirm(`确定删除「${song.originalName}」吗？`, '提示', { type: 'warning' })
    await deleteMusic(song.id)
    musicStore.removeSong(song.id)
    ElMessage.success('已删除')
  } catch {}
}

const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '0:00'
  const m = Math.floor(seconds / 60)
  const s = Math.floor(seconds % 60)
  return `${m}:${String(s).padStart(2, '0')}`
}

const fetchMusicList = async () => {
  try {
    const res = await getMusicList()
    musicStore.setPlaylist(res.data || [])
  } catch (e) {}
}

onMounted(async () => {
  await fetchMusicList()
  if (audioRef.value) {
    audioRef.value.volume = musicStore.volume
    if (musicStore.currentSong && musicStore.currentTime > 0) {
      audioRef.value.addEventListener('loadedmetadata', function restoreTime() {
        audioRef.value.currentTime = musicStore.currentTime
        audioRef.value.removeEventListener('loadedmetadata', restoreTime)
      }, { once: true })
    }
  }
})

onUnmounted(() => {
  if (audioRef.value) {
    audioRef.value.pause()
  }
})
</script>

<style scoped>
.music-player {
  position: fixed;
  bottom: 20px;
  left: 260px;
  right: 20px;
  z-index: 200;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.player-bar {
  display: flex;
  align-items: center;
  height: 52px;
  padding: 0 16px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  box-shadow: var(--shadow);
  backdrop-filter: blur(20px);
  gap: 12px;
  transition: all 0.3s;
}

.music-player.expanded .player-bar {
  border-radius: 16px 16px 0 0;
  border-bottom: none;
}

.bar-left {
  flex: 1;
  min-width: 0;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
}

.song-info {
  min-width: 0;
  flex: 1;
}

.song-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.song-progress-mini {
  height: 2px;
  background: var(--border-color);
  border-radius: 1px;
  margin-top: 6px;
  overflow: hidden;
}

.mini-bar {
  height: 100%;
  background: var(--accent);
  border-radius: 1px;
  transition: width 0.3s linear;
}

.no-song {
  font-size: 13px;
  color: var(--text-secondary);
}

.bar-controls {
  display: flex;
  align-items: center;
  gap: 4px;
}

.ctrl-btn {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: none;
  background: transparent;
  color: var(--text-secondary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.25s;
}

.ctrl-btn:hover {
  color: var(--accent);
  background: rgba(64, 158, 255, 0.08);
}

.play-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--accent);
  color: #fff;
}

.play-btn:hover {
  background: var(--accent-hover);
  color: #fff;
  transform: scale(1.08);
}

.bar-right {
  display: flex;
  align-items: center;
  gap: 2px;
}

.mode-btn.active {
  color: var(--accent);
}

.volume-slider-vertical {
  display: flex;
  justify-content: center;
  padding: 8px 0;
}

.player-panel {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-top: none;
  border-radius: 0 0 16px 16px;
  padding: 16px 20px 20px;
  box-shadow: var(--shadow);
}

.panel-slide-enter-active {
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}

.panel-slide-leave-active {
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.panel-slide-enter-from {
  opacity: 0;
  transform: translateY(-10px);
}

.panel-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.progress-section {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.time-label {
  font-size: 11px;
  color: var(--text-secondary);
  font-variant-numeric: tabular-nums;
  min-width: 32px;
  text-align: center;
}

.progress-bar-wrap {
  flex: 1;
  height: 20px;
  display: flex;
  align-items: center;
  cursor: pointer;
  position: relative;
}

.progress-bar-bg {
  width: 100%;
  height: 4px;
  background: var(--border-color);
  border-radius: 2px;
  position: relative;
  transition: height 0.2s;
}

.progress-bar-wrap:hover .progress-bar-bg {
  height: 6px;
}

.progress-bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #409EFF, #a78bfa);
  border-radius: 2px;
  position: relative;
  transition: width 0.1s linear;
}

.progress-bar-thumb {
  position: absolute;
  top: 50%;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #fff;
  border: 2px solid var(--accent);
  transform: translate(-50%, -50%);
  opacity: 0;
  transition: opacity 0.2s;
  box-shadow: 0 0 6px rgba(64, 158, 255, 0.4);
}

.progress-bar-wrap:hover .progress-bar-thumb {
  opacity: 1;
}

.panel-body {
  display: flex;
  gap: 20px;
}

.music-list-section {
  flex: 1;
  min-width: 0;
}

.list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.list-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.list-count {
  font-size: 12px;
  color: var(--text-secondary);
}

.music-list {
  max-height: 220px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.music-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.music-item:hover {
  background: var(--bg-hover);
}

.music-item.active {
  background: rgba(64, 158, 255, 0.1);
}

.music-item-index {
  width: 24px;
  font-size: 12px;
  color: var(--text-secondary);
  text-align: center;
  flex-shrink: 0;
}

.music-item.active .music-item-index {
  color: var(--accent);
}

.playing-icon {
  display: flex;
  align-items: flex-end;
  gap: 2px;
  height: 14px;
}

.bar-anim {
  width: 3px;
  background: var(--accent);
  border-radius: 1px;
  animation: barBounce 0.8s ease-in-out infinite;
}

.bar-anim:nth-child(1) {
  height: 6px;
  animation-delay: 0s;
}

.bar-anim:nth-child(2) {
  height: 10px;
  animation-delay: 0.15s;
}

.bar-anim:nth-child(3) {
  height: 4px;
  animation-delay: 0.3s;
}

@keyframes barBounce {
  0%, 100% { transform: scaleY(0.4); }
  50% { transform: scaleY(1); }
}

.music-item-name {
  flex: 1;
  font-size: 13px;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.music-item.active .music-item-name {
  color: var(--accent);
  font-weight: 500;
}

.music-item-del {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  border: none;
  background: transparent;
  color: var(--text-secondary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.2s;
}

.music-item:hover .music-item-del {
  opacity: 1;
}

.music-item-del:hover {
  color: var(--danger);
  background: rgba(245, 108, 108, 0.1);
}

.list-empty {
  text-align: center;
  color: var(--text-secondary);
  font-size: 13px;
  padding: 30px 0;
}

.upload-section {
  width: 160px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 20px 0;
}

.upload-btn {
  width: 120px;
}

.upload-hint {
  font-size: 11px;
  color: var(--text-secondary);
  text-align: center;
}

.music-player :deep(.el-slider__runway) {
  background: var(--border-color);
}

.music-player :deep(.el-slider__bar) {
  background: var(--accent);
}

.music-player :deep(.el-slider__button) {
  border-color: var(--accent);
}

@keyframes breathe {
  0%, 100% { box-shadow: 0 0 0 0 rgba(64, 158, 255, 0); }
  50% { box-shadow: 0 0 12px 2px rgba(64, 158, 255, 0.15); }
}

.music-player:not(.collapsed) .play-btn {
  animation: breathe 2.5s ease-in-out infinite;
}
</style>
