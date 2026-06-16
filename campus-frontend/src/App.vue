<template>
  <router-view />
  <AiAssistant v-if="isLoggedIn" />
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'
import AiAssistant from '@/components/AiAssistant.vue'

const userStore = useUserStore()
const isLoggedIn = computed(() => !!userStore.token)
</script>
