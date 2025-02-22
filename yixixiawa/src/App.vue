<template>
  <div>
    <router-view></router-view>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue"

const detailData = ref([
  {
    data: '2025-2-18',
    title: "标题1",
    content: "内容1"
  },
  {
    data: '2025-2-19',
    title: "标题2",
    content: "内容2"
  },
])


</script>

<style></style>