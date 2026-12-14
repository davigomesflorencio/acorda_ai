#!/bin/sh
# The Kotlin Toolchain takes the version only from app/module.yaml, so the release workflow rewrites it before building.
# Usage: set-version.sh <versionName> <versionCode>
set -e
file=app/module.yaml
sed -E "s/^( *versionName: ).*/\1\"$1\"/; s/^( *versionCode: ).*/\1$2/" "$file" > "$file.tmp"
mv "$file.tmp" "$file"
grep -q "versionName: \"$1\"\$" "$file" && grep -q "versionCode: $2\$" "$file" || { echo "version not found in $file" >&2; exit 1; }
