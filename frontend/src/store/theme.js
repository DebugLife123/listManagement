import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

export const useThemeStore = defineStore('theme', () => {
  const theme = ref(localStorage.getItem('theme') || 'dark')

  function toggleTheme() {
    theme.value = theme.value === 'dark' ? 'light' : 'dark'
  }

  function applyTheme() {
    const html = document.documentElement
    if (theme.value === 'light') {
      html.classList.remove('dark')
      html.classList.add('light')
    } else {
      html.classList.remove('light')
      html.classList.add('dark')
    }
    localStorage.setItem('theme', theme.value)
  }

  watch(theme, () => {
    applyTheme()
  })

  applyTheme()

  return { theme, toggleTheme, applyTheme }
})
