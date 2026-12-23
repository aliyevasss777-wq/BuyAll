package com.example.app;
import com.example.app.infrastructure.datasource.*;
import com.example.app.infrastructure.repository.*;
import com.example.app.application.usecase.*;
import com.example.app.presentation.controller.*;
import com.example.app.presentation.ui.*;
import javax.swing.*;
import com.example.app.domain.entity.User;
import com.example.app.domain.repository.*;
import com.example.app.domain.BusinessException;
import com.example.app.application.dto.ClothingDto;
import java.math.BigDecimal;
public final class Main {
    public static MarketController build(DatabaseConfig db)throws Exception {
        db.initialize();
        var users=new UserRepositoryImpl(db);var clothes=new ClothingRepositoryImpl(db);var orders=new OrderRepositoryImpl(db);var hasher=new PasswordHasher();
        seed(users,clothes,hasher);
        return new MarketController(new AuthService(users,hasher),new ClothingService(clothes),new OrderService(orders));
    }
    public static void main(String[] args)throws Exception{
        var controller=build(DatabaseConfig.fromResources());
        if(args.length>0&&args[0].equals("--console")){new MainFrame.ConsoleMenu(controller).run();return;}
        SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());}catch(Exception ignored){}
            applyBuyAllTheme();
            new MainFrame(controller).setVisible(true);});
    }
    static void applyBuyAllTheme(){
        java.awt.Color background=new java.awt.Color(239,246,253);
        java.awt.Color white=java.awt.Color.WHITE;
        java.awt.Color text=new java.awt.Color(35,52,72);
        java.awt.Color blue=new java.awt.Color(48,105,166);
        java.awt.Color paleBlue=new java.awt.Color(222,236,250);
        java.awt.Color selected=new java.awt.Color(215,232,250);
        UIManager.put("control",background);
        UIManager.put("Panel.background",background);
        UIManager.put("Label.foreground",text);
        UIManager.put("Button.background",blue);
        UIManager.put("Button.foreground",white);
        UIManager.put("TextField.background",white);
        UIManager.put("TextField.foreground",text);
        UIManager.put("TextField.caretForeground",blue);
        UIManager.put("PasswordField.background",white);
        UIManager.put("PasswordField.foreground",text);
        UIManager.put("PasswordField.caretForeground",blue);
        UIManager.put("ComboBox.background",white);
        UIManager.put("ComboBox.foreground",text);
        UIManager.put("TabbedPane.background",background);
        UIManager.put("TabbedPane.foreground",text);
        UIManager.put("TabbedPane.selected",white);
        UIManager.put("Table.background",white);
        UIManager.put("Table.foreground",text);
        UIManager.put("Table.selectionBackground",selected);
        UIManager.put("Table.selectionForeground",text);
        UIManager.put("TableHeader.background",paleBlue);
        UIManager.put("TableHeader.foreground",text);
        UIManager.put("OptionPane.background",background);
        UIManager.put("OptionPane.messageForeground",text);
    }

    private static void seed(UserRepository users,ClothingRepository clothes,PasswordHasher hash)throws BusinessException{
        if(users.findByLogin("admin").isEmpty())users.create("admin","Администратор",hash.hash("admin123"),"ADMIN");
        if(users.findByLogin("buyer").isEmpty())users.create("buyer","СамираМохинур",hash.hash("buyer123"),"CUSTOMER");
        if(users.findByLogin("seller").isEmpty()){
            User s=users.create("seller","Дана",hash.hash("seller123"),"CUSTOMER");
            ClothingService service=new ClothingService(clothes);
            Object[][] entries={{"Пальто шерстяное","Верхняя одежда","M","Новое","34900",3,"Бежевое двубортное пальто"},{"Джинсы прямого кроя","Джинсы","S","Отличное","12500",5,"Синий деним"},{"Рубашка oversize","Рубашки","L","Новое","9900",6,"Белый хлопок"},{"Свитер вязаный","Трикотаж","M","Отличное","14900",4,"Молочный цвет"},{"Кеды минималистичные","Обувь","38","Новое","21900",2,"Белые кеды"},{"Платье миди","Платья","S","Новое","18900",3,"Чёрное платье"},{"Куртка джинсовая","Верхняя одежда","L","Отличное","17900",2,"Классический крой"},{"Футболка базовая","Футболки","M","Новое","5900",8,"Плотный хлопок"}};
            for(Object[] e:entries)service.create(s,new ClothingDto((String)e[0],(String)e[1],(String)e[2],(String)e[3],new BigDecimal((String)e[4]),(int)e[5],(String)e[6]));
        }
    }
}
