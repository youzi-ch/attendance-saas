<template>
  <div class="layout">
    <SideNav />
    <div class="layout__main">
      <TopBar />
      <main class="layout__content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import SideNav from '@/components/SideNav.vue'
import TopBar from '@/components/TopBar.vue'
</script>

<style scoped>
.layout { display: flex; height: 100vh; }
.layout__main { flex: 1; display: flex; flex-direction: column; min-width: 0; }
.layout__content { flex: 1; overflow: auto; padding: 24px; max-width: var(--content-max); width: 100%; margin: 0 auto; }
</style>
