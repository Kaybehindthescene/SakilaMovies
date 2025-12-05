package com.pluralsight.dao;

import com.pluralsight.Actor;
import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ActorDao {

    private BasicDataSource dataSource;

    public ActorDao(BasicDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Actor> findByLastName(String lastName) throws SQLException {
        List<Actor> actors = new ArrayList<>();

        String sql = """
                SELECT actor_id, first_name, last_name
                FROM actor
                WHERE last_name = ?
                ORDER BY first_name, last_name
                """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, lastName);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    actors.add(new Actor(
                            rs.getInt("actor_id"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    ));
                }
            }
        }

        return actors;
    }
}

