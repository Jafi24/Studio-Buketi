package app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Connect implements AutoCloseable {
    private static final String DEFAULT_URL = "jdbc:sqlite:flower_studio.db";
    private final Connection conn;

    public Connect() throws SQLException {
        this.conn = DriverManager.getConnection(DEFAULT_URL);
    }

    public Connection getConnection() {
        return conn;
    }

    @Override
    public void close() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
    }
}