"""Build Java 8 example bundles and launch one isolated Equinox per role."""
import argparse
from contextlib import contextmanager
from collections import defaultdict
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET
import zipfile

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent
TARGET = ROOT / 'net.jxse.target'
CACHE = TARGET / 'target/minimal'
OUT = HERE / 'target/tutorials'
PROJECTS = {'tutorial': HERE, 'book': ROOT / 'net.chaupal.practical.jxta'}
PAIRS = [
    ('tutorial.PipeServer', 'tutorial.PipeClient'),
    ('tutorial.JxtaServerPipeExample', 'tutorial.JxtaBidiPipeExample'),
    ('tutorial.SocketServer', 'tutorial.SocketClient'),
    ('tutorial.DiscoveryServer', 'tutorial.DiscoveryClient'),
    ('tutorial.Receiver', 'tutorial.Sender'),
    ('tutorial.PropagatedPipeServer', 'tutorial.PropagatedPipeClient'),
    ('tutorial.ServiceServer', 'tutorial.ServiceClient'),
    ('tutorial.ContentServer', 'tutorial.ContentClient'),
    ('tutorial.JxtaMulticastSocketServer', 'tutorial.JxtaMulticastSocketClient'),
    ('book.RendezVousChandraReceivingMessages', 'book.EdgeDimitriSendingMessages'),
    ('book.RendezVousAdelaideAtOneEnd', 'book.EdgeQuiniselaAtTheOtherEnd'),
    ('book.RendezVousLidongTheJXTASocketServer', 'book.EdgeAyrtonTheJXTASocket'),
    ('book.RendezVousJoeTheAstrologer', 'book.EdgeJillTheCustomer'),
    ('book.RendezVousHansAMulticastParticipant', 'book.EdgeTeyacapanAnotherMulticastParticipant'),
    ('book.DiscoveryServer', 'book.DiscoveryClient'),
    ('book.Receiver', 'book.Sender'),
]

def catalog():
    entries = {}
    for label, project in PROJECTS.items():
        for source in (project / 'src').rglob('*.java'):
            code = source.read_text(encoding='utf-8')
            if re.search(r'^\s*public static void main\s*\(', code, re.M):
                name = label + '.' + source.stem
                if name in entries:
                    raise ValueError('Duplicate example ' + name)
                entries[name] = re.search(r'^package ([\w.]+);', code, re.M)[1] + '.' + source.stem
    return entries

def libraries():
    jars = {}
    for dep in ET.parse(TARGET / 'jxse-target.target').iter('dependency'):
        artifact = dep.findtext('artifactId')
        jars[artifact] = CACHE / (artifact + '-' + dep.findtext('version') + '.jar')
    return jars

def transports(jars):
    return [jar for key, jar in jars.items() if key == 'javax.servlet-api' or key.startswith(('jetty-', 'netty-'))]

FRAGMENTS = ['net.jxta.impl.endpoint.netty', 'net.jxta.impl.endpoint.servlethttp']

def temp_root():
    directory = Path(os.getenv('JXSE_TMP', tempfile.gettempdir()))
    if '#' in str(directory):
        raise SystemExit('Set JXSE_TMP to a local directory without # for Equinox')
    return directory


def build():
    OUT.mkdir(parents=True, exist_ok=True)
    env = os.environ.copy()
    env.setdefault('JXSE_TMP', str(temp_root()))
    subprocess.run([sys.executable, TARGET / 'smoke.py'], env=env, check=True)
    jars = libraries()
    # Compile annotation references without requiring a test engine to run a tutorial.
    for key in ['junit-jupiter-api', 'junit-platform-suite-api', 'apiguardian-api'] + [k for k in jars if jars[k] in transports(jars)]:
        if not jars[key].exists():
            dep = next(d for d in ET.parse(TARGET / 'jxse-target.target').iter('dependency')
                       if d.findtext('artifactId') == key)
            path = dep.findtext('groupId').replace('.', '/')
            url = f"https://repo.maven.apache.org/maven2/{path}/{key}/{dep.findtext('version')}/{jars[key].name}"
            subprocess.run(['curl', '-fsSL', '--retry', '2', url, '-o', jars[key].with_suffix('.part')], check=True)
            jars[key].with_suffix('.part').replace(jars[key])
    with tempfile.TemporaryDirectory() as temp:
        classes = Path(temp) / 'classes'
        sources = Path(temp) / 'sources'
        sources.write_text('\n'.join('"' + p.as_posix() + '"' for project in PROJECTS.values()
                                     for p in (project / 'src').rglob('*.java')), encoding='utf-8')
        flags = ['javac', '--release', '8', '-encoding', 'UTF-8', '-Xlint:none', '-cp']
        subprocess.run([*flags, jars['org.eclipse.osgi'], '-d', OUT, HERE / 'ExampleFramework.java'], check=True)
        libs = [jars[key] for key in ('junit-jupiter-api','junit-platform-suite-api','apiguardian-api')] + runtime_jars(jars) + [jars['org.eclipse.osgi']]
        subprocess.run([*flags, os.pathsep.join(map(str, libs)), '-d', classes, '@' + str(sources)], check=True)
        package_examples(classes)
        for name in FRAGMENTS:
            project = ROOT / name
            local = list((project / 'lib').glob('*.jar'))
            dest = Path(temp) / name
            sources.write_text('\n'.join('"' + p.as_posix() + '"' for p in (project / 'src').rglob('*.java')), encoding='utf-8')
            subprocess.run([*flags, os.pathsep.join(map(str, libs + local)), '-d', dest, '@' + str(sources)], check=True)
            with zipfile.ZipFile(OUT / (name + '.jar'), 'w', zipfile.ZIP_DEFLATED) as jar:
                for p in [project / 'META-INF/MANIFEST.MF', *(project / 'META-INF/services').glob('net.*'), *local]:
                    jar.write(p, p.relative_to(project).as_posix())
                for p in dest.rglob('*.class'):
                    jar.write(p, p.relative_to(dest).as_posix())

