package com.example.app.domain.entity;
import java.util.*;
import com.example.app.domain.BusinessException;
public final class Cart {
    // Map агрегирует идентификаторы товаров и количество. Товары существуют независимо.
    private final Map<Long,Integer> items=new LinkedHashMap<>();
    public void add(Clothing item,int quantity) throws BusinessException {
        int current=items.getOrDefault(item.getId(),0);
        if(quantity<=0||quantity>item.getStock()-current)throw new BusinessException("Недостаточно товара");
        items.put(item.getId(),current+quantity);
    }
    public void remove(long id){items.remove(id);}
    public Map<Long,Integer> items(){return Collections.unmodifiableMap(new LinkedHashMap<>(items));}
    public void clear(){items.clear();}
}
