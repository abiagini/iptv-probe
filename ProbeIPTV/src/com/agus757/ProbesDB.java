package com.agus757;

import java.sql.*;

public class ProbesDB {

    public static void logContinuityError(Connection connection) throws SQLException {

        String query = "INSERT INTO iptvYIPGOL.continuity_errors (id_raspberry)  VALUES (?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setInt(1, 1);

            preparedStatement.execute();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

}
