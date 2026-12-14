#!/bin/sh
# Self-check of version-from-tag.sh; the release workflow runs it before trusting the tag.
script="$(dirname "$0")/version-from-tag.sh"
failed=0

expect() {
    got=$(sh "$script" "$1" 2>/dev/null | tr '\n' ' ')
    [ "$got" = "$2" ] || { echo "FAIL $1: got '$got', expected '$2'"; failed=1; }
}

reject() {
    ! sh "$script" "$1" >/dev/null 2>&1 || { echo "FAIL $1: should be rejected"; failed=1; }
}

expect v01.03.00-beta 'version=1.3.0 suffix=-beta code=1030000 prerelease=true '
expect v01.03.00-beta.2 'version=1.3.0 suffix=-beta.2 code=1030002 prerelease=true '
expect v1.3.0 'version=1.3.0 suffix= code=1030099 prerelease=false '
expect v01.03.01-beta 'version=1.3.1 suffix=-beta code=1030100 prerelease=true '
expect v08.09.10-beta.08 'version=8.9.10 suffix=-beta.08 code=8091008 prerelease=true '
for tag in 1.3.0 v1.3 v1.3.0-rc v1.3.0-beta.0 v1.3.0-beta.99 v100.0.0 'v1.3.0; echo x' ios-v1.3.0 ''; do
    reject "$tag"
done

[ "$failed" = 0 ] && echo "version-from-tag: ok"
exit "$failed"
