#!/usr/bin/env sh
BASEDIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
WRAPPER_JAR="$BASEDIR/.mvn/wrapper/maven-wrapper.jar"
WRAPPER_PROPERTIES="$BASEDIR/.mvn/wrapper/maven-wrapper.properties"
if [ ! -f "$WRAPPER_JAR" ]; then
  echo "Maven wrapper JAR not found at $WRAPPER_JAR"
  exit 1
fi
exec java -Dmaven.multiModuleProjectDirectory="$BASEDIR" -Dmaven.wrapper.properties="$WRAPPER_PROPERTIES" -cp "$WRAPPER_JAR" org.apache.maven.wrapper.MavenWrapperMain "$@"
