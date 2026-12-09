// Builds memoria.pdf: markdown -> HTML (marked) -> Mermaid rendering + print to PDF with Chrome headless.
// Usage: node build.js <node_modules dir with marked and mermaid>
const fs = require('fs'), path = require('path'), { execFileSync } = require('child_process');
const nm = path.resolve(process.argv[2]);
const { marked } = require(path.join(nm, 'marked'));
let md = fs.readFileSync(path.join(__dirname, 'memoria.md'), 'utf8');
md = md.replace('<!--INCLUDE use-cases.md-->', fs.readFileSync(path.join(__dirname, '..', 'use-cases.md'), 'utf8').replace(/^# .*\n/, '').replace(/^## /gm, '### '));
const renderer = new marked.Renderer();
const baseCode = renderer.code.bind(renderer);
renderer.code = (a, b) => {
  const code = typeof a === 'object' ? a.text : a, lang = typeof a === 'object' ? a.lang : b;
  return lang === 'mermaid' ? `<pre class="mermaid">${code}</pre>` : baseCode(a, b);
};
let body = marked.parse(md, { renderer });
body = body.replace(/src="\.\.\/(er-diagram|ui\/[^"]+)"/g, (m, f) => `src="file:///${path.resolve(__dirname, '..', f).replace(/\\/g, '/')}"`);
const mermaidJs = 'file:///' + path.join(nm, 'mermaid', 'dist', 'mermaid.min.js').replace(/\\/g, '/');
const html = `<!doctype html><html lang="es"><meta charset="utf-8"><title>VulnFollowUp - Memoria</title><style>
body{font-family:Arial,sans-serif;font-size:11pt;line-height:1.4;margin:0 8px;color:#111}h1{font-size:22pt}h2{font-size:15pt;border-bottom:1px solid #999;margin-top:22px}h3{font-size:12pt}
table{border-collapse:collapse;width:100%;margin:8px 0;font-size:10pt}td,th{border:1px solid #999;padding:4px 6px;vertical-align:top}th{background:#e8eaf0}
img{max-width:100%}img[alt=Login],img[alt=Listado],img[alt=Detalle]{width:31%}pre{background:#f4f4f4;padding:6px}pre.mermaid{background:none;text-align:center;page-break-inside:avoid}code{font-size:10pt}
</style><body>${body}<script src="${mermaidJs}"></script><script>mermaid.initialize({startOnLoad:false,theme:'neutral'});mermaid.run().then(()=>document.title='ready');</script></body></html>`;
const out = path.join(__dirname, 'memoria.build.html');
fs.writeFileSync(out, html);
const pdf = path.join(__dirname, 'memoria.pdf');
execFileSync('C:/Program Files/Google/Chrome/Application/chrome.exe', ['--headless=new', '--disable-gpu', '--allow-file-access-from-files', '--virtual-time-budget=20000',
  '--no-pdf-header-footer', '--print-to-pdf=' + pdf, 'file:///' + out.replace(/\\/g, '/')], { stdio: 'inherit' });
if (!process.env.KEEP_HTML) fs.unlinkSync(out);
console.log('written', pdf);
