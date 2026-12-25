#!/usr/bin/env python3
"""Builds the files of a ready-made Sketchware project (the calculator) and encrypts them
the way the app does: AES/CBC/PKCS5 with the key and IV the app uses for project data."""
import json, os, sys
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes

KEY = b"sketchwaresecure"
OUT = sys.argv[1] if len(sys.argv) > 1 else "/tmp/template"

def enc(data: bytes) -> bytes:
    pad = 16 - (len(data) % 16)
    data = data + bytes([pad]) * pad
    c = Cipher(algorithms.AES(KEY), modes.CBC(KEY)).encryptor()
    return c.update(data) + c.finalize()

def write(path, text):
    full = os.path.join(OUT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "wb") as f:
        f.write(enc(text.encode("utf-8")))

def component(cid, ctype, index, text, text_size, width, height, gravity=0):
    return {
        "adSize": "", "adUnitId": "", "alpha": 1.0, "checked": 0, "choiceMode": 0,
        "clickable": 1, "convert": "", "customView": "", "dividerHeight": 1, "enabled": 1,
        "firstDayOfWeek": 1, "id": cid,
        "image": {"rotate": 0, "scaleType": "CENTER"},
        "indeterminate": "false", "index": index, "inject": "",
        "layout": {
            "backgroundColor": 16777215, "borderColor": -16740915, "gravity": gravity,
            "height": height, "layoutGravity": 0, "marginBottom": 8, "marginLeft": 16,
            "marginRight": 16, "marginTop": 8, "orientation": -1, "paddingBottom": 0,
            "paddingLeft": 0, "paddingRight": 0, "paddingTop": 0, "weight": 0, "weightSum": 0,
            "width": width,
        },
        # Every widget needs a parent: the screen's root layout, which the app itself supplies
        # from its default root (pro.sketchware.managers.inject.InjectRootLayoutManager, a
        # vertical LinearLayout with the id "root"). With a null parent the design editor's tree
        # builder throws a NullPointerException and the app crashes on open.
        "parent": "root", "parentType": 0,
        "max": 100, "parentAttributes": {},
        "preIndex": 0, "preParentType": 0,
        "progress": 0, "progressStyle": "?android:progressBarStyle", "scaleX": 1.0, "scaleY": 1.0,
        "spinnerMode": 1,
        "text": {
            "hint": "", "hintColor": 16777215, "imeOption": 0, "inputType": 1, "line": 0,
            "singleLine": 0, "text": text, "textColor": -16777216, "textFont": "default_font",
            "textSize": text_size, "textType": 0,
        },
        "translationX": 0.0, "translationY": 0.0, "type": ctype,
    }

SCREEN = "main"
# The component JSON carries exactly the fields the app writes for a widget it created itself: the
# app's own design file has no name/parent/preId/preParent keys, and writing them made the app
# reject every generated component and rewrite the file down to the default button.
# Sketchware names its widgets by type and number: textview1, edittext1, button1.
# Type numbers: 0 linear layout, 3 button, 4 text view, 5 edit text, 9 list view.
screens = {
    # The calculator itself.
    SCREEN: [
        component("textview1", 4, 0, "0", 28, -1, -2),
        component("edittext1", 5, 1, "", 18, -1, -2),
        component("edittext2", 5, 2, "", 18, -1, -2),
        component("button1", 3, 3, "+", 18, -1, -2),
        component("button2", 3, 4, "-", 18, -1, -2),
        component("button3", 3, 5, "×", 18, -1, -2),
        component("button4", 3, 6, "÷", 18, -1, -2),
    ],
    # A ready-made login screen: a title, two fields and a button.
    "login": [
        component("textview1", 4, 0, "تسجيل الدخول", 24, -1, -2),
        component("edittext1", 5, 1, "البريد الإلكتروني", 16, -1, -2),
        component("edittext2", 5, 2, "كلمة السر", 16, -1, -2),
        component("button1", 3, 3, "دخول", 18, -1, -2),
    ],
    # A ready-made list screen: one full-height list to fill with data.
    "list": [
        component("textview1", 4, 0, "العناصر", 22, -1, -2),
        component("listview1", 9, 1, "", 16, -1, -1),
    ],
    # A ready-made dashboard: a title and three buttons to hang sections off.
    "dashboard": [
        component("textview1", 4, 0, "لوحة التحكم", 24, -1, -2),
        component("button1", 3, 1, "الحساب", 18, -1, -2),
        component("button2", 3, 2, "الطلبات", 18, -1, -2),
        component("button3", 3, 3, "الإعدادات", 18, -1, -2),
    ],
}

