/**
 * Парсери CSV та XLSX (UC3, UC4, UC5) без зовнішніх залежностей.
 */

export function parseCsvRows(text) {
  const lines = String(text || '')
    .replace(/\r\n/g, '\n')
    .replace(/\r/g, '\n')
    .split('\n')
    .map((l) => l.trim())
    .filter(Boolean);

  if (lines.length === 0) return [];

  const delimiter = lines[0].includes(';') ? ';' : ',';
  const splitLine = (line) => {
    const out = [];
    let cur = '';
    let inQuotes = false;
    for (let i = 0; i < line.length; i += 1) {
      const ch = line[i];
      if (ch === '"') {
        inQuotes = !inQuotes;
      } else if (ch === delimiter && !inQuotes) {
        out.push(cur.trim());
        cur = '';
      } else {
        cur += ch;
      }
    }
    out.push(cur.trim());
    return out;
  };

  const headers = splitLine(lines[0]).map((h) => h.toLowerCase());
  const rows = [];
  for (let i = 1; i < lines.length; i += 1) {
    const cols = splitLine(lines[i]);
    const obj = {};
    headers.forEach((h, idx) => {
      obj[h] = cols[idx] ?? '';
    });
    rows.push({ lineNumber: i + 1, raw: obj });
  }
  return rows;
}

function readUint16LE(u8, off) {
  return u8[off] | (u8[off + 1] << 8);
}

function readUint32LE(u8, off) {
  return (u8[off] | (u8[off + 1] << 8) | (u8[off + 2] << 16) | (u8[off + 3] << 24)) >>> 0;
}

async function inflateRawBytes(compressed) {
  if (typeof DecompressionStream !== 'undefined') {
    const ds = new DecompressionStream('deflate-raw');
    const writer = ds.writable.getWriter();
    writer.write(compressed);
    writer.close();
    const buf = await new Response(ds.readable).arrayBuffer();
    return new Uint8Array(buf);
  }
  const zlib = await import('node:zlib');
  return new Uint8Array(zlib.inflateRawSync(compressed));
}

async function unzipEntries(arrayBuffer) {
  const u8 = new Uint8Array(arrayBuffer);
  const files = new Map();
  let offset = 0;
  const decoder = new TextDecoder('utf-8');

  while (offset + 30 <= u8.length) {
    const sig = readUint32LE(u8, offset);
    if (sig !== 0x04034b50) break;
    const compression = readUint16LE(u8, offset + 8);
    const compSize = readUint32LE(u8, offset + 18);
    const nameLen = readUint16LE(u8, offset + 26);
    const extraLen = readUint16LE(u8, offset + 28);
    const nameStart = offset + 30;
    const name = decoder.decode(u8.slice(nameStart, nameStart + nameLen));
    const dataStart = nameStart + nameLen + extraLen;
    const rawData = u8.slice(dataStart, dataStart + compSize);

    let contentBytes = rawData;
    if (compression === 8) {
      contentBytes = await inflateRawBytes(rawData);
    }
    files.set(name, decoder.decode(contentBytes));
    offset = dataStart + compSize;
  }
  return files;
}

function decodeXmlEntities(str) {
  return str
    .replace(/&amp;/g, '&')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&apos;/g, "'");
}

function colRefToIndex(ref) {
  const letters = ref.replace(/[0-9]/g, '');
  let idx = 0;
  for (let i = 0; i < letters.length; i += 1) {
    idx = idx * 26 + (letters.charCodeAt(i) - 64);
  }
  return idx - 1;
}

export async function parseXlsxRows(arrayBuffer) {
  const entries = await unzipEntries(arrayBuffer);
  const sheetXml = entries.get('xl/worksheets/sheet1.xml');
  if (!sheetXml) {
    throw new Error('Некоректний XLSX-файл: відсутній xl/worksheets/sheet1.xml');
  }

  const sharedStrings = [];
  const ssXml = entries.get('xl/sharedStrings.xml');
  if (ssXml) {
    const siMatches = ssXml.match(/<si>[\s\S]*?<\/si>/g) || [];
    for (const si of siMatches) {
      const tMatches = si.match(/<t[^>]*>([\s\S]*?)<\/t>/g) || [];
      const text = tMatches
        .map((t) => decodeXmlEntities(t.replace(/<t[^>]*>|<\/t>/g, '')))
        .join('');
      sharedStrings.push(text);
    }
  }

  const rowMatches = sheetXml.match(/<row[^>]*>[\s\S]*?<\/row>/g) || [];
  const matrix = [];
  for (const rowXml of rowMatches) {
    const cells = [];
    const cellRegex = /<c\b([^>]*)>([\s\S]*?)<\/c>/g;
    let m;
    while ((m = cellRegex.exec(rowXml)) !== null) {
      const attrs = m[1];
      const body = m[2];
      const rMatch = attrs.match(/\br="([A-Z]+\d+)"/);
      const tMatch = attrs.match(/\bt="([^"]+)"/);
      const colIdx = rMatch ? colRefToIndex(rMatch[1]) : cells.length;
      let val = '';
      const vMatch = body.match(/<v>([\s\S]*?)<\/v>/);
      const isMatch = body.match(/<is>[\s\S]*?<t[^>]*>([\s\S]*?)<\/t>[\s\S]*?<\/is>/);
      if (isMatch) {
        val = decodeXmlEntities(isMatch[1]);
      } else if (vMatch) {
        const raw = decodeXmlEntities(vMatch[1]);
        val = tMatch && tMatch[1] === 's' ? (sharedStrings[Number(raw)] ?? '') : raw;
      }
      cells[colIdx] = String(val).trim();
    }
    if (cells.some((c) => c && c.length > 0)) {
      matrix.push(cells);
    }
  }

  if (matrix.length === 0) return [];
  const headers = matrix[0].map((h) => String(h || '').toLowerCase());
  const rows = [];
  for (let i = 1; i < matrix.length; i += 1) {
    const obj = {};
    headers.forEach((h, idx) => {
      obj[h] = matrix[i][idx] ?? '';
    });
    rows.push({ lineNumber: i + 1, raw: obj });
  }
  return rows;
}

export function validatePlayerImportRows(parsedRows) {
  const valid = [];
  const invalid = [];

  for (const row of parsedRows) {
    const r = row.raw || {};
    const fullName = String(r.fullname || r.name || r['піб'] || r['гравець'] || '').trim();
    const numRaw = String(r.number || r['номер'] || '').trim();
    const number = Number(numRaw);
    const position = String(r.position || r['позиція'] || 'Універсал').trim();

    if (!fullName || !Number.isInteger(number) || number <= 0 || number > 99) {
      invalid.push({
        lineNumber: row.lineNumber,
        fullName,
        number: numRaw,
        position,
        reason: !fullName ? 'Порожнє імʼя гравця' : 'Номер має бути цілим числом від 1 до 99'
      });
    } else {
      valid.push({
        lineNumber: row.lineNumber,
        fullName,
        number,
        position: position || 'Універсал'
      });
    }
  }

  return { valid, invalid };
}
