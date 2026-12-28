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
            for (Bundle b : bundles) {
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
        } finally {
            fw.stop();
            if (fw.waitForStop(10000).getType() != FrameworkEvent.STOPPED) throw new AssertionError("Shutdown failed");
        }
    }
}
