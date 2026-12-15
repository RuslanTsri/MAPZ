import fs from 'node:fs';

const [input = 'reports/lcov.info', output = 'reports/cobertura-coverage.xml'] = process.argv.slice(2);
if (!fs.existsSync(input)) {
  console.error(`No ${input}, skipping cobertura conversion`);
  process.exit(0);
}
const data = fs.readFileSync(input, 'utf8');
let classes = '';
let totalLines = 0;
let coveredLines = 0;
let current = null;
for (const line of data.split(/\r?\n/)) {
  if (line.startsWith('SF:')) current = { file: line.slice(3).trim(), lines: new Map() };
  else if (line.startsWith('DA:') && current) {
    const [ln, hits] = line.slice(3).split(',').map(Number);
    current.lines.set(ln, (current.lines.get(ln) || 0) + hits);
  } else if (line === 'end_of_record' && current) {
    const linesXml = [...current.lines.entries()].map(([n, hits]) => `<line number="${n}" hits="${hits}"/>`).join('');
    const found = current.lines.size;
    const hit = [...current.lines.values()].filter(v => v > 0).length;
    totalLines += found; coveredLines += hit;
    const rate = found ? (hit / found).toFixed(4) : '1.0000';
    classes += `<class name="${current.file.replace(/[<&>"]/g,'_')}" filename="${current.file}" line-rate="${rate}" branch-rate="0" complexity="0"><lines>${linesXml}</lines></class>`;
    current = null;
  }
}
const lineRate = totalLines ? (coveredLines / totalLines).toFixed(4) : '1.0000';
const xml = `<?xml version="1.0" ?>\n<coverage line-rate="${lineRate}" branch-rate="0" lines-covered="${coveredLines}" lines-valid="${totalLines}" version="node-test">\n  <packages><package name="prototype" line-rate="${lineRate}" branch-rate="0"><classes>${classes}</classes></package></packages>\n</coverage>\n`;
fs.mkdirSync(output.includes('/') ? output.split('/').slice(0, -1).join('/') : '.', { recursive: true });
fs.writeFileSync(output, xml);
console.log(`Wrote ${output} (${coveredLines}/${totalLines})`);
