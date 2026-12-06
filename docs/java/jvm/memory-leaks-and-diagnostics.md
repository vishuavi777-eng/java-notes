# JVM Memory Leaks and Diagnostics

## Memory leak despite GC

A Java heap leak is unnecessary retained memory: objects still reachable but no longer useful. Typical sources include unbounded caches, static collections, listener registrations, ThreadLocal values in pooled threads and retained class loaders.

```java
import java.util.*;
class Example {
    private static final Map<Integer, byte[]> cache = new HashMap<>();
    public static void main(String[] args) {
        cache.put(1, new byte[1024]);
        cache.remove(1);
        System.out.println(cache.size());
    }
}
```

Output: 0. Removal drops this map's retention path; other references may still exist. Real caches need size bounds, expiration policies and metrics.

## Reference types

| Reference | Role |
|---|---|
| Strong | Ordinary reference; keeps an object strongly reachable |
| SoftReference | GC may clear under memory pressure; unsuitable for predictable capacity policies |
| WeakReference | GC may clear when referent is weakly reachable |
| PhantomReference | Post-mortem reachability notification with ReferenceQueue; get returns null |

WeakHashMap has weak keys, but values are strongly referenced; a value retaining its key may prevent reclamation. Do not rely on GC timing for business logic.

## Diagnostic workflow

| Symptom | Inspect first |
|---|---|
| Rising heap usage after GC | GC logs, class histogram, heap dump and retention paths |
| Native RSS grows, heap stable | Native Memory Tracking (if enabled), thread counts, direct buffers, OS metrics |
| CPU high | JFR/profile, thread dumps, GC time |
| Latency spikes | GC pauses, allocation rates, thread contention, JFR |

Example HotSpot commands for an authorized local process (replace PID):

```text
jcmd PID GC.heap_info
jcmd PID Thread.print
jcmd PID GC.class_histogram
jcmd PID GC.heap_dump /secure/path/heap.hprof
jcmd PID JFR.start name=investigation duration=60s filename=/secure/path/recording.jfr
```

Start GC logging with -Xlog:gc*:file=gc.log. Native Memory Tracking must be enabled at startup (e.g. -XX:NativeMemoryTracking=summary) before jcmd PID VM.native_memory summary. Diagnostic commands can impose overhead, pauses and disk usage; heap dumps and recordings can contain secrets. Run only with appropriate authorization, secure access and capacity.

## How to explain in interviews

First determine whether the issue is heap, native memory or threads. Compare trends after GC rather than just peak usage; find dominators and paths to GC roots, identify the owner, fix retention, then verify under the same workload. Increasing Xmx alone can delay rather than fix a leak.

See [memory structure](memory-structure.md) and [GC](garbage-collection.md).

## References

[jcmd Java 17](https://docs.oracle.com/en/java/javase/17/docs/specs/man/jcmd.html) · [Java troubleshooting guide](https://docs.oracle.com/en/java/javase/17/troubleshoot/) · [Reference API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/ref/package-summary.html)
