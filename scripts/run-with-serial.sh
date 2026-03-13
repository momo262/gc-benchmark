#!/bin/bash
java -Xms512m -Xmx512m \
     -XX:+UseSerialGC \
     -Xlog:gc*:file=gc-serial.log:time,level,tags \
     -jar target/gc-benchmark-1.0.0-SNAPSHOT.jar
