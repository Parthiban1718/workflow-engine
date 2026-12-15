package com.parthiban.workflow.jdbc;

import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * PLAIN JDBC bonus: JPA illama, direct Connection + PreparedStatement + ResultSet.
 * Interview la: "Report query ku plain JDBC use pannen" nu solla.
 */
@Repository
public class ExecutionSummaryDao {

    private final DataSource dataSource;

    public ExecutionSummaryDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** status -> count (SUCCESS=5, FAILED=1, SKIPPED=3) */
    public Map<String, Long> countByStatus() {
        String sql = "SELECT status, COUNT(*) AS total FROM execution_log GROUP BY status";
        Map<String, Long> result = new LinkedHashMap<>();

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.put(rs.getString("status"), rs.getLong("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Summary query fail aachu", e);
        }
        return result;
    }

    /** workflow_id -> count, oru workflow evlo thadava run aachu nu paaka */
    public Map<String, Long> countByWorkflow() {
        String sql = "SELECT workflow_name, COUNT(*) AS total FROM execution_log "
                + "GROUP BY workflow_name ORDER BY total DESC";
        Map<String, Long> result = new LinkedHashMap<>();

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.put(rs.getString("workflow_name"), rs.getLong("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Summary query fail aachu", e);
        }
        return result;
    }
}
