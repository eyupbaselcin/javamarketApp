package com.javamarket.ui.gui;

import com.javamarket.controller.MarketController;
import com.javamarket.enums.PaymentMethod;
import com.javamarket.enums.ProductCategory;
import com.javamarket.enums.UnitType;
import com.javamarket.event.CartEventListener;
import com.javamarket.model.Cart;
import com.javamarket.model.CartItem;
import com.javamarket.model.Product;
import com.javamarket.model.Receipt;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Modern Süpermarket Kasa & POS Görsel Kullanıcı Arayüzü (GUI).
 * Ürün kataloğu, dinamik arama, sepet yönetimi, KDV/indirim hesaplama ve fiş yazdırma içerir.
 */
public class MarketPosGui extends JFrame implements CartEventListener {
    private final MarketController controller;

    // Sol: Ürün Listesi Bileşenleri
    private JPanel productsGridPanel;
    private JTextField searchField;
    private ProductCategory currentCategoryFilter = null;

    // Sağ: Sepet ve Kasa Bileşenleri
    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    private JLabel lblSubtotal;
    private JLabel lblDiscount;
    private JLabel lblTax;
    private JLabel lblTotal;
    private JLabel lblCartBadge;
    private JLabel liveClockLabel;

    public MarketPosGui(MarketController controller) {
        this.controller = controller;
        this.controller.addEventListener(this);

        initWindow();
        initComponents();
        setupClockTimer();
        refreshProductGrid();
        updateCartSummary();
    }

    private void initWindow() {
        setTitle("X-Market POS & Kasa Sistemi - Modern Supermarket Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 800);
        setMinimumSize(new Dimension(1080, 720));
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(20, 23, 28));
        setLayout(new BorderLayout(15, 15));
    }

    private void initComponents() {
        add(createHeaderPanel(), BorderLayout.NORTH);

        // Ana İçerik: Sol (Ürünler) ve Sağ (Sepet/Kasa)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createProductCatalogPanel(), createCartPanel());
        splitPane.setResizeWeight(0.62);
        splitPane.setDividerSize(4);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        add(splitPane, BorderLayout.CENTER);

        add(createFooterPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(28, 32, 40));
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("🏪 X-MARKET SUPERSTORE POS TERMINAL");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(245, 245, 250));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        right.setOpaque(false);

        liveClockLabel = new JLabel();
        liveClockLabel.setFont(new Font("Consolas", Font.BOLD, 15));
        liveClockLabel.setForeground(new Color(0, 215, 255));

        JButton btnManage = createStyledButton("📦 Ürün / Stok Yönetimi", new Color(48, 55, 68), Color.WHITE);
        btnManage.addActionListener(e -> openStockManagerDialog());

