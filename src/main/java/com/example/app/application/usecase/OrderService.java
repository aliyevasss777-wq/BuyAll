package com.example.app.application.usecase;
import com.example.app.domain.entity.*;
import com.example.app.domain.repository.OrderRepository;
import com.example.app.domain.BusinessException;
import java.util.*;
public final class OrderService implements OrderUseCase {
    private final OrderRepository repository;
    public OrderService(OrderRepository repository){this.repository=repository;}
    public Order buy(User buyer,Cart cart,String payment) throws BusinessException {
        if(cart.items().isEmpty())throw new BusinessException("Корзина пуста");
        if(!Set.of("Карта (демо)","Наличные при получении").contains(payment))throw new BusinessException("Выберите способ оплаты");
        Order order=repository.checkout(buyer.getId(),cart.items(),payment);cart.clear();return order;
    }
    public List<Order> history(User user) throws BusinessException{return repository.history(user.getId());}
}
