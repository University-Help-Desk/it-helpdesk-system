package edu.university.helpdesk.security;

import edu.university.helpdesk.application.LoginAccount;
import edu.university.helpdesk.application.UserDirectory;
import edu.university.helpdesk.domain.Role;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Synthetic users loaded from {@code seed/users.csv} (username,bcrypt-hash,role). Used until a
 * database-backed {@link UserDirectory} exists.
 */
public final class SeedUserDirectory implements UserDirectory {

    static final String RESOURCE = "/seed/users.csv";

    private final Map<String, LoginAccount> accounts;

    private SeedUserDirectory(Map<String, LoginAccount> accounts) {
        this.accounts = accounts;
    }

    public static SeedUserDirectory fromClasspath() {
        try (InputStream in = SeedUserDirectory.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("Missing seed resource " + RESOURCE);
            }
            Map<String, LoginAccount> accounts = new LinkedHashMap<>();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                int lineNumber = 0;
                while ((line = reader.readLine()) != null) {
                    lineNumber++;
                    if (line.isBlank() || line.startsWith("#")) {
                        continue;
                    }
                    String[] parts = line.split(",");
                    if (parts.length != 3) {
                        throw new IllegalStateException("Invalid seed user line " + lineNumber + " in " + RESOURCE);
                    }
                    accounts.put(parts[0].trim(),
                        new LoginAccount(parts[0].trim(), parts[1].trim(), Role.valueOf(parts[2].trim())));
                }
            }
            return new SeedUserDirectory(accounts);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public Optional<LoginAccount> findByUsername(String username) {
        return Optional.ofNullable(accounts.get(username));
    }
}
