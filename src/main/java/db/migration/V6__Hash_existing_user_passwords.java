package db.migration;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class V6__Hash_existing_user_passwords extends BaseJavaMigration {

    @Override
    public void migrate(Context context) throws Exception {
        List<LegacyPassword> passwords = readPasswords(context);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        try (PreparedStatement update = context.getConnection()
                .prepareStatement("UPDATE users SET password = ? WHERE id = ?")) {
            for (LegacyPassword legacy : passwords) {
                update.setString(1, encoder.encode(legacy.password()));
                update.setLong(2, legacy.userId());
                update.addBatch();
            }
            update.executeBatch();
        }
    }

    private static List<LegacyPassword> readPasswords(Context context) throws SQLException {
        List<LegacyPassword> passwords = new ArrayList<>();
        try (PreparedStatement select = context.getConnection()
                .prepareStatement("SELECT id, password FROM users");
             ResultSet users = select.executeQuery()) {
            while (users.next()) {
                passwords.add(new LegacyPassword(users.getLong("id"), users.getString("password")));
            }
        }
        return passwords;
    }

    private record LegacyPassword(long userId, String password) {}
}
