package org.example.tool;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 一次性密码迁移工具：把 emp 表里遗留的明文密码转成 BCrypt 哈希。
 *
 * <p>运行方式（在 IDEA 里右键运行 main，或先 mvn test-compile 再用 java -cp ... 运行）：
 * <ul>
 *   <li>默认：只扫描并打印报告，不修改数据库（dry-run）</li>
 *   <li>--execute：真正写库；写之前会自动建一张备份表 emp_pwd_backup_yyyyMMdd_HHmmss_SSS</li>
 * </ul>
 *
 * <p>连接信息取自环境变量 DB_URL / DB_USERNAME / DB_PASSWORD，可用同名 -D 系统属性覆盖，
 * 例如 -Ddb.url=jdbc:mysql://localhost:3306/tlias。
 *
 * <p>安全性说明：
 * <ul>
 *   <li>幂等：已经是 BCrypt 格式的密码直接跳过，重复执行不会二次哈希；</li>
 *   <li>空密码、超过 BCrypt 72 字节上限的密码单独报告，不做任何重置；</li>
 *   <li>控制台报告只输出 id 和 username，不输出任何密码或哈希值。</li>
 * </ul>
 */
public final class EmpPasswordMigration {

    /** BCrypt 哈希的标准格式，例如 $2a$10$...，固定 60 个字符。 */
    private static final Pattern BCRYPT_PATTERN =
            Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    /** BCrypt 只处理前 72 字节，超出部分会被静默截断，因此超长密码不能直接迁移。 */
    private static final int BCRYPT_MAX_BYTES = 72;

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private static final DateTimeFormatter BACKUP_SUFFIX = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private EmpPasswordMigration() {
    }

    /** 单条员工密码的处理分类。 */
    public enum Category {
        ALREADY_HASHED("已是 BCrypt，跳过"),
        PLAIN("明文，待迁移"),
        EMPTY("空密码，跳过"),
        ABNORMAL("超长异常密码，跳过");

        private final String label;

        Category(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    /** 扫描结果中的一行，不含明文密码；newHash 只在 PLAIN 时有值。 */
    public static final class Row {
        public final int id;
        public final String username;
        public final Category category;
        final String newHash;

        Row(int id, String username, Category category, String newHash) {
            this.id = id;
            this.username = username;
            this.category = category;
            this.newHash = newHash;
        }
    }

    /** 迁移统计结果。 */
    public static final class Report {
        public int total;
        public int alreadyHashed;
        public int plain;
        public int empty;
        public int abnormal;
        public int updated;
        public String backupTable;
        public final List<String> skipped = new ArrayList<>();

        public boolean isClean() {
            return empty == 0 && abnormal == 0;
        }
    }

    /**
     * 扫描 emp 表并给出每行密码的分类。只读，不修改数据库。
     */
    public static List<Row> scan(Connection conn) throws SQLException {
        List<Row> rows = new ArrayList<>();
        String sql = "SELECT id, username, password FROM emp ORDER BY id";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String username = rs.getString("username");
                String password = rs.getString("password");
                if (password == null || password.trim().isEmpty()) {
                    rows.add(new Row(id, username, Category.EMPTY, null));
                } else if (BCRYPT_PATTERN.matcher(password).matches()) {
                    rows.add(new Row(id, username, Category.ALREADY_HASHED, null));
                } else if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
                    rows.add(new Row(id, username, Category.ABNORMAL, null));
                } else {
                    rows.add(new Row(id, username, Category.PLAIN, ENCODER.encode(password)));
                }
            }
        }
        return rows;
    }

    /**
     * 执行迁移。
     *
     * @param conn    数据库连接
     * @param execute false 时只统计不写库（dry-run）；true 时先建备份表再批量更新
     * @return 统计报告
     */
    public static Report migrate(Connection conn, boolean execute) throws SQLException {
        List<Row> rows = scan(conn);
        Report report = new Report();
        report.total = rows.size();

        for (Row row : rows) {
            switch (row.category) {
                case ALREADY_HASHED -> report.alreadyHashed++;
                case PLAIN -> report.plain++;
                case EMPTY -> {
                    report.empty++;
                    report.skipped.add("id=" + row.id + " username=" + row.username + " 原因=空密码");
                }
                case ABNORMAL -> {
                    report.abnormal++;
                    report.skipped.add("id=" + row.id + " username=" + row.username + " 原因=超过 72 字节上限");
                }
            }
        }

        if (!execute || report.plain == 0) {
            return report;
        }

        boolean originalAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try (Statement st = conn.createStatement()) {
            // 先备份整张 emp 表，确认迁移无误后可人工删除该备份表
            report.backupTable = "emp_pwd_backup_" + LocalDateTime.now().format(BACKUP_SUFFIX);
            st.execute("CREATE TABLE " + report.backupTable + " AS SELECT * FROM emp");
        } catch (SQLException e) {
            conn.rollback();
            conn.setAutoCommit(originalAutoCommit);
            throw e;
        }

        try (PreparedStatement ps = conn.prepareStatement("UPDATE emp SET password = ? WHERE id = ?")) {
            for (Row row : rows) {
                if (row.category != Category.PLAIN) {
                    continue;
                }
                ps.setString(1, row.newHash);
                ps.setInt(2, row.id);
                ps.addBatch();
            }
            report.updated = ps.executeBatch().length;
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(originalAutoCommit);
        }
        return report;
    }

    public static void main(String[] args) throws Exception {
        boolean execute = Arrays.asList(args).contains("--execute");

        String url = setting("db.url", "DB_URL", "jdbc:mysql://localhost:3306/tlias");
        String username = setting("db.username", "DB_USERNAME", "root");
        String password = setting("db.password", "DB_PASSWORD", "");

        System.out.println("模式：" + (execute ? "执行迁移（会修改数据库）" : "仅检查（dry-run，不修改数据库）"));
        System.out.println("目标库：" + url);
        System.out.println();

        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            Report report = migrate(conn, execute);
            printReport(report, execute);
        }
    }

    private static void printReport(Report report, boolean execute) {
        System.out.println("===== 员工密码迁移报告 =====");
        System.out.println("员工总数         : " + report.total);
        System.out.println("已是 BCrypt      : " + report.alreadyHashed);
        System.out.println("明文待迁移       : " + report.plain);
        System.out.println("空密码（跳过）   : " + report.empty);
        System.out.println("超长密码（跳过） : " + report.abnormal);
        if (execute) {
            System.out.println("本次已迁移       : " + report.updated);
            if (report.backupTable != null) {
                System.out.println("备份表           : " + report.backupTable);
            }
        } else if (report.plain > 0) {
            System.out.println("提示：以上为预演结果，加 --execute 参数才会真正写库。");
        }
        if (!report.skipped.isEmpty()) {
            System.out.println();
            System.out.println("需要人工处理（本次未改动）：");
            report.skipped.forEach(item -> System.out.println("  " + item));
        }
        System.out.println("============================");
    }

    private static String setting(String propertyKey, String envKey, String defaultValue) {
        String value = System.getProperty(propertyKey);
        if (value == null || value.isBlank()) {
            value = System.getenv(envKey);
        }
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}
