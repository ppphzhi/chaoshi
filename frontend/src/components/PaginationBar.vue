<template>
  <div v-if="total > size" class="pager pager-bar">
    <label v-if="showSizeSelect" class="pager-select">
      <span>每页</span>
      <select :value="size" @change="emitSizeChange">
        <option v-for="option in normalizedSizeOptions" :key="option" :value="option">{{ option }} 条</option>
      </select>
    </label>

    <label v-if="showJump" class="pager-jump">
      <span>跳至</span>
      <input
        ref="jumpInput"
        type="number"
        min="1"
        :max="pageTotal"
        :value="page"
        @keydown.enter.prevent="submitJump(true)"
        @blur="submitJump(false)"
      >
      <span>页</span>
    </label>

    <span v-if="showInfo" class="pager-info">当前显示 {{ currentCount }} 条 / 共 {{ total }} 条</span>

    <transition name="pager-fade">
      <span v-if="hint" class="pager-hint">{{ hint }}</span>
    </transition>

    <button class="btn secondary pager-edge" type="button" :disabled="isFirstPage" @click="requestPage(1)">
      <span aria-hidden="true">⏮</span>
      <span>首页</span>
    </button>
    <button class="btn secondary" type="button" :disabled="isFirstPage" @click="requestPage(page - 1)">上一页</button>
    <span>第 {{ page }} 页 / 共 {{ pageTotal }} 页</span>
    <button class="btn secondary" type="button" :disabled="isLastPage" @click="requestPage(page + 1)">下一页</button>
    <button class="btn secondary pager-edge" type="button" :disabled="isLastPage" @click="requestPage(pageTotal)">
      <span>末页</span>
      <span aria-hidden="true">⏭</span>
    </button>
  </div>
</template>

<script>
export default {
  name: 'PaginationBar',
  props: {
    page: { type: Number, required: true },
    size: { type: Number, required: true },
    total: { type: Number, required: true },
    currentCount: { type: Number, default: 0 },
    hint: { type: String, default: '' },
    showSizeSelect: { type: Boolean, default: true },
    showJump: { type: Boolean, default: true },
    showInfo: { type: Boolean, default: true },
    sizeOptions: {
      type: Array,
      default: () => [12, 24]
    }
  },
  computed: {
    pageTotal () {
      return Math.max(1, Math.ceil(Number(this.total || 0) / Math.max(1, Number(this.size) || 1)))
    },
    isFirstPage () {
      return Number(this.page || 1) <= 1
    },
    isLastPage () {
      return Number(this.page || 1) >= this.pageTotal
    },
    normalizedSizeOptions () {
      return this.sizeOptions.map(option => Number(option)).filter(option => Number.isFinite(option) && option > 0)
    }
  },
  methods: {
    emitSizeChange (event) {
      this.$emit('change-size', Number(event.target.value))
    },
    requestPage (nextPage) {
      const normalized = Math.min(this.pageTotal, Math.max(1, Number(nextPage || 1)))
      this.$emit('request-page', normalized)
    },
    submitJump (shouldSelect) {
      const input = this.$refs.jumpInput
      if (!input) return
      const raw = String(input.value || '').trim()
      const nextPage = Number(raw)
      const valid = Number.isInteger(nextPage) && nextPage >= 1 && nextPage <= this.pageTotal

      if (!valid) {
        this.$emit('invalid-page', {
          min: 1,
          max: this.pageTotal
        })
        if (shouldSelect && typeof input.select === 'function') {
          this.$nextTick(() => input.select())
        }
        return
      }

      this.$emit('request-page', nextPage)
      if (shouldSelect && typeof input.select === 'function') {
        this.$nextTick(() => input.select())
      }
    }
  }
}
</script>

<style scoped>
.pager {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 10px 12px;
  margin-top: 32px;
}

.pager-select,
.pager-jump {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.pager-select select {
  min-width: 88px;
}

.pager-jump input {
  width: 84px;
}

.pager-edge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding-left: 12px;
  padding-right: 12px;
}

.pager-edge span {
  display: inline-flex;
  align-items: center;
}

.pager-info {
  color: #7a7a7a;
  font-size: 13px;
}

.pager-hint {
  color: #d05b5b;
  font-size: 13px;
}

.pager-fade-enter-active,
.pager-fade-leave-active {
  transition: opacity 180ms ease, transform 180ms ease;
}

.pager-fade-enter,
.pager-fade-leave-to {
  opacity: 0;
  transform: translateY(4px);
}

@media (max-width: 833px) {
  .pager {
    justify-content: flex-start;
    gap: 8px;
  }

  .pager .btn {
    width: auto;
  }

  .pager-edge {
    gap: 4px;
    padding-left: 10px;
    padding-right: 10px;
  }

  .pager-jump input {
    width: 64px;
  }
}
</style>
