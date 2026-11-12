package ch.so.agi.datenportal.catalog.database;

import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PublicCatalogRoleIT {
    @Test
    void databaseRoleAllowsOnlyViewsAndNeverWriterOrSensitiveBaseTables() throws Exception {
        try (var source = DatabaseFixture.source("di_public", "DI_PUBLIC_TEST_PASSWORD");
             var connection = source.getConnection();
             var statement = connection.createStatement()) {
            connection.setReadOnly(false);
            try (var result = statement.executeQuery("SELECT title FROM di_api_public.datasets")) {
                assertTrue(result.next(), "Positive control must prove real public data");
            }
            for (String sql : List.of(
                    "SELECT * FROM di_management.principal",
                    "SELECT * FROM di_management.authorityassignment",
                    "SELECT * FROM di_management.submission",
                    "SELECT objectkey FROM di_management.distribution",
                    "UPDATE di_api_public.offices SET name='forbidden'",
                    "INSERT INTO di_api_public.offices (id) VALUES ('forbidden')",
                    "CREATE TABLE di_api_public.forbidden(id integer)")) {
                var error = assertThrows(SQLException.class, () -> statement.execute(sql));
                assertEquals("42501", error.getSQLState(), sql);
            }
            var error = assertThrows(SQLException.class,
                    () -> statement.execute("SELECT objectkey FROM di_api_public.distributions"));
            assertEquals("42703", error.getSQLState());
        }
    }
}
