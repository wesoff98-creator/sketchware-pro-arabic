#!/usr/bin/env python3
"""Counts the English left on a screen, from the app's own dump of it.

Reads one or more uiautomator XML files and prints, per file, every piece of visible text that is
Latin and not one of the tokens that stay Latin on purpose. The point is a number per screen that
anyone can recount, not an impression.

Usage: sweep_check.py <dump.xml> [<dump.xml> ...]
Exit 1 if a screen could not be read at all.
"""
import re
import sys

AR = re.compile(r'[\u0600-\u06FF]')
LATIN_WORD = re.compile(r'[A-Za-z][A-Za-z0-9_\-\.]{1,}')
# Tokens that stay Latin: brands, file names, event ids, format names, units, and anything inside
# guillemets or after a slash (a path). Everything else counts as English left on the screen.
KEEP = re.compile(
    r'^(on[A-Z]\w*|AdMob|Firebase|GoogleMap|Sketchware|ProGuard|StringFog|DayNight|MapView|WebView|'
    r'Spinner|ViewPager|TextView|EditText|ImageView|Button|RecyclerView|Map|DPI|SHA-?256|JSON|XML|'
    r'CSV|SQL|URL|URI|HTTP|HTTPS|API|SDK|ID|UUID|MB|KB|GB|dp|px|sp|res|attr|left|right|top|bottom|'
    r'center|start|end|main|name|permission|private|public|regular|android|fab|Void|Dexer|'
    r'[a-z_]+\.(xml|json|java|png|txt|apk))$')
CHROME = re.compile(r'^(إغلاق|Close)$')


def rows(xml_path):
    xml = open(xml_path, encoding='utf-8', errors='replace').read()
    out = []
    for tag in re.findall(r'<node[^>]*>', xml):
        text = re.search(r'\btext="([^"]*)"', tag)
        desc = re.search(r'content-desc="([^"]*)"', tag)
        label = (text.group(1) if text else '') or (desc.group(1) if desc else '')
        label = label.strip()
        if label:
            out.append(label)
    return out


def english_in(label):
    # A field placeholder (%m.view, %s.url) is a field, not a word.
    label = re.sub(r'%[msdb]\.[A-Za-z0-9_]+', ' ', label)
    if not LATIN_WORD.search(label):
        return []
    if AR.search(label):
        # A mixed label is only a problem if a Latin word survives outside quotes and paths.
        prose = re.sub(r'«[^»]*»', ' ', label)
    else:
        prose = label
    found = []
    for token in LATIN_WORD.findall(prose):
        if KEEP.match(token) or CHROME.match(token):
            continue
        found.append(token)
    return found


total = 0
failed = 0
for path in sys.argv[1:]:
    try:
        labels = rows(path)
    except Exception as exc:
        print('FAIL  %s: cannot be read (%s)' % (path, exc))
        failed += 1
        continue
    if not labels:
        print('FAIL  %s: no text on the screen at all' % path)
        failed += 1
        continue
    hits = []
    for label in labels:
        words = english_in(label)
        if words:
            hits.append((label, words))
    total += len(hits)
    print('%-34s %3d labels, %2d with English' % (path.split('/')[-1], len(labels), len(hits)))
    for label, words in hits[:15]:
        print('      %-60s %s' % (label[:60], ', '.join(words)))
    if len(hits) > 15:
        print('      ... %d more' % (len(hits) - 15))

print('TOTAL labels with English left: %d' % total)
sys.exit(1 if failed else 0)
