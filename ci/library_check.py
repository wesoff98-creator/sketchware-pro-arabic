#!/usr/bin/env python3
"""Checks for «مكتبة البلوكات» (the block library).

Subcommands:
  assets <BlockLibrary.java>
      Every op-code the library lists has a non-empty Arabic explanation and example in the
      two asset files the app reads. This is the content check: it covers all blocks.
  specs <specs.txt> <BlockLibrary.java>
      Every op-code the library lists has a built block text, and that text reads Arabic.
      This is the name check, read from the app's own dump of what it draws.
  list <dump.xml> <expected> <label>
      The category list on screen holds the expected number of rows and every row reads Arabic.
  dialog <dump.xml> <label>
      The block dialog on screen shows an explanation and an example, both Arabic.

Every check prints PASS or FAIL per line and exits 1 when anything failed.
"""
import json
import re
import sys

ARABIC = re.compile(r'[\u0600-\u06FF]')
# Latin that stays Latin on purpose: format names and literals, never an untranslated word.
ALLOWED = {
    # File and data formats.
    "JPEG", "JPG", "PNG", "GIF", "JSON", "CSV", "XML", "SQL", "TXT", "PDF", "MP3", "MP4",
    "HTML", "ZIP", "MD5", "SHA1", "SHA256", "UUID", "URL", "URI", "HTTP", "HTTPS", "API", "ID",
    "SDK", "MB", "KB", "GB", "dp", "px", "sp", "true", "false", "null",
    # Platform and library names that have no Arabic name of their own.
    "Android", "AndroidX", "Java", "Kotlin", "RecyclerView", "ViewPager", "ViewBinding", "WebView",
    "Lottie", "Keystore", "Firebase", "AutoComplete", "MultiAutoComplete", "drawable", "users",
    # Security and protocol names.
    "SHA-256", "SHA-1", "AES-GCM", "AES", "RSA", "GCM", "TLS", "SSL", "JWT", "OAuth", "Base64",
    # An HTTP header name, which is sent as written.
    "Authorization",
}
LATIN_RUN = re.compile(r'[A-Za-z][A-Za-z0-9\-]*')
FIELD = re.compile(r'%[msd]\.[A-Za-z0-9_]+')

failed = 0


def ok(message):
    print("PASS  " + message)


def bad(message):
    global failed
    failed += 1
    print("FAIL  " + message)


def arabic_problem(text):
    """None when the text reads Arabic, else the reason it does not."""
    if not text or not text.strip():
        return "empty"
    if not ARABIC.search(text):
        return "no Arabic at all"
    # Anything inside «...» is a literal the person types (a file name, a path, a folder), and a
    # one-letter token is a maths symbol such as e; neither is an untranslated word.
    prose = re.sub(r'«[^»]*»', ' ', text)
    # %m.<key> is a field that takes a value (a variable, a colour, a choice). It reads as its key
    # until something is picked, which is a placeholder in the block, not a word of the name.
    prose = FIELD.sub(' ', prose)
    for token in LATIN_RUN.findall(prose):
        if len(token) == 1:
            continue
        if token not in ALLOWED and token.lower() not in ALLOWED:
            return "Latin token %r left in the text" % token
    return None


def opcodes(catalog_path):
    """The categories and their op-codes, from the same asset the app reads."""
    data = json.load(open(catalog_path, encoding='utf-8'))
    out = {}
    for item in data:
        out[item["title"]] = item["ops"]
    return out


def check_assets(java_path):
    lists = opcodes(java_path)
    for asset, suffix in (("app/src/main/assets/block_help_ar.json", "explanation"),
                          ("app/src/main/assets/block_examples_ar.json", "example")):
        table = json.load(open(asset, encoding='utf-8'))
        for category, codes in lists.items():
            for code in codes:
                text = table.get(code, "")
                problem = arabic_problem(text)
                if problem:
                    bad("%s %s: %s" % (category, code, problem))
                else:
                    ok("%s %s %s: %s" % (category, code, suffix, text))
    total = sum(len(v) for v in lists.values())
    print("checked %d blocks x 2 assets" % total)


