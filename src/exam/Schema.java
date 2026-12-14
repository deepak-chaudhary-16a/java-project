package exam;

/** Table definitions and the sample data loaded on first run. */
final class Schema {
    static final String[] TABLES = {
        """
        CREATE TABLE IF NOT EXISTS users(
          id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(60) NOT NULL, email VARCHAR(100) NOT NULL UNIQUE,
          password_hash VARCHAR(200) NOT NULL, role VARCHAR(10) NOT NULL, active BOOLEAN NOT NULL DEFAULT TRUE)""",
        "CREATE TABLE IF NOT EXISTS subjects(id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(60) NOT NULL UNIQUE)",
        """
        CREATE TABLE IF NOT EXISTS questions(
          id INT AUTO_INCREMENT PRIMARY KEY, subject_id INT NOT NULL REFERENCES subjects(id),
          body VARCHAR(500) NOT NULL, opt_a VARCHAR(500) NOT NULL, opt_b VARCHAR(500) NOT NULL,
          opt_c VARCHAR(500) NOT NULL, opt_d VARCHAR(500) NOT NULL, correct VARCHAR(1) NOT NULL,
          marks INT NOT NULL, active BOOLEAN NOT NULL DEFAULT TRUE)""",
        """
        CREATE TABLE IF NOT EXISTS exams(
          id INT AUTO_INCREMENT PRIMARY KEY, subject_id INT NOT NULL REFERENCES subjects(id),
          title VARCHAR(100) NOT NULL, duration_min INT NOT NULL, negative_marks DECIMAL(4,2) NOT NULL,
          pass_percent INT NOT NULL, published BOOLEAN NOT NULL DEFAULT FALSE,
          created_by INT NOT NULL REFERENCES users(id))""",
        """
        CREATE TABLE IF NOT EXISTS exam_questions(
          exam_id INT NOT NULL REFERENCES exams(id) ON DELETE CASCADE,
          question_id INT NOT NULL REFERENCES questions(id), PRIMARY KEY(exam_id, question_id))""",
        """
        CREATE TABLE IF NOT EXISTS attempts(
          id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL REFERENCES users(id),
          exam_id INT NOT NULL REFERENCES exams(id) ON DELETE CASCADE, started_at BIGINT NOT NULL,
          submitted_at BIGINT, score DECIMAL(8,2), total INT, tab_switches INT NOT NULL DEFAULT 0,
          UNIQUE(user_id, exam_id))""",
        """
        CREATE TABLE IF NOT EXISTS answers(
          attempt_id INT NOT NULL REFERENCES attempts(id) ON DELETE CASCADE,
          question_id INT NOT NULL REFERENCES questions(id), position INT NOT NULL,
          selected VARCHAR(1), marked BOOLEAN NOT NULL DEFAULT FALSE, PRIMARY KEY(attempt_id, question_id))""",
        // ---- Added later: safe to run on an old database, columns are only added when missing ----
        "ALTER TABLE questions ADD COLUMN IF NOT EXISTS topic VARCHAR(60) NOT NULL DEFAULT ''",
        "ALTER TABLE questions ADD COLUMN IF NOT EXISTS difficulty VARCHAR(6) NOT NULL DEFAULT 'MEDIUM'",
        "ALTER TABLE questions ADD COLUMN IF NOT EXISTS explanation VARCHAR(500) NOT NULL DEFAULT ''",
        "ALTER TABLE exams ADD COLUMN IF NOT EXISTS opens_at BIGINT",
        "ALTER TABLE exams ADD COLUMN IF NOT EXISTS closes_at BIGINT",
        "ALTER TABLE users ADD COLUMN IF NOT EXISTS failed_logins INT NOT NULL DEFAULT 0",
        "ALTER TABLE users ADD COLUMN IF NOT EXISTS locked_until BIGINT NOT NULL DEFAULT 0",
        """
        CREATE TABLE IF NOT EXISTS activity_log(
          id INT AUTO_INCREMENT PRIMARY KEY, at BIGINT NOT NULL, user_id INT,
          action VARCHAR(30) NOT NULL, detail VARCHAR(200) NOT NULL DEFAULT '')""",
        """
        CREATE TABLE IF NOT EXISTS practice_log(
          id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
          question_id INT NOT NULL REFERENCES questions(id), correct BOOLEAN NOT NULL, at BIGINT NOT NULL)"""
    };

