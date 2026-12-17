package com.banking.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Creates MySQL connections. The URL, username and password come from db.properties,
// so they are not hard-coded in Java.
public class DBConnection {

	private static final Logger logger = LoggerFactory.getLogger(DBConnection.class);

	private static final Properties props = new Properties(); // holds the values from db.properties
	private static boolean loaded = false;

	private DBConnection() { }

	// Reads db.properties from the classpath (your resources folder) the first time it is needed.
	// "synchronized" stops two threads from loading it at the same time.
	private static synchronized void loadProperties() throws SQLException {
		if (loaded) {
			return;
		}
		// try-with-resources closes the stream automatically.
		try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
			if (in == null) {
				throw new SQLException("db.properties was not found on the classpath.");
			}
			props.load(in);
			loaded = true;
			logger.info("Database configuration loaded from db.properties");
		} catch (IOException e) {
			logger.error("Could not read db.properties", e);
			throw new SQLException("Could not read db.properties", e);
		}
	}

	// Opens a NEW connection every time. The caller must close it (use try-with-resources).
	public static Connection getConnection() throws SQLException {
		loadProperties();
		try {
			Connection conn = DriverManager.getConnection(
					props.getProperty("db.url"),
					props.getProperty("db.username"),
					props.getProperty("db.password"));
			logger.debug("Database connection opened");
			return conn;
		} catch (SQLException e) {
			// The password is deliberately NOT logged.
			logger.error("Could not connect to the database at {}", props.getProperty("db.url"), e);
			throw e;
		}
	}
}