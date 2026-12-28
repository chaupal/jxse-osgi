# JXSE Jupiter tests

Run from Workspace/net.jxse.target with Python 3.10+, curl and a recent JDK supporting javac --release 8 on PATH. Set JXSE_TMP to an existing local directory without a hash character if Equinox cannot create its lock manager.

    python tests.py
    python tests.py --java C:/jdk8/bin/java.exe
    python tests.py --network
    python tests.py --network --java C:/jdk8/bin/java.exe
    python tests.py --mode osgi --scope .*RelayedHttpCommsTest
    python tests.py --mode plain

The smoke build uses PATH. The --java option selects the test JVM. Plain mode omits OSGi-specific tests. Equinox attaches test fragments to the production bundles and delegates test libraries and optional transports to the application loader.

See target/tests under the timestamp and mode for logs and XML reports. Run one suite at a time because network fixtures share ports and multicast discovery. Disabled tests and external socket pair and rendezvous load scenarios are skipped by default.

## Network checks

The network selection runs both modes by default. It includes the transport-specific
tests, the six methods in AdHocCommsTest and RelayedCommsTest, blocking pipe
accept, servlet receiver, loader and routing checks. Each of the six methods runs
in its own process. Running those classes as a single Eclipse JUnit launch does
not give the same isolation. The two long-running loader cases retain their
existing disabled annotations.

The ad hoc tests exchange the peers' real route advertisements before opening
the bidirectional pipe to a specific peer ID. They test communication over the configured loopback
transport. They do not measure unaided peer discovery on a LAN. Relay fixtures
use a separate rendezvous peer and do not exchange direct routes.

After importing all projects, open jxse-target.target and reload the target
platform in Eclipse. The test.net.jxta project needs the Derby, H2, Netty and
servlet HTTP fragment projects open for its package-level tests.
