#!/usr/bin/env python3
"""Walk the Audioo 1.0.3 build on an emulator and screenshot every screen.

Taps are found by visible text from a uiautomator dump instead of fixed coordinates, so the
script survives small layout changes. Every step writes the texts that were on screen to
ui-<step>.txt, so a miss can be diagnosed from the artifacts alone.
"""
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG = os.environ.get("AUDIOO_PKG", "maro.player")
OUT = os.environ.get("SHOTS_DIR", "screenshots")
os.makedirs(OUT, exist_ok=True)

counter = {"n": 0}
misses = []


def adb(*args, timeout=180):
    return subprocess.run(["adb", *args], capture_output=True, text=True, timeout=timeout)


def shot(name):
    counter["n"] += 1
    path = os.path.join(OUT, f"{counter['n']:02d}-{name}.png")
    data = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True).stdout
    with open(path, "wb") as f:
        f.write(data)
    print(f"[shot] {path}")
    return path


def nodes():
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    raw = subprocess.run(["adb", "exec-out", "cat", "/sdcard/ui.xml"], capture_output=True).stdout
    try:
        root = ET.fromstring(raw)
    except ET.ParseError:
        return []
    out = []
    for n in root.iter("node"):
        text = (n.get("text") or "").strip()
        desc = (n.get("content-desc") or "").strip()
        bounds = n.get("bounds") or ""
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
        if not m:
            continue
        x1, y1, x2, y2 = map(int, m.groups())
        out.append({
            "text": text, "desc": desc,
            "cx": (x1 + x2) // 2, "cy": (y1 + y2) // 2,
            "cls": n.get("class"), "clickable": n.get("clickable") == "true",
        })
    return out


def dump_texts(step):
    ns = nodes()
    path = os.path.join(OUT, f"ui-{counter['n']:02d}-{step}.txt")
    with open(path, "w", encoding="utf-8") as f:
        for n in ns:
            if n["text"] or n["desc"]:
                f.write(f"{n['text']!r:55s} desc={n['desc']!r:35s} at ({n['cx']},{n['cy']}) clickable={n['clickable']}\n")
    return ns


def tap_text(*candidates, required=True, wait=1.5, exact=True):
    for _ in range(3):
        ns = nodes()
        for cand in candidates:
            low = cand.lower()
            for n in ns:
                t, d = (n["text"] or "").lower(), (n["desc"] or "").lower()
                if (exact and (low == t or low == d)) or (not exact and (low in t or low in d)):
                    print(f"[tap] {cand!r} at ({n['cx']},{n['cy']})")
                    adb("shell", "input", "tap", str(n["cx"]), str(n["cy"]))
                    time.sleep(wait)
                    return True
        time.sleep(1.0)
    print(f"[miss] {candidates}")
    misses.append(candidates[0])
    return False


def tap_contains(*candidates, required=True, wait=1.5):
    return tap_text(*candidates, required=required, wait=wait, exact=False)


def tap_row_containing(*candidates, wait=1.5):
    """Tap a list row whose text contains the candidate (settings rows carry title + summary)."""
    ns = nodes()
    for cand in candidates:
        low = cand.lower()
        for n in ns:
            if low in (n["text"] or "").lower():
                print(f"[tap-row] {cand!r} at ({n['cx']},{n['cy']})")
                adb("shell", "input", "tap", str(n["cx"]), str(n["cy"]))
                time.sleep(wait)
                return True
    print(f"[miss-row] {candidates}")
    misses.append(candidates[0])
    return False


def back(times=1, wait=1.2):
    for _ in range(times):
        adb("shell", "input", "keyevent", "4")
        time.sleep(wait)


def launch():
    adb("shell", "am", "force-stop", PKG)
    time.sleep(1)
    adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(10)


def open_drawer():
    return tap_text("Open drawer", "Open navigation drawer", "Show navigation drawer",
                    "Navigate up", required=False)


