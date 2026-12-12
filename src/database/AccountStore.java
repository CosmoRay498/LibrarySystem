package database;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import models.Admin;
import models.Student;
import models.User;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Persistent account repository for the current single-server deployment.
 * The file location can be configured with -Dlibrary.account.store=/absolute/path/accounts.json
 * or LIBRARY_ACCOUNT_STORE. By default it is stored outside the deployed web application.
 */
public final class AccountStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type RECORD_LIST = new TypeToken<List<AccountRecord>>() {}.getType();
    private static final Path STORE_PATH = resolveStorePath();

    private AccountStore() {}

    private static Path resolveStorePath() {
        String configured = System.getProperty("library.account.store");
        if (configured == null || configured.trim().isEmpty()) {
            configured = System.getenv("LIBRARY_ACCOUNT_STORE");
        }
        if (configured != null && !configured.trim().isEmpty()) {
            return Paths.get(configured.trim()).toAbsolutePath().normalize();
        }

        String base = System.getProperty("catalina.base");
        if (base == null || base.trim().isEmpty()) {
            base = System.getProperty("user.home", ".");
        }
        return Paths.get(base, "library-system-data", "accounts.json")
                .toAbsolutePath().normalize();
    }

    public static synchronized List<User> loadUsers() throws IOException {
        List<User> users = new ArrayList<>();
        if (!Files.exists(STORE_PATH)) return users;

        String json = Files.readString(STORE_PATH, StandardCharsets.UTF_8);
        if (json.trim().isEmpty()) return users;

        List<AccountRecord> records = GSON.fromJson(json, RECORD_LIST);
        if (records == null) return users;

        for (AccountRecord record : records) {
            if (record == null || blank(record.userID) || blank(record.email)
                    || blank(record.passwordHash) || blank(record.role)) {
                continue;
            }

            if ("Student".equals(record.role)) {
                users.add(new Student(record.userID, record.fullName, record.email,
                        record.passwordHash, record.accountStatus,
                        record.department == null ? "" : record.department, record.yearLevel));
            } else if ("Admin".equals(record.role)) {
                users.add(new Admin(record.userID, record.fullName, record.email,
                        record.passwordHash, record.accountStatus,
                        record.accessLevel == null ? "Librarian" : record.accessLevel));
            }
        }
        return users;
    }

    public static synchronized void saveUsers(List<User> users) throws IOException {
        Path parent = STORE_PATH.getParent();
        if (parent != null) Files.createDirectories(parent);

        List<AccountRecord> records = new ArrayList<>();
        for (User user : users) {
            if (user == null) continue;
            AccountRecord record = new AccountRecord();
            record.userID = user.getUserID();
            record.fullName = user.getFullName();
            record.email = user.getEmail();
            record.passwordHash = user.getPasswordHash();
            record.role = user.getRole();
            record.accountStatus = user.getAccountStatus();
            if (user instanceof Student) {
                Student student = (Student) user;
                record.department = student.getDepartment();
                record.yearLevel = student.getYearLevel();
            } else if (user instanceof Admin) {
                record.accessLevel = ((Admin) user).getAccessLevel();
            }
            records.add(record);
        }

        Path temp = Files.createTempFile(parent, "accounts-", ".tmp");
        try {
            Files.writeString(temp, GSON.toJson(records), StandardCharsets.UTF_8);
            restrictFilePermissions(temp);
            try {
                Files.move(temp, STORE_PATH, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, STORE_PATH, StandardCopyOption.REPLACE_EXISTING);
            }
            restrictFilePermissions(STORE_PATH);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void restrictFilePermissions(Path file) {
        try {
            Set<PosixFilePermission> permissions = EnumSet.of(
                    PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE);
            Files.setPosixFilePermissions(file, permissions);
        } catch (UnsupportedOperationException | IOException ignored) {
            // Windows and some filesystems do not expose POSIX permissions.
        }
    }

    private static boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static final class AccountRecord {
        String userID;
        String fullName;
        String email;
        String passwordHash;
        String role;
        String accountStatus;
        String department;
        int yearLevel;
        String accessLevel;
    }
}
