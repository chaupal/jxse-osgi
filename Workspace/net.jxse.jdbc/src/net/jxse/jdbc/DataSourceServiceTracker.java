package net.jxse.jdbc;

import java.util.HashMap;
import java.util.Map;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.osgi.service.jdbc.DataSourceFactory;
import org.osgi.util.tracker.ServiceTrackerCustomizer;

/** Track the configured driver and respect OSGi service ranking and removal. */
public class DataSourceServiceTracker implements ServiceTrackerCustomizer<DataSourceFactory, DataSourceFactory> {
    private final BundleContext context;
    private final JdbcDataSourceFactoryDispatcher dispatcher = JdbcDataSourceFactoryDispatcher.getInstance();
    private final Map<ServiceReference<DataSourceFactory>, DataSourceFactory> factories = new HashMap<>();

    public DataSourceServiceTracker(BundleContext context) {
        this.context = context;
    }

    @Override
    public DataSourceFactory addingService(ServiceReference<DataSourceFactory> reference) {
        DataSourceFactory factory = context.getService(reference);
        if (factory != null) {
            synchronized (this) {
                factories.put(reference, factory);
                select();
            }
        }
        return factory;
    }

    protected synchronized DataSourceFactory lookupDsf(String driverName) {
        ServiceReference<DataSourceFactory> best = null;
        for (ServiceReference<DataSourceFactory> reference : factories.keySet()) {
            if (driverName != null && driverName.equals(reference.getProperty(DataSourceFactory.OSGI_JDBC_DRIVER_CLASS))
                    && (best == null || reference.compareTo(best) > 0)) {
                best = reference;
            }
        }
        return best == null ? null : factories.get(best);
    }

    private void select() {
        dispatcher.setDataSourceFactory(lookupDsf(dispatcher.getDriverName()));
    }

    @Override
    public synchronized void modifiedService(ServiceReference<DataSourceFactory> reference, DataSourceFactory factory) {
        select();
    }

    @Override
    public void removedService(ServiceReference<DataSourceFactory> reference, DataSourceFactory factory) {
        synchronized (this) {
            factories.remove(reference);
            select();
        }
        context.ungetService(reference);
    }
}
