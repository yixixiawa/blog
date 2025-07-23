<template>
    <el-header class="blog-header">
        <h1>{{ title }}</h1>
        <div class="actions-container">
            <div class="back-button-container" v-if="showBackButton">
                <el-button @click="handleGoBack" type="primary" size="small" icon="ArrowLeft">
                    {{ backButtonText }}
                </el-button>
            </div>
            <div class="theme-switch-container">
                <el-switch v-model="localTheme" :active-value="'dark'" :inactive-value="'light'"
                    class="simple-switch" />
            </div>
        </div>
    </el-header>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'

interface Props {
    title?: string
    theme?: string
    showBackButton?: boolean
    backButtonText?: string
}

interface Emits {
    (e: 'update:theme', value: string): void
    (e: 'back'): void
}

const props = withDefaults(defineProps<Props>(), {
    title: "yixixiawa's blog",
    theme: 'light',
    showBackButton: false,
    backButtonText: '返回'
})

const emit = defineEmits<Emits>()
const router = useRouter()

const localTheme = computed({
    get: () => props.theme,
    set: (value: string) => emit('update:theme', value)
})

const handleGoBack = () => {
    emit('back')
    router.back()
}
</script>

<style lang="sass" scoped>
@use "@/sass/BlogHeader.sass"
</style>
