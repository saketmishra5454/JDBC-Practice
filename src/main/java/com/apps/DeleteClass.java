package com.apps;

import java.sql.*;

public class DeleteClass{
    public static void main(String[] args) throws ClassNotFoundException  {

        String url = "jdbc:mysql://127.0.0.1:3306/mydatabase";
        String username = "root";
        String password = "12345";
        String query = "DELETE FROM employees where id = 7;";

        try {
            Class.forName("com.mysql.jdbc.Driver");

            System.out.println("Drivers loaded Successfully!!!");
        }
        catch(ClassNotFoundException e){
            System.out.println(e.getMessage());
        }

        try{
            Connection con = DriverManager.getConnection(url,username,password);
            System.out.println("Connection Estabilished successfully!!");

            Statement stmt = con.createStatement();

            int rowsaffected = stmt.executeUpdate(query);


            if(rowsaffected>0){
                System.out.println("DELETION Successfull."+ rowsaffected+" row(s) affected.");

            }
            else{
                System.out.println("DELETION failed!!");
            }





            stmt.close();
            con.close();

            System.out.println( );
            System.out.println("Connection closed Successfully!!!!");


        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }

    }
}
