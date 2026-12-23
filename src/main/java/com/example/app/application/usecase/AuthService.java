package com.example.app.application.usecase;
import com.example.app.domain.entity.User;
import com.example.app.domain.repository.UserRepository;
import com.example.app.domain.BusinessException;
public final class AuthService implements AuthUseCase {
    private final UserRepository users; private final PasswordHasher hasher;
    public AuthService(UserRepository users,PasswordHasher hasher){this.users=users;this.hasher=hasher;}
    public User register(String login,String name,String password) throws BusinessException {
        if(login==null||!login.matches("[a-zA-Z0-9_]{3,30}")||name==null||name.isBlank()||password==null||password.length()<6)throw new BusinessException("Логин 3–30 латинских символов/цифр, имя и пароль от 6 символов");
        if(users.findByLogin(login.toLowerCase()).isPresent())throw new BusinessException("Логин уже занят");
        return users.create(login.toLowerCase(),name.trim(),hasher.hash(password),"CUSTOMER");
    }
    public User login(String login,String password) throws BusinessException {
        var c=users.findByLogin(login.trim().toLowerCase()).orElseThrow(()->new BusinessException("Неверный логин или пароль"));
        if(!hasher.verify(password,c.passwordHash()))throw new BusinessException("Неверный логин или пароль");
        return c.user();
    }
}
