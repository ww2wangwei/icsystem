<template>
  <div class="admin-login-layout">
    <RouterView />
  </div>
</template>

<script setup lang="ts">
import { RouterView } from 'vue-router'
</script>

<style scoped>
.admin-login-layout {
  width: 100%;
  height: 100vh;
  overflow: hidden;
}
</style>