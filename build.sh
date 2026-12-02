#!/bin/sh
SRC_DIR=.
BUILD_DIR=/tmp/transliterator
EXT_LIB=

missing=

if [ -z "$ANT_HOME" ] ; then
  missing= ANT_HOME
fi
if [ -z "$JAVA_HOME"    ] ; then
  missing="$missing JAVA_HOME"
fi
if [ -z "$missing" ] ; then
# echo $ANT_HOME
# echo $JAVA_HOME
# echo $SRC_DIR
# echo $BUILD_DIR

  PATH=$ANT_HOME\bin:$JAVA_HOME\bin:$PATH
  $ANT_HOME/bin/ant -buildfile build.xml $1 $2 $3 $4 $5 $6 $7 $8
else
  echo "globalne promenljive $missing moraju biti definisane !"
  missing=
fi
