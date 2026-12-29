package net.jxse.jdbc;

import java.io.IOException;
import java.net.URI;
import java.sql.SQLException;
import java.util.Properties;

import javax.sql.ConnectionPoolDataSource;

import org.osgi.service.jdbc.DataSourceFactory;

import net.jxta.impl.cm.sql.JdbcAdvertisementCache;
import net.jxta.core.service.util.threads.TaskManager;
import net.jxta.peergroup.ITaskManager;

public class JdbcDataSourceAdvertisementCache extends JdbcAdvertisementCache {
    public JdbcDataSourceAdvertisementCache(URI root, String area, ITaskManager tasks) throws IOException {
        super(root, area, tasks);
    }

    public JdbcDataSourceAdvertisementCache(URI root, String area, ITaskManager tasks, long gc, boolean deltas)
            throws IOException {
        super(root, area, tasks, gc, deltas);
    }

	
	public JdbcDataSourceAdvertisementCache(URI storeRoot, String areaName, TaskManager taskManager) throws IOException {
		super(storeRoot, areaName, taskManager);
	}
	
	public JdbcDataSourceAdvertisementCache(URI storeRoot, String areaName, TaskManager taskManager, long gcinterval, boolean trackDeltas) throws IOException {
		super(storeRoot, areaName, taskManager, gcinterval, trackDeltas);
	}
	
	/**
	 * Returns true if a JDBC datasource factory has been registered
	 * @return
	 */
	public static boolean hasJdbcdataSource(){
		JdbcDataSourceFactoryDispatcher dispatcher = JdbcDataSourceFactoryDispatcher.getInstance();
		return ( dispatcher.getFactory() != null );
	}
	
    @Override
    protected ConnectionPoolDataSource createDataSource() {
        JdbcDataSourceFactoryDispatcher dispatcher = JdbcDataSourceFactoryDispatcher.getInstance();
        DataSourceFactory factory = dispatcher.getFactory();
        if (factory == null) {
            throw new IllegalStateException("No JDBC service for " + dispatcher.getDriverName());
        }
        String url = System.getProperty("net.jxse.jdbc.url");
        if (url == null && "org.h2.Driver".equals(dispatcher.getDriverName())) {
            url = "jdbc:h2:" + dbDir.getAbsolutePath() + ";NON_KEYWORDS=VALUE";
        }
        if (url == null) {
            throw new IllegalStateException("Set net.jxse.jdbc.url for the configured JDBC driver");
        }
        Properties properties = new Properties();
        properties.setProperty(DataSourceFactory.JDBC_URL, url);
        try {
            return factory.createConnectionPoolDataSource(properties);
        } catch (SQLException failure) {
            throw new IllegalStateException("Cannot create JDBC connection pool", failure);
        }
    }

    @Override
    protected void shutdownDb() {
        // The provider owns the database lifecycle.
    }
}
