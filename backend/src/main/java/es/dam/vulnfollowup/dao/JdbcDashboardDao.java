package es.dam.vulnfollowup.dao;

import es.dam.vulnfollowup.model.RemediationStatus;
import es.dam.vulnfollowup.model.Severity;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.Map;

/**
 * DAO written with plain JDBC (the rest of the persistence layer uses JPA).
 * The connection comes from the same pool Spring configures, so there are no credentials here.
 * try-with-resources closes the connection, the statement and the result set even if something fails.
 */
@Repository
public class JdbcDashboardDao implements DashboardDao {

    private static final String COUNT_BY_SEVERITY =
            "SELECT severity, COUNT(*) AS total FROM vulnerability GROUP BY severity";

    private static final String COUNT_BY_STATUS =
            "SELECT status, COUNT(*) AS total FROM vulnerability GROUP BY status";

    private final DataSource dataSource;

    public JdbcDashboardDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Map<Severity, Long> countBySeverity() {
        return count(COUNT_BY_SEVERITY, Severity.class);
    }

    @Override
    public Map<RemediationStatus, Long> countByStatus() {
        return count(COUNT_BY_STATUS, RemediationStatus.class);
    }

    /** Runs a "SELECT enum_column, COUNT(*)" query and maps each row to the enum. */
    private <E extends Enum<E>> Map<E, Long> count(String sql, Class<E> type) {
        Map<E, Long> result = new EnumMap<>(type);
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                result.put(Enum.valueOf(type, rows.getString(1)), rows.getLong("total"));
            }
        } catch (SQLException e) {
            throw new DataAccessResourceFailureException("Could not read the dashboard counts", e);
        }
        return result;
    }
}
