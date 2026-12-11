import { defineStore } from 'pinia'
import { ref } from 'vue'

type SnackbarColor =
  | 'success'
  | 'error'
  | 'warning'

export const useSnackbarStore =
  defineStore('snackbar', () => {
    const visible = ref(false)
    const message = ref('')
    const color =
      ref<SnackbarColor>('success')

    const show = (
      text: string,
      type: SnackbarColor,
    ) => {
      message.value = text
      color.value = type
      visible.value = true
    }

    const showSuccess = (
      text: string,
    ) => {
      show(text, 'success')
    }

    const showError = (
      text: string,
    ) => {
      show(text, 'error')
    }

    const showWarning = (
      text: string,
    ) => {
      show(text, 'warning')
    }

    return {
      visible,
      message,
      color,
      showSuccess,
      showError,
      showWarning,
    }
  })