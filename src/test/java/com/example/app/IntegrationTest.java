package com.example.app;
import com.example.app.infrastructure.datasource.DatabaseConfig;
import com.example.app.presentation.controller.MarketController;
import com.example.app.application.dto.ClothingDto;
import com.example.app.domain.BusinessException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.concurrent.*;
public class IntegrationTest {
    private static int passed;
    private static void check(boolean value,String title){if(!value)throw new AssertionError(title);passed++;System.out.println("PASS: "+title);}
    @FunctionalInterface interface Throws{void run()throws Exception;}
    private static void expect(Throws action,String title)throws Exception{try{action.run();throw new AssertionError("Expected error: "+title);}catch(BusinessException|IllegalArgumentException e){check(true,title+" — "+e.getMessage());}}
    private static ClothingDto dto(String name,int qty){return new ClothingDto(name,"Тест","M","Новое",new BigDecimal("1000"),qty,"Проверка");}
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("buyall-test-");
        DatabaseConfig db=new DatabaseConfig("jdbc:h2:file:"+dir.resolve("database"));
        var c=Main.build(db);
        expect(()->c.login("buyer","bad"),"Неверный пароль");
        c.register("testuser","Тест","secret123");check(c.current().getLogin().equals("testuser"),"Регистрация");
        c.logout();c.login("testuser","secret123");check(c.current()!=null,"Авторизация");
        expect(()->c.register("testuser","Тест","secret123"),"Дубликат логина");
        long id=c.create(dto("Тестовая вещь",3));check(c.get(id).getStock()==3,"Create + Read");
        c.update(id,dto("Изменённая вещь",3));check(c.get(id).getName().equals("Изменённая вещь"),"Update");
        expect(()->c.add(id,1),"Самопокупка запрещена");
        long second=c.create(dto("Удаляемая",1));c.delete(second);expect(()->c.get(second),"Delete (скрыто)");
        expect(()->c.create(dto("Плохой остаток",-1)),"Валидация");
        c.logout();c.login("buyer","buyer123");
        expect(()->c.update(id,dto("Чужое",1)),"Права продавца");
        expect(()->c.add(id,4),"Недостаточный остаток");
        c.add(id,2);var o=c.checkout("Карта (демо)");check(o.total().compareTo(new BigDecimal("2000"))==0,"Покупка и сумма");
        check(c.get(id).getStock()==1&&c.cart().isEmpty(),"Списание остатка и очистка корзины");
        check(c.history().size()==1&&c.history().get(0).getLines().size()==1,"История");
        expect(()->c.checkout("Карта (демо)"),"Пустая корзина");
        var other=Main.build(db);other.login("testuser","secret123");c.add(id,1);other.update(id,dto("Изменённая вещь",0));expect(()->c.checkout("Карта (демо)"),"Rollback при изменившемся остатке");
        check(c.history().size()==1,"Не создан ошибочный заказ");
        var after=Main.build(db);after.login("buyer","buyer123");check(after.history().size()==1&&after.get(id).getStock()==0,"Сохранение после повторной инициализации");
        after.logout();after.login("admin","admin123");after.update(id,dto("Администратор изменил",2));check(after.get(id).getStock()==2,"Admin: редактирование чужого");
        // Два клиента пытаются купить последнюю единицу: успешен только один.
        after.update(id,dto("Последняя вещь",1));var a=Main.build(db);var b=Main.build(db);a.login("buyer","buyer123");b.register("otherbuyer","Другой","secret123");a.add(id,1);b.add(id,1);
        ExecutorService pool=Executors.newFixedThreadPool(2);Callable<Boolean> f1=()->{try{a.checkout("Карта (демо)");return true;}catch(BusinessException ex){return false;}};Callable<Boolean> f2=()->{try{b.checkout("Карта (демо)");return true;}catch(BusinessException ex){return false;}};
        Future<Boolean> one=pool.submit(f1),two=pool.submit(f2);check(one.get()!=two.get(),"Параллельная покупка: только одна успешна");pool.shutdown();check(after.get(id).getStock()==0,"Остаток не отрицательный");
        System.out.println("TOTAL PASSED: "+passed);
    }
}
