#!/usr/bin/env python3
"""Reads the design file and screen list of the project the ready-screen route just made.

The design file is keyed by screen: a line "@main.xml" then one JSON object per component. The
screen list file is keyed the same way with "@activity" / "@customview" sections. Both were pulled
off the device and decrypted by ci/ready_screen.sh before this runs.
"""
import json
import os


def sections(path):
    out, key = {}, None
    if not os.path.exists(path):
        return out
    for line in open(path, encoding='utf-8', errors='ignore'):
        line = line.rstrip('\n')
        if line.startswith('@'):
            key = line[1:]
            out[key] = []
        elif key and line.strip():
            out[key].append(line)
    return out


new = sections('rs/new-view.txt')
print('screens in the new project:', list(new.keys()))
print('screen count:', len(new))
print('main component count:', len(new.get('main.xml', [])))

texts = []
for line in new.get('main.xml', []):
    try:
        texts.append(json.loads(line).get('text', {}).get('text', ''))
    except Exception:
        texts.append('<unparsed>')
print('component texts on main:', texts)

files = sections('rs/new-file.txt')
activities = []
for line in files.get('activity', []):
    try:
        activities.append(json.loads(line).get('fileName', ''))
    except Exception:
        activities.append('<unparsed>')
print('activity list:', activities)