        JButton btnReset = createStyledButton("🔄 Kataloğu Sıfırla", new Color(48, 55, 68), Color.LIGHT_GRAY);
        btnReset.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Ürün kataloğu ve sepet varsayılana sıfırlansın mı?", "Onay", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                controller.clearCart();
                refreshProductGrid();
            }
        });

        right.add(liveClockLabel);
        right.add(btnManage);
        right.add(btnReset);

        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel createProductCatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 15, 10, 10));

        // Üst Filtre & Arama Çubuğu
        JPanel topFilter = new JPanel(new BorderLayout(10, 10));
        topFilter.setOpaque(false);

        // Arama Girişi
        JPanel searchBox = new JPanel(new BorderLayout(8, 0));
        searchBox.setBackground(new Color(32, 36, 45));
        searchBox.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel lblSearch = new JLabel("🔍");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSearch.setForeground(new Color(150, 160, 175));

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBackground(new Color(32, 36, 45));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(null);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterProducts(); }
            public void removeUpdate(DocumentEvent e) { filterProducts(); }
            public void changedUpdate(DocumentEvent e) { filterProducts(); }
        });

        searchBox.add(lblSearch, BorderLayout.WEST);
        searchBox.add(searchField, BorderLayout.CENTER);
        topFilter.add(searchBox, BorderLayout.NORTH);

        // Kategori Butonları (Pills)
        JPanel categoryPills = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        categoryPills.setOpaque(false);

        JButton btnAll = createPillButton("Tümü", null);
        categoryPills.add(btnAll);
        for (ProductCategory cat : ProductCategory.values()) {
            categoryPills.add(createPillButton(cat.getIcon() + " " + cat.getDisplayName(), cat));
        }

        JScrollPane catScroll = new JScrollPane(categoryPills);
        catScroll.setOpaque(false);
        catScroll.getViewport().setOpaque(false);
        catScroll.setBorder(null);
        catScroll.setPreferredSize(new Dimension(100, 48));
        topFilter.add(catScroll, BorderLayout.SOUTH);

        panel.add(topFilter, BorderLayout.NORTH);

        // Ürün Grid / Liste Alanı
        productsGridPanel = new JPanel(new GridLayout(0, 3, 12, 12));
        productsGridPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(productsGridPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCartPanel() {
        JPanel cartPanel = new JPanel(new BorderLayout(10, 10));
        cartPanel.setBackground(new Color(28, 32, 40));
        cartPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Başlık
        JPanel cartHeader = new JPanel(new BorderLayout());
        cartHeader.setOpaque(false);

        JLabel cartTitle = new JLabel("🛒 ALIŞVERİŞ SEPETİ");
        cartTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        cartTitle.setForeground(Color.WHITE);

        lblCartBadge = new JLabel("0 Ürün", SwingConstants.CENTER);
        lblCartBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCartBadge.setForeground(Color.WHITE);
        lblCartBadge.setOpaque(true);
        lblCartBadge.setBackground(new Color(38, 140, 85));
        lblCartBadge.setBorder(new EmptyBorder(3, 8, 3, 8));

        cartHeader.add(cartTitle, BorderLayout.WEST);
        cartHeader.add(lblCartBadge, BorderLayout.EAST);
        cartPanel.add(cartHeader, BorderLayout.NORTH);

        // Sepet Tablosu
        String[] columns = {"Kod", "Ürün", "Adet", "Fiyat", "Tutar"};
        cartTableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        cartTable = new JTable(cartTableModel);
        cartTable.setBackground(new Color(34, 38, 48));
        cartTable.setForeground(Color.WHITE);
        cartTable.setSelectionBackground(new Color(0, 140, 220));
        cartTable.setSelectionForeground(Color.WHITE);
        cartTable.setRowHeight(32);
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cartTable.getTableHeader().setBackground(new Color(45, 50, 62));
        cartTable.getTableHeader().setForeground(Color.WHITE);
        cartTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        cartTable.getColumnModel().getColumn(0).setCellRenderer(center);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(50);
        cartTable.getColumnModel().getColumn(2).setCellRenderer(center);

        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.getViewport().setBackground(new Color(34, 38, 48));
        cartScroll.setBorder(BorderFactory.createLineBorder(new Color(50, 55, 68)));
        cartPanel.add(cartScroll, BorderLayout.CENTER);

        // Sepet Kontrol & Özet Paneli
        JPanel summaryPanel = new JPanel();
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setOpaque(false);
        summaryPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        // Adet Azalt / Çıkar Butonları
        JPanel itemActions = new JPanel(new GridLayout(1, 2, 8, 0));
        itemActions.setOpaque(false);
        itemActions.setMaximumSize(new Dimension(500, 32));

        JButton btnDec = createStyledButton("➖ 1 Adet Azalt", new Color(55, 62, 75), Color.WHITE);
        btnDec.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row >= 0) {
                int code = (int) cartTableModel.getValueAt(row, 0);
                controller.decreaseQuantityInCart(code, 1);
            }
        });

        JButton btnRem = createStyledButton("🗑️ Ürünü Çıkar", new Color(180, 45, 55), Color.WHITE);
        btnRem.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row >= 0) {
                int code = (int) cartTableModel.getValueAt(row, 0);
                controller.removeFromCart(code);
            }
        });

        itemActions.add(btnDec);
        itemActions.add(btnRem);
        summaryPanel.add(itemActions);
        summaryPanel.add(Box.createVerticalStrut(12));

        // Hesap Satırları
        lblSubtotal = createSummaryLabel("Ara Toplam:", "0.00 ₺");
        lblDiscount = createSummaryLabel("İndirim Tutarı:", "0.00 ₺");
        lblTax = createSummaryLabel("KDV Tutarı (%10):", "0.00 ₺");
        lblTotal = createSummaryLabel("GENEL TOPLAM:", "0.00 ₺");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotal.setForeground(new Color(0, 230, 118));

        summaryPanel.add(lblSubtotal);
        summaryPanel.add(Box.createVerticalStrut(4));
        summaryPanel.add(lblDiscount);
        summaryPanel.add(Box.createVerticalStrut(4));
        summaryPanel.add(lblTax);
        summaryPanel.add(Box.createVerticalStrut(8));
        summaryPanel.add(new JSeparator());
        summaryPanel.add(Box.createVerticalStrut(8));
        summaryPanel.add(lblTotal);
        summaryPanel.add(Box.createVerticalStrut(14));

        // İndirim ve Ödeme Butonları
        JPanel checkoutActions = new JPanel(new GridLayout(2, 1, 0, 8));
        checkoutActions.setOpaque(false);
        checkoutActions.setMaximumSize(new Dimension(500, 85));

        JButton btnDiscount = createStyledButton("🏷️ %10 İndirim Kuponu Uygula", new Color(190, 140, 20), Color.WHITE);
        btnDiscount.addActionListener(e -> {
            controller.applyDiscount(0.10);
            JOptionPane.showMessageDialog(this, "%10 Kupon İndirimi Sepete Uygulandı!", "İndirim", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton btnCheckout = createStyledButton("💳 ÖDEME YAP & FİŞ AL", new Color(0, 168, 85), Color.WHITE);
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnCheckout.addActionListener(e -> openCheckoutDialog());

        checkoutActions.add(btnDiscount);
        checkoutActions.add(btnCheckout);
        summaryPanel.add(checkoutActions);

        cartPanel.add(summaryPanel, BorderLayout.SOUTH);
        return cartPanel;
    }

    private JLabel createSummaryLabel(String title, String val) {
        JLabel lbl = new JLabel(String.format("%-22s %12s", title, val));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(new Color(200, 210, 225));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton createPillButton(String text, ProductCategory category) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBackground(new Color(40, 45, 56));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 68, 85), 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            currentCategoryFilter = category;
            filterProducts();
        });
        return btn;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(24, 27, 33));
        footer.setBorder(new EmptyBorder(8, 20, 8, 20));

        JLabel info = new JLabel("X-Market POS Terminali • Ürünlere tıklayarak sepete ekleyebilir, sağdaki panelden ödeme yapabilirsiniz.");
        info.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        info.setForeground(new Color(130, 140, 160));

        JLabel tech = new JLabel("Java 25 • Enterprise Architecture • POS Checkout & Receipt System");
        tech.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tech.setForeground(new Color(90, 100, 120));

        footer.add(info, BorderLayout.WEST);
        footer.add(tech, BorderLayout.EAST);
        return footer;
    }

    private void filterProducts() {
        String keyword = searchField.getText().trim();
        List<Product> list;
        if (!keyword.isEmpty()) {
            list = controller.searchProducts(keyword);
            if (currentCategoryFilter != null) {
                list = list.stream().filter(p -> p.getCategory() == currentCategoryFilter).toList();
            }
        } else if (currentCategoryFilter != null) {
            list = controller.getProductsByCategory(currentCategoryFilter);
        } else {
            list = controller.getAllProducts();
        }
        renderProductCards(list);
    }

    private void refreshProductGrid() {
        filterProducts();
    }

    private void renderProductCards(List<Product> products) {
        productsGridPanel.removeAll();
        for (Product p : products) {
            productsGridPanel.add(createProductCard(p));
        }
        productsGridPanel.revalidate();
        productsGridPanel.repaint();
    }

    private JPanel createProductCard(Product p) {
        JPanel card = new JPanel(new BorderLayout(6, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(30, 34, 43));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(50, 56, 70));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        card.setBorder(new EmptyBorder(12, 12, 12, 12));
        card.setOpaque(false);

        // Üst Kısım: İkon ve Kategori
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel icon = new JLabel(p.getCategory().getIcon());
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel code = new JLabel("#" + p.getCode());
        code.setFont(new Font("Segoe UI", Font.BOLD, 11));
        code.setForeground(new Color(120, 130, 150));

        top.add(icon, BorderLayout.WEST);
        top.add(code, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        // Orta: Ürün Adı, Fiyat ve Stok
        JPanel mid = new JPanel(new GridLayout(3, 1, 0, 2));
        mid.setOpaque(false);

        JLabel name = new JLabel(p.getName());
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));
        name.setForeground(Color.WHITE);

        JLabel price = new JLabel(String.format("%.2f ₺ / %s", p.getUnitPrice(), p.getUnitType().getSymbol()));
        price.setFont(new Font("Segoe UI", Font.BOLD, 14));
        price.setForeground(new Color(0, 215, 255));

        boolean inStock = p.getStock() > 0;
        JLabel stock = new JLabel(inStock ? "Stok: " + p.getStock() + " " + p.getUnitType().getSymbol() : "TÜKENDİ");
        stock.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        stock.setForeground(inStock ? new Color(130, 140, 160) : Color.RED);

        mid.add(name);
        mid.add(price);
        mid.add(stock);
        card.add(mid, BorderLayout.CENTER);

        // Alt: Ekle Butonu
        JButton btnAdd = createStyledButton(inStock ? "+ Sepete Ekle" : "Stok Yok", inStock ? new Color(0, 140, 220) : new Color(60, 65, 75), Color.WHITE);
        btnAdd.setEnabled(inStock);
        btnAdd.addActionListener(e -> controller.addToCart(p.getCode(), 1));
        card.add(btnAdd, BorderLayout.SOUTH);

        return card;
    }

    private void updateCartSummary() {
        Cart cart = controller.getCart();
        cartTableModel.setRowCount(0);
        for (CartItem item : cart.getItems()) {
            cartTableModel.addRow(new Object[]{
                    item.getProduct().getCode(),
                    item.getProduct().getName(),
                    item.getQuantity(),
                    String.format("%.2f ₺", item.getProduct().getUnitPrice()),
                    String.format("%.2f ₺", item.getSubtotal())
            });
        }

        lblCartBadge.setText(cart.getItemCount() + " Ürün");
        lblSubtotal.setText(String.format("%-22s %12.2f ₺", "Ara Toplam:", cart.getSubtotal()));
        lblDiscount.setText(String.format("%-22s -%11.2f ₺", "İndirim Tutarı:", cart.getDiscountAmount()));
        lblTax.setText(String.format("%-22s %12.2f ₺", "KDV Tutarı (%10):", cart.getTaxAmount()));
        lblTotal.setText(String.format("%-18s %12.2f ₺", "GENEL TOPLAM:", cart.getTotalAmount()));
    }

    private void openCheckoutDialog() {
        Cart cart = controller.getCart();
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sepetiniz boş! Lütfen önce ürün ekleyiniz.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "💳 Kasa & Ödeme İşlemi", true);
        dialog.setSize(440, 360);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(new Color(28, 32, 40));
        dialog.setLayout(new GridLayout(5, 1, 10, 10));
        ((JPanel) dialog.getContentPane()).setBorder(new EmptyBorder(15, 20, 15, 20));

        double total = cart.getTotalAmount();
        JLabel lblTotalInfo = new JLabel(String.format("Ödenecek Toplam Tutar: %.2f ₺", total), SwingConstants.CENTER);
        lblTotalInfo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalInfo.setForeground(new Color(0, 230, 118));

        JPanel payMethodPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        payMethodPanel.setOpaque(false);
        JComboBox<PaymentMethod> comboMethod = new JComboBox<>(PaymentMethod.values());
        comboMethod.setFont(new Font("Segoe UI", Font.BOLD, 13));
        payMethodPanel.add(new JLabel("Ödeme Yöntemi: "));
        payMethodPanel.add(comboMethod);

        JPanel cashPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        cashPanel.setOpaque(false);
        JLabel lblPaid = new JLabel("Verilen Nakit (₺): ");
        lblPaid.setForeground(Color.WHITE);
        JTextField txtPaid = new JTextField(String.format("%.2f", total), 8);
        cashPanel.add(lblPaid);
        cashPanel.add(txtPaid);

        comboMethod.addActionListener(e -> {
            boolean isCash = comboMethod.getSelectedItem() == PaymentMethod.NAKIT;
            txtPaid.setEnabled(isCash);
            if (!isCash) txtPaid.setText(String.format("%.2f", total));
        });

        JButton btnPayConfirm = createStyledButton("Ödemeyi Tamamla ve Fiş Kes", new Color(0, 168, 85), Color.WHITE);
        btnPayConfirm.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPayConfirm.addActionListener(e -> {
            try {
                double paid = Double.parseDouble(txtPaid.getText().replace(",", ".").trim());
                PaymentMethod pm = (PaymentMethod) comboMethod.getSelectedItem();
                Receipt receipt = controller.checkout(pm, paid);
                dialog.dispose();
                openReceiptDialog(receipt);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Lütfen geçerli bir ödeme tutarı giriniz.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Ödeme Hatası", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(lblTotalInfo);
        dialog.add(payMethodPanel);
        dialog.add(cashPanel);
        dialog.add(btnPayConfirm);
        dialog.setVisible(true);
    }

    private void openReceiptDialog(Receipt receipt) {
        JDialog rDialog = new JDialog(this, "🧾 Satış Fişi / Fatura", true);
        rDialog.setSize(420, 560);
        rDialog.setLocationRelativeTo(this);
        rDialog.getContentPane().setBackground(new Color(245, 245, 245));
        rDialog.setLayout(new BorderLayout(10, 10));

        JTextArea txt = new JTextArea(receipt.formatReceiptText());
        txt.setFont(new Font("Consolas", Font.PLAIN, 12));
        txt.setEditable(false);
        txt.setBackground(new Color(255, 255, 250));
        txt.setForeground(Color.BLACK);
        txt.setBorder(new EmptyBorder(15, 15, 15, 15));

        JButton btnClose = new JButton("Kapat & Yeni Alışveriş");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClose.addActionListener(e -> rDialog.dispose());

        rDialog.add(new JScrollPane(txt), BorderLayout.CENTER);
        rDialog.add(btnClose, BorderLayout.SOUTH);
        rDialog.setVisible(true);
    }

    private void openStockManagerDialog() {
        JDialog dialog = new JDialog(this, "📦 Ürün & Stok Yönetimi", true);
        dialog.setSize(620, 480);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(new Color(28, 32, 40));
        dialog.setLayout(new BorderLayout(10, 10));

        String[] cols = {"Kod", "Ürün Adı", "Kategori", "Fiyat (₺)", "Stok"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Product p : controller.getAllProducts()) {
            model.addRow(new Object[]{p.getCode(), p.getName(), p.getCategory().getDisplayName(), p.getUnitPrice(), p.getStock()});
        }
        JTable table = new JTable(model);
        table.setRowHeight(26);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        actions.setOpaque(false);

        JButton btnAdd = createStyledButton("➕ Yeni Ürün Ekle", new Color(0, 140, 220), Color.WHITE);
        btnAdd.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(dialog, "Ürün Adı:");
            if (name != null && !name.trim().isEmpty()) {
                int code = controller.getAllProducts().size() + 1;
                Product p = new Product(code, name, 25.0, ProductCategory.TEMEL_GIDA, UnitType.ADET, 50);
                controller.addProductToCatalog(p);
                dialog.dispose();
                refreshProductGrid();
            }
        });

        JButton btnUpdateStock = createStyledButton("📈 Stok Güncelle (+20)", new Color(40, 130, 75), Color.WHITE);
        btnUpdateStock.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int code = (int) model.getValueAt(row, 0);
                int cur = (int) model.getValueAt(row, 4);
                controller.updateStock(code, cur + 20);
                model.setValueAt(cur + 20, row, 4);
                refreshProductGrid();
            }
        });

        actions.add(btnAdd);
        actions.add(btnUpdateStock);

        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void setupClockTimer() {
        Timer timer = new Timer(1000, e -> liveClockLabel.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))));
        timer.start();
        liveClockLabel.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    @Override
    public void onCartUpdated(Cart cart) {
        SwingUtilities.invokeLater(this::updateCartSummary);
    }

    @Override
    public void onProductStockChanged() {
        SwingUtilities.invokeLater(this::refreshProductGrid);
    }

    @Override
    public void onError(String errorMessage) {
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, errorMessage, "Market Uyarısı", JOptionPane.WARNING_MESSAGE));
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.brighter(), 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
