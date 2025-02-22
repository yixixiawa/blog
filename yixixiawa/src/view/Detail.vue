<template>
    <div>
        <h2>{{ $route.params.title }}</h2>
        <p>{{ $route.params.content }}</p>
        <p>{{ $route.params.data }}</p>
    </div>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'

const route = useRoute()
console.log(route.params)
</script>