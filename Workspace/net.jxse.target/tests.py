from pathlib import Path as P
import os,subprocess as sub,sys,tempfile,zipfile,re
def pathlist(paths):
    return os.pathsep.join(str(p.resolve()) for p in paths)
def run(work,java,mode,libs,framework,bundles,classes,scope='.*',minimal_tcp=False):
    targets=[]
    for p in classes.rglob('*.class'):
        if '$' in p.name:continue
        name='.'.join(p.relative_to(classes).with_suffix('').parts)
        # Include unconventional names and inherited tests on conventionally named subclasses.
        if not (name.endswith(('Test','Tests','TestCase','TestRouteAdv')) or
                b'Lorg/junit/jupiter/api/Test' in p.read_bytes() or
                b'Lorg/junit/jupiter/params/ParameterizedTest;' in p.read_bytes()):continue
        if mode=='plain' and 'OSGi' in name:continue
        if re.fullmatch(scope,name):targets.append(name)
    if not targets:raise ValueError('No matching tests')
    work.mkdir(parents=True,exist_ok=True)
    cp=[out/'launcher',root/'test.net.jxta/resources']+libs
    runtime=[]
    if mode=='plain':
        cp+=[classes]+[jar for jar in bundles if 'jdbc' not in jar.name]
    else:
        cp+=[framework]
        runtime=list(bundles)
        for host in ['net.jxta','net.jxta.core','net.jxta.impl','net.jxse']:
            fragment=work/(host+'.tests.jar')
            with zipfile.ZipFile(fragment,'w') as z:
                z.writestr('META-INF/MANIFEST.MF','Manifest-Version: 1.0\nBundle-ManifestVersion: 2\nBundle-SymbolicName: tests.'+host+'\nFragment-Host: '+host+('\nExport-Package: net.jxta.test.util,net.jxta.test.http' if host=='net.jxta' else '')+'\nDynamicImport-Package: net.jxta.*,net.jxse,net.jxse.*' + (',com.google.gson,io.netty.*' if not minimal_tcp else '') + '\n\n')
                descriptor = 'META-INF/services/net.jxta.platform.Module'
                if host == 'net.jxta.impl' and (classes/descriptor).exists():
                    z.write(classes/descriptor,descriptor)
                for p in classes.rglob('*.class'):
                    name=p.relative_to(classes).as_posix()
                    owner = ('net.jxse' if name.startswith('net/jxse/') else
                             'net.jxta.impl' if name.startswith(('net/jxta/impl/', 'net/jxta/core/server/')) else
                             'net.jxta.core' if name.startswith('net/jxta/core/') else
                             'net.jxta')
                    if host == owner:
                        z.write(p,name)
            runtime.append(fragment)
    opts=['-Xmx768m','-Djava.net.preferIPv4Stack=true','-Djunit.jupiter.execution.timeout.default=90 s']
    if not java8:opts+=['--add-opens=java.base/java.lang=ALL-UNNAMED']
    if minimal_tcp:
        opts.append('-Djxse.test.method=testTcpComms')
    def command(cwd, extra):
        return [java,*opts,'-Duser.home='+str(cwd.resolve()),'-Djava.io.tmpdir='+str(cwd.resolve()),
                *extra,'-cp',pathlist(cp),'JupiterRun','names',mode,*[p.resolve() for p in runtime]]

    import shutil
    with tempfile.TemporaryDirectory(dir=os.getenv('JXSE_TMP'),prefix='jxse-plan-') as tmp:
        cwd=P(tmp)
        (cwd/'names').write_text('\n'.join(sorted(targets)))
        with (work/'discovery.log').open('w') as log:
            sub.run(command(cwd,['-Djxse.test.discover=true']),cwd=cwd,stdout=log,
                    stderr=sub.STDOUT,check=True,timeout=120)
        shutil.copy2(cwd/'discovered.tsv',work)
    methods={}
    for line in (work/'discovered.tsv').read_text(encoding='utf-8').splitlines():
        name,method,uid=line.split('\t')
        methods.setdefault(name,[]).append(method)
    groups={}
    for name in sorted(methods):
        # Each transport needs its own JVM because peers share process-wide state.
        if name.rsplit('.',1)[-1] in ('AdHocCommsTest','RelayedCommsTest'):
            if not all(methods[name]) or len(set(methods[name])) != len(methods[name]):
                raise ValueError('Ambiguous isolated test methods in '+name)
            for method in methods[name]:
                groups[name+'@'+method]=[name]
            continue
        isolate=name.endswith(('CommsTest','BlockingPipeAcceptTest','RefJxtaLoaderTest','CharacteriseHttpMessageReceiverTest','TestRouteAdv'))
        # Secure local pipes depend on the peer's process-wide transport state.
        isolate = isolate or name == 'net.jxta.pipe.PipeTest'
        groups.setdefault(name if isolate else 'core',[]).append(name)
    failed=[]
    results=[]
    for group,names in groups.items():
        cwd=P(tempfile.mkdtemp(dir=os.getenv('JXSE_TMP'),prefix='jxse-'))
        (cwd/'names').write_text('\n'.join(names))
        extra = ['-Djxse.test.method='+group.split('@')[1]] if '@' in group else []
        if group.endswith('RefJxtaLoaderTest'):
            # Missing modules exercise the real timeout path without waiting a minute.
            extra.append('-Dnet.jxta.impl.loader.RefJxtaLoader.maxTransferTime=5000')
        cmd=command(cwd,extra)
        print(work,group,flush=True)
        with (cwd/'run.log').open('w') as log:
            try: code=sub.run(cmd,cwd=cwd,stdout=log,stderr=sub.STDOUT,timeout=480 if group=='core' else 150).returncode
            except sub.TimeoutExpired as exc:
                print('Test JVM timed out after',exc.timeout,'seconds',file=log)
                code=-1
        dest=work/group
        dest.mkdir()
        shutil.copy2(cwd/'run.log',dest)
        if (cwd/'report').exists():shutil.copytree(cwd/'report',dest/'report')
        for crash in cwd.glob("hs_err_pid*.log"):
            shutil.copy2(crash,dest)
        shutil.rmtree(cwd,ignore_errors=True)
        report=dest/'report/TEST-junit-jupiter.xml'
        if code or not report.exists():failed.append(group)
        if report.exists():
            data=ET.parse(report).getroot()
            if not int(data.get('tests',0)) or int(data.get('errors',0))+int(data.get('failures',0)):
                if group not in failed:failed.append(group)
            for case in data.iter('testcase'):
                outcome=next((k for k in ('failure','error','skipped') if case.find(k) is not None),'passed')
                reason='' if outcome=='passed' else case.find(outcome).get('message','')
                results.append([case.get('classname'),case.get('name'),outcome,reason])
            print({k:data.get(k) for k in ('tests','skipped','failures','errors')}, flush=True)
    import csv
    with (work/'results.csv').open('w',newline='',encoding='utf-8') as f:
        writer=csv.writer(f)
        writer.writerow(['Class','Test','Outcome','Reason'])
        writer.writerows(sorted(results))
    print(mode, {k:sum(r[2]==k for r in results) for k in ('passed','skipped','failure','error')},flush=True)
    return failed


