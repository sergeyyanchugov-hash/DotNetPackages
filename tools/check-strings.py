#!/usr/bin/env python3
import os
import sys
import xml.etree.ElementTree as ET

def get_string_keys(xml_path):
    if not os.path.exists(xml_path):
        print(f"Error: File not found: {xml_path}")
        return set()
    tree = ET.parse(xml_path)
    root = tree.getroot()
    keys = set()
    for elem in root.findall('string'):
        name = elem.get('name')
        if name:
            keys.add(name)
    return keys

def main():
    script_dir = os.path.dirname(os.path.abspath(__file__))
    project_root = os.path.dirname(script_dir)

    default_xml = os.path.join(project_root, "shared/src/commonMain/composeResources/values/strings.xml")
    en_xml = os.path.join(project_root, "shared/src/commonMain/composeResources/values-en/strings.xml")

    if not os.path.exists(default_xml) or not os.path.exists(en_xml):
        print("Error: strings.xml missing in default values or values-en location.")
        sys.exit(1)

    print(f"Checking default (RU) strings: {default_xml}")
    print(f"Checking EN strings: {en_xml}")

    default_keys = get_string_keys(default_xml)
    en_keys = get_string_keys(en_xml)

    print(f"Default (RU) keys count: {len(default_keys)}")
    print(f"EN keys count: {len(en_keys)}")

    missing_in_en = default_keys - en_keys
    missing_in_default = en_keys - default_keys

    has_error = False
    if missing_in_en:
        print(f"Keys missing in EN locale: {missing_in_en}")
        has_error = True
    if missing_in_default:
        print(f"Keys missing in Default locale: {missing_in_default}")
        has_error = True

    if has_error:
        print("String parity check FAILED!")
        sys.exit(1)
    else:
        print("String parity check PASSED! Both locales match 100%.")

if __name__ == "__main__":
    main()
