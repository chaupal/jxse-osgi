# JXSE Jupiter tests

Run from Workspace/net.jxse.target with Python 3.10+, curl and a recent JDK supporting javac --release 8 on PATH. Set JXSE_TMP to an existing local directory without a hash character if Equinox cannot create its lock manager.

    python tests.py
    python tests.py --java C:/jdk8/bin/java.exe
    python tests.py --minimal-tcp
    python tests.py --minimal-tcp --java C:/jdk8/bin/java.exe
    python tests.py --network
    python tests.py --network --java C:/jdk8/bin/java.exe
    python tests.py --mode osgi --scope .*RelayedHttpCommsTest
    python tests.py --mode plain

The smoke build uses PATH. The --java option selects the test JVM. Plain mode omits OSGi-specific tests. Equinox attaches test fragments to the production bundles and delegates test libraries and optional transports to the application loader.

See target/tests under the timestamp and mode for logs and XML reports. Run one suite at a time because network fixtures share ports and multicast discovery. Disabled tests and external socket pair and rendezvous load scenarios are skipped by default.

## Provider profiles

Use --minimal-tcp for direct and relayed TCP exchanges with the four base
bundles and JUnit. The regular network selection includes Netty and Jetty.
The full runner combines the transport module registrations into the test
fragment because the provider sources compile alongside the tests. Use
python smoke.py --jdbc to exercise the real OSGi JDBC service and H2 bundles.

## Network checks

The network selection runs both modes by default. It includes the transport-specific
tests, the discovered methods in AdHocCommsTest and RelayedCommsTest, blocking pipe
accept, servlet receiver, loader and routing checks. Each of the discovered methods runs
in its own process. Running those classes as a single Eclipse JUnit launch does
not give the same isolation. Both missing-content loader cases are enabled.

The ad hoc tests exchange the peers' real route advertisements before opening
the bidirectional pipe to a specific peer ID. They test communication over the configured loopback
transport. They do not measure unaided peer discovery on a LAN. Relay fixtures
use a separate rendezvous peer and do not exchange direct routes.

After importing all projects, open jxse-target.target and reload the target
platform in Eclipse. The test.net.jxta project needs the Derby, H2, Netty and
servlet HTTP fragment projects open for its package-level tests.

## Reports

* **discovered.tsv** lists class, method and JUnit unique ID before execution. The Jupiter engine discovers the methods of the ad hoc and relayed communication classes. The runner isolates them in separate JVMs.
* **results.csv** lists one row per reported test with its outcome and reason. Compare the class and method names across runs as well as counts. A disabled container can account for many skipped rows.
* **discovery.log**, group **run.log** files and JUnit XML retain diagnostics. Check the process exit code. A missing or empty group report is a failure even if its tests are absent from the CSV.

The runner compiles the three test projects and optional transport and database providers. Book lessons and interactive tutorials have a separate runner in net.jxta.tutorial. The full command includes enabled concurrency and network tests. For a smaller diagnostic run use `python tests.py --network` or `python tests.py --scope ".*EndpointApiTest"`.

## Reproducible runs

Run one full suite at a time on a shared machine. Each peer uses a disposable home. Concurrent runs require distinct port ranges. Set a different -Djxse.test.portOffset for each JVM via JAVA_TOOL_OPTIONS when using the colocated peer and HTTP characterization fixtures. Other fixtures can still require exclusive resources.

Routine tests keep all eight H2 workers and exercise repeated eviction, routing and listener registration with bounded iteration counts. To reproduce the original load sizes, set these JVM properties via JAVA_TOOL_OPTIONS for the appropriate scoped run. They can exceed normal CI time and memory limits.

| Property | Routine | Original |
|---|---:|---:|
| jxse.endpoint.iterations | 100 | 1000000 |
| jxse.lru.iterations | 100000 | 1000000000 |
| jxse.h2.iterations | 100 | 1000 |

The module-loader tests run in their own JVMs with a five-second transfer timeout to exercise the missing-content path. The default application timeout is unchanged. The cache concurrency tests have an explicit four-minute JUnit timeout. A run with any disabled or aborted cases must report them separately from passed cases.

## Transport, storage and serialization regression tests

Run `python tests.py --mode both --scope ".*(Document|Advertisement|ManagedCache|CmTest|CommsTest|Message|Netty|Transport|RouteAdv|Signed|XML|Framing|WireFormat|Srdi).*"`
with each test JVM selected via --java. The full runner builds the JSON bundle
and loads Gson in Equinox. JsonCommsTest sends application metadata between
real TCP peers. JsonMessageTest isolates the binary codec without a peer group.
Run `python tests.py --minimal-tcp` separately to verify direct and relayed
traffic without optional providers.

## Netty 4.2 and HTTP Upgrade

Run `python tests.py --mode both --scope ".*(netty[.].*|AdHocCommsTest|RelayedCommsTest|AdHocTcpCommsTest|RelayedTcpCommsTest|AdHocHttp2CommsTest|RelayedHttp2CommsTest|JsonCommsTest|ShutdownIsolationTest|RefJxtaLoaderTest)"`
with each JVM selected using --java. WebSocketTunnelTest checks the HTTP
101 response and binary data across multiple frames in both directions.
The ad hoc and relay tests use live peers. The Equinox harness installs
Netty modules as OSGi bundles.

Build the update site with a complete JDK containing lib/ct.sym. The parent
sets maven.compiler.release to 8. JDK 22 was verified with Tycho 5.0.4. Use
a clean build when switching from Netty 3 so deleted inner classes cannot
remain in the transport jar. A Java 8 bytecode version alone does not ensure
that method signatures such as ByteBuffer.position(int) match Java 8.

## Advertisement cache

The regular harness builds the legacy fragment for the migration and provider
tests. The minimal TCP profile omits it. To select the storage tests in both
standalone and Equinox modes, run the following command for each Java runtime.

    python tests.py --scope ".*(CmTest|CmConcurrencyTest|AdvertisementCacheTest|ManagedCacheTest|CacheMigrationTest|SrdiTest|SrdiConcurrencyTest|CmXIndiceImplTest|XindiceTest)"

Use smoke.py --legacy to build the optional migration JAR separately from
the minimal profile. See [the migration guide](MINIMAL.md#migrating-an-xindice-advertisement-cache)
before opening an existing store.
