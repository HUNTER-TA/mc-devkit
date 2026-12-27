#!/usr/bin/env bash
set -euo pipefail

# Lightweight wrapper delegating to unified mc-dev CLI when available,
# or running the shared GHCR builder image directly for standalone OSS builds.

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
cd "${PROJECT_DIR}"

if command -v mc-dev >/dev/null 2>&1; then
    exec mc-dev build "$@"
fi

IMAGE_NAME="${MC_BUILDER_IMAGE:-__BUILDER_IMAGE__}"
GRADLE_CACHE_DIR="${MC_GRADLE_CACHE:-${HOME}/.cache/mc-gradle}"
PLUGIN_SLUG="__PLUGIN_SLUG__"

mkdir -p "${PROJECT_DIR}/dist" "${GRADLE_CACHE_DIR}"

GRADLE_TASK="check shadowJar"
if [[ "${1:-}" == "--skip-checks" ]]; then
    GRADLE_TASK="shadowJar"
fi

docker run --rm \
    -u "$(id -u):$(id -g)" \
    -e HOME=/tmp/gradle-home \
    -e GRADLE_USER_HOME=/tmp/gradle-cache \
    -e PLUGIN_VERSION="${PLUGIN_VERSION:-}" \
    -v "${PROJECT_DIR}:/workspace" \
    -v "${GRADLE_CACHE_DIR}:/tmp/gradle-cache" \
    "${IMAGE_NAME}" \
    bash -c "mkdir -p /tmp/gradle-home && chmod +x ./gradlew && ./gradlew --no-daemon ${GRADLE_TASK}"

shopt -s nullglob
matches=("${PROJECT_DIR}"/build/libs/*-all.jar)
if [[ ${#matches[@]} -eq 0 ]]; then
    echo "ERROR: Built JAR not found in build/libs/*-all.jar" >&2
    exit 1
fi

JAR_SRC="${matches[0]}"
JAR_NAME="$(basename "${JAR_SRC}" -all.jar).jar"
cp "${JAR_SRC}" "${PROJECT_DIR}/dist/${JAR_NAME}"
(cd "${PROJECT_DIR}/dist" && sha256sum "${JAR_NAME}" > "${JAR_NAME}.sha256")
echo "==> Build succeeded: dist/${JAR_NAME}"
cat "${PROJECT_DIR}/dist/${JAR_NAME}.sha256"
