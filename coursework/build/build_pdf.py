
from pathlib import Path
import subprocess, sys, shutil, os

root = Path('mapz/coursework')
md = root/'coursework_report.md'
build = root/'build'
html = build/'report_tmp.html'

# pandoc markdown to standalone html with embedded images
subprocess.check_call([
    'pandoc', str(md), '-o', str(html),
    '--standalone', '--embed-resources', '--metadata', 'lang=uk',
    '--resource-path', str(root),
    '--css', str(build/'report.css')
], shell=False)
print('html ok', html.stat().st_size)

# use edge to print pdf
edge = r'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe'
pdf = build/'coursework_report.pdf'
cmd = [edge, '--headless=new','--disable-gpu','--no-pdf-header-footer', f'--print-to-pdf={pdf.resolve()}', html.resolve().as_uri()]
r = subprocess.run(cmd, capture_output=True, text=True)
print('pdf rc', r.returncode)
print(r.stdout[-200:])
print(r.stderr[-200:])
print('pdf size', pdf.stat().st_size if pdf.exists() else 'NO')
