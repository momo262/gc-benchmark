# GC Benchmark

A Spring Boot application for benchmarking and comparing JVM garbage collection algorithms.

## Project Overview

This tool runs configurable workloads against different JVM GC algorithms and collects metrics (pause times, throughput, heap usage, GC event counts) to help you choose the right GC for your application's workload profile.

## Build & Run

```bash
# Build the JAR
mvn clean package -DskipTests

# Run with default JVM (G1 GC)
java -jar target/gc-benchmark-1.0.0-SNAPSHOT.jar

# Run with a specific GC algorithm via scripts
./scripts/run-with-g1.sh
./scripts/run-with-zgc.sh
./scripts/run-with-shenandoah.sh
./scripts/run-with-parallel.sh
./scripts/run-with-serial.sh
./scripts/run-with-cms.sh
./scripts/run-with-epsilon.sh
```

The server starts on port 8080.

## API Endpoints

### Run a benchmark
```
POST /api/benchmark/run
Content-Type: application/json

{
  "gcAlgorithm": "G1",
  "workloadType": "HIGH_ALLOCATION_RATE",
  "durationSeconds": 30,
  "heapSizeMb": 512
}
```

### Compare multiple GC algorithms
```
POST /api/compare/run
```

### List available workloads
```
GET /api/benchmark/workloads
```

### Get current JVM GC info
```
GET /api/benchmark/gc-info
```

## GC Algorithms

| Enum Value  | JVM Flag                    | Notes                          |
|-------------|-----------------------------|--------------------------------|
| `SERIAL`    | `-XX:+UseSerialGC`          | Single-threaded, low overhead  |
| `PARALLEL`  | `-XX:+UseParallelGC`        | Throughput-focused             |
| `G1`        | `-XX:+UseG1GC`              | Default since JDK 9            |
| `CMS`       | `-XX:+UseConcMarkSweepGC`   | Deprecated in newer JDKs       |
| `ZGC`       | `-XX:+UseZGC`               | Low-latency, experimental flag |
| `SHENANDOAH`| `-XX:+UseShenandoahGC`      | Low-latency, experimental flag |
| `EPSILON`   | `-XX:+UseEpsilonGC`         | No-op GC, experimental flag    |

## Workload Types

| Enum Value              | Description                                              |
|-------------------------|----------------------------------------------------------|
| `HIGH_ALLOCATION_RATE`  | Rapid short-lived allocations (64B–8KB), stresses young gen |
| `LONG_LIVED_OBJECTS`    | Large in-memory structures surviving many GC cycles      |
| `MIXED`                 | Short-lived allocs + LRU cache + periodic batch processing |
| `LARGE_OBJECT_ALLOCATION` | 1–32MB arrays, stresses humongous region handling      |
| `FRAGMENTATION_STRESS`  | Varying object sizes with selective retention            |

## Project Structure

```
src/main/java/com/gcbench/
├── GcBenchmarkApplication.java      # Spring Boot entry point
├── controller/
│   ├── BenchmarkController.java     # /api/benchmark endpoints
│   └── ComparisonController.java    # /api/compare endpoints
├── model/                           # Request/response POJOs and enums
├── service/
│   ├── BenchmarkService.java        # Benchmark orchestration
│   ├── ComparisonService.java       # Multi-GC comparison logic
│   ├── MetricsCollector.java        # GC metrics collection
│   └── SubProcessLauncher.java      # Launches JVM subprocesses per GC
├── runner/
│   └── StandaloneBenchmarkRunner.java  # Subprocess entry point
├── util/
│   ├── ConsoleReporter.java         # Human-readable output
│   ├── GcFlagResolver.java          # Maps algorithms to JVM flags
│   └── JsonResultSerializer.java    # Result serialization
└── workload/
    ├── Workload.java                # Workload interface
    ├── WorkloadFactory.java
    ├── HighAllocationRateWorkload.java
    ├── LongLivedObjectsWorkload.java
    ├── MixedWorkload.java
    ├── LargeObjectAllocationWorkload.java
    └── FragmentationStressWorkload.java
scripts/                             # Convenience shell scripts per GC
```

## Requirements

- Java 12+
- Maven 3.6+
- For ZGC and Shenandoah: a JDK build that supports these experimental collectors
- CMS is deprecated and removed in JDK 15+; use JDK 12–14 to test it

## Testing

```bash
mvn test
```
