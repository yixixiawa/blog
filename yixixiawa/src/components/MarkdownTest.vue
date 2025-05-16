<template>
    <div class="markdown-test">
        <h2>Markdown处理测试工具</h2>

        <el-form>
            <el-form-item label="输入Markdown文本:">
                <el-input type="textarea" :rows="10" v-model="inputText" placeholder="输入Markdown文本进行测试"
                    @keydown.tab.prevent="insertTab"></el-input>
            </el-form-item>

            <el-form-item>
                <el-button type="primary" @click="processText">处理文本</el-button>
                <el-button @click="insertCodeExample">插入代码示例</el-button>
                <el-button @click="insertMarkdownExample">插入Markdown示例</el-button>
                <el-checkbox v-model="debugMode" label="调试模式" @change="toggleDebug"></el-checkbox>
            </el-form-item>
        </el-form>

        <div class="result" v-if="processedText">
            <h3>渲染结果:</h3>
            <div class="preview-panel">
                <div v-html="processedText"></div>
            </div>

            <h3>生成的HTML:</h3>
            <el-input type="textarea" :rows="8" v-model="htmlOutput" readonly></el-input>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { processContent, enableMarkdownDebug } from '@/script/markdown';

const inputText = ref(`# 测试Markdown标题

这是**粗体文本**和*斜体文本*。

## 代码块测试

\`\`\`javascript
function hello() {
  console.log('Hello world!');
}
\`\`\`

## 列表测试

* 项目1
* 项目2
  * 子项目A
  * 子项目B

1. 第一步
2. 第二步
`);

const processedText = ref('');
const htmlOutput = ref('');
const debugMode = ref(false);

const processText = () => {
    try {
        const result = processContent(inputText.value);
        processedText.value = result;
        htmlOutput.value = result
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;');
    } catch (error) {
        console.error('处理失败:', error);
        processedText.value = `<div class="error">处理失败: ${error.message}</div>`;
        htmlOutput.value = `处理错误: ${error.message}`;
    }
};

const insertTab = (e) => {
    e.preventDefault();
    const textarea = e.target;
    const start = textarea.selectionStart;
    const end = textarea.selectionEnd;

    const newText = inputText.value.substring(0, start) + '    ' + inputText.value.substring(end);
    inputText.value = newText;

    setTimeout(() => {
        textarea.selectionStart = textarea.selectionEnd = start + 4;
    }, 0);
};

const insertCodeExample = () => {
    inputText.value += `\n\n\`\`\`javascript
// 这是一个代码示例
function example() {
  const greeting = "Hello, world!";
  console.log(greeting);
  return greeting;
}
\`\`\`\n`;
};

const insertMarkdownExample = () => {
    inputText.value = `# Markdown综合示例

这是一个**粗体文本**和*斜体文本*。

## 链接和图片

这是一个[链接](https://example.com)

![示例图片](https://via.placeholder.com/150)

## 代码示例

行内代码 \`const x = 1;\`

\`\`\`javascript
// 这是一个代码块
function example() {
  const greeting = "Hello, world!";
  console.log(greeting);
  return greeting;
}
\`\`\`

## 列表

无序列表:
* 项目1
* 项目2
  * 子项目A
  * 子项目B

有序列表:
1. 第一步
2. 第二步
3. 第三步

## 引用

> 这是一段引用的文本
> 
> 引用可以有多行

## 表格

| 标题1 | 标题2 | 标题3 |
|-------|-------|-------|
| 单元格1 | 单元格2 | 单元格3 |
| 单元格4 | 单元格5 | 单元格6 |

## 分割线

---

以上就是Markdown示例。
`;
};

const toggleDebug = (val) => {
    enableMarkdownDebug(val);
};

onMounted(() => {
    processText();
});
</script>

<style>
.markdown-test {
    max-width: 900px;
    margin: 0 auto;
    padding: 20px;
}

.preview-panel {
    padding: 15px;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    margin-bottom: 20px;
    background-color: #fff;
    min-height: 200px;
}

/* Markdown styling */
.preview-panel h1,
.preview-panel h2,
.preview-panel h3 {
    margin-top: 1em;
    margin-bottom: 0.5em;
}

.preview-panel p {
    margin-bottom: 1em;
}

.preview-panel code {
    background-color: #f6f8fa;
    padding: 0.2em 0.4em;
    border-radius: 3px;
    font-family: monospace;
}

.preview-panel pre {
    background-color: #f6f8fa;
    padding: 16px;
    border-radius: 5px;
    overflow-x: auto;
    margin-bottom: 1em;
}

.preview-panel pre code {
    background: transparent;
    padding: 0;
}

.preview-panel blockquote {
    border-left: 4px solid #ddd;
    padding-left: 10px;
    color: #666;
    margin-bottom: 1em;
}

.preview-panel img {
    max-width: 100%;
}

.error {
    color: #f56c6c;
    background: #fef0f0;
    padding: 10px;
    border-radius: 4px;
    border: 1px solid #f56c6c;
}

.result h3 {
    margin-top: 20px;
    margin-bottom: 10px;
}
</style>
