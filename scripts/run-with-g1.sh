#!/bin/bash
java -Xms512m -Xmx512m \
     -XX:+UseG1GC \
     -Xlog:gc*:file=gc-g1.log:time,level,tags \
     -jar target/gc-benchmark-1.0.0-SNAPSHOT.jar
