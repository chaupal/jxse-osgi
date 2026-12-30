"""Build the workspace bundles and exercise the minimal target."""
import argparse
import os
from pathlib import Path
import subprocess
import tempfile
import xml.etree.ElementTree as ET
import zipfile

here = Path(__file__).resolve().parent
workspace = here.parent
cache = here / 'target' / 'minimal'
cache.mkdir(parents=True, exist_ok=True)
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--jdbc', action='store_true', help='Also verify the optional OSGi JDBC adapter with H2')
parser.add_argument('--legacy', action='store_true', help='Include XIndice migration support')
parser.add_argument('--json', action='store_true', help='Build and start the optional Gson adapter')
options = parser.parse_args()
projects = ['net.jxta', 'net.jxta.core', 'net.jxta.impl', 'net.jxse']
artifacts = {'org.eclipse.osgi', 'slf4j-api', 'slf4j-jdk14', 'bcprov-jdk18on'}
if options.legacy:
    projects.append("net.jxta.legacy")
if options.json:
    projects.append('net.jxse.json')
    artifacts.add('gson')
if options.jdbc:
    projects.append('net.jxse.jdbc')
    artifacts.update({'org.osgi.service.jdbc', 'h2'})
# Fail early if the standalone and PDE targets drift apart.
def coordinates(path):
    return {dep.findtext('artifactId'): (dep.findtext('groupId'), dep.findtext('version'))
            for dep in ET.parse(path).iter('dependency')}

development = here / 'jxse-target.target'
minimal = workspace / 'net.jxse.minimal.feature' / 'jxse-minimal.target'
full = coordinates(development)
if minimal.exists() and coordinates(minimal) != {
        name: full[name] for name in artifacts - {'gson', 'h2', 'org.osgi.service.jdbc'}}:
    raise SystemExit('Check dependency versions in jxse-minimal.target and jxse-target.target')

jars = []
for dep in ET.parse(development).iter('dependency'):
    group, artifact, version = [dep.findtext(k) for k in ('groupId', 'artifactId', 'version')]
    if artifact not in artifacts:
        continue
    jar = cache / f'{artifact}-{version}.jar'
    if not jar.exists():
        url = f"https://repo.maven.apache.org/maven2/{group.replace('.', '/')}/{artifact}/{version}/{jar.name}"
        tmp = jar.with_suffix('.part')
        subprocess.run(['curl', '-fsSL', '--retry', '2', url, '-o', tmp], check=True)
        tmp.replace(jar)
    jars.append(jar)

with tempfile.TemporaryDirectory(dir=os.getenv('JXSE_TMP')) as temp:
    os.chdir(temp)
    try:
        framework = next(j for j in jars if j.name.startswith('org.eclipse.osgi-'))
        runtime = [j for j in jars if j != framework]
        cp = list(jars)
        flags = ['--release', '8', '-Xlint:none', '-encoding', 'UTF-8']
        for name in projects:
            project = workspace / name
            classes = Path(name)
            classes.mkdir()
            src = project / 'src'
            sources = []
            for source in src.rglob('*.java'):
                if source.name == 'IOUtils.java':
                    # Two Windows-1252 smart quotes in the original Javadoc.
                    Path('IOUtils.java').write_text(source.read_text(encoding='cp1252'), encoding='utf-8')
                    source = Path('IOUtils.java')
                sources.append('"' + source.as_posix() + '"')
            if sources:
                Path('sources').write_text('\n'.join(sources), encoding='utf-8')
                # Keep the protocol API build independent of all providers and libraries.
                classpath = [classes] if name == 'net.jxta' else cp
                subprocess.run(['javac', *flags, '-cp', os.pathsep.join(map(str, classpath)),
                                '-d', classes, '@sources'], check=True)
            bundle = cache / (name + '.jar')
            with zipfile.ZipFile(bundle, 'w', zipfile.ZIP_DEFLATED) as out:
                for base, pattern in [(project, 'META-INF/MANIFEST.MF'), (project, 'lib/*.jar'),
                                      (project, 'META-INF/services/net.*'), (src, '**/*'),
                                      (classes, '**/*.class')]:
                    for f in base.glob(pattern):
                        if f.is_file() and f.suffix != '.java':
                            out.write(f, f.relative_to(base).as_posix())
            runtime.append(bundle)
            cp.append(bundle)
        subprocess.run(['javac', *flags, '-cp', framework, '-d', '.', here / 'Smoke.java',
                        here / 'CertificateSmoke.java'], check=True)
        plain = [jar for jar in runtime if not jar.name.startswith(('net.jxta.legacy.', 'org.osgi.', 'gson-', 'net.jxse.json.', 'h2-', 'net.jxse.jdbc.'))]
        standalone = os.pathsep.join(['.'] + [str(jar) for jar in plain])
        for java in dict.fromkeys(['java', os.environ.get('TEST_JAVA', 'java')]):
            subprocess.run([java, '-cp', standalone, 'CertificateSmoke'], check=True, timeout=60)
            opts = ['-Dnet.jxse.jdbc.cache=org.h2.Driver'] if options.jdbc else []
            subprocess.run([java, *opts, '-cp', '.' + os.pathsep + str(framework),
                            'Smoke', *runtime], check=True, timeout=60)
        profiles = {'standalone': plain, 'equinox': [framework, *plain]}
        if options.json:
            profiles['equinox-json'] = [framework, *plain, *(j for j in runtime if j.name.startswith(('gson-', 'net.jxse.json.')))]
        if options.jdbc:
            profiles['equinox-jdbc'] = [framework, *(j for j in runtime if not j.name.startswith(('gson-', 'net.jxse.json.')))]
        for name, files in profiles.items():
            (cache / (name + '.txt')).write_text(''.join(jar.name + '\n' for jar in files), encoding='utf-8')
    finally:
        os.chdir(here)
