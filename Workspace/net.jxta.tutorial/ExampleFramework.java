import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ServiceLoader;
import org.osgi.framework.Bundle;
import org.osgi.framework.Constants;
import org.osgi.framework.launch.Framework;
import org.osgi.framework.launch.FrameworkFactory;

/** One framework per example, with no JXTA classes on the launcher class path. */
public final class ExampleFramework {
    public static void main(String[] args) throws Exception {
        try {
            run(args);
        } catch (Throwable failure) {
            failure.printStackTrace();
            System.exit(1);
        }
        System.exit(0);
    }

    private static void run(String[] args) throws Exception {
        // Each disposable peer has its own identity and in-memory keystore password.
        System.setProperty("impl.membership.pse.authentication.principal", "example-" + java.util.UUID.randomUUID());
        System.setProperty("impl.membership.pse.authentication.password", java.util.UUID.randomUUID().toString());
        Framework framework = ServiceLoader.load(FrameworkFactory.class).iterator().next()
                .newFramework(Collections.singletonMap(Constants.FRAMEWORK_STORAGE,
                        System.getProperty(Constants.FRAMEWORK_STORAGE, "framework")));
        framework.start();
        try {
            List<Bundle> libraries = new ArrayList<>();
            for (int i = 1; i < args.length; i++) {
                Bundle bundle = framework.getBundleContext().installBundle(new File(args[i]).toURI().toString());
                if (bundle.getHeaders().get(Constants.FRAGMENT_HOST) == null) {
                    libraries.add(bundle);
                }
            }
            for (Bundle library : libraries) {
                library.start();
            }
            File[] examples = new File(args[0]).listFiles((dir, name) -> name.endsWith(".jar"));
            if (examples == null || examples.length == 0) throw new IllegalStateException("Build the tutorials first");
            for (File jar : examples) {
                Bundle example = framework.getBundleContext().installBundle(jar.toURI().toString());
                example.start();
                Class<?> entry = example.loadClass(example.getHeaders().get("Tutorial-Main"));
                java.lang.reflect.Method main = entry.getMethod("main", String[].class);
                System.out.println("ACTIVE " + example.getSymbolicName());
                if (!Boolean.getBoolean("tutorial.check")) {
                    Thread.currentThread().setContextClassLoader(entry.getClassLoader());
                    main.invoke(null, (Object) new String[0]);
                }
            }
        } finally {
            framework.stop();
            framework.waitForStop(10000);
        }
    }
}
