package com.example.app.domain.entity;
public abstract class User {
    private final long id;
    private final String login;
    private String name;
    protected User(long id,String login,String name){this.id=id;this.login=login;setName(name);}
    public long getId(){return id;}
    public String getLogin(){return login;}
    public String getName(){return name;}
    public void setName(String name){if(name==null||name.isBlank())throw new IllegalArgumentException("Введите имя");this.name=name.trim();}
    public abstract String role();
    public abstract boolean canEdit(long sellerId);
}
