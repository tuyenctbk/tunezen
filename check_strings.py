import os
import xml.etree.ElementTree as ET

base_tree = ET.parse('app/src/main/res/values/strings.xml')
base_root = base_tree.getroot()
base_keys = {child.attrib.get('name') for child in base_root if child.tag == 'string'}

for d in os.listdir('app/src/main/res'):
    if d.startswith('values-'):
        path = os.path.join('app/src/main/res', d, 'strings.xml')
        if os.path.exists(path):
            try:
                tree = ET.parse(path)
                root = tree.getroot()
                keys = [child.attrib.get('name') for child in root if child.tag == 'string']
                # Check for duplicates
                seen = set()
                dups = [k for k in keys if k in seen or seen.add(k)]
                if dups:
                    print(f"Duplicate keys in {path}: {dups}")
                missing = base_keys - set(keys)
                if missing:
                    print(f"Missing keys in {path}: {missing}")
            except Exception as e:
                print(f"Error parsing {path}: {e}")

print("Check completed.")
