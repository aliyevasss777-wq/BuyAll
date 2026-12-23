package com.example.app.domain.repository;
import com.example.app.domain.entity.User;
import com.example.app.domain.BusinessException;
import java.util.Optional;
public interface UserRepository {
    record Credential(User user,String passwordHash){}
    Optional<Credential> findByLogin(String login) throws BusinessException;
    User create(String login,String name,String hash,String role) throws BusinessException;
}
