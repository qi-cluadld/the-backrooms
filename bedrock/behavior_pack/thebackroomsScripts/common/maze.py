"""Level 0's layout, ported from the Java mod's GridShape.

Pure Python on purpose: this file knows nothing about the engine. It answers
"which block is at (x, y, z)" and a script in the pack turns that answer into
SetBlock calls. Keeping it pure means the layout can be tested headlessly.

Ported from src/main/java/com/thebackrooms/world/shapes/GridShape.java and the
yellow_maze spec in Shapes.java. Keep the two in sync if you change either.
"""

NS = "thebackrooms:"

# ---- the Level 0 palette (yellow_maze spec)
CELL = 8
WALL_PERCENT = 55
PILLAR_OPEN_PERCENT = 20
LIGHT_CELL_PERIOD = 3
DOOR_PERCENT = 8
SALT = 17  # level.depth() * 1013 + 17, Level 0 has depth 0

FLOOR_Y = 0
CEILING_Y = 7
WALK_Y = 1

FLOOR = NS + "musty_carpet"
FLOOR_ALT = NS + "damp_carpet"
FLOOR_ALT_PERCENT = 9
WALL = NS + "yellow_wallpaper"
WALL_ALT = NS + "damp_wallpaper"
WALL_ALT_PERCENT = 7
CEILING = NS + "ceiling_tile"
LIGHT = NS + "fluorescent_lamp"
DOOR = NS + "level_door"

MASK = (1 << 64) - 1


def _u64(value):
    return value & MASK


def hash64(seed, x, z, salt):
    """GridShape.hash: a 64-bit mix. Java longs wrap, so mask every step."""
    h = _u64(seed ^ 0x9E3779B97F4A7C15)
    h ^= _u64(x * 0xC2B2AE3D27D4EB4F)
    h ^= _u64(z * 0x165667B19E3779F9)
    h ^= _u64(salt * 0x27D4EB2F165667C5)
    h ^= h >> 33
    h = _u64(h * 0xFF51AFD7ED558CCD)
    h ^= h >> 33
    h = _u64(h * 0xC4CEB9FE1A85EC53)
    h ^= h >> 33
    return h


def roll(x, z, salt):
    """Long.remainderUnsigned(hash, 100) == 0..99."""
    return hash64(SALT, x, z, salt) % 100


def cell_roll(gx, gz, salt):
    return hash64(SALT, gx, gz, salt) % 100


def _lx(x):
    return x % CELL


def _gx(x):
    return x // CELL


def is_wall(x, z):
    lx, lz = _lx(x), _lx(z)
    gx, gz = _gx(x), _gx(z)
    if lx == 0 and lz == 0:
        return cell_roll(gx, gz, 5) >= PILLAR_OPEN_PERCENT
    if lx == 0:
        if cell_roll(gx, gz, 2) >= WALL_PERCENT:
            return False
        return lz not in (3, 4)
    if lz == 0:
        if cell_roll(gx, gz, 4) >= WALL_PERCENT:
            return False
        return lx not in (3, 4)
    return False


def is_door_site(x, z):
    lx, lz = _lx(x), _lx(z)
    gx, gz = _gx(x), _gx(z)
    if lx == 0 and lz == 1:
        return cell_roll(gx, gz, 21) < DOOR_PERCENT
    if lz == 0 and lx == 1:
        return cell_roll(gx, gz, 22) < DOOR_PERCENT
    return False


def is_light(x, z):
    period = LIGHT_CELL_PERIOD * CELL
    mid = CELL // 2
    return (x - mid) % period == 0 and (z - mid) % period == 0


def block_at(x, y, z):
    """Block id at a world position, or None for air / out of the level."""
    if y < FLOOR_Y or y > CEILING_Y:
        return None
    if y == FLOOR_Y:
        return FLOOR_ALT if roll(x, z, 11) < FLOOR_ALT_PERCENT else FLOOR
    if y == CEILING_Y:
        return LIGHT if is_light(x, z) else CEILING
    if is_wall(x, z):
        if y in (WALK_Y, WALK_Y + 1) and is_door_site(x, z):
            return DOOR
        if WALL_ALT_PERCENT > 0 and roll(x, y * 31 + z, 12) < WALL_ALT_PERCENT:
            return WALL_ALT
        return WALL
    return None


def chunk_blocks(cx, cz):
    """Every non-air block of one chunk, as (x, y, z, block_id) tuples.

    The Bedrock port calls this from a chunk task, then hands the list to the
    engine's bulk placement API.
    """
    out = []
    base_x, base_z = cx * 16, cz * 16
    for dx in range(16):
        for dz in range(16):
            x, z = base_x + dx, base_z + dz
            for y in range(FLOOR_Y, CEILING_Y + 1):
                block = block_at(x, y, z)
                if block is not None:
                    out.append((x, y, z, block))
    return out


if __name__ == "__main__":
    # headless sanity check: how much of a 3x3 chunk patch is solid, and does
    # the doorway pattern show up
    total = solid = doors = 0
    for cx in range(3):
        for cz in range(3):
            blocks = chunk_blocks(cx, cz)
            solid += len(blocks)
            doors += sum(1 for b in blocks if b[3] == DOOR)
            total += 16 * 16 * (CEILING_Y + 1)
    print("solid blocks / volume: %d / %d (%.1f%%)" % (solid, total, 100.0 * solid / total))
    print("level doors in 3x3 chunks:", doors)
