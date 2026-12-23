#!/usr/bin/env python3
"""Prints the package name of the project the ready-screen route just made."""
import json
import os

p = 'rs/new-project.txt'
print(json.load(open(p, encoding='utf-8'))['my_sc_pkg_name'] if os.path.exists(p) else '')
