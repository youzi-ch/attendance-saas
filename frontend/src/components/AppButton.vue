<template>
  <button
    class="app-btn"
    :class="[`app-btn--${type}`, { 'is-disabled': disabled, 'is-block': block }]"
    :disabled="disabled"
    @click="onClick"
  >
    <slot />
  </button>
</template>

<script setup>
const props = defineProps({
  type: { type: String, default: 'primary' }, // primary | secondary | ghost | success | danger
  disabled: { type: Boolean, default: false },
  block: { type: Boolean, default: false }
})
const emit = defineEmits(['click'])
function onClick(e) {
  if (!props.disabled) emit('click', e)
}
</script>

<style scoped>
.app-btn {
  height: 44px;
  padding: 0 20px;
  border-radius: var(--radius-btn);
  font-size: 15px;
  font-weight: 600;
  font-family: inherit;
  cursor: pointer;
  border: 1px solid transparent;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  transition: background .2s, border-color .2s, transform .1s;
}
.app-btn:active { transform: translateY(1px); }
.app-btn.is-block { width: 100%; }
.app-btn.is-disabled { opacity: .5; cursor: not-allowed; }
.app-btn--primary { background: var(--brand); color: #fff; }
.app-btn--primary:not(.is-disabled):hover { background: var(--brand-hover); }
.app-btn--secondary { background: #fff; border-color: var(--border); color: var(--brand-hover); }
.app-btn--secondary:not(.is-disabled):hover { border-color: var(--brand); }
.app-btn--ghost { background: transparent; color: var(--brand-hover); }
.app-btn--success { background: var(--success); color: #fff; }
.app-btn--danger { background: #fff; border-color: var(--danger-bg); color: var(--danger); }
.app-btn--danger:not(.is-disabled):hover { background: var(--danger-bg); }
</style>
