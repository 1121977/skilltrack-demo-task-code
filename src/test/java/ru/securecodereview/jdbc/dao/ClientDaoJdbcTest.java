package ru.securecodereview.jdbc.dao;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.securecodereview.core.DataSourceImpl;
import ru.securecodereview.core.dao.ClientDao;
import ru.securecodereview.core.model.Client;
import javax.sql.DataSource;
import java.util.List;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.*;

class ClientDaoJdbcTest {

    ClientDao clientDao;
    DataSource dataSource;

    @BeforeEach
    void setUp(){
        dataSource = new DataSourceImpl(getConnectionProperties(), "jdbc:h2:~/test");
        flywayMigrate(dataSource);
        clientDao = new ClientDaoJdbc(dataSource);
    }

    @Test
    @DisplayName("Test with name2")
    void selectName2Test(){
        List<Client> clientList = clientDao.findByName("name2");
        assertTrue(clientList.contains(new Client(2, "name2")));
    }

    @Test
    @DisplayName("Test with injection")
    void selectInjectionTest(){
        List<Client> clientList = clientDao.findByName("injection\' OR 1 = 1 --");
        assertFalse(clientList.contains(new Client(2, "name2")));
    }

    static Properties getConnectionProperties() {
        Properties props = new Properties();
        props.setProperty("ssl", "false");
        return props;
    }

    private void flywayMigrate(DataSource dataSource){
        var flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:/db/migration")
                .load();
        flyway.migrate();
    }

}