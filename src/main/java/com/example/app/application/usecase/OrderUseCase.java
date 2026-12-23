package com.example.app.application.usecase;
import com.example.app.domain.entity.*;
import com.example.app.domain.BusinessException;
import com.example.app.application.dto.ClothingDto;
import java.util.*;
public interface OrderUseCase {
    Order buy(User buyer,Cart cart,String payment) throws BusinessException;
    List<Order> history(User user) throws BusinessException;
}
