package com.example.app;
import com.example.app.infrastructure.datasource.DatabaseConfig;
import com.example.app.presentation.ui.MainFrame.MarketPanel;
import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
public class GuiSmoke {
    static JButton button(Container c,String text){for(Component p:c.getComponents()){if(p instanceof JButton b&&b.getText().equals(text))return b;if(p instanceof Container child){JButton b=button(child,text);if(b!=null)return b;}}return null;}
    static JTable table(Container c){for(Component p:c.getComponents()){if(p instanceof JTable t)return t;if(p instanceof Container child){JTable t=table(child);if(t!=null)return t;}}return null;}
    static void layout(Container c){c.doLayout();for(Component p:c.getComponents())if(p instanceof Container child)layout(child);}
    static void capture(JPanel f,String file)throws Exception{f.setSize(1120,730);layout(f);BufferedImage i=new BufferedImage(1120,730,BufferedImage.TYPE_INT_RGB);Graphics2D g=i.createGraphics();f.printAll(g);g.dispose();ImageIO.write(i,"png",new File(file));}
    public static void main(String[] args)throws Exception{
        var controller=Main.build(new DatabaseConfig("jdbc:h2:mem:gui;DB_CLOSE_DELAY=-1"));
        MarketPanel[] f=new MarketPanel[1];SwingUtilities.invokeAndWait(()->{try{UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());Main.applyBuyAllTheme();f[0]=new MarketPanel(controller);capture(f[0],"docs/login.png");button(f[0],"Войти").doClick();}catch(Exception ex){throw new RuntimeException(ex);}});
        Thread.sleep(3000);
        SwingUtilities.invokeAndWait(()->{try{if(button(f[0],"Добавить объявление")==null)throw new AssertionError("Login failed");if(table(f[0]).getRowCount()!=8)throw new AssertionError("Catalog not loaded");capture(f[0],"docs/catalog.png");button(f[0],"Найти").doClick();}catch(Exception ex){throw new RuntimeException(ex);}});
        Thread.sleep(1500);
        SwingUtilities.invokeAndWait(()->{if(table(f[0]).getRowCount()!=8)throw new AssertionError("Search failed");});
        System.out.println("GUI PASS: login button, background catalog display, search button; real Swing panels rendered offscreen");System.exit(0);
    }
}
