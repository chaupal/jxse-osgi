import java.io.File;
import java.util.*;
import org.osgi.framework.*;
import org.osgi.framework.launch.*;

/** Use the actual host bundles. Test classes attach as fragments for package access. */
final class EquinoxRun {
    static int run(List<String> names, String[] paths) throws Exception {
        Map<String,String> config = new HashMap<>();
        config.put(Constants.FRAMEWORK_STORAGE, "framework");
        config.put(Constants.FRAMEWORK_STORAGE_CLEAN, "onFirstInit");
        config.put(Constants.FRAMEWORK_BUNDLE_PARENT, Constants.FRAMEWORK_BUNDLE_PARENT_APP);
        config.put(Constants.FRAMEWORK_BOOTDELEGATION,
            "org.junit.*,org.apiguardian.*,org.opentest4j,org.hamcrest,org.hamcrest.*," +
            "org.jmock,org.jmock.*,net.sf.cglib.*,org.objenesis.*,org.apache.log4j,org.apache.log4j.*," +
            "org.h2,org.h2.*,org.apache.derby.*,org.jboss.netty.*,javax.servlet,javax.servlet.*,org.eclipse.jetty.*");
        Framework fw = ServiceLoader.load(FrameworkFactory.class).iterator().next().newFramework(config);
        fw.start();
        try {
            Map<String,Bundle> bundles = new LinkedHashMap<>();
            for (String path : paths) {
                Bundle b = fw.getBundleContext().installBundle(new File(path).toURI().toString());
                bundles.put(b.getSymbolicName(), b);
            }
            for (Bundle b : bundles.values()) {
                if (b.getHeaders().get(Constants.FRAGMENT_HOST) == null) b.start();
            }
            List<Class<?>> tests = new ArrayList<>();
            for (String name : names) {
                String owner = name.startsWith("net.jxse.") ? "net.jxse"
                        : name.startsWith("net.jxta.impl.") ? "net.jxta.impl"
                        : name.startsWith("net.jxta.core.") ? "net.jxta.core" : "net.jxta";
                Bundle host = bundles.get(owner);
                Class<?> test = host.loadClass(name);
                if (FrameworkUtil.getBundle(test) != host) throw new AssertionError("Incorrect host for " + name);
                tests.add(test);
            }
            return JupiterRun.execute(tests);
        } finally {
            fw.stop();
            if (fw.waitForStop(30000).getType() != FrameworkEvent.STOPPED) throw new AssertionError("Shutdown failed");
        }
    }
}
