# Running the JXSE examples

The two source projects stay together in the workspace. Each Java entry point builds into a separate OSGi bundle in `target/tutorials/<role>/`. The `book` roles come from `net.chaupal.practical.jxta` and the `tutorial` roles from `net.jxta.tutorial`. ExampleFramework starts the bundle and invokes its main method through its bundle class loader. Installing a jar by itself does not run the lesson.

## First exchange in Eclipse

1. Keep the projects alongside net.jxse.target. Refresh net.jxta.tutorial and open **Run → External Tools → External Tools Configurations → Program**. The shared configurations live in [launches](launches).
2. Run **JXTA - build** after checkout and after source changes. Use Python 3.10+ as python, curl and a full JDK with javac --release 8 and jdeps on PATH. The first build needs network access for the target dependencies. The build was tested with JDK 27. Java 8 can run the resulting bundles.
3. Run **JXTA - check** to check bundle activation without invoking the lessons.
4. Start **JXTA - tutorial.PipeServer**. Wait for “Waiting for msgs on input pipe”, then launch **JXTA - tutorial.PipeClient**. Look for “Delivery confirmed by” on the client. Use Eclipse's console selector to switch between peers.
5. Stop any remaining listeners before repeating a lesson. **JXTA - verify** runs the pairs below automatically and stops the processes after checking for traffic. Each role has a log under target/tutorials/reports-TIMESTAMP.

Each launch uses its own JVM, Equinox framework and peer home. The peers exchange JXTA traffic over loopback TCP. They do not share an OSGi service registry. The first peer acts as rendezvous and the second seeds it directly. The multicast lessons use JXTA propagation and do not require LAN multicast discovery.

## Terminal

Run these commands from net.jxta.tutorial. For manual pairs use two terminals.

```text
python tutorials.py list
python tutorials.py build
python tutorials.py check
python verify.py
python verify.py --java C:/jdk8/bin/java.exe --client tutorial.PipeClient
```

```text
python tutorials.py book.RendezVousChandraReceivingMessages --console
python tutorials.py book.EdgeDimitriSendingMessages --console
```

Use the same `--port 49000` on both manual launches to change the first port. Leave the following port free for the second peer. Verification uses a separate range starting at 48100. If Equinox cannot rename its files or the temporary path contains #, set JXSE_TMP to a writable local directory without # in the environment inherited by Eclipse.

| Start first | Start second | TCP ports |
|---|---|---|
| tutorial.PipeServer | tutorial.PipeClient | 47100–47101 |
| tutorial.JxtaServerPipeExample | tutorial.JxtaBidiPipeExample | 47102–47103 |
| tutorial.SocketServer | tutorial.SocketClient | 47104–47105 |
| tutorial.DiscoveryServer | tutorial.DiscoveryClient | 47106–47107 |
| tutorial.Receiver | tutorial.Sender | 47108–47109 |
| tutorial.PropagatedPipeServer | tutorial.PropagatedPipeClient | 47110–47111 |
| tutorial.ServiceServer | tutorial.ServiceClient | 47112–47113 |
| tutorial.ContentServer | tutorial.ContentClient | 47114–47115 |
| tutorial.JxtaMulticastSocketServer | tutorial.JxtaMulticastSocketClient | 47116–47117 |
| book.RendezVousChandraReceivingMessages | book.EdgeDimitriSendingMessages | 47118–47119 |
| book.RendezVousAdelaideAtOneEnd | book.EdgeQuiniselaAtTheOtherEnd | 47120–47121 |
| book.RendezVousLidongTheJXTASocketServer | book.EdgeAyrtonTheJXTASocket | 47122–47123 |
| book.RendezVousJoeTheAstrologer | book.EdgeJillTheCustomer | 47124–47125 |
| book.RendezVousHansAMulticastParticipant | book.EdgeTeyacapanAnotherMulticastParticipant | 47126–47127 |
| book.DiscoveryServer | book.DiscoveryClient | 47128–47129 |
| book.Receiver | book.Sender | 47130–47131 |

## Interactive lessons

Run book.CreateLocalConfigurationExample before book.RetrieveModifySaveExistingConfigurationExample. They share target/tutorials/configuration-lesson. Treat that directory as disposable example data and keep it private.

For the multi-peer lessons, start book.RendezVousJack and book.RendezVousAminah before book.EdgeAnna or book.EdgeChihiro. Keep the rendezvous dialogs open and accept the seed prompts. For the relay lesson start book.RendezVous_Mya and book.Relay_Robert before book.Edge_Gina. Check transport settings in the dialogs and run one group at a time because some examples reuse ports.

The `--console` option prints book helper dialogs and declines yes/no prompts. Omit it for interactive choices. Swing examples still need a desktop. The `--original` option disables local network overrides. Review seed addresses and transport settings before trying another machine. The automated checks cover loopback only.
