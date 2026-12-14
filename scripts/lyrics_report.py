"""Print what the app actually stored for each test file's lyrics, straight from its database."""
import os
import sqlite3

DB = "out/music_player_database"

if not os.path.exists(DB):
    print("no database pulled")
    raise SystemExit(1)

con = sqlite3.connect(DB)
try:
    rows = con.execute(
        "SELECT title, length(lyrics), substr(replace(lyrics, char(10), ' | '), 1, 70) "
        "FROM compositions ORDER BY title"
    ).fetchall()
except sqlite3.Error as e:
    print("query failed:", e)
    rows = []

print("compositions: %d" % len(rows))
for title, length, preview in rows:
    print("  %-28s lyrics_len=%-5s %s" % (title, length, preview or ""))
