
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

ADB = "adb"
PKG = "maro.player"
ACTIVITY = PKG + "/com.github.anrimian.musicplayer.ui.main.external_player.ExternalPlayerActivity"
OUT = "out"


def log(*a):
    print(*a)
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


def record(tag):
    raw = adb("shell", "dumpsys", "notification", "--noredact", timeout=120).stdout.decode("utf-8", "replace")
    lines = raw.splitlines()
    keep = []
    for i, line in enumerate(lines):
        if PKG in line:
            keep.extend(l.strip() for l in lines[max(0, i - 2): i + 22]
                        if re.search(r"color=|colorized|largeIcon|channel=", l))
    open("%s/notification-%s.txt" % (OUT, tag), "w").write("\n".join(keep[:40]))
    for line in keep[:8]:
        log("  %s" % line)
    adb("shell", "cmd", "statusbar", "expand-notifications")
    time.sleep(4)
    shot("notif-%s" % tag)
    adb("shell", "cmd", "statusbar", "collapse")
    time.sleep(1)


def play(file_name, wait=10):
    adb("shell", "am", "start", "-a", "android.intent.action.VIEW",
        "-d", "file:///sdcard/Music/%s.mp3" % file_name, "-t", "audio/mpeg", "-n", ACTIVITY)
    time.sleep(wait)
    tapped = tap_words(["play", "listen", "open", "confirm"])
    if tapped:
        log("  tapped: %s" % tapped)
        time.sleep(8)


def stop_app():
    adb("shell", "am", "force-stop", PKG)
    adb("shell", "cmd", "statusbar", "collapse")
    time.sleep(3)


def main():
    adb("shell", "settings", "put", "global", "hide_error_dialogs", "1")

    log("== state 1: no cover from a clean start")
    stop_app()
    play("plain")
    record("1-no-cover-clean")

    log("== state 2: cover, then no cover in the same session")
    play("covered")
    record("2a-cover")
    play("plain", wait=8)
    record("2b-no-cover-after-cover")

    log("== state 3: cover, app killed, then no cover")
    play("covered")
    record("3a-cover")
    stop_app()
    play("plain")
    record("3b-no-cover-after-restart")

    log("== done")


main()
