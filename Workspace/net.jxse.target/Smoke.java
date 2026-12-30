import java.io.File;
import java.util.*;
import org.osgi.framework.*;
import org.osgi.framework.launch.*;

public class Smoke {
    public static void main(String[] args) throws Exception {
        Map<String,String> config = new HashMap<>();
        config.put(Constants.FRAMEWORK_STORAGE, "target/smoke-storage");
        config.put(Constants.FRAMEWORK_STORAGE_CLEAN, "onFirstInit");
        Framework fw = ServiceLoader.load(FrameworkFactory.class).iterator().next().newFramework(config);
        fw.start();
        try {
            BundleContext context = fw.getBundleContext();
            List<Bundle> bundles = new ArrayList<>();
            for (String file : args) {
                Bundle b = context.installBundle(new File(file).toURI().toString());
                bundles.add(b);
            }
            Map<String,Bundle> installed = new HashMap<>();
            for (Bundle b : bundles) {
                installed.put(b.getSymbolicName(), b);
                if (b.getHeaders().get("Fragment-Host") != null) continue;
                b.start();
                if (b.getState() != Bundle.ACTIVE) throw new AssertionError(b);
                System.out.println("ACTIVE " + b.getSymbolicName());
                if ("net.jxta".equals(b.getSymbolicName())) {
                    b.loadClass("net.jxta.id.IDFactory").getMethod("newPeerGroupID").invoke(null);
                } else if ("net.jxta.impl".equals(b.getSymbolicName())) {
                    CertificateSmoke.check(b.loadClass("net.jxta.impl.membership.pse.PSEUtils"));
                }
            }
            ServiceReference<?> ref = context.getServiceReference("net.jxse.OSGi.Services.JxseOSGiNetworkManagerService");
            if (ref == null || context.getService(ref) == null) throw new AssertionError("Missing network manager");
            context.ungetService(ref);
            System.out.println("Network manager service available");
            if (installed.containsKey("net.jxse.jdbc")) {
                checkJdbc(installed);
            }
        } finally {
            fw.stop();
            if (fw.waitForStop(10000).getType() != FrameworkEvent.STOPPED) throw new AssertionError("Shutdown failed");
        }
    }

    private static void checkJdbc(Map<String,Bundle> installed) throws Exception {
        Bundle impl = installed.get("net.jxta.impl");
        Bundle h2 = installed.get("com.h2database");
        String adapter = "net.jxse.jdbc.JdbcDataSourceAdvertisementCache";
        Class<?> provider = impl.loadClass(adapter);
        java.lang.reflect.Method available = provider.getMethod("hasJdbcdataSource");
        if (!Boolean.TRUE.equals(available.invoke(null))) throw new AssertionError("Missing H2 service");
        System.setProperty("net.jxta.impl.cm.cache.impl", adapter);
        Class<?> manager = impl.loadClass("net.jxta.impl.cm.CacheManager");
        Class<?> taskType = impl.loadClass("net.jxta.peergroup.ITaskManager");
        Object tasks = installed.get("net.jxta.core").loadClass("net.jxta.core.service.util.threads.TaskManager")
                .getConstructor().newInstance();
        try {
            Object cache = manager.getConstructor(java.net.URI.class, String.class, taskType)
                    .newInstance(java.nio.file.Files.createTempDirectory(new File(".").toPath(), "jdbc").toUri(),
                            "test", tasks);
            try {
                if (!adapter.equals(manager.getMethod("getImplClassName").invoke(cache))) {
                    throw new AssertionError("Cache fell back to another provider");
                }
                manager.getMethod("save", String.class, String.class, byte[].class, long.class, long.class)
                        .invoke(cache, "smoke", "key", new byte[] {42}, 60000L, 60000L);
                try (java.io.InputStream input = (java.io.InputStream) manager
                        .getMethod("getInputStream", String.class, String.class).invoke(cache, "smoke", "key")) {
                    if (input == null || input.read() != 42) throw new AssertionError("JDBC read failed");
                }
            } finally {
                manager.getMethod("stop").invoke(cache);
            }
        } finally {
            taskType.getMethod("shutdown").invoke(tasks);
            System.clearProperty("net.jxta.impl.cm.cache.impl");
        }
        h2.stop();
        if (Boolean.TRUE.equals(available.invoke(null))) throw new AssertionError("Stale JDBC service");
        h2.start();
        if (!Boolean.TRUE.equals(available.invoke(null))) throw new AssertionError("H2 did not rebind");
        System.out.println("JDBC write, read, removal and restart passed");
    }
}