def package_examples(classes):
    # Keep nested classes together, including references to companion examples.
    files = defaultdict(list)
    deps = defaultdict(set)
    for f in classes.rglob('*.class'):
        name = '.'.join(f.relative_to(classes).with_suffix('').parts)
        files[name.split('$')[0]].append(f)
    result = subprocess.check_output(['jdeps', '-verbose:class', '-filter:none', classes], text=True)
    for line in result.splitlines():
        parts = line.split()
        if len(parts) >= 3 and parts[1] == '->':
            deps[parts[0].split('$')[0]].add(parts[2].split('$')[0])
    for name, entry in catalog().items():
        pending = [entry]
        included, imports = set(), set()
        while pending:
            owner = pending.pop()
            if owner in included:
                continue
            included.add(owner)
            for other in deps[owner]:
                if other in files:
                    pending.append(other)
                elif not other.startswith(('java.', 'org.junit.')):
                    imports.add(other.rpartition('.')[0])
        directory = OUT / name
        directory.mkdir(exist_ok=True)
        headers = ['Manifest-Version: 1.0', 'Bundle-ManifestVersion: 2',
                   'Bundle-SymbolicName: net.jxse.tutorials.' + name,
                   'Bundle-Version: 1.0.0', 'Bundle-RequiredExecutionEnvironment: JavaSE-1.8',
                   'Tutorial-Main: ' + entry]
        if imports:
            headers.append('Import-Package: ' + ',\r\n '.join(sorted(imports)))
        manifest = '\r\n'.join(h[:70] + ''.join('\r\n ' + h[i:i+69] for i in range(70, len(h), 69))
                               for header in headers for h in header.split('\r\n')) + '\r\n\r\n'
        with zipfile.ZipFile(directory / (name + '.jar'), 'w', zipfile.ZIP_DEFLATED) as jar:
            jar.writestr('META-INF/MANIFEST.MF', manifest)
            for owner in sorted(included):
                for f in files[owner]:
                    jar.write(f, f.relative_to(classes).as_posix())
    print('Built', len(catalog()), 'example bundles')

def runtime_jars(jars):
    runtime = [jars[x] for x in ('bcprov-jdk18on','slf4j-api','slf4j-jdk14')]
    runtime += [CACHE / (x + '.jar') for x in ('net.jxta','net.jxta.core','net.jxta.impl','net.jxse')]
    return runtime + transports(jars)

@contextmanager
def command_for(args):
    jars = libraries()
    runtime = runtime_jars(jars) + [OUT / (name + '.jar') for name in FRAGMENTS]
    cp = os.pathsep.join(map(str, [OUT, jars['org.eclipse.osgi']]))
    with tempfile.TemporaryDirectory(prefix='jxse-example-', dir=temp_root()) as tmp:
        work = Path(tmp)
        opts = ['-Djava.net.preferIPv4Stack=true', '-Duser.home=' + tmp,
                '-Dorg.osgi.framework.storage=' + str(work / 'framework')]
        if args.name in ('book.CreateLocalConfigurationExample', 'book.RetrieveModifySaveExistingConfigurationExample'):
            # The second lesson edits the configuration saved by the first one.
            work = OUT / 'configuration-lesson'
            work.mkdir(exist_ok=True)
        examples = OUT / args.name
        if args.name == 'check':
            opts.append('-Dtutorial.check=true')
            examples = work / 'check'
            examples.mkdir()
            for name in catalog():
                shutil.copyfile(OUT / name / (name + '.jar'), examples / (name + '.jar'))
        elif not args.original:
            opts.append('-Dtutorial.local=true')
            for i, pair in enumerate(PAIRS):
                if args.name in pair:
                    opts += ['-Dtutorial.role=' + ('server' if args.name == pair[0] else 'client'),
                             '-Dtutorial.port=' + str(args.port or 47100 + i * 2)]
        if args.console:
            opts.append('-Dtutorial.console=true')
        if not examples.is_dir():
            raise SystemExit('Run python tutorials.py build first')
        yield [args.java, *opts, '-cp', cp, 'ExampleFramework', examples, *runtime], work

if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('name', choices=['build', 'list', 'check', *sorted(catalog())])
    parser.add_argument('--java', default='java')
    parser.add_argument('--original', action='store_true', help='Use original network settings')
    parser.add_argument('--console', action='store_true', help='Print book Tools dialogs and decline prompts')
    parser.add_argument('--port', type=int, help='First of two consecutive loopback ports')
    args = parser.parse_args()
    if args.port is not None and not 1024 <= args.port <= 65534:
        parser.error('Choose a port from 1024 through 65534')
    if args.name == 'list':
        print('\n'.join(sorted(catalog())))
    elif args.name == 'build':
        build()
    else:
        with command_for(args) as (command, work):
            sys.exit(subprocess.call(command, cwd=work))
