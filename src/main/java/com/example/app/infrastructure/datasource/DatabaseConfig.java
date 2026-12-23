package com.example.app.infrastructure.datasource;
import java.sql.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
public final class DatabaseConfig {
    private final String url;
    public DatabaseConfig(String url){this.url=url;}
    public static DatabaseConfig fromResources() throws IOException {
        Properties p=new Properties();try(InputStream in=DatabaseConfig.class.getResourceAsStream("/db.properties")){p.load(in);}
        return new DatabaseConfig(System.getProperty("buyall.db",p.getProperty("db.url")));
    }
    public Connection connect() throws SQLException{return DriverManager.getConnection(url,"sa","");}
    public void initialize() throws SQLException,IOException {
        try(Connection c=connect();Statement s=c.createStatement();InputStream in=DatabaseConfig.class.getResourceAsStream("/schema.sql")){
            String sql=new String(in.readAllBytes(),StandardCharsets.UTF_8);
            for(String statement:sql.split(";"))if(!statement.isBlank())s.execute(statement);
        }
    }
}
