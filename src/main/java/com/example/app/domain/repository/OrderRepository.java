package com.example.app.domain.repository;
import com.example.app.domain.entity.Order;
import com.example.app.domain.BusinessException;
import java.util.*;
public interface OrderRepository {
    Order checkout(long buyerId,Map<Long,Integer> cart,String payment) throws BusinessException;
    List<Order> history(long buyerId) throws BusinessException;
}
