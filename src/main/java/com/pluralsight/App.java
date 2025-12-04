package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {

        if (args.length != 2) {
            System.out.println("Application needs two args to run: A username and a password for the db");
            System.exit(1);
        }

        String username = args[0];
        String password = args[1];

        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:mysql://localhost:3306/sakila");
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        DataManager dataManager = new DataManager(dataSource);

        try (Scanner scanner = new Scanner(System.in)) {

            // 1) Ask user for actor last name
            System.out.print("Enter the LAST name of an actor to search for: ");
            String lastName = scanner.nextLine();

            // 2) Search and display actors
            List<Actor> actors = dataManager.findActorsByLastName(lastName);

            if (actors.isEmpty()) {
                System.out.println("No actors found with last name '" + lastName + "'.");
                return;
            }

            System.out.println("\nMatches:");
            for (Actor actor : actors) {
                System.out.println(" - " + actor); // uses Actor.toString()
            }

            // 3) Ask user for actorId
            System.out.print("\nEnter the actorId of the actor to see their movies: ");
            int actorId = Integer.parseInt(scanner.nextLine());

            // 4) Get and display films for that actor
            List<Film> films = dataManager.findFilmsByActorId(actorId);

            if (films.isEmpty()) {
                System.out.println("No films found for that actor.");
            } else {
                System.out.println("\nFilms for actor id " + actorId + ":");
                for (Film film : films) {
                    System.out.println(" - " + film); // uses Film.toString()
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error:");
            e.printStackTrace();
        } finally {
            try {
                dataSource.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
