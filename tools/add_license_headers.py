"""Prefixes every source file with the GPL-3.0 notice (idempotent)."""
import os
import pathlib

ROOT = pathlib.Path(r"D:\deepseek is mod")

JAVA_HEADER = """/*
 * The Backrooms - a Minecraft mod about the endless yellow rooms.
 * Copyright (C) 2026 The Backrooms contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

"""

PY_HEADER = '''"""The Backrooms tooling.

Copyright (C) 2026 The Backrooms contributors

This program is free software: you can redistribute it and/or modify it under
the terms of the GNU General Public License as published by the Free Software
Foundation, version 3 of the License.  See <https://www.gnu.org/licenses/>.
"""
'''

MARKER = "GNU General Public License"


def java_files():
    for path in (ROOT / "src").rglob("*.java"):
        yield path


def py_files():
    for path in (ROOT / "tools").rglob("*.py"):
        yield path


def patch(path, header):
    text = path.read_text(encoding="utf-8")
    if MARKER in text[:1200]:
        return False
    if path.suffix == ".py":
        # keep a module docstring first: insert after it, or replace it
        stripped = text.lstrip()
        if stripped.startswith('"""'):
            end = text.find('"""', text.find('"""') + 3)
            if end != -1:
                end = text.find("\n", end + 3)
                if end != -1:
                    text = header + text[end + 1:]
                    path.write_text(text, encoding="utf-8")
                    return True
        path.write_text(header + "\n" + text, encoding="utf-8")
        return True
    path.write_text(header + text.lstrip("\ufeff"), encoding="utf-8")
    return True


count = 0
for path in java_files():
    count += 1 if patch(path, JAVA_HEADER) else 0
for path in py_files():
    count += 1 if patch(path, PY_HEADER) else 0
print(f"headers added to {count} files")
