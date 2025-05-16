import hljs from 'highlight.js';
import 'highlight.js/styles/atom-one-dark.css'; // You can choose a different style

// Function to escape HTML to prevent XSS
const escapeHtml = (unsafe: string): string => {
    return unsafe
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
};

// Debug function
const debug = (label: string, value: any) => {
    if (typeof window !== 'undefined' && (window as any).__MARKDOWN_DEBUG__) {
        console.log(`[Markdown Debug] ${label}:`, value);
    }
};

// Function to process markdown-like content into HTML
export const processContent = (content: string): string => {
    if (!content) return '';
    debug('Original content', content);

    // Store code blocks temporarily
    const codeBlocks: Array<{ language: string, code: string }> = [];

    // First, extract and store code blocks using a more robust regex
    let safeContent = content.replace(/```([\w-]*)\n([\s\S]+?)```/g, (match, language, code) => {
        debug('Found code block', { language, codePreview: code.substring(0, 30) });
        codeBlocks.push({
            language: language.trim() || 'plaintext',
            code: code.trim()
        });
        return `___CODE_BLOCK_${codeBlocks.length - 1}___`;
    });

    debug('Content after code block extraction', safeContent);
    debug('Extracted code blocks', codeBlocks);

    // Escape HTML in the remaining content
    safeContent = escapeHtml(safeContent);
    debug('Content after HTML escaping', safeContent);

    // Process headings (# Heading)
    safeContent = safeContent.replace(/^(#{1,6})\s+(.+)$/gm, (match, hashes, title) => {
        const level = hashes.length;
        return `<h${level}>${title}</h${level}>`;
    });

    // Process horizontal rules
    safeContent = safeContent.replace(/^([-*_])\1{2,}$/gm, '<hr>');

    // Process bold and italic
    safeContent = safeContent.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>');
    safeContent = safeContent.replace(/\*([^*]+)\*/g, '<em>$1</em>');
    safeContent = safeContent.replace(/_([^_]+)_/g, '<em>$1</em>');
    safeContent = safeContent.replace(/__([^_]+)__/g, '<strong>$1</strong>');

    // Process lists
    // Unordered lists
    safeContent = safeContent.replace(/^[ \t]*[-*+][ \t]+(.+)$/gm, '<li>$1</li>');
    safeContent = safeContent.replace(/(<li>.+<\/li>)\s+(?=<li>)/g, '$1');
    safeContent = safeContent.replace(/(?:^<li>.*<\/li>$(?:\n<li>.*<\/li>$)*)/gm, '<ul>$&</ul>');

    // Ordered lists
    safeContent = safeContent.replace(/^[ \t]*(\d+\.)[ \t]+(.+)$/gm, '<li>$2</li>');
    safeContent = safeContent.replace(/(<li>.+<\/li>)\s+(?=<li>)/g, '$1');
    safeContent = safeContent.replace(/(?:^<li>.*<\/li>$(?:\n<li>.*<\/li>$)*)/gm, '<ol>$&</ol>');

    // Process blockquotes
    safeContent = safeContent.replace(/^>[ \t]*(.+)$/gm, '<blockquote>$1</blockquote>');
    safeContent = safeContent.replace(/(<blockquote>.+<\/blockquote>)\s+(?=<blockquote>)/g, '$1');

    // Process inline code
    safeContent = safeContent.replace(/`([^`]+)`/g, '<code>$1</code>');

    // Process links
    safeContent = safeContent.replace(/\[([^\]]+)\]\(([^)]+)\)/g, '<a href="$2" target="_blank">$1</a>');

    // Process images
    safeContent = safeContent.replace(/!\[([^\]]*)\]\(([^)]+)\)/g, '<img src="$2" alt="$1" class="content-image">');

    // Restore code blocks with syntax highlighting
    safeContent = safeContent.replace(/___CODE_BLOCK_(\d+)___/g, (match, index) => {
        const idx = parseInt(index, 10);
        if (idx >= 0 && idx < codeBlocks.length) {
            const { language, code } = codeBlocks[idx];
            debug('Restoring code block', { index: idx, language, codePreview: code.substring(0, 30) });
            try {
                let highlighted;
                if (language && language !== 'plaintext') {
                    highlighted = hljs.highlight(code, { language }).value;
                } else {
                    highlighted = hljs.highlightAuto(code).value;
                }

                return `<pre class="code-block"><code class="language-${language}">${highlighted}</code></pre>`;
            } catch (e) {
                console.error('Highlight.js error:', e);
                return `<pre class="code-block"><code>${escapeHtml(code)}</code></pre>`;
            }
        } else {
            console.error(`Code block index out of range: ${idx}, total blocks: ${codeBlocks.length}`);
            return '<pre class="code-block"><code>Error: Code block not found</code></pre>';
        }
    });

    debug('Content after code block restoration', safeContent);

    // Process paragraphs 
    const paragraphs = safeContent.split(/\n\n+/);
    safeContent = paragraphs.map(p => {
        // Skip if paragraph already contains HTML block elements
        if (p.match(/^<(h[1-6]|ul|ol|blockquote|pre|hr)/)) {
            return p;
        }
        // Split by newlines and join with <br> for line breaks within paragraphs
        return `<p>${p.replace(/\n/g, '<br>')}</p>`;
    }).join('');

    debug('Final processed content', safeContent);

    return `<div class="markdown-content">${safeContent}</div>`;
};

// Helper function to enable debugging
export const enableMarkdownDebug = (enable = true) => {
    if (typeof window !== 'undefined') {
        (window as any).__MARKDOWN_DEBUG__ = enable;
    }
};
