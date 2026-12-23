package com.example.app.infrastructure.repository;
import com.example.app.infrastructure.datasource.DatabaseConfig;
import com.example.app.domain.repository.OrderRepository;
import com.example.app.domain.entity.Order;
import com.example.app.domain.BusinessException;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
public final class OrderRepositoryImpl implements OrderRepository {
    private final DatabaseConfig db;
    public OrderRepositoryImpl(DatabaseConfig db){this.db=db;}
    @Override public Order checkout(long buyerId,Map<Long,Integer> cart,String payment)throws BusinessException{
        try(Connection c=db.connect()){
            c.setAutoCommit(false);
            try{
                long id;LocalDateTime now=LocalDateTime.now();
                try(PreparedStatement p=c.prepareStatement("INSERT INTO orders(buyer_id,created_at,payment) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){p.setLong(1,buyerId);p.setObject(2,now);p.setString(3,payment);p.executeUpdate();try(ResultSet r=p.getGeneratedKeys()){r.next();id=r.getLong(1);}}
                Order order=new Order(id,buyerId,now,payment);
                for(var entry:new TreeMap<>(cart).entrySet()){
                    long item=entry.getKey();int qty=entry.getValue();
                    if(qty<=0)throw new BusinessException("Некорректное количество");
                    try(PreparedStatement p=c.prepareStatement("SELECT name,price,seller_id,stock FROM clothing WHERE id=? AND active=TRUE FOR UPDATE")){
                        p.setLong(1,item);
                        try(ResultSet r=p.executeQuery()){
                            if(!r.next()||r.getInt("stock")<qty)throw new BusinessException("Товар недоступен или его недостаточно");
                            if(r.getLong("seller_id")==buyerId)throw new BusinessException("Нельзя купить собственное объявление");
                            order.addLine(item,r.getString("name"),qty,r.getBigDecimal("price"));
                        }
                    }
                    try(PreparedStatement p=c.prepareStatement("UPDATE clothing SET stock=stock-? WHERE id=? AND stock>=?")){p.setInt(1,qty);p.setLong(2,item);p.setInt(3,qty);if(p.executeUpdate()!=1)throw new BusinessException("Остаток изменился");}
                    Order.Line line=order.getLines().get(order.getLines().size()-1);
                    try(PreparedStatement p=c.prepareStatement("INSERT INTO order_items(order_id,clothing_id,item_name,qty,price) VALUES(?,?,?,?,?)")){p.setLong(1,id);p.setLong(2,item);p.setString(3,line.name());p.setInt(4,qty);p.setBigDecimal(5,line.price());p.executeUpdate();}
                }
                c.commit();return order;
            }catch(SQLException|BusinessException e){c.rollback();if(e instanceof BusinessException b)throw b;throw new BusinessException("Заказ отменён: ошибка базы данных",e);}
        }catch(SQLException e){throw new BusinessException("Ошибка подключения к базе",e);}
    }
    @Override public List<Order> history(long buyerId)throws BusinessException {
        Map<Long,Order> map=new LinkedHashMap<>();
        String sql="SELECT o.id,o.buyer_id,o.created_at,o.payment,i.clothing_id,i.item_name,i.qty,i.price FROM orders o JOIN order_items i ON i.order_id=o.id WHERE o.buyer_id=? ORDER BY o.id DESC,i.id";
        try(Connection c=db.connect();PreparedStatement p=c.prepareStatement(sql)){p.setLong(1,buyerId);try(ResultSet r=p.executeQuery()){while(r.next()){
            long id=r.getLong("id");Order o=map.get(id);if(o==null){o=new Order(id,r.getLong("buyer_id"),r.getObject("created_at",LocalDateTime.class),r.getString("payment"));map.put(id,o);}
            o.addLine(r.getLong("clothing_id"),r.getString("item_name"),r.getInt("qty"),r.getBigDecimal("price"));
        }}return new ArrayList<>(map.values());}catch(SQLException e){throw new BusinessException("Ошибка истории заказов",e);}
    }
}
