package org.ai.emoji.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Service
public class LikeStorage {
    @Autowired
    DataSource dataSource;

    @EventListener
    void onApplicationReady(ApplicationReadyEvent event) {
        makeTableIfNotExists();
    }

    public void likeEmoji(String email, Set<String> htmlCodes, boolean flag) {
        try (Connection conn = dataSource.getConnection()) {
            Set<String> likedHtmlCodes = likedHtmlCodes(conn, email);
            if (flag) {
                likedHtmlCodes.addAll(htmlCodes);
            } else {
                likedHtmlCodes.removeAll(htmlCodes);
            }

            updateHtmlCodes(conn, email, likedHtmlCodes);
        } catch (SQLException e) {
            log.error("Can't be fetched likes from DB due ", e);
            throw new RuntimeException();
        }
    }

    public Set<String> likedHtmlCodes(String email) {
        try (Connection conn = dataSource.getConnection()) {
            return likedHtmlCodes(conn, email);
        } catch (SQLException e) {
            log.error("Can't be fetched likes from DB due ", e);
            throw new RuntimeException();
        }
    }

    private Set<String> likedHtmlCodes(Connection conn, String email) throws SQLException {
        String sql = """
                SELECT htmlCodes from USER_LIKES ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String tagsStr = rs.getString("htmlCodes");
                    if (tagsStr != null && !tagsStr.isBlank()) {
                        return Set.of(tagsStr.split(","));
                    }
                }
            }
        }

        return new HashSet<>();
    }

    private void updateHtmlCodes(Connection conn, String email, Set<String> htmlCodes) throws SQLException {
        String codes = String.join(",", htmlCodes);

        // H2 supports MERGE INTO (similar to UPSERT)
        String sql = """
            MERGE INTO USER_LIKES (email, tags)
            KEY(email)
            VALUES (?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, codes);
            ps.executeUpdate();
        }
    }

    private void makeTableIfNotExists() {
        String sql = """
                CREATE TABLE IF NOT EXISTS USER_LIKES (
                    email VARCHAR(255) PRIMARY KEY,
                    htmlCodes CLOB NOT NULL
                )
                """;

        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            log.error("Table USER_LIKES not created due ", e);
            throw new RuntimeException();
        }
    }
}
