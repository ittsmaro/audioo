#!/usr/bin/env python3
"""Write a USLT (unsynchronised lyrics) frame into an mp3 so the lyrics screen has content."""
import sys
from mutagen.id3 import ID3, USLT

path = sys.argv[1]
tags = ID3(path)
tags.delall("USLT")
tags.add(USLT(encoding=3, lang="eng", desc="",
              text="First line of the lyrics\nSecond line of the lyrics\nThird line of the lyrics"))
tags.save(path)
print("lyrics tag:", ID3(path).getall("USLT"))
