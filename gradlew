#!/bin/sh
# MUSE CyberLab — Gradle wrapper launcher (Unix).
# Delegates to the wrapper jar, which downloads the pinned Gradle
# distribution (see gradle/wrapper/gradle-wrapper.properties) on first use.
DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
exec java -jar "$DIR/gradle/wrapper/gradle-wrapper.jar" "$@"
