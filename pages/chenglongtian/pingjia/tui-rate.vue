<template>
  <div class="tui-rate">
    <span
      v-for="star in maxStars"
      :key="star"
      class="star"
      :class="{ 'active': star <= value }"
      @click="setValue(star)"
    >
      ★
    </span>
  </div>
</template>

<script>
export default {
  name: 'TuiRate',
  props: {
    maxStars: {
      type: Number,
      default: 5
    },
    value: {
      type: Number,
      default: 0
    }
  },
  methods: {
    setValue(star) {
      this.$emit('input', star);
    }
  }
}
</script>

<style scoped>
.tui-rate {
  display: inline-block;
  cursor: pointer;
}

.star {
  color: #ccc;
  font-size: 24px;
}

.star.active {
  color: #f00;
}

.star + .star {
  margin-left: 5px;
}
</style>