def main():
    launch()
    dump_texts("library")
    shot("library")

    # Library sections
    for label, name in [("Folders", "library-folders"), ("Albums", "library-albums"),
                        ("Artists", "library-artists"), ("Genres", "library-genres"),
                        ("Songs", "library-songs-again")]:
        if tap_text(label, required=False):
            time.sleep(1.5)
            dump_texts(name)
            shot(name)

    # Drawer
    if open_drawer():
        dump_texts("drawer")
        shot("drawer")
        if tap_text("Playlists", "Playlists", required=False):
            time.sleep(2)
            dump_texts("playlists")
            shot("playlists")
        open_drawer()
        if tap_text("About", required=False):
            time.sleep(1.5)
            dump_texts("about")
            shot("about")
        open_drawer()
        if tap_text("Settings", required=False):
            time.sleep(2)
            dump_texts("settings")
            shot("settings")
            # Settings sub screens
            for label, name in [("Display", "settings-display"), ("Library", "settings-library"),
                                ("Playing", "settings-playing"), ("Headset", "settings-headset")]:
                if tap_row_containing(label, required=False):
                    time.sleep(1.5)
                    dump_texts(name)
                    shot(name)
                    back()
            # Theme screen
            if tap_row_containing("Theme", required=False):
                time.sleep(1.5)
                dump_texts("settings-themes")
                shot("settings-themes")
                back()
            # Language chooser lives under Display
            if tap_row_containing("Display", required=False):
                time.sleep(1.5)
                if tap_row_containing("Language", required=False):
                    time.sleep(1.5)
                    dump_texts("language-dialog")
                    shot("language-dialog")
                    back()
                back()
            back()

    # Player: play something from the library and open the player screen
    open_drawer()
    tap_text("Library", required=False)
    time.sleep(1.5)
    ns = nodes()
    row = None
    for n in ns:
        if n["clickable"] and n["cy"] > 400:
            row = n
            break
    if row:
        print(f"[tap] first list row at ({row['cx']},{row['cy']})")
        adb("shell", "input", "tap", str(row["cx"]), str(row["cy"]))
        time.sleep(4)
        dump_texts("after-row-tap")
        shot("after-row-tap")
        # mini player sits at the bottom; tap it to open the player screen
        size = adb("shell", "wm", "size").stdout
        m = re.search(r"(\d+)x(\d+)", size or "")
        if m:
            w, h = int(m.group(1)), int(m.group(2))
            adb("shell", "input", "tap", str(w // 2), str(h - 120))
            time.sleep(3)
            dump_texts("player")
            shot("player")
            # overflow menu on the player
            if tap_text("More options", "Open current song menu", required=False):
                time.sleep(1.5)
                dump_texts("player-menu")
                shot("player-menu")
                if tap_text("Lyrics", required=False):
                    time.sleep(2)
                    dump_texts("lyrics")
                    shot("lyrics")
                    back()
                tap_text("More options", "Open current song menu", required=False)
                if tap_text("Play queue", "Queue", required=False):
                    time.sleep(2)
                    dump_texts("queue")
                    shot("queue")
                    back()
                tap_text("More options", "Open current song menu", required=False)
                if tap_text("Edit tags", required=False):
                    time.sleep(3)
                    dump_texts("tag-editor")
                    shot("tag-editor")
                    back(2)
                else:
                    back()

    # Dark mode: the app follows the system by default
    adb("shell", "cmd", "uimode", "night", "yes")
    time.sleep(3)
    launch()
    time.sleep(4)
    dump_texts("dark-library")
    shot("dark-library")
    adb("shell", "cmd", "uimode", "night", "no")
    time.sleep(2)

    with open(os.path.join(OUT, "misses.txt"), "w") as f:
        f.write("\n".join(misses) + "\n")
    print("misses:", misses)
    print("done")
    return 0


if __name__ == "__main__":
    sys.exit(main())
