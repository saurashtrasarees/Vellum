"""Copies only production web files into ./www for Capacitor Android packaging."""
import os
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
WWW = os.path.join(ROOT, 'www')

if os.path.exists(WWW):
    shutil.rmtree(WWW)
os.makedirs(WWW, exist_ok=True)

FILES = [
    'index.html',
    'catalog.html',
    'admin.html',
    'app.js',
    'admin.js',
    'data-adapter.js',
    'styles.css',
]

for fname in FILES:
    src = os.path.join(ROOT, fname)
    if os.path.exists(src):
        shutil.copy2(src, os.path.join(WWW, fname))

for folder in ['assets']:
    src_dir = os.path.join(ROOT, folder)
    if os.path.exists(src_dir):
        shutil.copytree(src_dir, os.path.join(WWW, folder))

data_dst = os.path.join(WWW, 'data')
os.makedirs(data_dst, exist_ok=True)
for df in ['catalogs.json', 'google_sheet_master.csv']:
    src = os.path.join(ROOT, 'data', df)
    if os.path.exists(src):
        shutil.copy2(src, os.path.join(data_dst, df))

print('✓ Built ./www bundle cleanly for Capacitor.')
