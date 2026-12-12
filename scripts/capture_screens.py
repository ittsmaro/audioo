#!/usr/bin/env python3
"""Walk the Audioo 1.0.3 build on an emulator and screenshot every screen.

Taps are found by visible text from a uiautomator dump instead of fixed coordinates, so the
script survives small layout changes. Every step also writes the texts that were on screen to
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


def adb(*args, timeout=120):
    return subprocess.run(["adb", *args], capture_output=True, text=True, timeout=timeout)


def sh(cmd, timeout=120):
    return subprocess.run(cmd, shell=True, capture_output=True, text=True, timeout=timeout)


def shot(name):
    counter["n"] += 1
    path = os.path.join(OUT, f"{counter['n']:02d}-{name}.png")
    with open(path, "wb") as f:
        f.write(adb("exec-out", "screencap", "-p").stdout if False else subprocess.run(
            ["adb", "exec-out", "screencap", "-p"], capture_output=True).stdout)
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
                f.write(f"{n['text']!r:60s} desc={n['desc']!r:40s} at ({n['cx']},{n['cy']}) clickable={n['clickable']}\n")
    print(f"[dump] {path} ({len(ns)} nodes)")
    return ns


def tap_text(*candidates, required=True, wait=1.2):
    """Tap the first node whose text or content-desc matches one of the candidates."""
    for attempt in range(3):
        ns = nodes()
        for cand in candidates:
            low = cand.lower()
            for n in ns:
                if low == (n["text"] or "").lower() or low == (n["desc"] or "").lower():
                    print(f"[tap] {cand!r} at ({n['cx']},{n['cy']})")
                    adb("shell", "input", "tap", str(n["cx"]), str(n["cy"]))
                    time.sleep(wait)
                    return True
        time.sleep(1.0)
    if required:
        print(f"[miss] none of {candidates} on screen")
    return False


def tap_contains(*candidates, required=True, wait=1.2):
    for attempt in range(3):
        ns = nodes()
        for cand in candidates:
            low = cand.lower()
            for n in ns:
                if low in (n["text"] or "").lower() or low in (n["desc"] or "").lower():
                    print(f"[tap~] {cand!r} at ({n['cx']},{n['cy']})")
                    adb("shell", "input", "tap", str(n["cx"]), str(n["cy"]))
                    time.sleep(wait)
                    return True
        time.sleep(1.0)
    if required:
        print(f"[miss~] none of {candidates} on screen")
    return False


def back(times=1, wait=1.0):
    for _ in range(times):
        adb("shell", "input", "keyevent", "4")
        time.sleep(wait)


def open_drawer():
    return tap_text("Open drawer", "Open navigation drawer", required=False)


def step(name, fn):
    print(f"\n=== {name} ===")
    try:
        fn()
    except Exception as exc:  # keep walking; the screenshots show where it stopped
        print(f"[error] {name}: {exc}")


def main():
    adb("shell", "am", "force-stop", PKG)
    time.sleep(1)
    adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(12)
    dump_texts("start")
    shot("library-songs")
    print("done: first pass")
    return 0


if __name__ == "__main__":
    sys.exit(main())
