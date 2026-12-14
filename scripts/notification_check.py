"""Capture the player notification with and without cover art, in a light and a dark theme.

The colour of a MediaStyle notification comes from its large icon, so the case that matters is the
one with no artwork at all. Each case starts playback from a file uri, opens the shade and records
both the screenshot and the notification's own colour field.
"""
import re
import subprocess
import time
import xml.etree.ElementTree as ET

ADB = "adb"
PKG = "maro.player"
ACTIVITY = PKG + "/com.github.anrimian.musicplayer.ui.main.external_player.ExternalPlayerActivity"
OUT = "out"
FILES = [("no-cover", "plain"), ("cover", "covered")]
MODES = [("light", "no"), ("dark", "yes")]


def log(*a):
    print(*a)
    import sys
    sys.stdout.flush()


def adb(*args, timeout=180):
    return subprocess.run([ADB] + list(args), capture_output=True, timeout=timeout)


def nodes():
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml", timeout=120)
    raw = adb("exec-out", "cat", "/sdcard/ui.xml", timeout=120).stdout.decode("utf-8", "replace")
    start = raw.find("<hierarchy")
    if start < 0:
        return []
    raw = raw[start:]
    try:
        root = ET.fromstring(raw)
    except ET.ParseError:
        end = raw.rfind("</node>")
        if end <= 0:
            return []
        try:
            root = ET.fromstring(raw[: end + len("</node>")] + "</hierarchy>")
        except ET.ParseError:
            return []
    out = []
    for n in root.iter("node"):
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n.get("bounds") or "")
        if m:
            x1, y1, x2, y2 = (int(v) for v in m.groups())
            out.append(((n.get("text") or "").strip() or (n.get("content-desc") or "").strip(),
                        (x1 + x2) // 2, (y1 + y2) // 2))
    return out


def tap_words(words):
    for label, cx, cy in nodes():
        low = label.lower()
        if low and any(w in low for w in words):
            adb("shell", "input", "tap", str(cx), str(cy))
            return label
    return None


def shot(name):
    data = adb("exec-out", "screencap", "-p", timeout=180).stdout
    if len(data) > 1000:
        open("%s/%s.png" % (OUT, name), "wb").write(data)
        log("  shot %s (%d bytes)" % (name, len(data)))


def notification_colors(tag):
    raw = adb("shell", "dumpsys", "notification", "--noredact", timeout=120).stdout.decode("utf-8", "replace")
    lines = raw.splitlines()
    keep = []
    for i, line in enumerate(lines):
        if PKG in line:
            block = lines[max(0, i - 4): i + 24]
            keep.extend(l.strip() for l in block if re.search(r"color|largeIcon|isColorized|channel", l))
    text = "\n".join(keep[:40])
    open("%s/notification-%s.txt" % (OUT, tag), "w").write(text)
    for line in keep[:12]:
        log("  %s" % line)


def main():
    adb("shell", "settings", "put", "global", "hide_error_dialogs", "1")
    for mode_name, night in MODES:
        adb("shell", "cmd", "uimode", "night", night)
        time.sleep(2)
        for case_name, fname in FILES:
            tag = "%s-%s" % (mode_name, case_name)
            log("== %s" % tag)
            adb("shell", "am", "force-stop", PKG)
            adb("shell", "cmd", "statusbar", "collapse")
            time.sleep(2)
            adb("shell", "am", "start", "-a", "android.intent.action.VIEW",
                "-d", "file:///sdcard/Music/%s.mp3" % fname, "-t", "audio/mpeg", "-n", ACTIVITY)
            time.sleep(8)
            tapped = tap_words(["play", "listen", "open", "confirm"])
            if tapped:
                log("  tapped: %s" % tapped)
                time.sleep(6)
            notification_colors(tag)
            adb("shell", "cmd", "statusbar", "expand-notifications")
            time.sleep(4)
            shot("notif-%s" % tag)
            for label, _, _ in nodes()[:14]:
                if label:
                    log("  shade text: %s" % label)
            adb("shell", "cmd", "statusbar", "collapse")
    log("== done")


main()
