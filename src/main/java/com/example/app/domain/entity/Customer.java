package com.example.app.domain.entity;
public final class Customer extends User {
    public Customer(long id,String login,String name){super(id,login,name);}
    @Override public String role(){return "CUSTOMER";}
    @Override public boolean canEdit(long sellerId){return getId()==sellerId;}
}