    static void seed() {
        Users.create("Admin", "admin@exam.local", "admin123", "ADMIN");
        int teacher = Users.create("Neha Sharma", "teacher@exam.local", "teacher123", "TEACHER");
        Users.create("Rahul Verma", "student@exam.local", "student123", "STUDENT");

        // Each row: question, four options, correct letter, topic, difficulty, explanation
        String[][] java = {
            {"Which part of Java runs the bytecode?", "JDK compiler", "JVM", "Javadoc", "JAR tool", "B", "Basics", "EASY", "The JVM (Java Virtual Machine) loads and executes bytecode. javac only produces it."},
            {"Which keyword stops a class from being inherited?", "static", "private", "final", "abstract", "C", "OOP", "EASY", "A final class cannot be extended. String is a well known example."},
            {"What is the default value of an int instance variable?", "0", "null", "1", "Undefined", "A", "Basics", "EASY", "Instance variables get default values. Numbers start at 0, objects at null. Local variables get none."},
            {"Which collection does not allow duplicate elements?", "ArrayList", "LinkedList", "Vector", "HashSet", "D", "Collections", "EASY", "A Set stores unique elements only. List types allow duplicates."},
            {"Which method is the entry point of a Java application?", "start()", "main()", "init()", "run()", "B", "Basics", "EASY", "The JVM starts the program from public static void main(String[] args)."},
            {"Which of these is a checked exception?", "NullPointerException", "ArithmeticException", "IOException", "ClassCastException", "C", "Exceptions", "MEDIUM", "Checked exceptions must be caught or declared. IOException is one. The others are runtime exceptions."},
            {"Which OOP idea lets one method name behave differently in different classes?", "Encapsulation", "Polymorphism", "Abstraction only", "Composition", "B", "OOP", "MEDIUM", "Polymorphism means many forms. Overriding picks the method of the real object at run time."},
            {"How do you compare the contents of two String objects?", "equals()", "==", "compare", "=", "A", "Basics", "EASY", "== compares references. equals() compares the characters."},
            {"Which keyword is used to inherit a class?", "implements", "inherits", "super", "extends", "D", "OOP", "EASY", "A class extends a class. It implements an interface."},
            {"Which interface do you implement to create a thread task?", "Serializable", "Cloneable", "Runnable", "Comparable", "C", "Multithreading", "MEDIUM", "Runnable has one method, run(), which a Thread executes."},
            {"Which block always runs, whether or not an exception happens?", "try", "catch", "finally", "throws", "C", "Exceptions", "MEDIUM", "finally runs after try and catch. It is used to release resources."},
            {"Which Map implementation keeps its keys sorted?", "HashMap", "TreeMap", "Hashtable", "LinkedList", "B", "Collections", "HARD", "TreeMap keeps keys in sorted order using a red-black tree. HashMap gives no order."}
        };
        String[][] dbms = {
            {"Which key uniquely identifies each row of a table?", "Foreign key", "Primary key", "Composite index", "Candidate column", "B", "Keys", "EASY", "The primary key is unique and never null. It identifies one row."},
            {"Which SQL command removes a table along with its structure?", "DELETE", "TRUNCATE", "DROP", "REMOVE", "C", "SQL", "EASY", "DROP removes the table itself. DELETE and TRUNCATE only remove rows."},
            {"Which normal form removes partial dependency?", "Second normal form", "First normal form", "Third normal form", "Boyce-Codd normal form", "A", "Normalization", "MEDIUM", "2NF removes partial dependency: no column may depend on only part of a composite key."},
            {"What does the A in ACID stand for?", "Availability", "Accuracy", "Association", "Atomicity", "D", "Transactions", "EASY", "Atomicity: a transaction happens fully or not at all."},
            {"Which clause filters groups after GROUP BY?", "WHERE", "HAVING", "ORDER BY", "DISTINCT", "B", "SQL", "MEDIUM", "WHERE filters rows before grouping. HAVING filters the groups."},
            {"Which join returns only the matching rows of both tables?", "Left join", "Full outer join", "Inner join", "Cross join", "C", "SQL", "EASY", "An inner join keeps only rows that have a match on both sides."},
            {"Which key in one table refers to the primary key of another?", "Super key", "Foreign key", "Alternate key", "Unique key", "B", "Keys", "EASY", "A foreign key creates the link between two tables."},
            {"Which isolation problem reads data that another transaction has not committed?", "Dirty read", "Phantom row", "Deadlock", "Lost commit", "A", "Transactions", "HARD", "A dirty read sees uncommitted changes that may later be rolled back."}
        };
        load("Java Programming", "Core Java test", 10, 0.25, java, teacher);
        load("DBMS", "DBMS basics", 6, 0, dbms, teacher);
    }

    private static void load(String subject, String title, int minutes, double negative, String[][] rows, int teacher) {
        int subjectId = Db.insert("INSERT INTO subjects(name) VALUES(?)", subject);
        int examId = Db.insert("INSERT INTO exams(subject_id,title,duration_min,negative_marks,pass_percent,published,created_by) "
                + "VALUES(?,?,?,?,40,TRUE,?)", subjectId, title, minutes, negative, teacher);
        for (String[] r : rows) {
            int q = Db.insert("INSERT INTO questions(subject_id,body,opt_a,opt_b,opt_c,opt_d,correct,marks,topic,difficulty,explanation) "
                    + "VALUES(?,?,?,?,?,?,?,1,?,?,?)", subjectId, r[0], r[1], r[2], r[3], r[4], r[5], r[6], r[7], r[8]);
            Db.run("INSERT INTO exam_questions(exam_id,question_id) VALUES(?,?)", examId, q);
        }
    }
}
