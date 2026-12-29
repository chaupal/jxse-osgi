import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.junit.platform.launcher.*;
import org.junit.platform.launcher.core.*;
import org.junit.platform.launcher.listeners.*;
import org.junit.platform.reporting.legacy.xml.LegacyXmlReportGeneratingListener;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectMethod;

/** Select leaf test classes explicitly so nested suites do not duplicate tests. */
public final class JupiterRun {
    public static void main(String[] args) throws Exception {
        List<String> names = Files.readAllLines(Paths.get(args[0]));
        int failures;
        if ("osgi".equals(args[1])) {
            failures = EquinoxRun.run(names, Arrays.copyOfRange(args, 2, args.length));
        } else {
            List<Class<?>> tests = new ArrayList<>();
            for (String name : names) tests.add(Class.forName(name, false, JupiterRun.class.getClassLoader()));
            failures = execute(tests);
        }
        System.exit(failures == 0 ? 0 : 1);
    }

    static int execute(List<Class<?>> tests) throws IOException {
        LauncherDiscoveryRequestBuilder request = LauncherDiscoveryRequestBuilder.request()
                .filters(EngineFilter.includeEngines("junit-jupiter"));
        String method = System.getProperty("jxse.test.method");
        for (Class<?> test : tests) {
            if (method == null) request.selectors(selectClass(test));
            else request.selectors(selectMethod(test, method));
        }
        Launcher launcher = LauncherFactory.create();
        TestPlan plan = launcher.discover(request.build());
        if (Boolean.getBoolean("jxse.test.discover")) {
            // Ask Jupiter for the actual methods, including inherited tests.
            List<String> entries = new ArrayList<>();
            for (TestIdentifier root : plan.getRoots()) {
                for (TestIdentifier type : plan.getChildren(root)) {
                    if (!(type.getSource().orElse(null) instanceof org.junit.platform.engine.support.descriptor.ClassSource)) continue;
                    String name = ((org.junit.platform.engine.support.descriptor.ClassSource)
                            type.getSource().get()).getClassName();
                    for (TestIdentifier child : plan.getChildren(type)) {
                        String selector = "";
                        if (child.getSource().orElse(null) instanceof org.junit.platform.engine.support.descriptor.MethodSource) {
                            org.junit.platform.engine.support.descriptor.MethodSource source =
                                    (org.junit.platform.engine.support.descriptor.MethodSource) child.getSource().get();
                            selector = source.getMethodName();
                        }
                        entries.add(name + "\t" + selector + "\t" + child.getUniqueId());
                    }
                }
            }
            Collections.sort(entries);
            Files.write(Paths.get("discovered.tsv"), entries);
            return entries.isEmpty() ? 1 : 0;
        }
        SummaryGeneratingListener summary = new SummaryGeneratingListener();
        PrintWriter out = new PrintWriter(System.out, true);
        launcher.execute(plan, summary,
                new LegacyXmlReportGeneratingListener(Paths.get("report"), out));
        TestExecutionSummary result = summary.getSummary();
        result.printFailuresTo(out);
        result.printTo(out);
        if (result.getTestsFoundCount() == 0) throw new AssertionError("No tests discovered");
        return result.getTotalFailureCount() == 0 ? 0 : 1;
    }
}
