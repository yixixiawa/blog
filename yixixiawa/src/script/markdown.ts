import { marked } from 'marked';
import hljs from 'highlight.js';
import 'highlight.js/styles/atom-one-dark.css';
import DOMPurify from 'dompurify'; // 用于防止XSS攻击

// 配置marked使用highlight.js进行代码高亮
marked.setOptions({
    highlight: function (code, lang) {
        const language = hljs.getLanguage(lang) ? lang : 'plaintext';
        try {
            return hljs.highlight(code, { language }).value;
        } catch (e) {
            console.error('Highlight error:', e);
            return hljs.highlight(code, { language: 'plaintext' }).value;
        }
    },
    langPrefix: 'hljs language-', // 添加到code标签的类名前缀
    headerIds: true, // 生成header id
    mangle: false, // 不转义markdown中的HTML
    breaks: true, // 将换行符转换为<br>标签
    pedantic: false, // 尽可能地符合标准markdown文档
    gfm: true, // 允许GitHub风格的markdown
    silent: false // 不忽略错误
});

/**
 * 处理markdown内容为HTML
 * @param content markdown格式的内容
 * @returns 安全的HTML内容
 */
export const processContent = (content: string): string => {
    if (!content) return '';

    try {
        // 使用marked解析markdown
        const rawHtml = marked(content);

        // 使用DOMPurify清理HTML，防止XSS攻击
        const cleanHtml = DOMPurify.sanitize(rawHtml, {
            USE_PROFILES: { html: true },
            ALLOWED_TAGS: [
                'h1', 'h2', 'h3', 'h4', 'h5', 'h6', 'blockquote', 'p', 'a',
                'ul', 'ol', 'nl', 'li', 'b', 'i', 'strong', 'em', 'strike',
                'code', 'hr', 'br', 'div', 'table', 'thead', 'tbody', 'tr', 'th',
                'td', 'pre', 'img', 'span'
            ],
            ALLOWED_ATTR: [
                'href', 'name', 'target', 'class', 'id', 'style', 'src',
                'alt', 'title', 'width', 'height', 'lang'
            ]
        });

        return `<div class="markdown-content">${cleanHtml}</div>`;
    } catch (error) {
        console.error('Markdown processing error:', error);
        return `<div class="error-message">Markdown解析错误: ${error.message || '未知错误'}</div>`;
    }
};
