package com.javamarket;

import com.javamarket.controller.MarketController;
import com.javamarket.repository.InMemoryProductRepository;
import com.javamarket.repository.ProductRepository;
import com.javamarket.service.MarketService;
import com.javamarket.service.MarketServiceImpl;
import com.javamarket.ui.console.ConsoleMarketApp;
import com.javamarket.ui.gui.MarketPosGui;

import javax.swing.*;

/**
 * Market Uygulaması Giriş Noktası (Application Entrypoint).
 * Bağımlılık Enjeksiyonunu (Dependency Injection) koordine eder ve
 * isteğe göre Modern Görsel POS GUI'sini veya Konsol Menüsünü başlatır.
 */
public class Main {
    public static void main(String[] args) {
        // 1. Veri Katmanı
        ProductRepository productRepository = new InMemoryProductRepository();

        // 2. Servis Katmanı
        MarketService marketService = new MarketServiceImpl(productRepository);

        // 3. Kontrolör Katmanı (MVC)
        MarketController controller = new MarketController(marketService);

        // 4. Mod Seçimi (--cli veya GUI)
        boolean cliMode = false;
        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg)) {
                cliMode = true;
                break;
            }
        }

        if (cliMode) {
            ConsoleMarketApp consoleApp = new ConsoleMarketApp(controller);
            consoleApp.start();
        } else {
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {}
                MarketPosGui gui = new MarketPosGui(controller);
                gui.setVisible(true);
            });
        }
    }
}
