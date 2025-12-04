package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {

        if (args.length != 2) {
            System.out.println("Application needs two args to run: A username and a password for the db");
            System.exit(1);
        }

        String username = args[0];
        String password = args[1];

        BasicDataSource basicDataSource = new BasicDataSource();
        basicDataSource.setUrl("jdbc:mysql://localhost:3306/sakila");
        basicDataSource.setUsername(username);
        basicDataSource.setPassword(password);

        try (Scanner scanner = new Scanner(System.in)) {

            // Ask user for last name of actor they like
            System.out.print("Enter the last name of an actor you like: ");
            String lastName = scanner.nextLine();

            // Show actors with that last name
            listActorsByLastName(basicDataSource, lastName);

            // Ask user for first + last name of actor to show films for
            System.out.print("\nEnter the FIRST name of the actor you want movies for: ");
            String firstName = scanner.nextLine();

            System.out.print("Enter the LAST name of that actor: ");
            String fullLastName = scanner.nextLine();

            // Show films for that actor
            listFilmForActor(basicDataSource, firstName, fullLastName);

        } finally {
            try {
                basicDataSource.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ------------------------------------------------------------------------
    // LIST ACTORS BY LAST NAME
    // ------------------------------------------------------------------------
    private static void listActorsByLastName(BasicDataSource basicDataSource, String lastName) {

        String sql = """
                SELECT actor_id, first_name, last_name
                FROM actor
                WHERE last_name = ?
                ORDER BY first_name, last_name
                """;

        try (Connection connection = basicDataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, lastName);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                // Workbook's recommended pattern
                if (resultSet.next()) {
                    System.out.println("\nActors with last name '" + lastName + "':");

                    do {
                        int id = resultSet.getInt("actor_id");
                        String first = resultSet.getString("first_name");
                        String last = resultSet.getString("last_name");
                        System.out.printf(" - %d: %s %s%n", id, first, last);
                    } while (resultSet.next());

                } else {
                    System.out.println("No actors found with that last name.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching for actors.");
            e.printStackTrace();
        }
    }

    // ------------------------------------------------------------------------
    // LIST FILMS BY ACTOR FIRST + LAST NAME
    // ------------------------------------------------------------------------
    private static void listFilmForActor(BasicDataSource basicDataSource,
                                         String firstName,
                                         String lastName) {

        String sql = """
                SELECT f.title
                FROM film f
                JOIN film_actor fa ON f.film_id = fa.film_id
                JOIN actor a ON fa.actor_id = a.actor_id
                WHERE a.first_name = ? AND a.last_name = ?
                ORDER BY f.title
                """;

        try (Connection connection = basicDataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, firstName);
            preparedStatement.setString(2, lastName);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    System.out.println("\nFilms starring " + firstName + " " + lastName + ":");

                    do {
                        System.out.println(" - " + resultSet.getString("title"));
                    } while (resultSet.next());

                } else {
                    System.out.println("No films found for that actor.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching for films.");
            e.printStackTrace();
        }
    }
}
