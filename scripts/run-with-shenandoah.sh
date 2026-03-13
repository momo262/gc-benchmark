#!/bin/bash
java -Xms512m -Xmx512m \
     -XX:+UnlockExperimentalVMOptions -XX:+UseShenandoahGC \
     -Xlog:gc*:file=gc-shenandoah.log:time,level,tags \
     -jar target/gc-benchmark-1.0.0-SNAPSHOT.jar
