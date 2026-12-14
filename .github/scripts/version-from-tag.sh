#!/bin/sh
# One tag rule for both stores: v01.03.00-beta, v01.03.00-beta.2 (a second beta of the same version) or v1.3.0.
# Usage: version-from-tag.sh <tag>. Prints version, suffix, code (Android versionCode) and prerelease as key=value lines.
set -e
tag=$1

fail() {
    echo "invalid tag '$tag': use v01.03.00-beta, v01.03.00-beta.2 (1 to 98) or v1.3.0" >&2
    exit 1
}

echo "$tag" | grep -Eq '^v[0-9]{1,2}\.[0-9]{1,2}\.[0-9]{1,2}(-beta(\.[0-9]{1,2})?)?$' || fail

# one leading zero less: the stores take plain numbers, and the shell would read 08 as an invalid octal
number() {
    n=${1#0}
    echo "${n:-0}"
}

numbers=${tag#v}
IFS=. read -r major minor patch <<EOF
${numbers%%-*}
EOF
major=$(number "$major")
minor=$(number "$minor")
patch=$(number "$patch")

# the last two digits of the versionCode order the betas of a version (0 to 98) before its final release (99)
prerelease=true
case "$tag" in
    *-beta.*)
        beta=$(number "${tag##*.}")
        [ "$beta" -ge 1 ] && [ "$beta" -le 98 ] || fail
        ;;
    *-beta) beta=0 ;;
    *)
        beta=99
        prerelease=false
        ;;
esac

case "$tag" in
    *-*) suffix="-${tag#*-}" ;;
    *) suffix="" ;;
esac

echo "version=$major.$minor.$patch"
echo "suffix=$suffix"
echo "code=$((major * 1000000 + minor * 10000 + patch * 100 + beta))"
echo "prerelease=$prerelease"
