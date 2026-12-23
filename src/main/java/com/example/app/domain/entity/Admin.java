package com.example.app.domain.entity;
public final class Admin extends User {
    public Admin(long id,String login,String name){super(id,login,name);}
    @Override public String role(){return "ADMIN";}
    @Override public boolean canEdit(long sellerId){return true;}
}
