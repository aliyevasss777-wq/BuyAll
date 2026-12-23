package com.example.app.infrastructure.repository;
import com.example.app.infrastructure.datasource.DatabaseConfig;
import com.example.app.domain.repository.UserRepository;
import com.example.app.domain.entity.*;
import com.example.app.domain.BusinessException;
import java.sql.*;
import java.util.*;
public final class UserRepositoryImpl implements UserRepository {
    private final DatabaseConfig db;
    public UserRepositoryImpl(DatabaseConfig db){this.db=db;}
    private User user(long id,String login,String name,String role){return role.equals("ADMIN")?new Admin(id,login,name):new Customer(id,login,name);}
    @Override public Optional<Credential> findByLogin(String login) throws BusinessException {
        try(Connection c=db.connect();PreparedStatement p=c.prepareStatement("SELECT * FROM users WHERE login=?")){p.setString(1,login);
            try(ResultSet r=p.executeQuery()){return r.next()?Optional.of(new Credential(user(r.getLong("id"),r.getString("login"),r.getString("name"),r.getString("role")),r.getString("password_hash"))):Optional.empty();}
        }catch(SQLException e){throw new BusinessException("Ошибка чтения пользователя",e);}
    }
    @Override public User create(String login,String name,String hash,String role) throws BusinessException {
        try(Connection c=db.connect();PreparedStatement p=c.prepareStatement("INSERT INTO users(login,name,password_hash,role) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){
            p.setString(1,login);p.setString(2,name);p.setString(3,hash);p.setString(4,role);p.executeUpdate();try(ResultSet r=p.getGeneratedKeys()){r.next();return user(r.getLong(1),login,name,role);}
        }catch(SQLException e){throw new BusinessException("Не удалось зарегистрировать пользователя (проверьте логин)",e);}
    }
}
