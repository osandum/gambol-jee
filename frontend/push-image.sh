#!/bin/sh
# Build the WAR and the image, and push it under a new tag. Does not deploy.
set -e

IMAGE=${GAMBOL_IMAGE:?set it to <registry>/<path>, without a tag}
TAG=$1

if [ -z "$TAG" ]; then
  echo "use: $(basename "$0") <new-tag>   (e.g. wf25-11-4)" >&2
  exit 1
fi

cd "$(dirname "$0")"

TAGS=$(curl -fsS -m 10 "https://${IMAGE%%/*}/v2/${IMAGE#*/}/tags/list")
if echo "$TAGS" | grep -qF "\"$TAG\""; then
  echo "$IMAGE:$TAG exists already" >&2
  echo "$TAGS" >&2
  exit 1
fi

mvn -f ../pom.xml clean install -DskipTests

podman build --format docker -t "$IMAGE:$TAG" --rm --squash .

podman push "$IMAGE:$TAG"
