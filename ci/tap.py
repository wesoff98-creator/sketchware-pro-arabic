import re, sys
path, *labels = sys.argv[1:]
xml = open(path, encoding='utf-8', errors='ignore').read()
for label in labels:
    m = re.search(r'text="%s"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"' % re.escape(label), xml)
    if m:
        a, b, c, d = map(int, m.groups())
        print((a + c) // 2, (b + d) // 2)
        sys.exit(0)
sys.exit(1)
