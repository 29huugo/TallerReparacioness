package dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import com.mysql.cj.jdbc.MysqlDataSource;

public class DBConnection {
    private static DBConnection instance;

    private Connection conexionMySQL;

    private DBConnection() {
        try {
            MysqlDataSource dataSource = new MysqlDataSource();
            Properties props = loadProperties();

            dataSource.setUrl(props.getProperty("url"));
            dataSource.setUser(props.getProperty("user"));
            dataSource.setPassword(props.getProperty("password"));

            conexionMySQL = dataSource.getConnection();
            System.out.println("> Conexion establecida correctamente");
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Error al conectar con mysql: " + e.getMessage(), e);
        }
    }

    private Properties loadProperties() throws IOException {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("conexion.properties")) {
            if (in == null) {
                throw new IOException("No se encontro el archivo conexion.properties en classpath");
            }
            props.load(in);
        }
        return props;
    }

    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return conexionMySQL;
    }
}
