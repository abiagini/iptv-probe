package com.agus757;

import java.sql.*;

public class MySQLConnection {

    private static Connection connection = null;

    public static Connection getConnection() {

        try {
            if (connection == null) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection("jdbc:mysql://200.85.96.200/iptv", "raspi", "kjbcjhba,as-d.am,sd,.,m3n,m242.-3");
            }

        } catch (SQLException e){
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

        return connection;

    }

    public static void closeConnection() throws SQLException {

        if (!connection.isClosed())
            connection.close();
    }

}