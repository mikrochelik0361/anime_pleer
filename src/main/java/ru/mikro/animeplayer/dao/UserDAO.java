package ru.mikro.animeplayer.dao;

import ru.mikro.animeplayer.model.User;
import java.sql.SQLException;


public interface UserDAO {

    User authenticate(String username, String password) throws SQLException;

    boolean register(String username, String password, String email) throws SQLException;
}