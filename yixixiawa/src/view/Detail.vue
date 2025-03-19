<template>
  <div>
    <h1>Detail</h1>
    <div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const content = ref([
  {
    data: '2025-2-18',
    title: "标题1",
    content: "内容1",
    alias: 'Detail'
  },
  {
    data: '2025-2-19',
    title: "标题2",
    content: "内容2"
  },
])


</script>

<style scoped></style>