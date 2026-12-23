package com.example.app.presentation.ui;
import com.example.app.application.dto.ClothingDto;
import com.example.app.domain.entity.*;
import com.example.app.presentation.controller.MarketController;
import java.awt.*;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
public final class MainFrame extends JFrame {
    public MainFrame(MarketController controller){
        super("BuyAll — магазин одежды");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new MarketPanel(controller));
        setMinimumSize(new Dimension(1000,650));pack();setLocationRelativeTo(null);
    }

public static final class MarketPanel extends JPanel {
    private static final Color TEXT = new Color(35, 52, 72);          // тёмно-синий, комфортный для чтения
    private static final Color ACCENT = new Color(48, 105, 166);     // спокойный насыщенный синий
    private static final Color PAPER = new Color(239, 246, 253);     // очень светлый голубой фон
    private static final Color WHITE = new Color(255, 255, 255);
    private static final Color HEADER = new Color(222, 236, 250);
    private static final Color BORDER = new Color(202, 220, 239);
    private static final Color SELECTED = new Color(215, 232, 250);
    private final MarketController controller;
    private final JLabel status=new JLabel("Готово");
    private final JPanel root=new JPanel(new BorderLayout(12,12));
    private final JPanel content=new JPanel(new BorderLayout(10,10));
    private final JTextField search=new JTextField(18);
    private final JComboBox<String> category=new JComboBox<>(new String[]{"Все"});
    private final JComboBox<String> sort=new JComboBox<>(new String[]{"По названию","Сначала дешевле","Сначала дороже"});
    private final DefaultTableModel catalogModel=model("ID","Название","Категория","Размер","Состояние","Цена, ₸","Остаток","Продавец");
    private final DefaultTableModel cartModel=model("ID","Название","Количество","Цена, ₸","Сумма, ₸");
    private final DefaultTableModel historyModel=model("Заказ","Дата","Товар","Кол-во","Сумма, ₸","Оплата");
    private final JTable catalogTable=table(catalogModel),cartTable=table(cartModel),historyTable=table(historyModel);
    private List<Clothing> displayed=List.of();
    private boolean busy;
    public MarketPanel(MarketController controller){
        super(new BorderLayout());
        this.controller=controller;setPreferredSize(new Dimension(1120,730));
        root.setBackground(PAPER);root.setBorder(new EmptyBorder(16,20,14,20));add(root,BorderLayout.CENTER);loginScreen();
    }
    private static DefaultTableModel model(String... columns){return new DefaultTableModel(columns,0){@Override public boolean isCellEditable(int r,int c){return false;}};}
    private static JTable table(DefaultTableModel m){
        JTable t=new JTable(m);
        t.setRowHeight(33);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(false);
        t.getTableHeader().setReorderingAllowed(false);
        t.setFillsViewportHeight(true);
        t.setBackground(WHITE);t.setForeground(TEXT);
        t.setSelectionBackground(SELECTED);t.setSelectionForeground(TEXT);
        t.setGridColor(BORDER);t.setShowGrid(true);
        t.setFont(new Font("SansSerif",Font.PLAIN,13));
        t.getTableHeader().setBackground(HEADER);t.getTableHeader().setForeground(TEXT);
        t.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,13));
        t.getTableHeader().setPreferredSize(new Dimension(0,36));
        t.getColumnModel().getColumn(0).setPreferredWidth(45);
        if(m.getColumnCount()==8){int[] widths={45,235,155,65,110,100,75,120};for(int i=0;i<widths.length;i++)t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);}
        return t;
    }
    private static JScrollPane scroll(JTable t){JScrollPane p=new JScrollPane(t);p.setColumnHeaderView(t.getTableHeader());p.getViewport().setBackground(WHITE);p.setBorder(BorderFactory.createLineBorder(BORDER));return p;}
    private JLabel title(String t,int size){JLabel l=new JLabel(t);l.setFont(new Font("SansSerif",Font.BOLD,size));l.setForeground(TEXT);return l;}
    private JButton btn(String text,Runnable action){
        JButton b=new JButton(text);b.setFocusPainted(false);
        b.setBackground(ACCENT);b.setForeground(WHITE);b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ACCENT.darker()),new EmptyBorder(7,12,7,12)));
        b.setFont(new Font("SansSerif",Font.BOLD,12));
        b.addActionListener(e->{if(busy){status.setText("Дождитесь завершения операции");return;}try{action.run();}catch(Exception ex){error(ex);}});
        return b;
    }
    private void error(Throwable e){status.setText("Ошибка: "+e.getMessage());JOptionPane.showMessageDialog(this,e.getMessage(),"Ошибка",JOptionPane.ERROR_MESSAGE);}
    private <T> void task(String label,Callable<T> work,Consumer<T> done){
        if(busy)return;busy=true;status.setText(label+" • фоновый поток");
        // JDBC выполняется не в Event Dispatch Thread; результат возвращается в EDT.
        Runnable job=()->{try{T result=work.call();SwingUtilities.invokeLater(()->{busy=false;status.setText("Готово");try{done.accept(result);}catch(Exception ex){error(ex);}});}
            catch(Exception ex){SwingUtilities.invokeLater(()->{busy=false;error(ex);});}};
        new Thread(job,"buyall-db-worker").start();
    }
    private void loginScreen(){
        root.removeAll();JPanel hero=new JPanel(new GridBagLayout());hero.setBackground(PAPER);
        JPanel form=new JPanel();form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));form.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),new EmptyBorder(35,45,35,45)));form.setBackground(WHITE);
        JLabel heading=title("BuyAll",36);heading.setAlignmentX(Component.LEFT_ALIGNMENT);form.add(heading);
        form.add(title("Покупка и продажа одежды",17));form.add(Box.createVerticalStrut(25));
        JTextField login=new JTextField("buyer",24);JPasswordField password=new JPasswordField("buyer123",24);
        login.setBackground(WHITE);login.setForeground(TEXT);login.setCaretColor(ACCENT);
        password.setBackground(WHITE);password.setForeground(TEXT);password.setCaretColor(ACCENT);
        form.add(new JLabel("Логин"));form.add(login);form.add(Box.createVerticalStrut(10));form.add(new JLabel("Пароль"));form.add(password);form.add(Box.createVerticalStrut(15));
        JButton enter=btn("Войти",()->task("Авторизация",()->controller.login(login.getText(),new String(password.getPassword())),u->dashboard()));enter.setAlignmentX(Component.LEFT_ALIGNMENT);form.add(enter);
        JButton reg=btn("Создать аккаунт",()->{JTextField l=new JTextField(),n=new JTextField();JPasswordField p=new JPasswordField();Object[] fields={"Логин",l,"Имя",n,"Пароль",p};if(JOptionPane.showConfirmDialog(this,fields,"Регистрация",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)task("Регистрация",()->controller.register(l.getText(),n.getText(),new String(p.getPassword())),u->dashboard());});reg.setAlignmentX(Component.LEFT_ALIGNMENT);form.add(reg);
        form.add(Box.createVerticalStrut(15));form.add(new JLabel("Демо: buyer / buyer123"));hero.add(form);root.add(hero,BorderLayout.CENTER);root.add(status,BorderLayout.SOUTH);root.revalidate();root.repaint();
    }
    private JPanel bar(){JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,8,5));p.setOpaque(false);return p;}
    private void dashboard(){
        root.removeAll();JPanel header=new JPanel(new BorderLayout());header.setOpaque(false);header.add(title("BuyAll",32),BorderLayout.WEST);
        JPanel account=bar();account.add(new JLabel(controller.current().getName()+"  |  "+(controller.current().role().equals("ADMIN")?"Администратор":"Покупатель / продавец")));account.add(btn("Выйти",()->{controller.logout();loginScreen();}));header.add(account,BorderLayout.EAST);root.add(header,BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane();tabs.addTab("Каталог и объявления",catalogPanel());tabs.addTab("Корзина",cartPanel());tabs.addTab("История покупок",historyPanel());tabs.addChangeListener(e->{if(!busy){if(tabs.getSelectedIndex()==1)refreshCart();else if(tabs.getSelectedIndex()==2)refreshHistory();}});root.add(tabs,BorderLayout.CENTER);
        status.setForeground(ACCENT);root.add(status,BorderLayout.SOUTH);root.revalidate();root.repaint();refreshCatalog();
    }
    private JPanel catalogPanel(){
        JPanel p=new JPanel(new BorderLayout(10,10));p.setBorder(new EmptyBorder(12,12,12,12));p.setBackground(WHITE);
        JPanel filters=bar();filters.add(new JLabel("Поиск"));filters.add(search);filters.add(category);filters.add(sort);filters.add(btn("Найти",this::refreshCatalog));filters.add(btn("Сброс",()->{search.setText("");category.setSelectedItem("Все");sort.setSelectedIndex(0);refreshCatalog();}));p.add(filters,BorderLayout.NORTH);
        p.add(scroll(catalogTable),BorderLayout.CENTER);JPanel actions=bar();
        actions.add(btn("Добавить объявление",()->edit(null)));actions.add(btn("Изменить",()->edit(selected())));actions.add(btn("Удалить",()->{Clothing c=selected();if(JOptionPane.showConfirmDialog(this,"Снять объявление «"+c.getName()+"»?","Удаление",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)task("Удаление",()->{controller.delete(c.getId());return null;},x->refreshCatalog());}));
        actions.add(btn("Подробнее",()->{Clothing c=selected();JOptionPane.showMessageDialog(this,c.getName()+"\nРазмер: "+c.getSize()+"\nСостояние: "+c.getCondition()+"\nЦена: "+c.getPrice()+" ₸\nПродавец: "+c.getSeller()+"\n"+c.getDescription());}));
        actions.add(btn("В корзину",()->{Clothing c=selected();String v=JOptionPane.showInputDialog(this,"Количество","1");if(v!=null){int qty=Integer.parseInt(v);task("Добавление в корзину",()->{controller.add(c.getId(),qty);return null;},x->status.setText("Добавлено в корзину"));}}));p.add(actions,BorderLayout.SOUTH);return p;
    }
    private Clothing selected(){int row=catalogTable.getSelectedRow();if(row<0)throw new IllegalArgumentException("Выберите объявление в таблице");return displayed.get(row);}
    private record CatalogData(List<Clothing> items,Set<String> categories){}
    private void refreshCatalog(){String q=search.getText(),cat=String.valueOf(category.getSelectedItem());int s=sort.getSelectedIndex();task("Загрузка каталога",()->new CatalogData(controller.catalog(q,cat,s),controller.categories()),data->{
        displayed=data.items();catalogModel.setRowCount(0);
        for(Clothing c:displayed)catalogModel.addRow(new Object[]{c.getId(),c.getName(),c.getCategory(),c.getSize(),c.getCondition(),c.getPrice(),c.getStock(),c.getSeller()});
        category.removeAllItems();category.addItem("Все");for(String v:data.categories())category.addItem(v);category.setSelectedItem(data.categories().contains(cat)?cat:"Все");status.setText("Объявлений: "+displayed.size());});}
    private void edit(Clothing c){
        if(c!=null&&!controller.current().canEdit(c.getSellerId()))throw new IllegalArgumentException("Редактировать можно только свои объявления");
        JTextField n=new JTextField(c==null?"":c.getName()),cat=new JTextField(c==null?"":c.getCategory()),size=new JTextField(c==null?"":c.getSize()),cond=new JTextField(c==null?"Новое":c.getCondition()),price=new JTextField(c==null?"":c.getPrice().toPlainString()),qty=new JTextField(c==null?"1":String.valueOf(c.getStock())),desc=new JTextField(c==null?"":c.getDescription());
        Object[] fields={"Название",n,"Категория",cat,"Размер",size,"Состояние",cond,"Цена (₸)",price,"Количество",qty,"Описание",desc};
        if(JOptionPane.showConfirmDialog(this,fields,c==null?"Новое объявление":"Редактирование",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            ClothingDto d=new ClothingDto(n.getText(),cat.getText(),size.getText(),cond.getText(),new BigDecimal(price.getText().replace(',','.')),Integer.parseInt(qty.getText()),desc.getText());
            task("Сохранение",()->{if(c==null)controller.create(d);else controller.update(c.getId(),d);return null;},x->refreshCatalog());
        }
    }
    private JPanel cartPanel(){JPanel p=new JPanel(new BorderLayout(10,10));p.setBorder(new EmptyBorder(12,12,12,12));p.setBackground(WHITE);p.add(scroll(cartTable));JPanel bar=bar();bar.add(btn("Обновить",this::refreshCart));bar.add(btn("Убрать",()->{int row=cartTable.getSelectedRow();if(row<0)throw new IllegalArgumentException("Выберите товар");controller.remove(((Number)cartModel.getValueAt(row,0)).longValue());refreshCart();}));JComboBox<String> payment=new JComboBox<>(new String[]{"Карта (демо)","Наличные при получении"});bar.add(payment);bar.add(btn("Оформить покупку",()->{if(JOptionPane.showConfirmDialog(this,"Подтвердить покупку? Оплата демонстрационная.","Заказ",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){String option=(String)payment.getSelectedItem();task("Оформление заказа",()->controller.checkout(option),o->{JOptionPane.showMessageDialog(this,"Заказ №"+o.getId()+" оформлен. Итог: "+o.total()+" ₸");refreshCart();});}}));p.add(bar,BorderLayout.SOUTH);return p;}
    private record CartRows(List<Object[]> rows,BigDecimal total){}
    private void refreshCart(){task("Загрузка корзины",()->{List<Object[]> rows=new ArrayList<>();BigDecimal total=BigDecimal.ZERO;for(var e:controller.cart().entrySet()){try{Clothing c=controller.get(e.getKey());BigDecimal sum=c.getPrice().multiply(BigDecimal.valueOf(e.getValue()));rows.add(new Object[]{c.getId(),c.getName(),e.getValue(),c.getPrice(),sum});total=total.add(sum);}catch(com.example.app.domain.BusinessException ex){rows.add(new Object[]{e.getKey(),"Недоступен",e.getValue(),"-","-"});}}return new CartRows(rows,total);},data->{cartModel.setRowCount(0);for(Object[] row:data.rows())cartModel.addRow(row);status.setText("Корзина: "+data.total()+" ₸");});}
    private JPanel historyPanel(){JPanel p=new JPanel(new BorderLayout(10,10));p.setBorder(new EmptyBorder(12,12,12,12));p.setBackground(WHITE);p.add(scroll(historyTable));JPanel b=bar();b.add(btn("Обновить историю",this::refreshHistory));p.add(b,BorderLayout.SOUTH);return p;}
    private void refreshHistory(){task("Загрузка истории",controller::history,list->{historyModel.setRowCount(0);for(Order o:list)for(Order.Line l:o.getLines())historyModel.addRow(new Object[]{o.getId(),o.getCreated().toString().replace('T',' ').substring(0,16),l.name(),l.quantity(),l.subtotal(),o.getPayment()});status.setText("Заказов: "+list.size());});}
}

public static final class ConsoleMenu {
    private final MarketController c;private final Scanner scanner=new Scanner(System.in);
    public ConsoleMenu(MarketController c){this.c=c;}
    private String ask(String prompt){System.out.print(prompt+": ");return scanner.nextLine();}
    private long id(){return Long.parseLong(ask("ID товара"));}
    private ClothingDto dto(){return new ClothingDto(ask("Название"),ask("Категория"),ask("Размер"),ask("Состояние"),new BigDecimal(ask("Цена")),Integer.parseInt(ask("Количество")),ask("Описание"));}
    public void run(){while(true){try{
        if(c.current()==null){System.out.println("1. Вход  2. Регистрация  0. Выход");switch(ask("Пункт")){case "0":return;case "1":c.login(ask("Логин"),ask("Пароль"));break;case "2":c.register(ask("Логин"),ask("Имя"),ask("Пароль"));break;default:System.out.println("Нет такого пункта");}continue;}
        System.out.println("1. Каталог  2. Добавить объявление  3. Изменить  4. Удалить  5. В корзину  6. Купить  7. История  8. Корзина  9. Убрать из корзины  0. Выйти из аккаунта");
        switch(ask("Пункт")){case "1":for(var x:c.catalog(ask("Поиск"),"Все",0))System.out.println(x.getId()+" "+x.getName()+" "+x.getPrice()+" ₸ ("+x.getStock()+")");break;case "2":System.out.println("ID "+c.create(dto()));break;case "3":c.update(id(),dto());break;case "4":c.delete(id());break;case "5":c.add(id(),Integer.parseInt(ask("Количество")));break;case "6":System.out.println("Итого: "+c.checkout("Карта (демо)").total()+" ₸");break;case "7":for(var x:c.history())System.out.println(x.getId()+" "+x.getCreated()+" "+x.total()+" ₸");break;case "8":System.out.println(c.cart());break;case "9":c.remove(id());break;case "0":c.logout();break;default:System.out.println("Нет такого пункта");}
    }catch(Exception e){if(!scanner.hasNextLine())return;System.out.println("Ошибка: "+e.getMessage());}}}
}

}
