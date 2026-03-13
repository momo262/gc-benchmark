#!/bin/bash
java -Xms512m -Xmx512m \
     -XX:+UnlockExperimentalVMOptions -XX:+UseEpsilonGC \
     -Xlog:gc*:file=gc-epsilon.log:time,level,tags \
     -jar target/gc-benchmark-1.0.0-SNAPSHOT.jar
