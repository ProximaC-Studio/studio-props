"""Generate the original 16px studio surface tiles used by the prop models."""
import pathlib
import struct
import zlib

SIZE = 128
pixels = [[(20, 23, 28, 255) for _ in range(SIZE)] for _ in range(SIZE)]
palette = {
    "dark": (30, 34, 41), "edge": (54, 60, 69), "mid": (70, 78, 88),
    "light": (102, 113, 124), "metal": (133, 145, 153), "black": (15, 19, 25),
    "blue": (26, 54, 78), "glass": (43, 91, 122), "shine": (100, 177, 201),
    "red": (230, 44, 49), "green": (74, 207, 111), "amber": (243, 179, 55),
    "white": (225, 228, 213), "dim": (157, 168, 161), "screen": (40, 103, 105),
}
def put(tile, x, y, color):
    if 0 <= x < 16 and 0 <= y < 16:
        pixels[(tile // 8) * 16 + y][(tile % 8) * 16 + x] = (*palette[color], 255)
def fill(tile, color):
    for y in range(16):
        for x in range(16):
            put(tile, x, y, color)
def rect(tile, x1, y1, x2, y2, color):
    for y in range(y1, y2 + 1):
        for x in range(x1, x2 + 1):
            put(tile, x, y, color)

# 0 painted camera housing, 1 brushed metal, 2 lens, 3 grille,
# 4 buttons, 5 red tally, 6 monitor, 7 diffuser, 8 dark rubber,
# 9 lit diffuser, 10 cable, 11 amber, 12 green, 13 truss steel.
for tile in range(14):
    fill(tile, "dark")
rect(0, 0, 0, 15, 0, "mid"); rect(0, 0, 15, 15, 15, "black")
rect(0, 1, 2, 14, 13, "edge"); rect(0, 2, 3, 13, 3, "mid")
for x in (2, 13):
    for y in (5, 11):
        put(0, x, y, "light")
fill(1, "mid")
for y in range(16):
    rect(1, 0, y, 15, y, "light" if y % 5 == 0 else "mid")
rect(1, 0, 0, 0, 15, "metal"); rect(1, 15, 0, 15, 15, "edge")
fill(2, "black")
for y in range(16):
    for x in range(16):
        d = (x - 7.5)**2 + (y - 7.5)**2
        if d < 56: put(2, x, y, "mid" if d > 39 else "blue" if d > 20 else "glass")
        if 21 < d < 35 and x < 8 and y < 8: put(2, x, y, "shine")
fill(3, "black")
for y in range(2, 15, 3):
    rect(3, 2, y, 13, y, "edge")
    rect(3, 3, y, 12, y, "mid")
fill(4, "edge")
for x, color in ((2, "red"), (7, "green"), (12, "amber")):
    rect(4, x, 3, x+2, 6, color)
rect(4, 2, 10, 13, 12, "black")
fill(5, "red"); rect(5, 2, 2, 6, 4, "amber")
fill(6, "black"); rect(6, 2, 2, 13, 13, "blue")
for y in (4, 7, 10): rect(6, 3, y, 10, y, "screen")
put(6, 12, 4, "red"); rect(6, 4, 12, 8, 12, "shine")
for tile in (7, 9):
    fill(tile, "dim" if tile == 7 else "white")
    for x in range(1, 16, 4): rect(tile, x, 0, x, 15, "white")
    for y in range(3, 16, 4): rect(tile, 0, y, 15, y, "dim")
fill(8, "dark"); rect(8, 0, 0, 15, 1, "edge")
fill(10, "black"); rect(10, 3, 0, 5, 15, "edge")
fill(11, "amber"); fill(12, "green")
fill(13, "edge")
for y in range(16):
    put(13, y, y, "metal"); put(13, 15-y, y, "light")
rect(13, 0, 0, 15, 1, "mid"); rect(13, 0, 14, 15, 15, "mid")

# Flat chroma surfaces, with no pixel pattern on the keying area.
palette["chroma_green"] = (0, 177, 64)
palette["chroma_blue"] = (0, 71, 187)
fill(14, "chroma_green")
fill(15, "chroma_blue")

def chunk(kind, data):
    return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xffffffff)
raw = b"".join(b"\0" + bytes(c for pixel in row for c in pixel) for row in pixels)
png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">2I5B", SIZE, SIZE, 8, 6, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
path = pathlib.Path(__file__).resolve().parents[1] / "src/main/resources/assets/studio_props/textures/studio_atlas.png"
path.parent.mkdir(parents=True, exist_ok=True)
path.write_bytes(png)
