# APK Project Structure Specification

This document defines the standard file and directory layout for projects created by the **IntelliJ “From APK” importer
**. It applies to both single-APK and multi-APK (split) applications.

## Overview

When importing an APK or bundle (e.g., `.apk`, `.apkm`, `.apks`, `.xapk`), the plugin decompiles it into a readable and
editable project structure.

The goal is to:

* Preserve the original package(s) as **read-only** reference files
* Decompile them into editable modules
* Provide a consistent layout for editing, rebuilding, and signing

## Project Layout (Split APK Example)

* `MyAppProject/`
    * `base/` : Decompiled base APK
        * `AndroidManifest.xml`
        * `smali/`
        * `res/`
        * `assets/`
        * `lib/`
        * `classes.dex`
        * `resources.arsc`
        * `META-INF/`
    * `splits/` : Decompiled split APKs (optional)
        * `config.en/`
            * `AndroidManifest.xml`
            * `res/values-en/`
            * `resources.arsc`
        * `config.xxhdpi/`
            * `res/drawable-xxhdpi/`
            * `resources.arsc`
        * `feature_chat/`
            * `AndroidManifest.xml`
            * `smali/`
            * `res/`
            * `assets/`
            * `classes.dex`
            * `resources.arsc`
    * `build/`
        * `base_rebuilt.apk`
        * `splits/`
            * `config.en.apk`
            * `config.xxhdpi.apk`
            * `feature_chat.apk`
        * `merged_signed.apk` (optional)
        * `logs/`
    * `project.yml` : Project metadata
    * `*.apk` : 🔒 Original source APK (read-only)

## Project Layout (Single APK Example)

* `MyAppProject/`
    * `base/`
        * `AndroidManifest.xml`
        * `smali/`
        * `res/`
        * `assets/`
        * `classes.dex`
        * `resources.arsc`
    * `build/`
        * `base_rebuilt.apk`
    * `project.yml`
    * `*.apk` : 🔒 read-only

## Folder Purpose

| Path                        | Description                                    | Editable    | Notes                                    |
|-----------------------------|------------------------------------------------|-------------|------------------------------------------|
| `/base.apk`, `/split_*.apk` | Original imported package(s)                   | ❌           | Marked read-only, always in project root |
| `/base/`                    | Decompiled contents of base APK                | ✅           | Main editable source                     |
| `/splits/`                  | Decompiled contents of split APKs              | ✅           | One subfolder per split                  |
| `/build/`                   | Recompiled and signed output                   | ⚠️ Excluded | Can be recreated any time                |
| `/project.yml`              | Metadata for package mapping and build process | ✅           | Managed by plugin                        |

## Example `project.yml`

```yaml
apkProject:
  packageName: com.example.myapp
  versionName: "1.2.3"
  versionCode: 45
  apks:
    - name: base
      file: base.apk
    - name: config.en
      file: split_config.en.apk
    - name: config.xxhdpi
      file: split_config.xxhdpi.apk
    - name: feature_chat
      file: split_feature_chat.apk
```

## IntelliJ Integration Rules

* Root-level `.apk`, `.apkm`, `.apks`, `.xapk` files:
    * Set to **read-only** (filesystem + IDE)
    * Optionally show a lock icon in Project View
* `/build/` directory:
    * Marked as **excluded folder** to avoid indexing
* `/base/` and `/splits/*/`:
    * Registered as **content roots** and **source roots**
* Optional UI enhancements:
    * Custom icons for APKs and modules
    * Context menu actions: “Rebuild APK”, “Compare with Source”, “Sign APK”, “Open Manifest”

## Summary

| Folder                        | Purpose                         | Applies to      | Access       |
|-------------------------------|---------------------------------|-----------------|--------------|
| `/base.apk` or `/split_*.apk` | Original imported APKs          | Always          | 🔒 Read-only |
| `/base/`                      | Decompiled base APK             | Always          | Editable     |
| `/splits/`                    | Decompiled split APKs           | Split APKs only | Editable     |
| `/build/`                     | Recompiled APKs                 | Always          | Excluded     |
| `/project.yml`                | Metadata for build/sign mapping | Always          | Editable     |

## Notes

* Plugin must **never modify** files in the project root directly.
* Rebuild output always goes to `/build/`.
* Decompilation should be **idempotent** — repeated imports produce the same folder tree.
* Single and split APK projects share the same conventions, simplifying tooling.
