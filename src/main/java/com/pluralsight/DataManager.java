package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DataManager {
    private final BasicDataSource dataSource;

    public DataManager(BasicDataSource dataSource){
        this.dataSource = dataSource;
    }

    public List<Actor>findActorsByLastName(String lastName)throws SQLException{
        List<Actor>actors = new ArrayList<>();

        String sql = """
                SELECT actor_id, first_name, last_name
                                FROM actor
                                WHERE last_name = ?
                                ORDER BY first_name, last_name
                """;
        try(Connection connection = dataSource.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setString(1,lastName);
            try(ResultSet resultSet = statement.executeQuery()){
                while (resultSet.next()){
                    Actor actor = new Actor(resultSet.getInt("actor_id"),
                            resultSet.getString("first_name"),
                            resultSet.getString("last_name")
                    );
                    actors.add(actor);
                }
            }
        }
        return actors;
    }
    public List<Film>findFilmsByActorId(int actorId)throws SQLException{
        List<Film>films = new ArrayList<>();

        String sql = """
                SELECT f.film_id,
                       f.title,
                       f.description,
                       f.release_year,
                       f.length
                FROM film f
                JOIN film_actor fa ON f.film_id = fa.film_id
                WHERE fa.actor_id = ?
                ORDER BY f.title
                
                """;
        try(Connection connection =dataSource.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setInt(1,actorId);

            try(ResultSet resultSet = statement.executeQuery()){
                while (resultSet.next()){
                    Film film =new Film(
                            resultSet.getInt("film_id"),
                            resultSet.getString("title"),
                            resultSet.getString("description"),
                            resultSet.getInt("release_year"),
                            resultSet.getInt("length")
                    );
                    films.add(film);
                }
            }
        }
        return films;

    }
}
