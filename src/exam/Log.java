package exam;

/** Activity log: who did what and when. Shown to the admin. Never stops the real work if logging fails. */
final class Log {
    static void add(Integer userId, String action, String detail) {
        try {
            if (detail.length() > 200) detail = detail.substring(0, 200);
            Db.run("INSERT INTO activity_log(at,user_id,action,detail) VALUES(?,?,?,?)",
                    System.currentTimeMillis(), userId, action, detail);
        } catch (RuntimeException ignored) {
            // logging is best effort
        }
    }
}
