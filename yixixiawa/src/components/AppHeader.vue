<template>
    <el-header class="header">
        <h1>yixixiawa's blog</h1>
        <div class="actions-container">
            <slot name="actions"></slot>
            <div v-if="showThemeSwitch" class="theme-switch">
                <el-switch v-model="themeValue" :active-value="'dark'" :inactive-value="'light'"
                    class="simple-switch" />
            </div>
        </div>
    </el-header>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue';

const props = defineProps({
    title: {
        type: String,
        default: 'Welcome'
    },
    theme: {
        type: String,
        default: 'light'
    },
    showThemeSwitch: {
        type: Boolean,
        default: true
    }
});

const emit = defineEmits(['update:theme']);

const themeValue = computed({
    get: () => props.theme,
    set: (value) => {
        console.log('Theme changed to:', value);
        emit('update:theme', value);
    }
});

// Debug to verify theme changes
watch(() => props.theme, (newTheme) => {
    console.log('AppHeader received theme change:', newTheme);
});
</script>

<style lang="sass">
@use '@/sass/AppHeader.sass'
</style>
