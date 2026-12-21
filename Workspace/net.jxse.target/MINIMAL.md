# Headless JXSE startup

Open jxse-target.target and select Set as Active Target Platform or Reload Target Platform.
Import net.jxta and net.jxse as the two workspace bundles. The development
target also includes libraries for optional transports, persistence and tests.

For the minimal launch use Equinox with bcprov, org.osgi.service.jdbc,
slf4j.api and slf4j.jdk14. Install all bundles before starting them to
allow the logging bundles to resolve each other's imports. Disable the
console and start net.jxse to register the network manager.

Run `python smoke.py` from this folder with Python 3.9+, curl and a JDK
supporting javac --release 8. The check downloads the five Maven artifacts
from jxse-target.target, builds both workspace bundles and tests standalone
Java and a temporary Equinox framework. To include a second runtime, set
TEST_JAVA to the absolute path to its java executable. Both modes generate
and verify a PSE certificate and create a peer group ID. Equinox also checks
service registration and framework shutdown. No network peers are started.

The standalone core requires bcprov-jdk18on, slf4j-api and a logging binding.
Use the versions in jxse-target.target. The public CertificateSigningRequest
accessors now use org.bouncycastle.jce.PKCS10CertificationRequest.
Recompile clients that use these methods against the new provider.
