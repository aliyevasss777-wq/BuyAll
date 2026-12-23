package com.example.app.domain.entity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
public final class Order {
    // Композиция: строка заказа создаётся только внутри заказа и хранит снимок цены.
    public record Line(long clothingId,String name,int quantity,BigDecimal price) {
        public BigDecimal subtotal(){return price.multiply(BigDecimal.valueOf(quantity));}
    }
    private final long id,buyerId;
    private final LocalDateTime created;
    private final String payment;
    private final List<Line> lines=new ArrayList<>();
    public Order(long id,long buyerId,LocalDateTime created,String payment){this.id=id;this.buyerId=buyerId;this.created=created;this.payment=payment;}
    public void addLine(long clothingId,String name,int quantity,BigDecimal price){lines.add(new Line(clothingId,name,quantity,price));}
    public List<Line> getLines(){return List.copyOf(lines);}
    public BigDecimal total(){BigDecimal total=BigDecimal.ZERO;for(Line line:lines)total=total.add(line.subtotal());return total;}
    public long getId(){return id;} public long getBuyerId(){return buyerId;} public LocalDateTime getCreated(){return created;} public String getPayment(){return payment;}
}
