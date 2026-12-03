"""Copies the bedrock/ starter pack into an MC Studio (China Edition) project.

MC Studio keeps each work under
    <MCStudioDownload>/work/<account>/Cpp/AddOn/<projectId>/
        behavior_pack_<random>/
        resource_pack_<random>/
        studio.json
so this script finds the newest AddOn project there and merges our files in.
It never deletes anything and never touches the project's manifest.json.

Usage:
    python tools/install_to_mcstudio.py             # newest project
    python tools/install_to_mcstudio.py <projectId>
    python tools/install_to_mcstudio.py --dry-run
"""
import io
import json
import os
import shutil
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BEDROCK = os.path.join(ROOT, "bedrock")
WORK = r"D:\MCStudioDownload\work"


def find_projects():
    projects = []
    for account in os.listdir(WORK) if os.path.isdir(WORK) else []:
        addon = os.path.join(WORK, account, "Cpp", "AddOn")
        if not os.path.isdir(addon):
            continue
        for project_id in os.listdir(addon):
            path = os.path.join(addon, project_id)
            if os.path.isdir(path) and os.path.exists(os.path.join(path, "studio.json")):
                projects.append((os.path.getmtime(path), path))
    projects.sort(reverse=True)
    return [path for _, path in projects]


def pack_dir(project, prefix):
    for name in os.listdir(project):
        if name.startswith(prefix) and os.path.isdir(os.path.join(project, name)):
            return os.path.join(project, name)
    return None


def merge(source, target, dry_run):
    copied = 0
    for dirpath, _, filenames in os.walk(source):
        rel = os.path.relpath(dirpath, source)
        out_dir = os.path.join(target, rel) if rel != "." else target
        for name in filenames:
            if name == "manifest.json":
                continue  # the project owns its manifest
            src = os.path.join(dirpath, name)
            dst = os.path.join(out_dir, name)
            if not dry_run:
                if not os.path.isdir(out_dir):
                    os.makedirs(out_dir)
                shutil.copy2(src, dst)
            copied += 1
    return copied


def enable_code(project, dry_run):
    path = os.path.join(project, "studio.json")
    with io.open(path, encoding="utf-8-sig") as handle:
        data = json.load(handle)
    if data.get("CodeEnable"):
        return False
    data["CodeEnable"] = True
    if not dry_run:
        with io.open(path, "w", encoding="utf-8") as handle:
            json.dump(data, handle, indent=2, ensure_ascii=False)
    return True


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    dry_run = "--dry-run" in sys.argv
    projects = find_projects()
    if not projects:
        print("no MC Studio AddOn project found under", WORK)
        return 1
    if args:
        projects = [p for p in projects if os.path.basename(p) == args[0]]
        if not projects:
            print("project not found:", args[0])
            return 1
    project = projects[0]
    behaviour = pack_dir(project, "behavior_pack")
    resource = pack_dir(project, "resource_pack")
    print("project :", project)
    print("behaviour:", behaviour)
    print("resource :", resource)
    if not behaviour or not resource:
        print("that project has no behavior_pack/resource_pack folder")
        return 1

    b = merge(os.path.join(BEDROCK, "behavior_pack"), behaviour, dry_run)
    r = merge(os.path.join(BEDROCK, "resource_pack"), resource, dry_run)
    code = enable_code(project, dry_run)
    print(("would copy" if dry_run else "copied"), b, "behaviour files and", r, "resource files")
    if code:
        print(("would enable" if dry_run else "enabled"), "CodeEnable in studio.json")
    print("now open MC Studio -> the project -> 开发测试")
    return 0


if __name__ == "__main__":
    sys.exit(main())
