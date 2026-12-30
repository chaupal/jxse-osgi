package net.jxta.impl.cm.sql;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Statement;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ManagedCacheTest {
    @Test void reopenAndRelease() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:managed;NON_KEYWORDS=VALUE");
        try (Connection owner = source.getConnection()) {
            JdbcAdvertisementCache first = JdbcAdvertisementCache.open(source);
            try {
                first.save("dir", "id", new byte[] {42}, 60000, 60000);
            } finally {
                first.stop();
            }
            JdbcAdvertisementCache second = JdbcAdvertisementCache.open(source);
            try {
                assertEquals(42, second.getInputStream("dir", "id").read());
            } finally {
                second.stop();
            }
            assertFalse(owner.isClosed());
            try (Statement statement = owner.createStatement()) {
                statement.execute("DROP TABLE IndexField");
            }
            assertThrows(IOException.class, () -> JdbcAdvertisementCache.open(source));
        }
    }
}
