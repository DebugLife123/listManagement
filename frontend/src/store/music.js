import { defineStore } from 'pinia'
import { ref, computed, watch } from 'vue'

const STORAGE_KEY = 'music-player-state'

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (raw) return JSON.parse(raw)
  } catch (e) {}
  return null
}

function saveState(state) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state))
  } catch (e) {}
}

const saved = loadState()

export const useMusicStore = defineStore('music', () => {
  const playlist = ref(saved?.playlist || [])
  const currentIndex = ref(saved?.currentIndex ?? -1)
  const isPlaying = ref(false)
  const currentTime = ref(saved?.currentTime || 0)
  const duration = ref(saved?.duration || 0)
  const volume = ref(saved?.volume ?? 0.7)
  const playMode = ref(saved?.playMode || 'sequence')

  const currentSong = computed(() => {
    if (currentIndex.value >= 0 && currentIndex.value < playlist.value.length) {
      return playlist.value[currentIndex.value]
    }
    return null
  })

  const hasNext = computed(() => {
    if (playlist.value.length === 0) return false
    if (playMode.value === 'random') return true
    return currentIndex.value < playlist.value.length - 1
  })

  const hasPrev = computed(() => {
    if (playlist.value.length === 0) return false
    if (playMode.value === 'random') return true
    return currentIndex.value > 0
  })

  function setPlaylist(list) {
    const currentId = currentSong.value?.id
    playlist.value = list
    if (currentId != null) {
      const newIdx = list.findIndex(s => s.id === currentId)
      if (newIdx >= 0) {
        currentIndex.value = newIdx
      }
    }
  }

  function playSong(song) {
    const idx = playlist.value.findIndex(s => s.id === song.id)
    if (idx >= 0) {
      currentIndex.value = idx
    } else {
      playlist.value.push(song)
      currentIndex.value = playlist.value.length - 1
    }
    isPlaying.value = true
    currentTime.value = 0
  }

  function playByIndex(idx) {
    if (idx >= 0 && idx < playlist.value.length) {
      currentIndex.value = idx
      isPlaying.value = true
      currentTime.value = 0
    }
  }

  function togglePlay() {
    if (playlist.value.length === 0) return
    isPlaying.value = !isPlaying.value
  }

  function nextSong() {
    if (playlist.value.length === 0) return
    if (playMode.value === 'random') {
      let newIdx = Math.floor(Math.random() * playlist.value.length)
      if (playlist.value.length > 1) {
        while (newIdx === currentIndex.value) {
          newIdx = Math.floor(Math.random() * playlist.value.length)
        }
      }
      currentIndex.value = newIdx
    } else {
      currentIndex.value = (currentIndex.value + 1) % playlist.value.length
    }
    isPlaying.value = true
    currentTime.value = 0
  }

  function prevSong() {
    if (playlist.value.length === 0) return
    if (playMode.value === 'random') {
      let newIdx = Math.floor(Math.random() * playlist.value.length)
      if (playlist.value.length > 1) {
        while (newIdx === currentIndex.value) {
          newIdx = Math.floor(Math.random() * playlist.value.length)
        }
      }
      currentIndex.value = newIdx
    } else {
      currentIndex.value = (currentIndex.value - 1 + playlist.value.length) % playlist.value.length
    }
    isPlaying.value = true
    currentTime.value = 0
  }

  function togglePlayMode() {
    const modes = ['sequence', 'loop', 'random']
    const idx = modes.indexOf(playMode.value)
    playMode.value = modes[(idx + 1) % modes.length]
  }

  function setVolume(val) {
    volume.value = Math.max(0, Math.min(1, val))
  }

  function setCurrentTime(val) {
    currentTime.value = val
  }

  function setDuration(val) {
    duration.value = val
  }

  function onSongEnd() {
    if (playMode.value === 'loop') {
      currentTime.value = 0
      isPlaying.value = true
    } else if (playMode.value === 'sequence') {
      if (currentIndex.value < playlist.value.length - 1) {
        nextSong()
      } else {
        isPlaying.value = false
      }
    } else {
      nextSong()
    }
  }

  function removeSong(songId) {
    const idx = playlist.value.findIndex(s => s.id === songId)
    if (idx < 0) return
    const wasCurrent = idx === currentIndex.value
    playlist.value.splice(idx, 1)
    if (playlist.value.length === 0) {
      currentIndex.value = -1
      isPlaying.value = false
      currentTime.value = 0
      duration.value = 0
    } else if (wasCurrent) {
      if (currentIndex.value >= playlist.value.length) {
        currentIndex.value = 0
      }
      currentTime.value = 0
    } else if (idx < currentIndex.value) {
      currentIndex.value--
    }
  }

  return {
    playlist,
    currentIndex,
    isPlaying,
    currentTime,
    duration,
    volume,
    playMode,
    currentSong,
    hasNext,
    hasPrev,
    setPlaylist,
    playSong,
    playByIndex,
    togglePlay,
    nextSong,
    prevSong,
    togglePlayMode,
    setVolume,
    setCurrentTime,
    setDuration,
    onSongEnd,
    removeSong,
  }

  watch(
    [playlist, currentIndex, currentTime, duration, volume, playMode],
    () => {
      saveState({
        playlist: playlist.value,
        currentIndex: currentIndex.value,
        currentTime: currentTime.value,
        duration: duration.value,
        volume: volume.value,
        playMode: playMode.value,
      })
    },
    { deep: true }
  )
})
