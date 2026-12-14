"""Print the run's screenshots into the log as small text, with a hash to check them by.

Nothing is uploaded: the repository is public, so the picture travels in the log only.
"""
import base64
import glob
import hashlib
import os

from PIL import Image

for src in sorted(glob.glob("out/notif-*.png")):
    name = os.path.basename(src)[:-4]
    dst = "out/%s.small.jpg" % name
    im = Image.open(src).convert("RGB")
    if im.width > 420:
        im = im.resize((420, round(im.height * 420 / im.width)), Image.LANCZOS)
    im.save(dst, "JPEG", quality=62, optimize=True)
    data = open(dst, "rb").read()
    print("shot %s bytes=%d sha256=%s" % (name, len(data), hashlib.sha256(data).hexdigest()))
    b64 = base64.b64encode(data).decode()
    for i in range(0, len(b64), 96):
        print(b64[i:i + 96])
    print("shot-end %s" % name)
