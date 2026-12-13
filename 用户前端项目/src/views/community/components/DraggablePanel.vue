<template>
  <div v-show="!hidden" ref="myCard" class="drag-card"
    :style="{ transform: `translate(${position.x}px, ${position.y}px)` }">
    <el-card>
      <slot />
    </el-card>
  </div>
  <button v-if="hidden" type="button" class="edge-tab" :class="'edge-tab--' + side" :style="{ top: tabTop + 'px' }"
    @click="hidden = false">{{ props.label }}</button>
</template>

<script setup>
import { useDraggable } from '@vueuse/core'

const props = defineProps({
  label: { type: String, default: '' },
  autoHide: { type: Boolean, default: false }
})
const myCard = ref(null);
const hidden = ref(false);
const side = ref('');
const tabTop = ref(120);
let start = null;

const { position } = useDraggable(myCard, {
  initialValue: { x: 0, y: 0 },
  preventDefault: true,
  onStart(_pos, event) {
    start = { x: position.value.x, y: position.value.y, pointerX: event.clientX, pointerY: event.clientY }
  },
  onMove(_pos, event) {
    position.value = {
      x: start.x + event.clientX - start.pointerX,
      y: start.y + event.clientY - start.pointerY
    }
  },
  onEnd() {
    const card = myCard.value.getBoundingClientRect()
    const edge = 50; // 边缘px
    if (props.autoHide) {
      side.value = card.left <= edge ? 'left'
        : window.innerWidth - card.right <= edge ? 'right' : ''
      if (side.value) {
        position.value.x += side.value === 'left' ? -card.left : window.innerWidth - card.right
        tabTop.value = Math.max(12, Math.min(card.top + card.height / 2 - 48, window.innerHeight - 108));
        hidden.value = true;
        return
      }
    }
    const parent = myCard.value.parentElement.getBoundingClientRect()
    position.value.x += card.left - parent.left < edge ? parent.left - card.left
      : parent.right - card.right < edge ? parent.right - card.right : 0
    position.value.y += card.top - parent.top < edge ? parent.top - card.top
      : parent.bottom - card.bottom < edge ? parent.bottom - card.bottom : 0
  }
});
</script>

<style scoped>
.drag-card {
  position: relative;
  touch-action: none;
  user-select: none;
  cursor: grab;
  will-change: transform;
}

.edge-tab {
  position: fixed;
  z-index: 100;
  width: 28px;
  height: 96px;
  padding: 8px 5px;
  border: 0;
  background: #409eff;
  color: #fff;
  cursor: pointer;
  writing-mode: vertical-rl;
  box-shadow: 0 2px 8px rgb(0 0 0 / 18%);
}

.edge-tab--left {
  left: 0;
  border-radius: 0 8px 8px 0;
}

.edge-tab--right {
  right: 0;
  border-radius: 8px 0 0 8px;
}
</style>