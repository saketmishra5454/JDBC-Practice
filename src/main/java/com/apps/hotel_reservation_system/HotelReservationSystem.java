package com.apps.hotel_reservation_system;

import java.sql.*;
import java.util.Scanner;

public class HotelReservationSystem {

    private static final String url = "jdbc:mysql://127.0.0.1:3306/hotel_db";
    private static final String username = "root";
    private static final String password = "12345";

    public static void main(String[] args) throws ClassNotFoundException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            while (true) {
                System.out.println();
                System.out.println("HOTEL MANAGEMENT SYSTEM");
                Scanner scanner = new Scanner(System.in);
                System.out.println("1. Reserve a room\n2. View Reservations\n3. Get Room Number\n" +
                        "4. Update Reservations\n5. Delete Reservations\n6. Exit");

                int choice = scanner.nextInt();

                switch (choice) {
                    case 1:
                        reserveRoom(connection, scanner);
                        break;
                    case 2:
                        viewReservations(connection, scanner);
                        break;
                    case 3:
                        getRoomNumber(connection, scanner);
                        break;
                    case 4:
                        updateReservation(connection, scanner);
                        break;
                    case 5:
                        deleteReservation(connection, scanner);
                        break;
                    case 6:
                        exit();
                        return;
                    default:
                        System.out.println("Invalid choice!");
                }

            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

    public static void reserveRoom(Connection connection, Scanner scanner) {
        try {

            System.out.println("Enter the guest name: ");
            scanner.nextLine();
            String guestName = scanner.nextLine();

            System.out.println("Enter room number: ");
            int roomNumber = scanner.nextInt();
            System.out.println("Enter contact number: ");
            String contactNumber = scanner.next();

            String sql = "INSERT INTO reservations(guest_name, room_number, contact_number)" +
                    "VALUES('" + guestName + "', " + roomNumber + ", '" + contactNumber + "')";

            try (Statement statement = connection.createStatement()) {
                int affestedRows = statement.executeUpdate(sql);

                if (affestedRows > 0) {
                    System.out.println("Reservation successfull!!");
                } else {
                    System.out.println("Reservation failed");
                }
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
    }

    private static void viewReservations(Connection connection, Scanner scanner) throws  SQLException {
        String sql = "SELECT reservation_id, guest_name, room_number,contact_number, reservation_date FROM reservations";


        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            System.out.println("Current Reservations:");
            System.out.println("+----------------+----------------------+-----------------+----------------------+-------------------------+");
            System.out.println("| Reservation ID | Guest Name           | Room Number     | Contact Number       | Reservation Date        |");
            System.out.println("+----------------+----------------------+-----------------+----------------------+-------------------------+");

            while (resultSet.next()) {
                int reservationId = resultSet.getInt("reservation_id");
                String guestName = resultSet.getString("guest_name");
                int roomNumber = resultSet.getInt("room_number");
                String contactNumber = resultSet.getString("contact_number");
                String reservationDate = resultSet.getTimestamp("reservation_date").toString();

                System.out.printf("| %-14d | %-20s | %-15d | %-20s | %-23s |\n",
                        reservationId, guestName, roomNumber, contactNumber, reservationDate);

                System.out.println("+----------------+----------------------+-----------------+----------------------+-------------------------+");
            }

        }
    }

    private static void getRoomNumber(Connection connection, Scanner scanner){
        try{
            System.out.println("Enter reservation ID: ");
            int reservationId = scanner.nextInt();
            scanner.nextLine(); // consume newline

            System.out.println("Enter guest name: ");
            String guestName = scanner.nextLine();

            String sql = "SELECT room_number FROM reservations WHERE reservation_id = ? AND guest_name = ?";

            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, reservationId);
            ps.setString(2, guestName);

            ResultSet resultSet = ps.executeQuery();

            if (resultSet.next()) {
                int roomNumber = resultSet.getInt("room_number");
                System.out.println("Room number is: " + roomNumber);
            } else {
                System.out.println("Reservation not found.");
            }

        } catch (SQLException e){
            e.printStackTrace();
        }
    }

    private static void updateReservation(Connection connection, Scanner scanner){
        try {
            System.out.println("Enter reservation ID to update: ");
            int reservationId = scanner.nextInt();
            scanner.nextLine();     //Consume the newLine character

            if (!reservationExists(connection, reservationId)) {
                System.out.println("Reservation not found for the given ID.");
                return;
            }
            System.out.println("Enter the guest name: ");
            String newGuestName = scanner.nextLine();

            System.out.println("Enter room number: ");
            int newRoomNumber = scanner.nextInt();
            scanner.nextLine(); // consume newline

            System.out.println("Enter contact number: ");
            String newContactNumber = scanner.nextLine();

            String sql = "UPDATE reservations SET guest_name = '" + newGuestName + "', " +
                    "room_number = " + newRoomNumber + ", " +
                    "contact_number = '" + newContactNumber + "' " +
                    "WHERE reservation_id = " + reservationId;

            try (Statement statement = connection.createStatement()) {

                int affectRows = statement.executeUpdate(sql);

                if (affectRows > 0) {
                    System.out.println("Reservation update successfully!");
                } else {
                    System.out.println("Reservation update failed.");
                }
            }
        }catch(SQLException e){
            e.printStackTrace();

            }
        }

        private static void deleteReservation(Connection connection, Scanner scanner){
        try{
            System.out.println("Enter reservation ID to delete: ");
            int reservationId = scanner.nextInt();

            if(!reservationExists(connection,reservationId)){
                System.out.println("Reservation not found for the given ID.");
                return;
            }

            String sql = "DELETE FROM reservations WHERE reservation_id = " + reservationId;

            try (Statement statement = connection.createStatement()) {

                int affectRows = statement.executeUpdate(sql);

                if (affectRows > 0) {
                    System.out.println("Reservation deleted successfully!");
                } else {
                    System.out.println("Reservation deletion failed.");
                }
            }
        }catch(SQLException e) {
            e.printStackTrace();

           }
        }

        private static boolean reservationExists(Connection connection, int reservationId){
        try {
            String sql = "SELECT reservation_id FROM reservations WHERE reservation_id = " + reservationId;

            try (Statement statement = connection.createStatement()) {

                ResultSet resultSet = statement.executeQuery(sql);

                return resultSet.next();   //If there's a result, the reservation exists
            }
        }
        catch(SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    public  static void exit() throws InterruptedException{
        System.out.print("Exiting System");
        int i = 5;
        while(i!=0){
            System.out.print(".");
            Thread.sleep(450);
            i--;
        }
        System.out.println();
        System.out.println("THANK YOU For Using Hotel Reservation System!!!");
    }
}
