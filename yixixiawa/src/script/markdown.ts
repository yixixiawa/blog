import hljs from 'highlight.js';
import 'highlight.js/styles/atom-one-dark.css'; // You can choose a different style

// Function to process markdown-like content into HTML
export const processContent = (content: string): string => {
    if (!content) return '';

    // Process code blocks (```code```)
    content = content.replace(/```(\w+)?\n([\s\S]+?)\n```/g, (match, language, code) => {
        const lang = language || 'plaintext';
        try {
            const highlighted = language
                ? hljs.highlight(code, { language: lang }).value
                : hljs.highlightAuto(code).value;

            return `<pre class="code-block"><code class="language-${lang}">${highlighted}</code></pre>`;
        } catch (e) {
            return `<pre class="code-block"><code>${code}</code></pre>`;
        }
    });

    // Process image tags
    content = content.replace(/!\[(.*?)\]\((.*?)\)/g, '<img alt="$1" src="$2" class="content-image">');

    // Process links
    content = content.replace(/\[(.*?)\]\((.*?)\)/g, '<a href="$2" target="_blank">$1</a>');

    // Process basic markdown
    content = content.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>');
    content = content.replace(/\*(.*?)\*/g, '<em>$1</em>');

    // Return processed content with paragraphs
    return `<div class="markdown-content">${content.replace(/\n\n/g, '</p><p>').replace(/\n/g, '<br>')}</div>`;
};
