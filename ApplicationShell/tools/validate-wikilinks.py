#!/usr/bin/env python3
from __future__ import annotations
import re, sys
from pathlib import Path
import yaml
ROOT = Path(__file__).resolve().parents[1]

def frontmatter(path: Path):
    text=path.read_text(encoding='utf-8', errors='ignore')
    if not text.startswith('---'): return None, text
    end=text.find('\n---',3)
    if end<0: return None, text
    try: data=yaml.safe_load(text[3:end]) or {}
    except Exception as e: return {'__error__':str(e)}, text[end+4:]
    return data, text[end+4:]

def active_md():
    for p in ROOT.rglob('*.md'):
        rel=p.relative_to(ROOT).as_posix()
        if rel.startswith('_archive/'): continue
        yield p

def listify(v):
    if v is None: return []
    return v if isinstance(v,list) else [v]

def link_target(x):
    m=re.match(r'^\[\[([^\]|#]+)', str(x).strip())
    return m.group(1).strip() if m else str(x).strip()

def build_targets():
    ids={}; names={}
    for p in ROOT.rglob('*.md'):
        rel=p.relative_to(ROOT).with_suffix('').as_posix()
        names[rel]=p
        names[p.stem]=p
        fm,_=frontmatter(p)
        if isinstance(fm,dict):
            if fm.get('id'): ids[str(fm['id'])]=p
            for a in listify(fm.get('aliases')): ids[str(a)]=p
    return ids,names

errors=[]
ids,names=build_targets()
for p in active_md():
    text=p.read_text(encoding='utf-8', errors='ignore')
    rel=p.relative_to(ROOT).as_posix()
    for raw in re.findall(r'\[\[([^\]]+)\]\]', text):
        tgt=raw.split('|',1)[0].split('#',1)[0].strip()
        if not tgt: continue
        if tgt in ids or tgt in names or Path(tgt).stem in names: continue
        errors.append(f'{rel}: broken wikilink [[{tgt}]]')
if errors:
    print('\n'.join(errors)); sys.exit(1)
print('validate-wikilinks: PASS')
