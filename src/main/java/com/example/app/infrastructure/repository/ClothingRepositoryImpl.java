package com.example.app.infrastructure.repository;
import com.example.app.infrastructure.datasource.DatabaseConfig;
import com.example.app.domain.repository.ClothingRepository;
import com.example.app.domain.entity.Clothing;
import com.example.app.domain.BusinessException;
import java.sql.*;
import java.util.*;
public final class ClothingRepositoryImpl implements ClothingRepository {
    private final DatabaseConfig db;
    private static final String SELECT="SELECT p.*,u.name AS seller FROM clothing p JOIN users u ON p.seller_id=u.id WHERE p.active=TRUE";
    public ClothingRepositoryImpl(DatabaseConfig db){this.db=db;}
    private Clothing map(ResultSet r)throws SQLException{return new Clothing(r.getLong("id"),r.getLong("seller_id"),r.getString("seller"),r.getString("name"),r.getString("category"),r.getString("size"),r.getString("item_condition"),r.getBigDecimal("price"),r.getInt("stock"),r.getString("description"));}
    @Override public List<Clothing> findAll()throws BusinessException{
        try(Connection c=db.connect();PreparedStatement p=c.prepareStatement(SELECT+" ORDER BY p.id");ResultSet r=p.executeQuery()){List<Clothing> list=new ArrayList<>();while(r.next())list.add(map(r));return list;}catch(SQLException e){throw new BusinessException("Ошибка загрузки каталога",e);}
    }
    @Override public Optional<Clothing> findById(long id)throws BusinessException{
        try(Connection c=db.connect();PreparedStatement p=c.prepareStatement(SELECT+" AND p.id=?")){p.setLong(1,id);try(ResultSet r=p.executeQuery()){return r.next()?Optional.of(map(r)):Optional.empty();}}catch(SQLException e){throw new BusinessException("Ошибка поиска товара",e);}
    }
    private void fields(PreparedStatement p,Clothing x)throws SQLException{p.setString(1,x.getName());p.setString(2,x.getCategory());p.setString(3,x.getSize());p.setString(4,x.getCondition());p.setBigDecimal(5,x.getPrice());p.setInt(6,x.getStock());p.setString(7,x.getDescription());}
    @Override public long create(Clothing x)throws BusinessException{
        try(Connection c=db.connect();PreparedStatement p=c.prepareStatement("INSERT INTO clothing(name,category,size,item_condition,price,stock,description,seller_id) VALUES(?,?,?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){fields(p,x);p.setLong(8,x.getSellerId());p.executeUpdate();try(ResultSet r=p.getGeneratedKeys()){r.next();return r.getLong(1);}}catch(SQLException e){throw new BusinessException("Ошибка добавления объявления",e);}
    }
    @Override public void update(Clothing x)throws BusinessException {
        try(Connection c=db.connect();PreparedStatement p=c.prepareStatement("UPDATE clothing SET name=?,category=?,size=?,item_condition=?,price=?,stock=?,description=? WHERE id=? AND active=TRUE")){fields(p,x);p.setLong(8,x.getId());if(p.executeUpdate()!=1)throw new BusinessException("Объявление не найдено");}catch(SQLException e){throw new BusinessException("Ошибка изменения объявления",e);}
    }
    @Override public void delete(long id)throws BusinessException{
        // Мягкое удаление сохраняет ссылки из истории заказов.
        try(Connection c=db.connect();PreparedStatement p=c.prepareStatement("UPDATE clothing SET active=FALSE WHERE id=? AND active=TRUE")){p.setLong(1,id);if(p.executeUpdate()!=1)throw new BusinessException("Объявление не найдено");}catch(SQLException e){throw new BusinessException("Ошибка удаления",e);}
    }
}
