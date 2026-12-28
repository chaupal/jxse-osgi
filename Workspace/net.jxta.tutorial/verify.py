"""Verify actual traffic between the tutorial bundles in independent JVMs."""
import argparse
from contextlib import ExitStack
from pathlib import Path
import subprocess
import time
import tutorials

# Output that can be produced only after receiving remote data.
PROBES = {
    'tutorial.PipeClient': (1, 'Delivery confirmed by'),
    'tutorial.JxtaBidiPipeExample': (0, 'Completed 10 in'),
    'tutorial.SocketClient': (1, 'EOT. Processed'),
    'tutorial.DiscoveryClient': (1, 'Got a Discovery Response [1'),
    'tutorial.Sender': (0, 'Hello from urn:jxta:'),
    'tutorial.PropagatedPipeClient': (1, 'Received a pong from'),
    'tutorial.ServiceClient': (0, 'receive message: Hello my friend!'),
    'tutorial.ContentClient': (1, 'Transfer state: COMPLETED'),
    'tutorial.JxtaMulticastSocketClient': (1, 'Received data from :urn:jxta:'),
    'book.EdgeDimitriSendingMessages': (0, 'Hello from Edge Dimitri'),
    'book.EdgeQuiniselaAtTheOtherEnd': (1, 'Hello from RendezVous Adelaide'),
    'book.EdgeAyrtonTheJXTASocket': (1, 'Received socket message:'),
    'book.EdgeJillTheCustomer': (1, 'Received message:'),
    'book.EdgeTeyacapanAnotherMulticastParticipant': (1, 'Received multicast message:'),
    'book.DiscoveryClient': (1, 'Got a Discovery Response [1'),
    'book.Sender': (0, 'Hello from urn:jxta:'),
}

def await_text(log, marker, process, timeout):
    deadline = time.monotonic() + timeout
    with log.open('rb') as stream:
        buf = b''
        while time.monotonic() < deadline:
            data = stream.read(65536)
            buf = buf[-len(marker):] + data
            if marker.encode() in buf:
                return
            if not data:
                if process.poll() is not None:
                    break
                time.sleep(0.1)
    raise RuntimeError(f'{log.name} did not report {marker!r}')

def verify(pair, java, port, logs):
    # Servers such as SocketServer normally listen indefinitely. Own and reap only
    # the two processes created for this check, even on failure or interruption.
    with ExitStack() as stack:
        children = []
        try:
            for name in pair:
                options = argparse.Namespace(name=name, java=java, port=port, console=True, original=False)
                cmd, cwd = stack.enter_context(tutorials.command_for(options))
                log = logs / (name + '.log')
                with log.open('wb') as stream:
                    process = subprocess.Popen(cmd, cwd=cwd, stdout=stream, stderr=subprocess.STDOUT)
                children.append((log, process))
                if name == pair[0]:
                    await_text(log, 'JXTA server online', process, 45)
                else:
                    await_text(log, 'JXTA client online', process, 60)
            index, proof = PROBES[pair[1]]
            log, process = children[index]
            await_text(log, proof, process, 60)
            if pair[1] == 'tutorial.PipeClient':
                for log, process in children:
                    if process.wait(timeout=30):
                        raise RuntimeError(f'{log.name} failed during shutdown')
        finally:
            for _, process in reversed(children):
                if process.poll() is None:
                    process.terminate()
                process.wait()

if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--java', default='java')
    parser.add_argument('--port', type=int, default=48100)
    parser.add_argument('--client', choices=sorted(PROBES))
    args = parser.parse_args()
    logs = tutorials.OUT / ('reports-' + time.strftime('%Y%m%d-%H%M%S'))
    logs.mkdir(parents=True)
    print('Logs', logs, flush=True)
    failed = []
    for i, pair in enumerate(tutorials.PAIRS):
        if args.client and args.client != pair[1]:
            continue
        try:
            verify(pair, args.java, args.port + i * 2, logs)
            print('PASS', *pair, flush=True)
        except (RuntimeError, subprocess.TimeoutExpired) as error:
            failed.append(pair)
            print('FAIL', *pair, error, flush=True)
    if failed:
        raise SystemExit(1)
