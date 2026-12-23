package com.example.app.presentation.controller;
import com.example.app.application.usecase.*;
import com.example.app.application.dto.ClothingDto;
import com.example.app.domain.entity.*;
import com.example.app.domain.BusinessException;
import java.util.*;
public final class MarketController {
    private final AuthUseCase auth;
    private final ClothingUseCase clothes;
    private final OrderUseCase orders;
    private User current;
    private final Cart cart=new Cart();
    public MarketController(AuthUseCase auth,ClothingUseCase clothes,OrderUseCase orders){this.auth=auth;this.clothes=clothes;this.orders=orders;}
    public User login(String login,String pass)throws BusinessException{current=auth.login(login,pass);cart.clear();return current;}
    public User register(String login,String name,String pass)throws BusinessException{current=auth.register(login,name,pass);cart.clear();return current;}
    public User current(){return current;}
    public void logout(){current=null;cart.clear();}
    private User require()throws BusinessException{if(current==null)throw new BusinessException("Войдите в аккаунт");return current;}
    public List<Clothing> catalog(String q,String category,int sort)throws BusinessException {
        require();
        return clothes.search(q,category,sort);
    }
    public Set<String> categories()throws BusinessException{require();return clothes.categories();}
    public long create(ClothingDto d)throws BusinessException{return clothes.create(require(),d);}
    public void update(long id,ClothingDto d)throws BusinessException{clothes.update(require(),id,d);}
    public void delete(long id)throws BusinessException{clothes.delete(require(),id);}
    public void add(long id,int qty)throws BusinessException{User u=require();Clothing c=clothes.get(id);if(c.getSellerId()==u.getId())throw new BusinessException("Нельзя купить собственный товар");cart.add(c,qty);}
    public Map<Long,Integer> cart(){return cart.items();}
    public void remove(long id){cart.remove(id);}
    public Order checkout(String payment)throws BusinessException{return orders.buy(require(),cart,payment);}
    public List<Order> history()throws BusinessException{return orders.history(require());}
    public Clothing get(long id)throws BusinessException{require();return clothes.get(id);}
}
