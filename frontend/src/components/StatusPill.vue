<template>
  <span class="status-pill" :class="`status-pill--${status}`">{{ label }}</span>
</template>

<script setup>
defineProps({
  status: { type: String, default: 'normal' }, // normal | late | pending | disabled
  label: { type: String, default: '' }
})
</script>

<style scoped>
.status-pill {
  display: inline-flex;
  align-items: center;
  height: 26px;
  padding: 0 12px;
  border-radius: var(--radius-pill);
  font-size: 12px;
  font-weight: 500;
}
.status-pill--normal { background: var(--success-bg); color: var(--success); }
.status-pill--late { background: var(--danger-bg); color: var(--danger); }
.status-pill--pending { background: var(--warning-bg); color: var(--warning); }
.status-pill--disabled { background: var(--disabled-bg); color: var(--disabled); }
</style>
