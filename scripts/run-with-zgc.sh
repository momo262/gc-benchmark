#!/bin/bash
java -Xms512m -Xmx512m \
     -XX:+UnlockExperimentalVMOptions -XX:+UseZGC \
     -Xlog:gc*:file=gc-zgc.log:time,level,tags \
     -jar target/gc-benchmark-1.0.0-SNAPSHOT.jar
