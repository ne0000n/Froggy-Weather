import pathlib, re, sys, xml.etree.ElementTree as ET
src, out, xmlout = map(pathlib.Path, sys.argv[1:])
out.mkdir(parents=True, exist_ok=True)
files = sorted(p for p in src.rglob("*") if p.is_file() and p.suffix.lower() in (".png", ".webp", ".jpg"))
# Only full-scene images; layered sprites are excluded.
files = [p for p in files if not any(x in p.stem.lower() for x in ("foreground","midground","background","_fg","_mg","_bg"))]
if not files:
    raise SystemExit("No full-scene PNG/WebP files found in upstream square asset folder.")
names=[]
for p in files:
    name = re.sub(r"[^a-z0-9_]", "_", p.stem.lower())
    if not name or name[0].isdigit(): name = "frog_" + name
    dest = out / (name + p.suffix.lower())
    dest.write_bytes(p.read_bytes())
    names.append(name)
root=ET.Element("resources")
arr=ET.SubElement(root,"string-array",{"name":"froggy_scene_map"})
for n in names: ET.SubElement(arr,"item").text=n
xmlout.parent.mkdir(parents=True,exist_ok=True)
ET.ElementTree(root).write(xmlout,encoding="utf-8",xml_declaration=True)
print(f"Imported {len(names)} Google Froggy full-scene images")
