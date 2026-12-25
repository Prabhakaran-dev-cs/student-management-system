package com.college.sms.util;

import com.college.sms.exception.DataAccessException;

import java.io.IOException ;
import java.io.InputStream ;
import java.sql.Connection ;
import java.sql.DriverManager ;
import java.sql.SQLException ;
import java.util.Properties ;

public class DBConnection {

    public static final String CONFIG_FILE = "db.properties" ;
    public static final Properties properties = new Properties() ;

    static {

        try( InputStream input =
                        DBConnection.class.getClassLoader()
                                .getResourceAsStream( CONFIG_FILE ) ) {

            if( input == null ) {
                throw new IllegalStateException(
                        "Database Configuration file is not found : " + CONFIG_FILE
                ) ;
            }

            properties.load( input );
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBConnection() {}

    public static Connection getConnection() {

        String url = properties.getProperty("db.url") ;
        String username = properties.getProperty("db.username") ;
        String password = properties.getProperty("db.password") ;

        if( url == null || username == null || password == null ) {
            throw new DataAccessException(
                    "Database Configuration is incomplete"
            );
        }

        try {
            return DriverManager.getConnection( url , username , password ) ;
        } catch ( SQLException e ) {
            throw new DataAccessException(
                    "Failed to establish the Database Connection: " ,e
            ) ;
        }
    }
}
