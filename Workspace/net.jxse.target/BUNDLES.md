# JXTA protocol and runtime bundles

The [JXTA v2.0 protocols draft](https://datatracker.ietf.org/doc/html/draft-duigou-jxta-protocols-05)
describes endpoint routing, rendezvous, peer resolution, discovery, peer
information and pipe binding. The [JXSE 2.6 programmer's guide](https://www.scribd.com/document/213937569/JXSE-ProgGuide-v2-6-final)
describes the Java binding. The bundle split is a project design decision.

| Bundle | Responsibility |
| --- | --- |
| net.jxta | Protocol contracts, IDs, peer groups, advertisements, documents, messages, credentials and their shared support code |
| net.jxta.core | Runtime configuration, module loading contracts, scheduling, caches, content transfer, monitoring, logging adapters, sockets and messenger helpers |
| net.jxta.impl | Default providers, NIO advertisement cache and host for optional fragments |
| net.jxta.legacy | Deprecated XIndice providers and one-time advertisement cache importer |
| net.jxse | Network manager and integration with OSGi |
| net.jxse.json | Optional Gson adapter for UTF-8 application message elements |
| net.jxse.jdbc | Optional bridge from OSGi DataSourceFactory services to the advertisement cache |

The built-in module registry lives in net.jxta.impl. Transport fragments contribute
their own META-INF/services/net.jxta.platform.Module files. Keep those resources
when exporting jars. The network manager no longer imports the OSGi JDBC API.

The smoke build compiles the API against Java 8 alone. The API uses JDK logging.
Its factories still discover providers through service descriptors and dynamic
imports. Install the providers before using those factories. In standalone
applications place the jars on the classpath as described in [MINIMAL.md](MINIMAL.md).

## Migrating callers

Recompile clients and update OSGi imports. In Eclipse refresh the workspace,
reload the target and clean the projects to clear classes in the old packages.
Keep existing system property names, IDs and wire names unchanged.

* Use `ITaskManager` for the value returned by `PeerGroup.getTaskManager()`.
  Cache constructors discovered by reflection now accept that interface.
* Use `ContentService.forGroup(group)` for typed access. The API accessor
  returns `Service`. Content providers register under
  `META-INF/services/net.jxta.core.content.ContentProviderSPI`.
* Check `instanceof MonitoringService` before using the advanced monitoring
  methods of a peer information service.
* The socket key bridge now belongs to `IPSECredential`.

## Package map

Insert `core` after `net.jxta` only for the types below. For instance,
`ContentID` stays in `net.jxta.content` and `ContentService` moves to
`net.jxta.core.content`. An entry of "All" refers to the package itself,
not its subpackages.

| Old package | New package | Moved types |
| --- | --- | --- |
| net.jxta.annotation | net.jxta.core.annotation | All |
| net.jxta.cm | net.jxta.core.cm | All |
| net.jxta.configuration | net.jxta.core.configuration | All |
| net.jxta.content | net.jxta.core.content | Content, ContentProvider, ContentProviderEvent, ContentProviderListener, ContentProviderSPI, ContentService, ContentShare, ContentShareEvent, ContentShareListener, ContentSourceLocationState, ContentTransfer, ContentTransferAggregator, ContentTransferAggregatorEvent, ContentTransferAggregatorListener, ContentTransferEvent, ContentTransferListener, ContentTransferState, Metadata, NullContentTransfer, TransferCancelledException, TransferException, TransferFailedException |
| net.jxta.document | net.jxta.core.document | BinaryDocument, FileDocument |
| net.jxta.endpoint | net.jxta.core.endpoint | AbstractMessenger, AsyncChannelMessenger, ChannelMessenger, DeferredMessenger, IEndpointService, ListenerAdaptor, MessagePropagater, MessengerState, MessengerStateBarrier, MessengerStateListenerSet, NullMessengerStateListener, ThreadedMessenger |
| net.jxta.logging | net.jxta.core.logging | All |
| net.jxta.meter | net.jxta.core.meter | All |
| net.jxta.module | net.jxta.core.module | All |
| net.jxta.osgi | net.jxta.core.osgi | All |
| net.jxta.peergroup | net.jxta.core.peergroup | ICachedPeerGroup, IModuleDefinitions |
| net.jxta.peergroup.core | net.jxta.core.peergroup.core | IJxtaLoader |
| net.jxta.platform | net.jxta.core.platform | All |
| net.jxta.service | net.jxta.core.service | JxtaService |
| net.jxta.service.util | net.jxta.core.service.util | JavaSystemClock, SystemClock, TimeUtils |
| net.jxta.service.util.threads | net.jxta.core.service.util.threads | All |
| net.jxta.socket | net.jxta.core.socket | All |
| net.jxta.util | net.jxta.core.util | CountingInputStream, IOUtils, IgnoreFlushFilterOutputStream, LimitInputStream, PipeEventListener, PipeStateListener |
| net.jxta.util.cardinality | net.jxta.core.util.cardinality | All |
| net.jxta.util.documentSerializable | net.jxta.core.util.documentSerializable | All |

## Netty 4.2 transport

The full jxse-target.target includes Netty 4.2.22.Final. Reload it in Eclipse
and import the workspace projects net.jxta.impl.endpoint.netty and
net.jxse.json. Use Ctrl+Shift+T to find net.jxse.json.JsonMessage.
The JSON project exports that class. Gson alone does not provide it.

The fragment uses Java NIO event loops for TCP and the historical JXTA
`http2` protocol. That name refers to the JXTA tunnel. The new implementation
uses a plaintext HTTP/1.1 WebSocket upgrade at `/jxse`, subprotocol
`jxse.binary.v1`. JXTA welcome and message bytes travel in binary frames.
WebSocket chunks are at most 64 KiB. JXTA messages are limited to 64 MiB
and headers to 128 KiB.

Upgrade both tunnel peers together. The old 0.92 paired polling protocol
cannot communicate with this endpoint. Proxies must permit WebSocket Upgrade.
The tunnel does not provide TLS or HTTP CONNECT proxy configuration.
The servlet HTTP provider remains separate. The minimal target continues
to use the built-in TCP implementation without Netty.

For standalone deployment use the net.jxta.impl.endpoint.netty jar and
the io.netty.* jars from the same full update site alongside the base
runtime. Remove the Netty 3 and httptunnel jars from old launch classpaths.
In Equinox install the transport fragment before starting net.jxta.impl.

## XML advertisements with StAX

StructuredDocumentFactory still resolves LiteXMLDocument. Its existing provider
name and LiteXMLElement API are retained for callers. Java 8 supplies the
javax.xml.stream reader and writer, so there is no new Maven dependency.
The parser preserves literal JXTA prefixes, extension names and child order.
External entities and DTD loading are disabled. The writer emits a local
DOCTYPE when needed. Text and attribute escaping and indentation can differ
from earlier releases. Compare parsed data rather than serialized whitespace.

Nesting is limited to 256 elements. For malformed legacy input up to 65,536
bytes (or characters for Reader), the parser retries bare ampersands before
whitespace once. Inputs containing CDATA or entity declarations are excluded
from that retry. Use ordinary XML escaping in new applications.

The XML interchange format remains supported, including signed peer
advertisements. Java ObjectOutputStream snapshots of the old internal
LiteXML tree have a different serialVersionUID. Export those snapshots as
XML using the previous release before upgrading. No conversion is needed
for ordinary XML advertisement files.
