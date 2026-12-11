<template>
  <div class="profile-photo">
    <v-avatar
      size="88"
      color="surface-variant"
      class="profile-photo__avatar"
    >
      <v-img
        v-if="displayUrl"
        :src="displayUrl"
        @error="removed=true"
        cover
      />

      <v-icon
        v-else
        icon="mdi-account-outline"
        size="42"
      />
    </v-avatar>

    <div class="profile-photo__content">
      <div class="profile-photo__title">
        Profile Photo
      </div>

      <div class="profile-photo__description">
        Upload a JPG or PNG image, up to 2 MB.
      </div>

      <div class="profile-photo__actions">
        <v-btn
          variant="outlined"
          size="small"
          prepend-icon="mdi-upload-outline"
          @click="openPhotoPicker"
        >
          Upload Photo
        </v-btn>

        <v-btn
          v-if="displayUrl"
          color="error"
          variant="text"
          size="small"
          prepend-icon="mdi-delete-outline"
          @click="removePhoto"
        >
          Remove
        </v-btn>
      </div>

      <input
        ref="photoInput"
        type="file"
        accept="image/png,image/jpeg"
        class="profile-photo__input"
        @change="handlePhotoChange"
      >
    </div>
  </div>
</template>
<script setup lang="ts">
import { computed,onBeforeUnmount, ref } from 'vue'
import api from '@/api/axios'
import {useSnackbarStore} from '@/stores/snackbar'
const props=defineProps<{employeeId?:string}>()
const snackbar=useSnackbarStore(),removed=ref(false)
const displayUrl=computed(()=>previewUrl.value || (!removed.value&&props.employeeId?`${api.defaults.baseURL}/portal/employees/${props.employeeId}/photo`:null))

const model = defineModel<File | null>()

const photoInput = ref<HTMLInputElement | null>(null)
const previewUrl = ref<string | null>(null)

const openPhotoPicker = () => {
  photoInput.value?.click()
}

const handlePhotoChange = (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]

  if (!file) {
    return
  }

  if(!['image/png','image/jpeg'].includes(file.type)||file.size>2*1024*1024){snackbar.showError('Choose a PNG or JPEG image up to 2 MB.');input.value='';return}
  if (previewUrl.value) URL.revokeObjectURL(previewUrl.value)
  removed.value=false
  model.value = file
  previewUrl.value = URL.createObjectURL(file)
}

const removePhoto = async () => {
  if(props.employeeId){try{await api.delete(`/portal/employees/${props.employeeId}/photo`)}catch{snackbar.showError('Photo could not be removed.');return}}
  removed.value=true
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
  }

  previewUrl.value = null
  model.value = null

  if (photoInput.value) {
    photoInput.value.value = ''
  }
}

onBeforeUnmount(() => {
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
  }
})
</script>
<style scoped>
.profile-photo {
  display: flex;
  align-items: center;
  gap: 20px;
}

.profile-photo__avatar {
  flex-shrink: 0;
  border: 1px solid rgba(var(--v-theme-on-surface), 0.14);
}

.profile-photo__content {
  min-width: 0;
}

.profile-photo__title {
  font-size: 15px;
  font-weight: 600;
}

.profile-photo__description {
  margin-top: 4px;
  font-size: 13px;
  color: rgba(var(--v-theme-on-surface), 0.6);
}

.profile-photo__actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.profile-photo__input {
  display: none;
}
</style>