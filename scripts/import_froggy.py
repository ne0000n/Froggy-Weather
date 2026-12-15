
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

src, out, xmlout = map(pathlib.Path, sys.argv[1:])

if not src.is_dir():
    raise SystemExit(f"Asset directory not found: {src}")

out.mkdir(parents=True, exist_ok=True)
xmlout.parent.mkdir(parents=True, exist_ok=True)

# Ищем готовые PNG-сцены во всех вложенных папках.
files = sorted(
    p for p in src.rglob("*.png")
    if p.is_file()
    and not p.stem.lower().endswith("fallback")
)

if not files:
    raise SystemExit(f"No PNG scenes found in: {src}")

names = []
used_names = set()

for p in files:
    # Android resource names: lowercase letters, digits and underscores.
    name = re.sub(r"[^a-z0-9_]", "_", p.stem.lower())

    if not name or name[0].isdigit():
        name = "frog_" + name

    # Не допускаем совпадения имён ресурсов.
    base = name
    counter = 2
    while name in used_names:
        name = f"{base}_{counter}"
        counter += 1

    used_names.add(name)

    dest = out / f"{name}.png"
    dest.write_bytes(p.read_bytes())
    names.append(name)

# Создаём Android string-array со всеми сценами.
root = ET.Element("resources")
arr = ET.SubElement(
    root,
    "string-array",
    {"name": "froggy_scene_map"}
)

for name in names:
    ET.SubElement(arr, "item").text = name

ET.indent(root, space="    ")

ET.ElementTree(root).write(
    xmlout,
    encoding="utf-8",
    xml_declaration=True
)

print(f"Successfully imported {len(names)} Froggy PNG scenes.")

for name in names:
    print(f"Imported: {name}")
