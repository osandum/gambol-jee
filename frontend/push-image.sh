#!/bin/sh
# Build the WAR and the image, and push it, replacing the image under the same tag. Does not deploy.
set -e

IMAGE=${GAMBOL_IMAGE:?set it to <registry>/<path>, without a tag}
TAG=wf42   # the WildFly version in the Dockerfile

cd "$(dirname "$0")"

mvn -f ../pom.xml clean install -DskipTests

podman build --format docker -t "$IMAGE:$TAG" --rm --squash .

podman push "$IMAGE:$TAG"
