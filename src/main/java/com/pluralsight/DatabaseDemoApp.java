package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.*;
import java.util.Scanner;

public class DatabaseDemoApp {

    public static void main(String[] args) {
        //Create the data source
        BasicDataSource dataSource = new BasicDataSource();

        //set the url for the datasource to connect to
        dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
        dataSource.setUsername(System.getenv("DB_USER"));
        dataSource.setPassword(System.getenv("DB_PASSWORD"));

        Scanner scanner = new Scanner(System.in);

        //create the connection and wrap it in try catch block to catch issues
        try (Connection connection = dataSource.getConnection()) {
            while (true) {
                System.out.println("""
                        What do you want to do?
                            1)Display All Films
                            2)Display All Customers
                            3)Display All categories
                            4)Display All products in a specific category ID
                            0)Exit the dang old app
                        """);
                switch (scanner.nextInt()) {
                    case 1 -> displayAllFilms(connection);
                    case 2 -> displayAllCustomers(connection);
                    case 3 -> displayAllCategories(connection);
                    case 4 -> displayCategoryByID(connection, scanner);
                    case 0 -> {

                        System.out.println("Bye bye!");
                        System.exit(0);
                    }

                }
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }

    //method to display all films
    public static void displayAllFilms(Connection connection) {
        //sql query to get all products details
        String sql = """
                    SELECT 
                        productID,
                        productName,
                        unitPrice,
                        unitsInStock 
                    FROM 
                      products
                """;

        try (   //prepared statement
                PreparedStatement stmt = connection.prepareStatement(sql);
                ResultSet resultSet = stmt.executeQuery();
        ) {

            //print results
            printResults(resultSet);

        } catch (SQLException e) {
            System.out.println("Can't get all the films: " + e.getMessage());
        }

    }


    //method to display all films
    public static void displayAllCustomers(Connection connection) {
        //sql query to get all customers and their information
        String sql = """
                    SELECT 
                        customerID,
                        contactName,
                        companyName,
                        city,
                        country,
                        phone 
                    FROM 
                      customers
                
                     ORDER BY country
                """;

        try (   //prepared statement
                PreparedStatement stmt = connection.prepareStatement(sql);
                ResultSet resultSet = stmt.executeQuery();
        ) {

            //print results
            printResults(resultSet);

        } catch (SQLException e) {
            System.out.println("Can't get all the customers: " + e.getMessage());
        }

    }

    //method to display categories
    public static void displayAllCategories(Connection connection) {
        //sql query to get all the categories
        String sql = """
                    SELECT 
                        categoryID,
                        categoryName,
                        description
                    FROM 
                      categories
                    ORDER BY categoryID
                
                """;

        try (   //prepared statement
                PreparedStatement stmt = connection.prepareStatement(sql);
                ResultSet resultSet = stmt.executeQuery();
        ) {

            //print results
            printResults(resultSet);

        } catch (SQLException e) {
            System.out.println("Can't get all the categories: " + e.getMessage());
        }

    }


    //method to display by categoryID
    public static void displayCategoryByID(Connection connection, Scanner scanner) {
        //prompt to ask user for produts based on the category ID
        System.out.println("What category ID do you want to display products for ?");
        int filmId = scanner.nextInt();//store the answer
        //string query stored in the sql
        String sql = """
                     SELECT
                         productID,
                         productName,
                         unitPrice,
                         unitsInStock
                     FROM
                         products
                     WHERE
                         categoryID = ?
                     ORDER BY productID;
                """;

        try (
                PreparedStatement stmt = connection.prepareStatement(sql);

        ) {

            //replace the ? in a safe way to avoid sql injection attacks
            stmt.setInt(1, filmId);

            try (
                    ResultSet resultSet = stmt.executeQuery();
            ) {

                printResults(resultSet);

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

        } catch (SQLException e) {// catch the sql exception and print the message
            System.out.println("Can't get the film by id: " + e.getMessage());
        }

    }


    //this method will be used in the displayMethods to actually print the results to the screen
    public static void printResults(ResultSet results) throws SQLException {
        //get the meta data so we have access to the field names
        ResultSetMetaData metaData = results.getMetaData();
        //get the number of rows returned
        int columnCount = metaData.getColumnCount();

        //this is looping over all the results from the DB
        while (results.next()) {

            //loop over each column in the rown and display the data
            for (int i = 1; i <= columnCount; i++) {
                //gets the current colum name
                String columnName = metaData.getColumnName(i);
                //get the current column value
                String value = results.getString(i);
                //print out the column name and column value
                System.out.println(columnName + ": " + value + " ");
            }

            //print an empty line to make the results prettier
            System.out.println("--------------");
            System.out.println();


        }

    }
}
