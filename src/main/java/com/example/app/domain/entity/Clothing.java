package com.example.app.domain.entity;
import java.math.BigDecimal;
public final class Clothing {
    private final long id,sellerId;
    private final String seller;
    private String name,category,size,condition,description;
    private BigDecimal price;
    private int stock;
    public Clothing(long id,long sellerId,String seller,String name,String category,String size,String condition,BigDecimal price,int stock,String description){
        this.id=id;this.sellerId=sellerId;this.seller=seller;
        setName(name);setCategory(category);setSize(size);setCondition(condition);setPrice(price);setStock(stock);setDescription(description);
    }
    private static String required(String s){if(s==null||s.isBlank())throw new IllegalArgumentException("Заполните обязательные поля");return s.trim();}
    public long getId(){return id;} public long getSellerId(){return sellerId;} public String getSeller(){return seller;}
    public String getName(){return name;} public void setName(String v){name=required(v);}
    public String getCategory(){return category;} public void setCategory(String v){category=required(v);}
    public String getSize(){return size;} public void setSize(String v){size=required(v);}
    public String getCondition(){return condition;} public void setCondition(String v){condition=required(v);}
    public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal v){if(v==null||v.signum()<=0||v.scale()>2||v.compareTo(new BigDecimal("99999999"))>0)throw new IllegalArgumentException("Цена должна быть больше 0, не более 2 знаков после запятой");price=v;}
    public int getStock(){return stock;} public void setStock(int v){if(v<0||v>100000)throw new IllegalArgumentException("Количество от 0 до 100000");stock=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v==null?"":v.trim();}
}
