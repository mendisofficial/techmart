package lk.techmart.config;

import jakarta.annotation.sql.DataSourceDefinition;

@DataSourceDefinition(
        name = "java:app/jdbc/TechMartDS",
        className = "com.mysql.cj.jdbc.MysqlDataSource",
        serverName = "localhost",
        portNumber = 3306,
        databaseName = "techmart_db",
        user = "techmart",
        password = "techmart123",
        properties = {
                "useSSL=false",
                "allowPublicKeyRetrieval=true",
                "serverTimezone=UTC",
                "cachePrepStmts=true",
                "prepStmtCacheSize=250",
                "prepStmtCacheSqlLimit=2048"
        }
)
public class DatabaseResources {
}
