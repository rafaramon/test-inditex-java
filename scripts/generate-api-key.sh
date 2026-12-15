#!/usr/bin/env bash
set -euo pipefail

readonly DEFAULT_SECRET="change-me-this-is-a-local-development-secret-key"
readonly MIN_SECRET_BYTES=32

usage() {
    echo "Usage: $0 [subject] [validity-in-seconds]" >&2
    echo "Signs an HS256 api-key with API_KEY_SECRET, or the local development secret when it is not set." >&2
    echo "Defaults: subject 'demo-client', validity 3600 seconds." >&2
    exit 1
}

base64url() {
    openssl base64 -A | tr '+/' '-_' | tr -d '='
}

[[ $# -le 2 ]] || usage

subject="${1:-demo-client}"
validity="${2:-3600}"
secret="${API_KEY_SECRET:-$DEFAULT_SECRET}"

[[ "$subject" =~ ^[A-Za-z0-9._@-]+$ ]] || usage
[[ "$validity" =~ ^[1-9][0-9]*$ ]] || usage
if (( $(printf '%s' "$secret" | wc -c) < MIN_SECRET_BYTES )); then
    echo "API_KEY_SECRET must be at least $MIN_SECRET_BYTES bytes long" >&2
    exit 1
fi

issued_at=$(date +%s)
expires_at=$((issued_at + validity))

header=$(printf '{"alg":"HS256","typ":"JWT"}' | base64url)
payload=$(printf '{"sub":"%s","iat":%d,"exp":%d}' "$subject" "$issued_at" "$expires_at" | base64url)
signature=$(printf '%s.%s' "$header" "$payload" | openssl dgst -sha256 -hmac "$secret" -binary | base64url)

echo "$header.$payload.$signature"
