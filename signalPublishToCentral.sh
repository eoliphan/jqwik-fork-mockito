#!/usr/bin/env bash
# Moves the staged deployment of namespace io.github.eoliphan into the Central Portal.
# Usage: signalPublishToCentral.sh <username> <password>
set -euo pipefail
token=$(printf '%s:%s' "$1" "$2" | base64 -w0)
echo "Posting deployment to ossrh-staging-api.central"
curl --fail-with-body -sS -X POST \
  -H 'accept: application/json' \
  -H "Authorization: Bearer ${token}" \
  'https://ossrh-staging-api.central.sonatype.com/manual/upload/defaultRepository/io.github.eoliphan'
