<template>
    <div class="markdown-test">
        <h2>Markdown/HTML Processing Test</h2>

        <el-form>
            <el-form-item label="Input Text:">
                <el-input type="textarea" :rows="6" v-model="inputText"
                    placeholder="Enter markdown or HTML text to test"></el-input>
            </el-form-item>

            <el-form-item>
                <el-button type="primary" @click="processText">Process Text</el-button>
            </el-form-item>
        </el-form>

        <div class="result" v-if="processedText">
            <h3>Rendered Result:</h3>
            <div class="content">
                <div v-html="processedText"></div>
            </div>

            <h3 class="mt-4">Generated HTML:</h3>
            <pre class="html-output">{{ processedText }}</pre>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { processContent } from '@/script/markdown';

const inputText = ref(`# Test Markdown

This is a **bold text** and *italics text*.

## Links and Images

Here's a [link to Google](https://google.com)

And an image: ![Vue Logo](https://vuejs.org/images/logo.png)

## Code Block

\`\`\`javascript
function hello() {
  console.log('Hello world!');
}
\`\`\`

## HTML directly

<a href="https://github.com" style="color:red;">GitHub Link</a>

<div style="padding: 10px; background-color: #f5f5f5; border-radius: 4px;">
  This is a custom div with styling
</div>
`);

const processedText = ref('');

const processText = () => {
    processedText.value = processContent(inputText.value);
};
</script>

<style scoped>
.markdown-test {
    max-width: 800px;
    margin: 0 auto;
    padding: 20px;
}

.result {
    margin-top: 20px;
}

.content {
    padding: 15px;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    margin-bottom: 20px;
    background-color: #fff;
}

.html-output {
    padding: 10px;
    background-color: #f5f5f5;
    border-radius: 4px;
    font-family: monospace;
    white-space: pre-wrap;
    font-size: 12px;
    overflow-x: auto;
}

.mt-4 {
    margin-top: 20px;
}
</style>