# The design file is keyed by screen, not by component: one "@main.xml" line, then one JSON
# line per component of that screen. Read straight out of the closed class eC: its writer
# b(StringBuffer) appends "@" + entry.getKey() once per screen (the fab map is the only one that
# gets a suffix, "_fab"), and its reader d(xmlName) looks the list up by the screen's xml name.
# Writing one "@main.xml<componentId>" line per component made every one of them land under an
# unknown key, so the screen read back as zero views and the app rewrote the file down to the fab.
view = ""
for screen_name, screen_components in screens.items():
    view += "@%s.xml\n" % screen_name
    for c in screen_components:
        view += json.dumps(c, ensure_ascii=False, separators=(",", ":")) + "\n"

project = {
    "custom_icon": True,
    "sc_ver_code": "1",
    "my_ws_name": "الآلة الحاسبة",
    "color_accent": -10455380,
    "my_app_name": "الآلة الحاسبة",
    "sc_ver_name": "1.0",
    "sc_id": "700",
    "color_primary": -10455380,
    "color_control_highlight": -2497793,
    "color_control_normal": -10455380,
    "my_sc_reg_dt": "20261222190000",
    "sketchware_ver": 150,
    "isIconAdaptive": False,
    "my_sc_pkg_name": "com.my.calculator",
    "color_primary_dark": -10455380,
}

write("mysc/list/700/project", json.dumps(project, ensure_ascii=False, separators=(",", ":")))
# The build only copies a launcher icon when the project says it has a custom one, and without
# mipmap/ic_launcher the manifest fails with "resource mipmap/ic_launcher not found". The app
# copies resources/icons/<id>/icon.png into res/mipmap-xhdpi, so ship one, using the app's own
# launcher icon as the artwork.
ICON_SOURCE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..",
                           "app", "src", "main", "res", "mipmap-xhdpi", "ic_launcher.png")
os.makedirs(os.path.join(OUT, "resources/icons/700"), exist_ok=True)
with open(ICON_SOURCE, "rb") as f, open(os.path.join(OUT, "resources/icons/700/icon.png"), "wb") as out:
    out.write(f.read())

# The screen list the app keeps and reads back. Without it the app has no screens for the project,
# so it drops every generated component and rewrites the design file down to the default button.
screen_list = "@activity\n"
for screen_name in screens:
    screen_list += json.dumps({
        "fileName": screen_name,
        "fileType": 0,
        "keyboardSetting": 0,
        "options": 1,
        "orientation": 0,
        "theme": -1,
    }, separators=(",", ":")) + "\n"
screen_list += "@customview\n"
write("data/700/file", screen_list)
write("bak/700/file", screen_list)
# The app stores the whole project's design and logic in two files, not one per screen.
write("data/700/view", view)
write("data/700/logic", "")
write("bak/700/view", view)
write("bak/700/logic", "")
# These two are stored as plain text by the app, not encrypted.
os.makedirs(os.path.join(OUT, "data/700"), exist_ok=True)
open(os.path.join(OUT, "data/700/project_config"), "w").write('{"enable_viewbinding":"false","xml_command":"true"}')
open(os.path.join(OUT, "data/700/permission"), "w").write("")

# A second project whose package name is deliberately invalid, so the harness can reach the build
# failure path and check the Arabic build-log screen with a real compiler error. It is never the
# project a person opens first: it is named so it is obvious what it is.
BROKEN_ID = "701"
broken_project = dict(project)
broken_project["sc_id"] = BROKEN_ID
broken_project["my_ws_name"] = "مشروع فيه خطأ"
broken_project["my_app_name"] = "مشروع فيه خطأ"
broken_project["my_sc_pkg_name"] = "com.my.broken."
write("mysc/list/%s/project" % BROKEN_ID, json.dumps(broken_project, ensure_ascii=False, separators=(",", ":")))
write("data/%s/view" % BROKEN_ID, view)
write("bak/%s/view" % BROKEN_ID, view)
write("data/%s/logic" % BROKEN_ID, "")
write("bak/%s/logic" % BROKEN_ID, "")
write("data/%s/file" % BROKEN_ID, screen_list)
write("bak/%s/file" % BROKEN_ID, screen_list)
os.makedirs(os.path.join(OUT, "data/%s" % BROKEN_ID), exist_ok=True)
open(os.path.join(OUT, "data/%s/project_config" % BROKEN_ID), "w").write('{"enable_viewbinding":"false","xml_command":"true"}')
open(os.path.join(OUT, "data/%s/permission" % BROKEN_ID), "w").write("")
os.makedirs(os.path.join(OUT, "resources/icons/%s" % BROKEN_ID), exist_ok=True)
with open(ICON_SOURCE, "rb") as f, open(os.path.join(OUT, "resources/icons/%s/icon.png" % BROKEN_ID), "wb") as out:
    out.write(f.read())