if __name__ == '__main__':
    import argparse
    import xml.etree.ElementTree as ET
    from datetime import datetime
    parser = argparse.ArgumentParser(description="Run JXSE Jupiter tests in isolated JVMs")
    parser.add_argument('--mode', choices=['plain','osgi','both'], default='both')
    selection = parser.add_mutually_exclusive_group()
    selection.add_argument('--scope', default='.*', help='Full regular expression for test class names')
    selection.add_argument('--minimal-tcp', action='store_true',
                           help='Exchange messages using only JDK TCP, the base bundles and JUnit')
    selection.add_argument('--network', dest='scope', action='store_const',
                           const='.*(CommsTest|ShutdownIsolationTest|[.]pipe[.]PipeTest|BlockingPipeAcceptTest|CharacteriseHttpMessageReceiverTest|RefJxtaLoaderTest|TestRouteAdv)',
                           help='Run the isolated communication, receiver, loader and routing tests')
    parser.add_argument('--java', default=os.environ.get('TEST_JAVA','java'))
    args = parser.parse_args()
    if args.minimal_tcp:
        args.scope = '.*[.](AdHoc|Relayed)CommsTest'
    here = P(__file__).resolve().parent
    root = here.parent
    cache = here/'target/minimal'
    out = here/'target/tests'/datetime.now().strftime('%Y%m%d-%H%M%S-%f')
    out.mkdir(parents=True)
    java8 = 'version "1.8.' in sub.check_output([args.java,'-version'],stderr=sub.STDOUT,text=True)
    sub.run([sys.executable,here/'smoke.py',*([] if args.minimal_tcp else ['--json','--legacy'])],cwd=here,check=True)
    bundles = []
    libs = []
    for dep in ET.parse(here/'jxse-target.target').iter('dependency'):
        g,a,v = (dep.findtext(k) for k in ('groupId','artifactId','version'))
        jar = cache/f'{a}-{v}.jar'
        if args.minimal_tcp and not (a.startswith('junit-') or a in (
                'org.eclipse.osgi','bcprov-jdk18on','slf4j-api','slf4j-jdk14','apiguardian-api','opentest4j')):
            continue
        if a == 'org.eclipse.osgi':
            framework = jar
        elif a in ('gson','bcprov-jdk18on','slf4j-api','slf4j-jdk14'):
            bundles.append(jar)
        elif a in ('derby','h2','javax.servlet-api','hamcrest','apiguardian-api','opentest4j') or a.startswith(('junit-','jetty-','netty-')):
            if not jar.exists():
                url = f"https://repo.maven.apache.org/maven2/{g.replace('.', '/')}/{a}/{v}/{jar.name}"
                tmp = P(tempfile.gettempdir()) / (jar.name + str(os.getpid()) + '.part')
                sub.run(['curl','-fsSL','--retry','2',url,'-o',tmp],check=True)
                jar.write_bytes(tmp.read_bytes())
                tmp.unlink()
            (bundles if a.startswith('netty-') else libs).append(jar)
    bundles.extend([cache/'net.jxta.jar',cache/'net.jxta.core.jar',cache/'net.jxta.impl.jar',cache/'net.jxse.jar'])
    if not args.minimal_tcp:
        bundles.extend([cache/'net.jxse.json.jar',cache/'net.jxta.legacy.jar'])
        libs += [root/'test.net.jxta/lib/apache/log4j-1.2.17.jar']
        libs += [p for p in (root/'test.net.jxta/lib/jmock').glob('*.jar')
                 if 'junit' not in p.name and 'hamcrest' not in p.name and p.name!='cglib-3.3.0.jar']
    flags = ['javac','--release','8','-encoding','UTF-8','-Xlint:none','-cp',pathlist(libs+bundles+[framework])]
    sub.run([*flags,'-d',out/'launcher',here/'JupiterRun.java',here/'EquinoxRun.java'],check=True)
    if args.minimal_tcp:
        peers = root/'test.net.jxse/src/net/jxse/systemtests/colocated'
        sources = [peers/'AdHocCommsTest.java',peers/'RelayedCommsTest.java',peers/'SystemTestUtils.java',peers/'PipeEnds.java',peers/'configs/PeerConfigurator.java']
    else:
        sources = list(root.glob('test.*/src/**/*.java'))+list(root.glob('net.jxta.impl.*/src/**/*.java'))
    (out/'sources').write_text('\n'.join('"'+p.as_posix()+'"' for p in sources),encoding='utf-8')
    sub.run([*flags,'-d',out/'classes','@'+str(out/'sources')],check=True)
    if not args.minimal_tcp:
        # The test runner attaches optional implementations as host fragments.
        descriptor = P('META-INF/services/net.jxta.platform.Module')
        providers = sorted(root.glob('net.jxta.impl.endpoint.*/'+descriptor.as_posix()))
        (out/'classes'/descriptor).parent.mkdir(parents=True,exist_ok=True)
        (out/'classes'/descriptor).write_text(''.join(p.read_text(encoding='utf-8') for p in providers),encoding='utf-8')
    failures = []
    for mode in (['plain','osgi'] if args.mode=='both' else [args.mode]):
        failures += [(mode,g) for g in run(out/mode,args.java,mode,libs,framework,bundles,out/'classes',args.scope,args.minimal_tcp)]
    print('Reports',out)
    if failures:sys.exit('Failed test groups '+str(failures))
