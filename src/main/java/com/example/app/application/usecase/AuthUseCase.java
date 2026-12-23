package com.example.app.application.usecase;
import com.example.app.domain.entity.*;
import com.example.app.domain.BusinessException;
import com.example.app.application.dto.ClothingDto;
import java.util.*;
public interface AuthUseCase {
    User register(String login,String name,String password) throws BusinessException;
    User login(String login,String password) throws BusinessException;
}
