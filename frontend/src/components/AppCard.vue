<template>
  <section class="app-card">
    <header v-if="title || $slots.header" class="app-card__head">
      <slot name="header">{{ title }}</slot>
    </header>
    <div class="app-card__body"><slot /></div>
  </section>
</template>

<script setup>
defineProps({ title: { type: String, default: '' } })
</script>

<style scoped>
.app-card {
  position: relative;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  overflow: hidden;
}
/* 视觉签名：hover 左侧浮现 3px 主色细条 */
.app-card::before {
  content: '';
  position: absolute;
  left: 0; top: 0; bottom: 0;
  width: 3px;
  background: var(--brand);
  transform: scaleX(0);
  transform-origin: left;
  transition: transform .2s ease;
}
.app-card:hover::before { transform: scaleX(1); }
.app-card__head {
  padding: 16px 20px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-1);
  border-bottom: 1px solid var(--border);
}
.app-card__body { padding: 20px; }
</style>
