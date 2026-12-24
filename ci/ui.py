#!/usr/bin/env python3
"""Tiny adb/uiautomator helper used by ci/palette.sh.

Subcommands:
  dump <out.xml>            dump the current window hierarchy, print visible texts
  shot <out.png>            screencap
  tap <regex>               tap the best node whose text / content-desc / resource-id matches
  taprid <regex>            same but resource-id only
  type <text>               focus-free text input (spaces escaped)
  key <keycode>             send a key event
  wait <regex> [tries]      poll dump until a node matches, then print OK
Exit codes: 0 found/done, 1 not found.
"""
import re
import subprocess
import sys
import time


def sh(cmd):
    return subprocess.run(cmd, shell=True, capture_output=True, text=True).stdout


def dump_xml():
    for _ in range(4):
        sh("adb shell uiautomator dump /sdcard/_ui.xml")
        xml = sh("adb shell cat /sdcard/_ui.xml")
        if "<hierarchy" in xml:
            return xml
        time.sleep(1)
    return ""


def nodes(xml):
    out = []
    for m in re.finditer(r"<node[^>]*>", xml):
        tag = m.group(0)

        def attr(name):
            mm = re.search(r'\b%s="([^"]*)"' % name, tag)
            return mm.group(1) if mm else ""

        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', tag)
        if not b:
            continue
        x1, y1, x2, y2 = map(int, b.groups())
        out.append({
            "text": attr("text"),
            "desc": attr("content-desc"),
            "rid": attr("resource-id"),
            "cls": attr("class"),
            "clickable": attr("clickable"),
            "bounds": (x1, y1, x2, y2),
        })
    return out


def area(n):
    x1, y1, x2, y2 = n["bounds"]
    return max(1, (x2 - x1) * (y2 - y1))


def find(xml, pattern, fields=("text", "desc", "rid")):
    rx = re.compile(pattern)
    cands = []
    for n in nodes(xml):
        for f in fields:
            if n[f] and rx.search(n[f]):
                cands.append(n)
                break
    if not cands:
        return None
    # prefer clickable, then the smallest hit (innermost view for the same label)
    cands.sort(key=lambda n: (n["clickable"] != "true", area(n)))
    return cands[0]


def tap(n):
    x1, y1, x2, y2 = n["bounds"]
    x, y = (x1 + x2) // 2, (y1 + y2) // 2
    sh("adb shell input tap %d %d" % (x, y))
    print("TAPPED %r rid=%s at %d,%d" % (n["text"] or n["desc"], n["rid"], x, y))


def texts(xml):
    seen = []
    for n in nodes(xml):
        label = n["text"] or n["desc"]
        if label:
            seen.append("%s%s" % (label, " [" + n["rid"] + "]" if n["rid"] else ""))
    return seen


def main():
    cmd = sys.argv[1]
    arg = sys.argv[2] if len(sys.argv) > 2 else ""
    if cmd == "dump":
        xml = dump_xml()
        if arg:
            open(arg, "w", encoding="utf-8").write(xml)
        for t in texts(xml):
            print("TXT", t)
        sys.exit(0 if xml else 1)
    if cmd == "shot":
        sh("adb exec-out screencap -p > %s" % arg)
        sys.exit(0)
    if cmd in ("tap", "taprid"):
        fields = ("rid",) if cmd == "taprid" else ("text", "desc", "rid")
        xml = dump_xml()
        n = find(xml, arg, fields)
        if not n:
            print("NOTFOUND %s" % arg)
            sys.exit(1)
        tap(n)
        sys.exit(0)
    if cmd == "tapin":
        # tap the topmost clickable descendant inside the container whose resource-id matches arg
        xml = dump_xml()
        box = find(xml, arg, ("rid",))
        if not box:
            print("NOTFOUND container %s" % arg)
            sys.exit(1)
        x1, y1, x2, y2 = box["bounds"]
        inside = []
        for n in nodes(xml):
            if n["clickable"] != "true":
                continue
            cx = (n["bounds"][0] + n["bounds"][2]) // 2
            cy = (n["bounds"][1] + n["bounds"][3]) // 2
            if x1 <= cx <= x2 and y1 <= cy <= y2:
                inside.append(n)
        if not inside:
            print("NOTFOUND clickable inside %s" % arg)
            sys.exit(1)
        inside.sort(key=lambda n: (n["bounds"][1], n["bounds"][0]))
        tap(inside[0])
        sys.exit(0)
    if cmd == "taprow":
        # Tap the nth text row in a dump, counted top to bottom. Used for dialogs whose rows are
        # lists of Arabic block names, where matching by text is not practical.
        xml = open(sys.argv[2], encoding="utf-8").read()
        index = int(sys.argv[3])
        rows = [n for n in nodes(xml) if n["text"].strip()]
        rows.sort(key=lambda n: (n["bounds"][1], n["bounds"][0]))
        if index >= len(rows):
            print("NOTFOUND row %d of %d" % (index, len(rows)))
            sys.exit(1)
        tap(rows[index])
        sys.exit(0)
    if cmd == "dismiss":
        # Clear an "isn't responding" system dialog, which otherwise eats every later tap.
        for _ in range(3):
            xml = dump_xml()
            # "Close app" actually clears the dialog; "Wait" leaves a frozen launcher behind.
            n = find(xml, r'aerr_close|Close app|إغلاق التطبيق', ("rid", "text"))
            if not n:
                print("NO_ANR")
                sys.exit(0)
            tap(n)
            time.sleep(3)
        print("DISMISSED")
        sys.exit(0)
    if cmd == "longpress":
        # Press and hold the node whose text or content description matches, at its own centre.
        n = find(dump_xml(), arg, ("text", "desc"))
        if not n:
            print("NOTFOUND %s" % arg)
            sys.exit(1)
        x1, y1, x2, y2 = n["bounds"]
        cx, cy = (x1 + x2) // 2, (y1 + y2) // 2
        sh("adb shell input swipe %d %d %d %d 900" % (cx, cy, cx, cy))
        print("LONGPRESSED %s" % arg)
        sys.exit(0)
    if cmd == "type":
        sh("adb shell input text '%s'" % arg.replace(" ", "%s"))
        sys.exit(0)
    if cmd == "key":
        sh("adb shell input keyevent %s" % arg)
        sys.exit(0)
    if cmd == "wait":
        tries = int(sys.argv[3]) if len(sys.argv) > 3 else 10
        for _ in range(tries):
            if find(dump_xml(), arg):
                print("OK %s" % arg)
                sys.exit(0)
            time.sleep(2)
        print("TIMEOUT %s" % arg)
        sys.exit(1)
    print("unknown subcommand %s" % cmd)
    sys.exit(2)


if __name__ == "__main__":
    main()
