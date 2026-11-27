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
import javax.swing.table.JTableHeader;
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
    // Uyumlu, sakin bir palet: nötr gri-mavi tonlar + tek ana renk (zümrüt yeşili)
    private static final Color APP_BACKGROUND = new Color(241, 245, 249);   // slate-100
    private static final Color SURFACE = Color.WHITE;
    private static final Color SURFACE_ALT = new Color(248, 250, 252);      // slate-50
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);        // slate-900
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);   // slate-500
    private static final Color TEXT_MUTED = new Color(148, 163, 184);       // slate-400
    private static final Color BORDER = new Color(226, 232, 240);           // slate-200
    private static final Color ACCENT = new Color(5, 150, 105);             // emerald-600
    private static final Color ACCENT_DARK = new Color(4, 120, 87);         // emerald-700
    private static final Color ACCENT_SOFT = new Color(209, 250, 229);      // emerald-100
    private static final Color WARNING_SOFT = new Color(254, 243, 199);     // amber-100
    private static final Color WARNING_TEXT = new Color(146, 64, 14);       // amber-800
    private static final Color WARNING_BORDER = new Color(252, 211, 77);    // amber-300
    private static final Color DANGER = new Color(220, 38, 38);             // red-600
    private static final Color DANGER_SOFT = new Color(254, 226, 226);      // red-100
    private static final Color DANGER_TEXT = new Color(185, 28, 28);        // red-700
    private static final Color DANGER_BORDER = new Color(252, 165, 165);    // red-300
    private static final Color DISABLED_BG = new Color(241, 245, 249);

    private final MarketController controller;

    // Sol: Ürün Listesi Bileşenleri
    private JPanel productsGridPanel;
    private JTextField searchField;
    private ProductCategory currentCategoryFilter = null;
    private final java.util.Map<RoundedButton, ProductCategory> categoryPillButtons = new java.util.LinkedHashMap<>();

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
        getContentPane().setBackground(APP_BACKGROUND);
        setLayout(new BorderLayout(15, 15));
    }

    private void initComponents() {
        add(createHeaderPanel(), BorderLayout.NORTH);

        // Ana İçerik: Sol (Ürünler) ve Sağ (Sepet/Kasa)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createProductCatalogPanel(), createCartPanel());
        splitPane.setResizeWeight(0.62);
        splitPane.setDividerSize(6);
        if (splitPane.getUI() instanceof javax.swing.plaf.basic.BasicSplitPaneUI ui) {
            ui.getDivider().setBorder(null);
            ui.getDivider().setBackground(APP_BACKGROUND);
        }
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        splitPane.setBackground(APP_BACKGROUND);
        add(splitPane, BorderLayout.CENTER);

        add(createFooterPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(12, 20, 12, 20)
        ));

        JLabel title = new JLabel("🏪 X-MARKET SUPERSTORE POS TERMINAL");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(TEXT_PRIMARY);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        right.setOpaque(false);

        liveClockLabel = new JLabel();
        liveClockLabel.setFont(new Font("Consolas", Font.BOLD, 15));
        liveClockLabel.setForeground(ACCENT_DARK);

        JButton btnManage = createSecondaryButton("📦 Ürün / Stok Yönetimi");
        btnManage.addActionListener(e -> openStockManagerDialog());

        JButton btnReset = createSecondaryButton("🔄 Kataloğu Sıfırla");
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
        searchBox.setBackground(SURFACE);
        searchBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));

        JLabel lblSearch = new JLabel("🔍");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSearch.setForeground(TEXT_SECONDARY);

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBackground(SURFACE);
        searchField.setForeground(TEXT_PRIMARY);
        searchField.setCaretColor(ACCENT);
        searchField.setSelectionColor(ACCENT_SOFT);
        searchField.setSelectedTextColor(TEXT_PRIMARY);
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
        updatePillStyles();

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
        cartPanel.setBackground(SURFACE);
        cartPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, BORDER),
                new EmptyBorder(15, 15, 15, 15)
        ));

        // Başlık
        JPanel cartHeader = new JPanel(new BorderLayout());
        cartHeader.setOpaque(false);

        JLabel cartTitle = new JLabel("🛒 ALIŞVERİŞ SEPETİ");
        cartTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        cartTitle.setForeground(TEXT_PRIMARY);

        lblCartBadge = new JLabel("0 Ürün", SwingConstants.CENTER);
        lblCartBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCartBadge.setForeground(ACCENT_DARK);
        lblCartBadge.setOpaque(true);
        lblCartBadge.setBackground(ACCENT_SOFT);
        lblCartBadge.setBorder(new EmptyBorder(4, 10, 4, 10));

        cartHeader.add(cartTitle, BorderLayout.WEST);
        cartHeader.add(lblCartBadge, BorderLayout.EAST);
        cartPanel.add(cartHeader, BorderLayout.NORTH);

        // Sepet Tablosu
        String[] columns = {"Kod", "Ürün", "Adet", "Fiyat", "Tutar"};
        cartTableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        cartTable = new JTable(cartTableModel);
        cartTable.setBackground(SURFACE);
        cartTable.setForeground(TEXT_PRIMARY);
        cartTable.setRowHeight(32);
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        styleTable(cartTable);

        DefaultTableCellRenderer center = createCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        cartTable.getColumnModel().getColumn(0).setCellRenderer(center);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(50);
        cartTable.getColumnModel().getColumn(2).setCellRenderer(center);

        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.getViewport().setBackground(SURFACE);
        cartScroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        cartScroll.getViewport().setBackground(SURFACE);
        cartPanel.add(cartScroll, BorderLayout.CENTER);

        // Sepet Kontrol & Özet Paneli
        JPanel summaryPanel = new JPanel();
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setOpaque(true);
        summaryPanel.setBackground(SURFACE_ALT);
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(10, 10, 10, 10)
        ));

        // Adet Azalt / Çıkar Butonları
        JPanel itemActions = new JPanel(new GridLayout(1, 2, 8, 0));
        itemActions.setOpaque(false);
        itemActions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        itemActions.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnDec = createSecondaryButton("➖ 1 Adet Azalt");
        btnDec.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row >= 0) {
                int code = (int) cartTableModel.getValueAt(row, 0);
                controller.decreaseQuantityInCart(code, 1);
            }
        });

        JButton btnRem = createStyledButton("🗑️ Ürünü Çıkar", DANGER_SOFT, DANGER_TEXT, DANGER_BORDER);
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

        // Hesap Satırları (solda başlık, sağda tutar)
        lblSubtotal = createValueLabel(false);
        lblDiscount = createValueLabel(false);
        lblTax = createValueLabel(false);
        lblTotal = createValueLabel(true);

        summaryPanel.add(createSummaryRow("Ara Toplam", lblSubtotal, false));
        summaryPanel.add(Box.createVerticalStrut(4));
        summaryPanel.add(createSummaryRow("İndirim Tutarı", lblDiscount, false));
        summaryPanel.add(Box.createVerticalStrut(4));
        summaryPanel.add(createSummaryRow("KDV Tutarı (%10)", lblTax, false));
        summaryPanel.add(Box.createVerticalStrut(8));
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        sep.setBackground(SURFACE_ALT);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryPanel.add(sep);
        summaryPanel.add(Box.createVerticalStrut(8));
        summaryPanel.add(createSummaryRow("GENEL TOPLAM", lblTotal, true));
        summaryPanel.add(Box.createVerticalStrut(14));

        // İndirim ve Ödeme Butonları
        JPanel checkoutActions = new JPanel(new GridLayout(2, 1, 0, 8));
        checkoutActions.setOpaque(false);
        checkoutActions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        checkoutActions.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnDiscount = createStyledButton("🏷️ %10 İndirim Kuponu Uygula", WARNING_SOFT, WARNING_TEXT, WARNING_BORDER);
        btnDiscount.addActionListener(e -> {
            controller.applyDiscount(0.10);
            JOptionPane.showMessageDialog(this, "%10 Kupon İndirimi Sepete Uygulandı!", "İndirim", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton btnCheckout = createStyledButton("💳 ÖDEME YAP & FİŞ AL", ACCENT, Color.WHITE, null);
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnCheckout.addActionListener(e -> openCheckoutDialog());

        checkoutActions.add(btnDiscount);
        checkoutActions.add(btnCheckout);
        summaryPanel.add(checkoutActions);

        cartPanel.add(summaryPanel, BorderLayout.SOUTH);
        return cartPanel;
    }

    private JLabel createValueLabel(boolean emphasized) {
        JLabel lbl = new JLabel("0,00 ₺", SwingConstants.RIGHT);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, emphasized ? 20 : 13));
        lbl.setForeground(emphasized ? ACCENT_DARK : TEXT_PRIMARY);
        return lbl;
    }

    private JPanel createSummaryRow(String title, JLabel valueLabel, boolean emphasized) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", emphasized ? Font.BOLD : Font.PLAIN, emphasized ? 16 : 13));
        titleLabel.setForeground(emphasized ? TEXT_PRIMARY : TEXT_SECONDARY);
        titleLabel.setBorder(new EmptyBorder(0, 0, 0, 6));
        row.add(titleLabel, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height + 4));
        return row;
    }

    private JButton createPillButton(String text, ProductCategory category) {
        RoundedButton btn = new RoundedButton(text, SURFACE, TEXT_SECONDARY, BORDER, 999);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btn.addActionListener(e -> {
            currentCategoryFilter = category;
            updatePillStyles();
            filterProducts();
        });
        categoryPillButtons.put(btn, category);
        return btn;
    }

    private void updatePillStyles() {
        for (java.util.Map.Entry<RoundedButton, ProductCategory> entry : categoryPillButtons.entrySet()) {
            if (entry.getValue() == currentCategoryFilter) {
                entry.getKey().setColors(ACCENT, Color.WHITE, ACCENT);
            } else {
                entry.getKey().setColors(SURFACE, TEXT_SECONDARY, BORDER);
            }
        }
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(APP_BACKGROUND);
        footer.setBorder(new EmptyBorder(8, 20, 8, 20));

        JLabel info = new JLabel("X-Market POS Terminali • Ürünlere tıklayarak sepete ekleyebilir, sağdaki panelden ödeme yapabilirsiniz.");
        info.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        info.setForeground(TEXT_SECONDARY);

        JLabel tech = new JLabel("Java 25 • Enterprise Architecture • POS Checkout & Receipt System");
        tech.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tech.setForeground(TEXT_MUTED);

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
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(BORDER);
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
        code.setForeground(TEXT_SECONDARY);

        top.add(icon, BorderLayout.WEST);
        top.add(code, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        // Orta: Ürün Adı, Fiyat ve Stok
        JPanel mid = new JPanel(new GridLayout(3, 1, 0, 2));
        mid.setOpaque(false);

        JLabel name = new JLabel(p.getName());
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));
        name.setForeground(TEXT_PRIMARY);

        JLabel price = new JLabel(String.format("%.2f ₺ / %s", p.getUnitPrice(), p.getUnitType().getSymbol()));
        price.setFont(new Font("Segoe UI", Font.BOLD, 14));
        price.setForeground(ACCENT_DARK);

        boolean inStock = p.getStock() > 0;
        JLabel stock = new JLabel(inStock ? "Stok: " + p.getStock() + " " + p.getUnitType().getSymbol() : "TÜKENDİ");
        stock.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        stock.setForeground(inStock ? TEXT_SECONDARY : DANGER);

        mid.add(name);
        mid.add(price);
        mid.add(stock);
        card.add(mid, BorderLayout.CENTER);

        // Alt: Ekle Butonu
        JButton btnAdd = inStock
                ? createStyledButton("+ Sepete Ekle", ACCENT, Color.WHITE, null)
                : createStyledButton("Stok Yok", DISABLED_BG, TEXT_MUTED, BORDER);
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
        lblSubtotal.setText(String.format("%.2f ₺", cart.getSubtotal()));
        lblDiscount.setText(String.format("-%.2f ₺", cart.getDiscountAmount()));
        lblDiscount.setForeground(cart.getDiscountAmount() > 0 ? DANGER_TEXT : TEXT_PRIMARY);
        lblTax.setText(String.format("%.2f ₺", cart.getTaxAmount()));
        lblTotal.setText(String.format("%.2f ₺", cart.getTotalAmount()));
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
        dialog.getContentPane().setBackground(APP_BACKGROUND);
        dialog.setLayout(new GridLayout(5, 1, 10, 10));
        ((JPanel) dialog.getContentPane()).setBorder(new EmptyBorder(15, 20, 15, 20));

        double total = cart.getTotalAmount();
        JLabel lblTotalInfo = new JLabel(String.format("Ödenecek Toplam Tutar: %.2f ₺", total), SwingConstants.CENTER);
        lblTotalInfo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalInfo.setForeground(TEXT_PRIMARY);

        JPanel payMethodPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        payMethodPanel.setOpaque(false);
        JComboBox<PaymentMethod> comboMethod = new JComboBox<>(PaymentMethod.values());
        comboMethod.setFont(new Font("Segoe UI", Font.BOLD, 13));
        comboMethod.setBackground(SURFACE);
        comboMethod.setForeground(TEXT_PRIMARY);
        JLabel lblMethod = new JLabel("Ödeme Yöntemi: ");
        lblMethod.setForeground(TEXT_PRIMARY);
        payMethodPanel.add(lblMethod);
        payMethodPanel.add(comboMethod);

        JPanel cashPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        cashPanel.setOpaque(false);
        JLabel lblPaid = new JLabel("Verilen Nakit (₺): ");
        lblPaid.setForeground(TEXT_PRIMARY);
        JTextField txtPaid = new JTextField(String.format("%.2f", total), 8);
        txtPaid.setBackground(SURFACE);
        txtPaid.setForeground(TEXT_PRIMARY);
        txtPaid.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPaid.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
        cashPanel.add(lblPaid);
        cashPanel.add(txtPaid);

        comboMethod.addActionListener(e -> {
            boolean isCash = comboMethod.getSelectedItem() == PaymentMethod.NAKIT;
            txtPaid.setEnabled(isCash);
            if (!isCash) txtPaid.setText(String.format("%.2f", total));
        });

        JButton btnPayConfirm = createStyledButton("Ödemeyi Tamamla ve Fiş Kes", ACCENT, Color.WHITE, null);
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
        rDialog.getContentPane().setBackground(APP_BACKGROUND);
        rDialog.setLayout(new BorderLayout(10, 10));

        JTextArea txt = new JTextArea(receipt.formatReceiptText());
        txt.setFont(new Font("Consolas", Font.PLAIN, 12));
        txt.setEditable(false);
        txt.setBackground(SURFACE);
        txt.setForeground(TEXT_PRIMARY);
        txt.setBorder(new EmptyBorder(15, 15, 15, 15));

        JButton btnClose = createStyledButton("Kapat & Yeni Alışveriş", ACCENT, Color.WHITE, null);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClose.addActionListener(e -> rDialog.dispose());

        JScrollPane receiptScroll = new JScrollPane(txt);
        receiptScroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        JPanel closeWrap = new JPanel(new BorderLayout());
        closeWrap.setOpaque(false);
        closeWrap.setBorder(new EmptyBorder(0, 0, 12, 0));
        closeWrap.add(btnClose, BorderLayout.CENTER);
        ((JPanel) rDialog.getContentPane()).setBorder(new EmptyBorder(12, 12, 0, 12));
        rDialog.add(receiptScroll, BorderLayout.CENTER);
        rDialog.add(closeWrap, BorderLayout.SOUTH);
        rDialog.setVisible(true);
    }

    private void openStockManagerDialog() {
        JDialog dialog = new JDialog(this, "📦 Ürün & Stok Yönetimi", true);
        dialog.setSize(620, 480);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(APP_BACKGROUND);
        dialog.setLayout(new BorderLayout(10, 10));

        String[] cols = {"Kod", "Ürün Adı", "Kategori", "Fiyat (₺)", "Stok"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Product p : controller.getAllProducts()) {
            model.addRow(new Object[]{p.getCode(), p.getName(), p.getCategory().getDisplayName(), p.getUnitPrice(), p.getStock()});
        }
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        styleTable(table);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        actions.setOpaque(false);

        JButton btnAdd = createSecondaryButton("➕ Yeni Ürün Ekle");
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

        JButton btnUpdateStock = createStyledButton("📈 Stok Güncelle (+20)", ACCENT, Color.WHITE, null);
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

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.getViewport().setBackground(SURFACE);
        tableScroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        ((JPanel) dialog.getContentPane()).setBorder(new EmptyBorder(12, 12, 0, 12));
        dialog.add(tableScroll, BorderLayout.CENTER);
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

    private JButton createStyledButton(String text, Color bg, Color fg, Color border) {
        RoundedButton btn = new RoundedButton(text, bg, fg, border, 10);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        return createStyledButton(text, SURFACE, TEXT_PRIMARY, BORDER);
    }

    private void styleTable(JTable table) {
        table.setBackground(SURFACE);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(ACCENT_SOFT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        DefaultTableCellRenderer cellRenderer = createCellRenderer();
        table.setDefaultRenderer(Object.class, cellRenderer);
        table.setDefaultRenderer(Number.class, cellRenderer);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer((tbl, value, isSelected, hasFocus, row, column) -> {
            JLabel l = new JLabel(value == null ? "" : value.toString());
            l.setOpaque(true);
            l.setBackground(SURFACE_ALT);
            l.setForeground(TEXT_SECONDARY);
            l.setFont(new Font("Segoe UI", Font.BOLD, 12));
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                    new EmptyBorder(8, 10, 8, 10)
            ));
            return l;
        });
    }

    private DefaultTableCellRenderer createCellRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setForeground(TEXT_PRIMARY);
                if (isSelected) {
                    setBackground(ACCENT_SOFT);
                } else {
                    setBackground(row % 2 == 0 ? SURFACE : SURFACE_ALT);
                }
                return this;
            }
        };
    }

    /**
     * Look & Feel'den bağımsız, kendi rengini çizen yuvarlatılmış buton.
     * (Windows sistem teması JButton arka plan rengini yok saydığı için gerekli.)
     */
    private static class RoundedButton extends JButton {
        private Color base;
        private Color fg;
        private Color borderColor;
        private final int arc;

        RoundedButton(String text, Color base, Color fg, Color borderColor, int arc) {
            super(text);
            this.arc = arc;
            setColors(base, fg, borderColor);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        void setColors(Color base, Color fg, Color borderColor) {
            this.base = base;
            this.fg = fg;
            this.borderColor = borderColor;
            setForeground(fg);
            repaint();
        }

        private static Color shade(Color c, double factor) {
            return new Color(
                    (int) Math.max(0, Math.min(255, c.getRed() * factor)),
                    (int) Math.max(0, Math.min(255, c.getGreen() * factor)),
                    (int) Math.max(0, Math.min(255, c.getBlue() * factor)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            ButtonModel m = getModel();
            Color fill = base;
            if (isEnabled()) {
                if (m.isPressed()) fill = shade(base, 0.88);
                else if (m.isRollover()) fill = shade(base, 0.95);
            }
            int w = getWidth();
            int h = getHeight();
            int a = Math.min(arc, h);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w, h, a, a);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, w - 1, h - 1, a, a);
            }

            g2.setFont(getFont());
            g2.setColor(fg);
            FontMetrics fm = g2.getFontMetrics();
            String text = getText();
            int tx = (w - fm.stringWidth(text)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, tx, ty);
            g2.dispose();
        }
    }
}
