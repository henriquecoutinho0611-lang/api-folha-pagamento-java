import fs from 'node:fs';
import path from 'node:path';
import { defineConfig } from 'vite';
import { SEO_POR_ROTA } from './src/seo.js';

function escapeHtmlAttr(valor) {
  return valor.replace(/&/g, '&amp;').replace(/"/g, '&quot;');
}

/**
 * Gera um index.html estático para cada sub-rota no diretório de saída,
 * garantindo título, description, canonical e Open Graph específicos sem SSR.
 */
function gerarHtmlPorRota() {
  return {
    name: 'gerar-html-por-rota',
    closeBundle() {
      const outDir = path.resolve(__dirname, '../src/main/resources/static');
      const indexPath = path.join(outDir, 'index.html');
      if (!fs.existsSync(indexPath)) return;

      const htmlBase = fs.readFileSync(indexPath, 'utf-8');

      for (const [rota, meta] of Object.entries(SEO_POR_ROTA)) {
        if (rota === '/') continue;

        const titulo = escapeHtmlAttr(meta.title);
        const desc = escapeHtmlAttr(meta.description);
        const canonical = escapeHtmlAttr(meta.canonical);

        const htmlRota = htmlBase
          .replace(/<title>[\s\S]*?<\/title>/, `<title>${meta.title}</title>`)
          .replace(
            /<meta\s+name="description"\s+content="[\s\S]*?"\s*\/>/,
            `<meta name="description" content="${desc}" />`
          )
          .replace(
            /<link\s+rel="canonical"\s+href="[\s\S]*?"\s*\/>/,
            `<link rel="canonical" href="${canonical}" />`
          )
          .replace(
            /<meta\s+property="og:url"\s+content="[\s\S]*?"\s*\/>/,
            `<meta property="og:url" content="${canonical}" />`
          )
          .replace(
            /<meta\s+property="og:title"\s+content="[\s\S]*?"\s*\/>/,
            `<meta property="og:title" content="${titulo}" />`
          )
          .replace(
            /<meta\s+property="og:description"\s+content="[\s\S]*?"\s*\/>/,
            `<meta property="og:description" content="${desc}" />`
          )
          .replace(
            /<meta\s+name="twitter:title"\s+content="[\s\S]*?"\s*\/>/,
            `<meta name="twitter:title" content="${titulo}" />`
          )
          .replace(
            /<meta\s+name="twitter:description"\s+content="[\s\S]*?"\s*\/>/,
            `<meta name="twitter:description" content="${desc}" />`
          );

        const dirRota = path.join(outDir, rota.replace(/^\//, ''));
        fs.mkdirSync(dirRota, { recursive: true });
        fs.writeFileSync(path.join(dirRota, 'index.html'), htmlRota, 'utf-8');
      }
    }
  };
}

export default defineConfig({
  plugins: [gerarHtmlPorRota()],
  build: {
    outDir: '../src/main/resources/static',
    emptyOutDir: true
  }
});