# A fourth project with a single screen, clean and buildable: the ready-made screen menu needs a
# project that does not already contain the screen being added, so the CI proof can show the add,
# the untouched comparison and the running screen for real.
EMPTY_ID = "702"
empty_project = dict(project)
empty_project["sc_id"] = EMPTY_ID
empty_project["my_ws_name"] = "مشروع فاضي"
empty_project["my_app_name"] = "مشروع فاضي"
empty_project["my_sc_pkg_name"] = "com.my.empty"
empty_view = "@main.xml\n" + json.dumps(screens[SCREEN][0], ensure_ascii=False, separators=(",", ":")) + "\n"
empty_list = "@activity\n" + json.dumps({
    "fileName": SCREEN,
    "fileType": 0,
    "keyboardSetting": 0,
    "options": 1,
    "orientation": 0,
    "theme": -1,
}, separators=(",", ":")) + "\n@customview\n"
write("mysc/list/%s/project" % EMPTY_ID, json.dumps(empty_project, ensure_ascii=False, separators=(",", ":")))
write("data/%s/view" % EMPTY_ID, empty_view)
write("bak/%s/view" % EMPTY_ID, empty_view)
write("data/%s/logic" % EMPTY_ID, "")
write("bak/%s/logic" % EMPTY_ID, "")
write("data/%s/file" % EMPTY_ID, empty_list)
write("bak/%s/file" % EMPTY_ID, empty_list)
os.makedirs(os.path.join(OUT, "data/%s" % EMPTY_ID), exist_ok=True)
open(os.path.join(OUT, "data/%s/project_config" % EMPTY_ID), "w").write('{"enable_viewbinding":"false","xml_command":"true"}')
open(os.path.join(OUT, "data/%s/permission" % EMPTY_ID), "w").write("")
os.makedirs(os.path.join(OUT, "resources/icons/%s" % EMPTY_ID), exist_ok=True)
with open(ICON_SOURCE, "rb") as f, open(os.path.join(OUT, "resources/icons/%s/icon.png" % EMPTY_ID), "wb") as out:
    out.write(f.read())

# A fifth project, built to answer one question: what does an app made by Sketchware do when the
# permission it asked for is denied? It carries the permission block and a call that opens the
# camera, so the generated code asks first and then touches the guarded resource regardless.
PERM_ID = "703"
perm_project = dict(project)
perm_project["sc_id"] = PERM_ID
perm_project["my_ws_name"] = "مشروع صلاحية"
perm_project["my_app_name"] = "مشروع صلاحية"
perm_project["my_sc_pkg_name"] = "com.my.permsample"
perm_logic = {
    "main.xml": {
        "onCreate_onCreate": [
            {
                "color": -1, "id": "b1", "nextBlock": 1, "opCode": "addPermission",
                "parameters": ["CAMERA"], "spec": "", "subStack1": -1, "subStack2": -1,
                "type": " ", "typeName": "",
            },
            {
                "color": -1, "id": "b2", "nextBlock": -1, "opCode": "addSourceDirectly",
                "parameters": ["android.hardware.Camera.open();"], "spec": "",
                "subStack1": -1, "subStack2": -1, "type": " ", "typeName": "",
            },
        ]
    }
}
perm_view = "@main.xml\n" + json.dumps(screens[SCREEN][0], ensure_ascii=False, separators=(",", ":")) + "\n"
perm_list = "@activity\n" + json.dumps({
    "fileName": SCREEN,
    "fileType": 0,
    "keyboardSetting": 0,
    "options": 1,
    "orientation": 0,
    "theme": -1,
}, separators=(",", ":")) + "\n@customview\n"
write("mysc/list/%s/project" % PERM_ID, json.dumps(perm_project, ensure_ascii=False, separators=(",", ":")))
write("data/%s/view" % PERM_ID, perm_view)
write("bak/%s/view" % PERM_ID, perm_view)
write("data/%s/logic" % PERM_ID, json.dumps(perm_logic, ensure_ascii=False, separators=(",", ":")))
write("bak/%s/logic" % PERM_ID, json.dumps(perm_logic, ensure_ascii=False, separators=(",", ":")))
write("data/%s/file" % PERM_ID, perm_list)
write("bak/%s/file" % PERM_ID, perm_list)
os.makedirs(os.path.join(OUT, "data/%s" % PERM_ID), exist_ok=True)
open(os.path.join(OUT, "data/%s/project_config" % PERM_ID), "w").write('{"enable_viewbinding":"false","xml_command":"true"}')
open(os.path.join(OUT, "data/%s/permission" % PERM_ID), "w").write("")
os.makedirs(os.path.join(OUT, "resources/icons/%s" % PERM_ID), exist_ok=True)
with open(ICON_SOURCE, "rb") as f, open(os.path.join(OUT, "resources/icons/%s/icon.png" % PERM_ID), "wb") as out:
    out.write(f.read())

print("written to", OUT)