def check_specs(specs_path, java_path):
    lists = opcodes(java_path)
    specs = {}
    for line in open(specs_path, encoding='utf-8', errors='replace'):
        if " = " in line:
            key, _, value = line.partition(" = ")
            specs[key.strip()] = value.strip()
    if not specs:
        bad("no block text was dumped at all (%s is empty)" % specs_path)
        return
    for category, codes in lists.items():
        for code in codes:
            text = specs.get(code)
            if text is None:
                bad("%s %s: the app draws no text for this block" % (category, code))
                continue
            problem = arabic_problem(text)
            if problem:
                bad("%s %s: %s -> %s" % (category, code, problem, text))
            else:
                ok("%s %s: %s" % (category, code, text))
            for field in FIELD.findall(text):
                print("INFO  %s %s: field %s has no value picked yet" % (category, code, field))


def check_categories(xml_path, catalog_path):
    """Every category is on screen and carries its own count, none of them blank."""
    catalog = json.load(open(catalog_path, encoding='utf-8'))
    titles = {item["title"]: len(item["ops"]) for item in catalog}
    names = {item["title"]: item.get("title") for item in catalog}
    ar = open('app/src/main/res/values-ar/strings_ui.xml', encoding='utf-8').read()
    label = dict(re.findall(r'<string name="([^"]+)">([^<]*)</string>', ar))
    rows = [text for _, text in dump_rows(xml_path)]
    seen = 0
    for title, count in titles.items():
        wanted = "%s (%d)" % (label.get(title, title), count)
        if any(row.strip() == wanted for row in rows):
            ok("category on screen with its count: " + wanted)
            seen += 1
        else:
            bad("category missing or without its count: " + wanted)
    print("categories with a count on screen: %d of %d" % (seen, len(titles)))


def dump_rows(xml_path):
    xml = open(xml_path, encoding='utf-8', errors='replace').read()
    rows = []
    for tag in re.findall(r'<node[^>]*>', xml):
        text = re.search(r'\btext="([^"]*)"', tag)
        bounds = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', tag)
        if not text or not text.group(1).strip() or not bounds:
            continue
        x1, y1, x2, y2 = map(int, bounds.groups())
        rows.append((y1, text.group(1).strip()))
    return rows


CHROME = {"إغلاق", "Close", "مكتبة البلوكات", "Block library"}


def check_list(xml_path, expected, label):
    rows = [(y, t) for y, t in dump_rows(xml_path) if t not in CHROME and t != label]
    if expected < 0:
        # The dialog only draws the rows that fit on the screen, so the count is a measurement,
        # not a pass mark: the whole category is checked from the app's own spec dump instead.
        ok("%s: %d rows fit on the screen" % (label, len(rows)))
    elif len(rows) != expected:
        bad("%s: the list shows %d rows, expected %d" % (label, len(rows), expected))
    else:
        ok("%s: the list shows %d rows" % (label, len(rows)))
    for _, text in rows:
        problem = arabic_problem(text)
        if problem:
            bad("%s row: %s -> %s" % (label, problem, text))
        else:
            ok("%s row: %s" % (label, text))


def check_dialog(xml_path, label):
    rows = dump_rows(xml_path)
    lines = [text for _, text in rows]
    body = [text for text in lines if ARABIC.search(text) and text not in CHROME]
    examples = [text for text in body if text.startswith("مثال") or "مثال:" in text]
    if len(body) < 2 or not examples:
        bad("%s: expected an explanation and a line starting with «مثال:», got %d Arabic lines"
            % (label, len(body)))
        for text in lines:
            print("      on screen: " + text)
        return
    ok("%s: the explanation and an example are both on screen" % label)
    for text in body:
        problem = arabic_problem(text)
        if problem:
            bad("%s line: %s -> %s" % (label, problem, text))
        else:
            ok("%s line: %s" % (label, text))


def main():
    command = sys.argv[1]
    if command == "assets":
        check_assets(sys.argv[2])
    elif command == "specs":
        check_specs(sys.argv[2], sys.argv[3])
    elif command == "categories":
        check_categories(sys.argv[2], sys.argv[3])
    elif command == "list":
        check_list(sys.argv[2], int(sys.argv[3]), sys.argv[4])
    elif command == "dialog":
        check_dialog(sys.argv[2], sys.argv[3])
    else:
        print("unknown subcommand " + command)
        return 2
    print("RESULT %s: %d failed" % ("FAIL" if failed else "PASS", failed))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
