import re, sys
path, *labels = sys.argv[1:]
xml = open(path, encoding='utf-8', errors='ignore').read()
bounds = r'[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"'
for attr in ('text', 'content-desc'):
    for label in labels:
        m = re.search(r'%s="%s"%s' % (attr, re.escape(label), bounds), xml)
        if m:
            a, b, c, d = map(int, m.groups())
            print((a + c) // 2, (b + d) // 2)
            sys.exit(0)
sys.exit(1)
