package exam;

import java.sql.*;
import java.util.*;

/** Small JDBC helper. Every query uses PreparedStatement, which blocks SQL injection. */
public final class Db {
    private static String url;

    public static void init(String jdbcUrl) throws Exception {
        Class.forName("org.h2.Driver");
        // Keep the database open between queries, otherwise H2 reopens the file each time.
        url = jdbcUrl + ";DB_CLOSE_DELAY=-1";
        try (Connection c = open(); Statement s = c.createStatement()) {
            for (String sql : Schema.TABLES) s.execute(sql);
        }
        if (one("SELECT COUNT(*) AS n FROM users").num("n") == 0) Schema.seed();
    }

    static Connection open() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    /** One result row. Column names are read in lower case. */
    public static final class Row extends HashMap<String, Object> {
        public String str(String k) { Object v = get(k); return v == null ? "" : v.toString(); }
        public int num(String k) { Object v = get(k); return v == null ? 0 : ((Number) v).intValue(); }
        public double dec(String k) { Object v = get(k); return v == null ? 0 : ((Number) v).doubleValue(); }
        public long time(String k) { Object v = get(k); return v == null ? 0 : ((Number) v).longValue(); }
        public boolean is(String k) { return Boolean.TRUE.equals(get(k)); }
    }

    public static List<Row> list(String sql, Object... args) {
        try (Connection c = open(); PreparedStatement p = prepare(c, sql, args); ResultSet r = p.executeQuery()) {
            List<Row> rows = new ArrayList<>();
            ResultSetMetaData m = r.getMetaData();
            while (r.next()) {
                Row row = new Row();
                for (int i = 1; i <= m.getColumnCount(); i++)
                    row.put(m.getColumnLabel(i).toLowerCase(), r.getObject(i));
                rows.add(row);
            }
            return rows;
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    /** First row, or null when nothing matches. */
    public static Row one(String sql, Object... args) {
        List<Row> rows = list(sql, args);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public static int run(String sql, Object... args) {
        try (Connection c = open(); PreparedStatement p = prepare(c, sql, args)) {
            return p.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    public static int insert(String sql, Object... args) {
        try (Connection c = open()) {
            return insert(c, sql, args);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    static int insert(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql, new String[] {"id"})) {
            bind(p, args);
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) {
                k.next();
                return k.getInt(1);
            }
        }
    }

    public interface Work<T> { T apply(Connection c) throws SQLException; }

    /** Runs several statements together: either all succeed or none do. */
    public static <T> T transaction(Work<T> work) {
        try (Connection c = open()) {
            c.setAutoCommit(false);
            try {
                T result = work.apply(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    static PreparedStatement prepare(Connection c, String sql, Object... args) throws SQLException {
        PreparedStatement p = c.prepareStatement(sql);
        bind(p, args);
        return p;
    }

    private static void bind(PreparedStatement p, Object... args) throws SQLException {
        for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
    }
}
