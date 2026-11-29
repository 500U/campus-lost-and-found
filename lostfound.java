import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class lostfound {
    // Soft campus palette with teal accents
    private static final Color BG_PAGE = new Color(244, 248, 250);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BG_SUBTLE = new Color(236, 244, 246);
    private static final Color BG_SUBTLE_HOVER = new Color(222, 237, 239);
    private static final Color PRIMARY = new Color(20, 78, 82);
    private static final Color PRIMARY_HOVER = new Color(15, 63, 67);
    private static final Color ACCENT = new Color(13, 148, 136);
    private static final Color ACCENT_PALE = new Color(221, 243, 239);
    private static final Color TEXT_DARK = new Color(24, 43, 52);
    private static final Color TEXT_MUTED = new Color(91, 112, 121);
    private static final Color BORDER_LIGHT = new Color(218, 230, 233);
    private static final Color BORDER_INPUT = new Color(191, 210, 214);
    private static final Color ROW_ALT = new Color(247, 250, 250);
    private static final Color ROW_SELECTED = new Color(218, 241, 238);
    private static final Color DISABLED_BG = new Color(226, 232, 240);

    private final JFrame frame = new JFrame("Campus Lost & Found Portal");
    private final JPanel screen = new JPanel(new BorderLayout());
    private final PortalRepository repository = new FilePortalRepository();
    private final PortalData data;
    private User currentUser;

    public lostfound() {
        data = loadData();

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        frame.setSize(Math.min(1100, screenSize.width - 80), Math.min(720, screenSize.height - 80));
        frame.setMinimumSize(new Dimension(Math.min(900, screenSize.width - 80),
                Math.min(600, screenSize.height - 80)));
        frame.getContentPane().setBackground(BG_PAGE);
        frame.setLocationRelativeTo(null);
        showLogin();
        frame.setVisible(true);
    }

    private PortalData loadData() {
        try {
            PortalData loaded = repository.load();
            if (loaded != null) return loaded;
            PortalData demoData = createDemoData();
            repository.save(demoData);
            return demoData;
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(null, "Could not load portal-data.ser:\n" + ex.getMessage(),
                    "Data error", JOptionPane.ERROR_MESSAGE);
            throw new IllegalStateException("Portal data could not be loaded.", ex);
        }
    }

    private PortalData createDemoData() {
        PortalData demo = new PortalData();
        demo.addUser(new AdminUser("admin", "admin", "admin123"));
        demo.addUser(new StudentUser("S1001", "Alex", "student123"));
        demo.addUser(new StudentUser("S1002", "Maya Chen", "demo123"));
        demo.addUser(new StudentUser("S1003", "Noah Patel", "demo123"));
        demo.addUser(new StudentUser("S1004", "Sara Khan", "demo123"));
        demo.addUser(new StudentUser("S1005", "Omar Ali", "demo123"));
        demo.addUser(new StudentUser("S1006", "Lina Ahmed", "demo123"));
        demo.addUser(new StudentUser("S1007", "Ethan Reed", "demo123"));
        demo.addUser(new StudentUser("S1008", "Zoe Park", "demo123"));

        demo.addItem(ItemType.LOST, "Blue water bottle", "Metal bottle with a campus sticker",
                "Library, 2nd floor", LocalDate.now().toString(), "S1001");
        demo.addItem(ItemType.FOUND, "Blue bottle", "Blue metal bottle found near the study desks",
                "Library, 2nd floor", LocalDate.now().toString(), "admin");
        demo.addItem(ItemType.LOST, "Wireless earbuds", "White earbuds in a small charging case",
                "Cafeteria", LocalDate.now().toString(), "S1002");
        demo.addItem(ItemType.FOUND, "Red umbrella", "Compact red umbrella with a wooden handle",
                "Library", LocalDate.now().toString(), "S1003");
        demo.addItem(ItemType.LOST, "Black backpack", "Black backpack with a silver keychain",
                "Computer lab", LocalDate.now().toString(), "S1004");
        demo.addItem(ItemType.FOUND, "Black backpack", "Black backpack with a silver keychain on the zipper",
                "Computer lab", LocalDate.now().toString(), "S1005");
        demo.addItem(ItemType.LOST, "Scientific calculator",
                "Casio scientific calculator with initials on the back", "Room 204",
                LocalDate.now().toString(), "S1006");
        demo.addItem(ItemType.FOUND, "Scientific calculator",
                "Casio calculator with initials written on the back", "Room 204",
                LocalDate.now().toString(), "S1007");
        demo.addItem(ItemType.FOUND, "Set of keys", "Three keys on a green key ring",
                "Sports hall", LocalDate.now().toString(), "S1008");

        linkItems(demo, 1, 2, ItemStatus.MATCHED);
        linkItems(demo, 5, 6, ItemStatus.MATCHED);
        linkItems(demo, 7, 8, ItemStatus.CLAIMED);
        Claim approvedDemoClaim = demo.addClaim(8, "S1006",
                "My initials are written on the back, and I can describe the calculator case.");
        approvedDemoClaim.setStatus(ClaimStatus.APPROVED);
        return demo;
    }

    private boolean saveData() {
        try {
            repository.save(data);
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Could not save portal data:\n" + ex.getMessage(),
                    "Data error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // ---------------------------------------------------------------- layout helpers

    private void display(String title, JComponent content) {
        display(title, null, content, null);
    }

    private void display(String title, String subtitle, JComponent content, JButton topRightButton) {
        frame.getRootPane().setDefaultButton(null);
        screen.removeAll();
        screen.setBackground(BG_PAGE);
        screen.setBorder(BorderFactory.createEmptyBorder(26, 34, 28, 34));

        JPanel header = plain(new BorderLayout(12, 0));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                BorderFactory.createEmptyBorder(0, 0, 17, 0)));

        JPanel titleBox = plain(null);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("CAMPUS  /  LOST & FOUND");
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 10.5f));
        brand.setForeground(ACCENT);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 1, 5, 0));
        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        heading.setForeground(TEXT_DARK);
        titleBox.add(brand);
        titleBox.add(heading);

        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel sub = new JLabel(subtitle);
            sub.setFont(sub.getFont().deriveFont(Font.PLAIN, 13f));
            sub.setForeground(TEXT_MUTED);
            sub.setBorder(BorderFactory.createEmptyBorder(5, 1, 0, 0));
            titleBox.add(sub);
        }

        JPanel titleAccent = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, new Color(40, 190, 166),
                        0, getHeight(), new Color(20, 78, 82)));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), getWidth(), getWidth());
                g.dispose();
            }
        };
        titleAccent.setOpaque(false);
        titleAccent.setPreferredSize(new Dimension(6, 62));
        JPanel headingGroup = plain(new BorderLayout(13, 0));
        headingGroup.add(titleAccent, BorderLayout.WEST);
        headingGroup.add(titleBox, BorderLayout.CENTER);
        header.add(headingGroup, BorderLayout.CENTER);
        JPanel rightWrap = plain(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        if (topRightButton != null) rightWrap.add(topRightButton);
        JLabel campusLogo = loadCampusLogo(205, 62);
        if (campusLogo != null) {
            JPanel logoFrame = new JPanel(new BorderLayout());
            logoFrame.setBackground(Color.WHITE);
            logoFrame.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_LIGHT),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)));
            logoFrame.add(campusLogo, BorderLayout.CENTER);
            rightWrap.add(logoFrame);
        }
        header.add(rightWrap, BorderLayout.EAST);

        JPanel body = plain(new BorderLayout());
        body.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        body.add(content, BorderLayout.CENTER);

        screen.add(header, BorderLayout.NORTH);
        screen.add(body, BorderLayout.CENTER);
        frame.setContentPane(screen);
        frame.revalidate();
        frame.repaint();
    }

    private JPanel plain(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    private JPanel card(JComponent inner) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_LIGHT),
                        BorderFactory.createMatteBorder(2, 0, 0, 0, ACCENT)),
                BorderFactory.createEmptyBorder(24, 26, 24, 26)));
        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private JPanel centered(JComponent component) {
        JPanel wrapper = plain(new GridBagLayout());
        wrapper.add(component);
        return wrapper;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 13f));
        label.setForeground(TEXT_DARK);
        return label;
    }

    private void styleField(JTextField field) {
        field.setPreferredSize(new Dimension(320, 36));
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_DARK);
        field.setCaretColor(TEXT_DARK);
        field.setFont(field.getFont().deriveFont(Font.PLAIN, 13.5f));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_INPUT),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setPreferredSize(new Dimension(320, 36));
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_DARK);
        combo.setFont(combo.getFont().deriveFont(Font.PLAIN, 13.5f));
        combo.setBorder(BorderFactory.createLineBorder(BORDER_INPUT));
    }

    // primary = true: dark navy filled button | primary = false: clean light neutral button
    private JButton styledButton(String text, boolean primary) {
        final Color baseBg = primary ? PRIMARY : BG_SUBTLE;
        final Color hoverBg = primary ? PRIMARY_HOVER : BG_SUBTLE_HOVER;
        final Color fg = primary ? Color.WHITE : TEXT_DARK;
        final Border normalBorder = primary
                ? BorderFactory.createEmptyBorder(9, 18, 9, 18)
                : BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_INPUT),
                BorderFactory.createEmptyBorder(8, 17, 8, 17));

        JButton button = new JButton(text);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 13.5f));
        button.setForeground(fg);
        button.setBackground(baseBg);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(normalBorder);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) button.setBackground(hoverBg);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button.isEnabled()) button.setBackground(baseBg);
            }
        });
        button.addPropertyChangeListener("enabled", e -> {
            if (button.isEnabled()) {
                button.setBackground(baseBg);
                button.setForeground(fg);
            } else {
                button.setBackground(DISABLED_BG);
                button.setForeground(TEXT_MUTED);
            }
        });
        return button;
    }

    private JPanel buttonRow(JButton... buttons) {
        JPanel row = plain(new FlowLayout(FlowLayout.LEFT, 10, 0));
        for (JButton button : buttons) row.add(button);
        return row;
    }

    private JScrollPane scroll(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT));
        pane.getViewport().setBackground(Color.WHITE);
        return pane;
    }

    // ---------------------------------------------------------------- login and registration

    private void showLogin() {
        JTextField loginId = new JTextField(20);
        JPasswordField password = new JPasswordField(20);
        styleField(loginId);
        styleField(password);

        JButton login = styledButton("Sign In", true);
        JButton register = styledButton("Create Account", false);
        JPanel buttons = plain(new GridLayout(1, 2, 10, 0));
        buttons.add(login);
        buttons.add(register);

        JPanel form = plain(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridx = 0;
        c.gridy = 0;

        // Image Integration - banner.png fits beautifully atop the 'Sign in' components
        JLabel bannerLabel = loadOptionalBanner(330, 190);
        if (bannerLabel != null) {
            c.insets = new Insets(0, 0, 14, 0);
            form.add(bannerLabel, c);
            c.gridy++;
        }

        JLabel cardTitle = new JLabel("Sign in");
        cardTitle.setFont(cardTitle.getFont().deriveFont(Font.BOLD, 20f));
        cardTitle.setForeground(TEXT_DARK);
        c.insets = new Insets(0, 0, 4, 0);
        form.add(cardTitle, c);

        c.gridy++;
        JLabel cardSub = new JLabel("Enter your campus ID and password to continue.");
        cardSub.setFont(cardSub.getFont().deriveFont(Font.PLAIN, 13f));
        cardSub.setForeground(TEXT_MUTED);
        c.insets = new Insets(0, 0, 16, 0);
        form.add(cardSub, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 5, 0);
        form.add(label("ID"), c);

        c.gridy++;
        c.insets = new Insets(0, 0, 12, 0);
        form.add(loginId, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 5, 0);
        form.add(label("Password"), c);

        c.gridy++;
        c.insets = new Insets(0, 0, 18, 0);
        form.add(password, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 14, 0);
        form.add(buttons, c);

        JLabel note = new JLabel("<html>Demo admin: <b>admin</b> / admin123 &nbsp;•&nbsp; "
                + "Student: <b>S1001</b> / student123</html>");
        note.setFont(note.getFont().deriveFont(Font.PLAIN, 12f));
        note.setForeground(TEXT_MUTED);
        c.gridy++;
        c.insets = new Insets(4, 0, 0, 0);
        form.add(note, c);

        login.addActionListener(e -> {
            String id = loginId.getText().trim();
            String pass = new String(password.getPassword());
            User found = data.getUsers().stream()
                    .filter(u -> u.getId().equalsIgnoreCase(id) && u.passwordMatches(pass))
                    .findFirst().orElse(null);
            if (found == null) {
                JOptionPane.showMessageDialog(frame, "Incorrect ID or password.", "Login failed",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            currentUser = found;
            if (found.getRole() == UserRole.ADMIN) showAdminHome();
            else showStudentHome();
        });
        register.addActionListener(e -> showRegistration());

        JPanel loginCard = card(form);
        display("Campus Lost & Found", "Report, search, and claim lost items on campus.",
                centered(loginCard), null);
        frame.getRootPane().setDefaultButton(login);
        loginId.requestFocusInWindow();
    }

    private JLabel loadOptionalBanner(int maxWidth, int maxHeight) {
        return loadCroppedImage(new File("images/banner.jpg"), maxWidth, maxHeight);
    }

    private JLabel loadCampusLogo(int maxWidth, int maxHeight) {
        File file = new File("images/Birla_Institute_of_Technology_and_Science_BITS_Pilani_Dubai_Campus_402f8ba711.png");
        return loadCroppedImage(file, maxWidth, maxHeight);
    }

    private JLabel loadCroppedImage(File file, int maxWidth, int maxHeight) {
        if (!file.isFile()) return null;
        try {
            BufferedImage source = ImageIO.read(file);
            if (source == null) return null;
            Rectangle bounds = visibleImageBounds(source);
            BufferedImage cropped = source.getSubimage(bounds.x, bounds.y, bounds.width, bounds.height);
            double scale = Math.min((double) maxWidth / cropped.getWidth(),
                    (double) maxHeight / cropped.getHeight());
            int width = Math.max(1, (int) Math.round(cropped.getWidth() * scale));
            int height = Math.max(1, (int) Math.round(cropped.getHeight() * scale));
            BufferedImage rendered = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = rendered.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.drawImage(cropped, 0, 0, width, height, null);
            graphics.dispose();

            JLabel image = new JLabel(new ImageIcon(rendered));
            image.setPreferredSize(new Dimension(width, height));
            image.setHorizontalAlignment(SwingConstants.CENTER);
            return image;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Could not load image " + file.getPath() + ":\n"
                            + ex.getMessage(), "Image error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private Rectangle visibleImageBounds(BufferedImage image) {
        int left = image.getWidth();
        int top = image.getHeight();
        int right = -1;
        int bottom = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int pixel = image.getRGB(x, y);
                int alpha = (pixel >>> 24) & 0xff;
                int red = (pixel >>> 16) & 0xff;
                int green = (pixel >>> 8) & 0xff;
                int blue = pixel & 0xff;
                if (alpha > 16 && Math.min(red, Math.min(green, blue)) < 245) {
                    left = Math.min(left, x);
                    top = Math.min(top, y);
                    right = Math.max(right, x);
                    bottom = Math.max(bottom, y);
                }
            }
        }
        if (right < left || bottom < top) return new Rectangle(0, 0, image.getWidth(), image.getHeight());

        int marginX = Math.max(3, (right - left + 1) / 40);
        int marginY = Math.max(3, (bottom - top + 1) / 40);
        left = Math.max(0, left - marginX);
        top = Math.max(0, top - marginY);
        right = Math.min(image.getWidth() - 1, right + marginX);
        bottom = Math.min(image.getHeight() - 1, bottom + marginY);
        return new Rectangle(left, top, right - left + 1, bottom - top + 1);
    }

    private void showRegistration() {
        JTextField name = new JTextField(18);
        JTextField id = new JTextField(18);
        JPasswordField password = new JPasswordField(18);
        JComboBox<UserRole> role = new JComboBox<>(new UserRole[]{
                UserRole.STUDENT, UserRole.FACULTY, UserRole.STAFF
        });
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Full name"));
        form.add(name);
        form.add(new JLabel("Unique student/faculty/staff ID"));
        form.add(id);
        form.add(new JLabel("Choose a password"));
        form.add(password);
        form.add(new JLabel("Account type"));
        form.add(role);
        int result = JOptionPane.showConfirmDialog(frame, form, "Account Registration",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String displayName = name.getText().trim();
        String accountId = id.getText().trim();
        String pass = new String(password.getPassword());
        User account = UserFactory.create((UserRole) role.getSelectedItem(), accountId, displayName, pass);
        try {
            account.validate();
            if (data.getUsers().stream().anyMatch(u -> u.getId().equalsIgnoreCase(accountId))) {
                throw new PortalValidationException("That ID is already registered.");
            }
            data.addUser(account);
            if (saveData()) {
                JOptionPane.showMessageDialog(frame,
                        account.getRole().getLabel() + " account created. You can now log in.");
            }
        } catch (PortalValidationException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Invalid account", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------------------------------------------------------------- home screens

    private void showStudentHome() {
        JPanel actions = plain(new GridLayout(0, 1, 0, 12));
        actions.add(actionTile("Report an Item",
                "Report an item lost or found on campus.", false, this::showReportForm));
        actions.add(actionTile("Claim a Found Item",
                "Browse found items and submit ownership proof.", false, this::showClaimItems));
        actions.add(actionTile("My Reports & Claims",
                "Track your reports and claim requests.", false, this::showMyReports));

        JButton logoutBtn = styledButton("Logout", false);
        logoutBtn.addActionListener(e -> logout());

        JPanel dashboardColumns = plain(new GridLayout(1, 2, 18, 0));
        dashboardColumns.add(dashboardActionSection("QUICK ACTIONS", actions));
        dashboardColumns.add(recentFoundPanel());

        JPanel container = plain(new BorderLayout(0, 20));
        container.setPreferredSize(new Dimension(900, 455));
        container.add(dashboardHero("STUDENT SPACE", "Lost something? Let's get it back.",
                "Report an item, browse discoveries, and keep track of your claims."), BorderLayout.NORTH);
        container.add(dashboardColumns, BorderLayout.CENTER);

        display("Welcome, " + currentUser.getName(),
                currentUser.getRole().getLabel() + "  •  ID " + currentUser.getId(),
                centered(container), logoutBtn);
    }

    private JPanel recentFoundPanel() {
        JPanel content = plain(new BorderLayout(0, 12));
        JLabel heading = new JLabel("Recently Found Items");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 16f));
        heading.setForeground(TEXT_DARK);
        content.add(heading, BorderLayout.NORTH);

        JPanel items = plain(new GridLayout(0, 1, 0, 8));
        List<Item> recentItems = data.getItems().stream()
                .filter(item -> item.getType() == ItemType.FOUND)
                .filter(item -> item.getStatus() == ItemStatus.OPEN || item.getStatus() == ItemStatus.MATCHED)
                .sorted((first, second) -> second.getDate().compareTo(first.getDate()))
                .limit(3)
                .collect(Collectors.toList());
        if (recentItems.isEmpty()) {
            JLabel empty = new JLabel("<html>No recently found items.<br>Check back later.</html>");
            empty.setForeground(TEXT_MUTED);
            items.add(empty);
        } else {
            for (Item item : recentItems) items.add(recentFoundRow(item));
        }
        content.add(items, BorderLayout.CENTER);

        JButton viewAll = styledButton("View All  >", true);
        viewAll.addActionListener(event -> showClaimItems());
        JPanel footer = plain(new BorderLayout());
        footer.add(viewAll, BorderLayout.EAST);
        content.add(footer, BorderLayout.SOUTH);
        return card(content);
    }

    private JPanel recentFoundRow(Item item) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(true);
        row.setBackground(new Color(247, 250, 250));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, ACCENT),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));

        JLabel name = new JLabel(item.getName());
        name.setFont(name.getFont().deriveFont(Font.BOLD, 13f));
        name.setForeground(TEXT_DARK);
        JLabel details = new JLabel(item.getLocation() + "  •  " + item.getDate());
        details.setFont(details.getFont().deriveFont(Font.PLAIN, 11.5f));
        details.setForeground(TEXT_MUTED);
        JPanel copy = plain(new GridLayout(2, 1, 0, 3));
        copy.add(name);
        copy.add(details);
        JLabel pickup = new JLabel("ADMIN OFFICE");
        pickup.setFont(pickup.getFont().deriveFont(Font.BOLD, 9f));
        pickup.setForeground(PRIMARY);
        pickup.setOpaque(true);
        pickup.setBackground(ACCENT_PALE);
        pickup.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        row.add(copy, BorderLayout.CENTER);
        row.add(pickup, BorderLayout.EAST);
        row.setPreferredSize(new Dimension(320, 52));
        row.setMinimumSize(new Dimension(220, 52));
        return row;
    }

    private void showAdminHome() {
        JPanel actions = plain(new GridLayout(2, 2, 14, 14));
        actions.add(actionTile("Report an Item",
                "Add lost or found item records.", false, this::showReportForm));
        actions.add(actionTile("Review Claims",
                "Approve or reject ownership claims.", false, this::showClaims));
        actions.add(actionTile("Manage All Items",
                "Search, match, edit, or remove items.", false, this::showManageItems));
        actions.add(actionTile("Statistics",
                "View report and claim totals.", false, this::showStatistics));

        JButton logoutBtn = styledButton("Logout", false);
        logoutBtn.addActionListener(e -> logout());

        JPanel actionSection = dashboardActionSection("PORTAL TOOLS", actions);
        JPanel container = plain(new BorderLayout(0, 20));
        container.setPreferredSize(new Dimension(900, 390));
        container.add(dashboardHero("ADMIN CONSOLE", "A better view of campus lost & found.",
                "Review claims, connect reports, and keep items moving to their owners."), BorderLayout.NORTH);
        container.add(actionSection, BorderLayout.CENTER);

        display(currentUser.getHomeTitle(),
                "Signed in as " + currentUser.getName() + "  •  ID " + currentUser.getId(),
                centered(container), logoutBtn);
    }

    private JPanel dashboardActionSection(String heading, JPanel actions) {
        JPanel section = plain(new BorderLayout(0, 10));
        JLabel label = new JLabel(heading);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 11f));
        label.setForeground(TEXT_MUTED);
        section.add(label, BorderLayout.NORTH);
        section.add(actions, BorderLayout.CENTER);
        return section;
    }

    private JPanel dashboardHero(String eyebrow, String heading, String detail) {
        JPanel hero = new JPanel(new BorderLayout(12, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, new Color(17, 66, 72),
                        getWidth(), getHeight(), new Color(30, 116, 112)));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g.setColor(new Color(255, 255, 255, 16));
                g.fillOval(getWidth() - 210, -105, 290, 290);
                g.fillOval(getWidth() - 120, 75, 170, 170);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        hero.setOpaque(false);
        hero.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 22));
        hero.setPreferredSize(new Dimension(760, 156));

        JPanel copy = plain(null);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel overline = new JLabel(eyebrow);
        overline.setFont(overline.getFont().deriveFont(Font.BOLD, 10.5f));
        overline.setForeground(new Color(172, 232, 220));
        JLabel title = new JLabel("<html>" + heading + "</html>");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));
        JLabel caption = new JLabel("<html>" + detail + "</html>");
        caption.setFont(caption.getFont().deriveFont(Font.PLAIN, 12.5f));
        caption.setForeground(new Color(218, 237, 234));
        copy.add(overline);
        copy.add(title);
        copy.add(caption);

        hero.add(copy, BorderLayout.CENTER);
        hero.add(dashboardIllustration(), BorderLayout.EAST);
        return hero;
    }

    private JComponent dashboardIllustration() {
        JPanel illustration = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g.setColor(new Color(255, 255, 255, 34));
                g.fillOval(22, 8, 104, 104);
                g.setColor(new Color(255, 255, 255, 225));
                g.fillRoundRect(34, 22, 72, 58, 12, 12);
                g.setColor(ACCENT_PALE);
                g.fillRoundRect(42, 31, 24, 24, 7, 7);
                g.setColor(PRIMARY);
                g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawRoundRect(47, 37, 14, 11, 2, 2);
                g.drawArc(49, 33, 10, 10, 0, 180);
                g.setColor(new Color(20, 78, 82, 125));
                g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(73, 38, 94, 38);
                g.drawLine(73, 48, 88, 48);

                g.setColor(new Color(250, 255, 254));
                g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawOval(71, 57, 28, 28);
                g.drawLine(94, 81, 108, 95);
                g.setColor(new Color(192, 241, 226));
                g.fillOval(16, 20, 7, 7);
                g.fillOval(118, 36, 5, 5);
                g.dispose();
            }
        };
        illustration.setOpaque(false);
        illustration.setPreferredSize(new Dimension(148, 116));
        return illustration;
    }

    private JPanel actionTile(String title, String description, boolean primary, Runnable action) {
        JPanel tile = new JPanel(new BorderLayout(12, 0));
        tile.setBackground(BG_CARD);
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_LIGHT),
                        BorderFactory.createMatteBorder(0, 3, 0, 0, ACCENT)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        tile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel iconSlot = new JPanel(new BorderLayout());
        iconSlot.setOpaque(false);
        iconSlot.setPreferredSize(new Dimension(48, 44));
        iconSlot.setMinimumSize(new Dimension(48, 44));
        JPanel iconCenter = new JPanel(new GridBagLayout());
        iconCenter.setOpaque(false);
        iconCenter.add(new ActionIcon(actionIconKind(title)));
        iconSlot.add(iconCenter, BorderLayout.CENTER);

        JPanel text = plain(null);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(titleLbl.getFont().deriveFont(Font.BOLD, 14f));
        titleLbl.setForeground(TEXT_DARK);
        JLabel descLbl = new JLabel("<html>" + description + "</html>");
        descLbl.setFont(descLbl.getFont().deriveFont(Font.PLAIN, 12f));
        descLbl.setForeground(TEXT_MUTED);
        descLbl.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        text.add(titleLbl);
        text.add(descLbl);

        JButton go = styledButton("Open", primary);
        go.setPreferredSize(new Dimension(82, 38));
        go.addActionListener(e -> action.run());

        tile.add(iconSlot, BorderLayout.WEST);
        tile.add(text, BorderLayout.CENTER);
        tile.add(go, BorderLayout.EAST);

        tile.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                tile.setBackground(BG_SUBTLE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                tile.setBackground(BG_CARD);
            }
        });
        return tile;
    }

    private String actionIconKind(String title) {
        if (title.startsWith("Report")) return "report";
        if (title.startsWith("Claim")) return "search";
        if (title.startsWith("My Reports")) return "clipboard";
        if (title.startsWith("Review")) return "check";
        if (title.startsWith("Manage")) return "box";
        return "chart";
    }

    private static final class ActionIcon extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String kind;

        private ActionIcon(String kind) {
            this.kind = kind;
            setPreferredSize(new Dimension(44, 44));
            setMinimumSize(new Dimension(44, 44));
            setMaximumSize(new Dimension(44, 44));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(ACCENT_PALE);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 13, 13);
            g.setColor(PRIMARY);
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (kind) {
                case "report":
                    g.drawRoundRect(12, 8, 20, 27, 3, 3);
                    g.drawLine(17, 15, 27, 15);
                    g.drawLine(17, 20, 27, 20);
                    g.drawLine(17, 25, 23, 25);
                    g.drawLine(25, 29, 33, 29);
                    g.drawLine(29, 25, 29, 33);
                    break;
                case "search":
                    g.drawOval(10, 9, 19, 19);
                    g.drawLine(25, 25, 34, 34);
                    g.drawLine(15, 18, 24, 18);
                    g.drawLine(19, 14, 19, 23);
                    break;
                case "clipboard":
                    g.drawRoundRect(11, 11, 22, 25, 3, 3);
                    g.drawRoundRect(17, 8, 10, 6, 2, 2);
                    g.drawLine(16, 20, 27, 20);
                    g.drawLine(16, 25, 27, 25);
                    g.drawLine(16, 30, 24, 30);
                    break;
                case "check":
                    g.drawRoundRect(11, 9, 22, 27, 4, 4);
                    g.drawLine(16, 22, 20, 26);
                    g.drawLine(20, 26, 28, 17);
                    g.drawLine(16, 14, 24, 14);
                    break;
                case "box":
                    g.drawRect(10, 12, 24, 22);
                    g.drawLine(10, 19, 34, 19);
                    g.drawLine(22, 19, 22, 34);
                    g.drawLine(10, 12, 22, 19);
                    g.drawLine(34, 12, 22, 19);
                    break;
                default:
                    g.drawLine(11, 34, 34, 34);
                    g.drawLine(14, 31, 14, 24);
                    g.drawLine(21, 31, 21, 17);
                    g.drawLine(28, 31, 28, 11);
                    g.drawLine(11, 19, 19, 12);
                    g.drawLine(19, 12, 26, 16);
                    g.drawLine(26, 16, 34, 8);
            }
            g.dispose();
        }
    }

    private void logout() {
        currentUser = null;
        showLogin();
    }

    // ---------------------------------------------------------------- report item

    private void showReportForm() {
        JComboBox<String> type = new JComboBox<>(new String[]{"Lost", "Found"});
        JTextField name = new JTextField(22);
        JTextField description = new JTextField(22);
        JTextField location = new JTextField(22);
        JTextField date = new JTextField(LocalDate.now().toString(), 22);

        styleCombo(type);
        styleField(name);
        styleField(description);
        styleField(location);
        styleField(date);

        JPanel fields = plain(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridx = 0;
        c.gridy = 0;

        addFormField(fields, c, label("Report type"), type);
        addFormField(fields, c, label("Item name"), name);
        addFormField(fields, c, label("Description"), description);
        addFormField(fields, c, label("Location lost / found"), location);
        addFormField(fields, c, label("Date (YYYY-MM-DD)"), date);

        JLabel foundItemNote = label("Please hand the found item to the Admin Office before submitting. "
                + "Approved claims are collected there.");
        foundItemNote.setForeground(TEXT_MUTED);
        c.insets = new Insets(8, 0, 4, 0);
        fields.add(foundItemNote, c);
        c.gridy++;
        foundItemNote.setVisible(false);
        type.addActionListener(e -> {
            boolean found = "Found".equals(type.getSelectedItem());
            foundItemNote.setVisible(found);
            fields.revalidate();
            fields.repaint();
        });

        JButton submit = styledButton("Submit Report", true);
        JButton back = styledButton("Cancel", false);
        JPanel buttons = buttonRow(submit, back);
        buttons.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JPanel formCard = card(fields);
        JPanel container = plain(new BorderLayout());
        container.add(formCard, BorderLayout.CENTER);
        container.add(buttons, BorderLayout.SOUTH);

        submit.addActionListener(e -> {
            ItemType reportType = ItemType.fromLabel((String) type.getSelectedItem());
            Item candidate = new Item(0, reportType, name.getText().trim(),
                    description.getText().trim(), location.getText().trim(),
                    date.getText().trim(), currentUser.getId());
            try {
                candidate.validate();
                data.addItem(reportType, candidate.getName(), candidate.getDescription(),
                        candidate.getLocation(), candidate.getDate(), currentUser.getId());
                if (!saveData()) return;
            } catch (PortalValidationException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Invalid report",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(frame, "Your report was submitted with status Open.");
            showHome();
        });
        back.addActionListener(e -> showHome());

        JScrollPane scrollPane = new JScrollPane(centered(container));
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        display("Report an Item", "Fill in the details below to submit a report.", scrollPane, null);
    }

    private void addFormField(JPanel panel, GridBagConstraints c, JLabel lbl, JComponent input) {
        c.insets = new Insets(6, 0, 4, 0);
        panel.add(lbl, c);
        c.gridy++;
        c.insets = new Insets(0, 0, 8, 0);
        panel.add(input, c);
        c.gridy++;
    }

    private void showHome() {
        if (currentUser.getRole() == UserRole.ADMIN) showAdminHome();
        else showStudentHome();
    }

    // ---------------------------------------------------------------- claim item

    private void showClaimItems() {
        JTextField search = new JTextField(24);
        styleField(search);
        JPanel searchBar = plain(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        searchBar.add(label("Search:"));
        searchBar.add(search);

        DefaultTableModel model = readOnlyModel(new String[]{
                "ID", "Item", "Description", "Found at", "Current location",
                "Reported by", "Reporter ID", "Status"
        });
        JTable table = new JTable(model);
        configureTable(table);
        hideIdColumn(table);

        Runnable refresh = () -> {
            model.setRowCount(0);
            String query = search.getText().trim().toLowerCase(Locale.ROOT);
            data.getItems().stream()
                    .filter(i -> i.getType() == ItemType.FOUND)
                    .filter(i -> i.getStatus() == ItemStatus.OPEN || i.getStatus() == ItemStatus.MATCHED)
                    .filter(i -> (i.getName() + " " + i.getDescription() + " " + i.getLocation())
                            .toLowerCase(Locale.ROOT).contains(query))
                    .forEach(i -> model.addRow(new Object[]{i.getId(), i.getName(), i.getDescription(),
                            i.getLocation(), currentWhereabouts(i),
                            i.getReporterId().equalsIgnoreCase(currentUser.getId())
                                    ? "You" : userWithRole(i.getReporterId()),
                            userIdForDisplay(i.getReporterId()), i.getStatus()}));
        };
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh.run(); }
            public void removeUpdate(DocumentEvent e) { refresh.run(); }
            public void changedUpdate(DocumentEvent e) { refresh.run(); }
        });
        refresh.run();

        JButton claim = styledButton("Claim Selected Item", true);
        claim.setEnabled(false);
        JButton back = styledButton("Back", false);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                boolean canClaim = false;
                if (row >= 0) {
                    int itemId = (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
                    Item selected = findItem(itemId);
                    canClaim = selected != null
                            && !selected.getReporterId().equalsIgnoreCase(currentUser.getId())
                            && !hasRejectedClaim(itemId, currentUser.getId());
                }
                claim.setEnabled(canClaim);
            }
        });
        claim.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(frame, "Select a found item first.");
                return;
            }
            int itemId = (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
            Item item = findItem(itemId);
            if (item == null) return;
            List<Item> openLostReports = data.getItems().stream()
                    .filter(report -> report.getType() == ItemType.LOST)
                    .filter(report -> report.getStatus() == ItemStatus.OPEN)
                    .filter(report -> report.getReporterId().equalsIgnoreCase(currentUser.getId()))
                    .collect(Collectors.toList());
            JComboBox<LostReportChoice> lostReportChoice = new JComboBox<>();
            lostReportChoice.addItem(new LostReportChoice(null));
            for (Item report : openLostReports) lostReportChoice.addItem(new LostReportChoice(report));
            lostReportChoice.setPreferredSize(new Dimension(320, 36));
            lostReportChoice.setBackground(Color.WHITE);
            lostReportChoice.setForeground(TEXT_DARK);
            lostReportChoice.setFont(lostReportChoice.getFont().deriveFont(Font.PLAIN, 13.5f));

            JTextField proof = new JTextField(26);
            styleField(proof);
            JPanel claimForm = new JPanel(new GridLayout(0, 1, 5, 5));
            claimForm.add(new JLabel("Which of your lost reports is this? (optional)"));
            claimForm.add(lostReportChoice);
            claimForm.add(new JLabel("Describe proof that this item belongs to you"));
            claimForm.add(proof);
            int result = JOptionPane.showConfirmDialog(frame, claimForm, "Claim Found Item",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            LostReportChoice selectedReport = (LostReportChoice) lostReportChoice.getSelectedItem();
            Integer linkedLostReportId = selectedReport == null || selectedReport.getItem() == null
                    ? null : selectedReport.getItem().getId();
            try {
                PortalService.submitClaim(data, item.getId(), currentUser.getId(), proof.getText().trim(),
                        linkedLostReportId);
                if (!saveData()) return;
            } catch (PortalValidationException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Invalid claim", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(frame, "Claim submitted. Its status is Pending.");
            showClaimItems();
        });
        back.addActionListener(e -> showStudentHome());

        JPanel actions = buttonRow(claim, back);
        actions.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        JPanel content = plain(new BorderLayout(8, 8));
        content.add(searchBar, BorderLayout.NORTH);
        content.add(scroll(table), BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);

        display("Claim a Found Item", "Select an item from the list to submit a claim.", content, null);
    }

    private static final class LostReportChoice {
        private final Item item;

        private LostReportChoice(Item item) {
            this.item = item;
        }

        private Item getItem() {
            return item;
        }

        @Override
        public String toString() {
            return item == null ? "No report selected" : item.getName() + " (ID " + item.getId() + ")";
        }
    }

    private boolean hasRejectedClaim(int itemId, String claimantId) {
        return PortalService.hasRejectedClaim(data, itemId, claimantId);
    }

    // ---------------------------------------------------------------- my reports

    private void showMyReports() {
        DefaultTableModel reports = readOnlyModel(new String[]{
                "ID", "Type", "Item", "Description", "Location", "Date", "Reported by", "Reporter ID", "Status"
        });
        data.getItems().stream().filter(i -> i.getReporterId().equalsIgnoreCase(currentUser.getId())).forEach(i -> {
            String status = i.getStatus().toString();
            if (i.getType() == ItemType.LOST && i.getStatus() == ItemStatus.MATCHED) {
                status = "Matched: your item may have been found";
            }
            reports.addRow(new Object[]{i.getId(), i.getType().getLabel(), i.getName(), i.getDescription(),
                    i.getLocation(), i.getDate(), "You", userIdForDisplay(i.getReporterId()), status});
        });
        JTable reportsTable = new JTable(reports);
        configureTable(reportsTable);
        hideIdColumn(reportsTable);
        JButton claimMatched = styledButton("Claim Matched Item", true);
        claimMatched.setEnabled(false);
        reportsTable.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) return;
            int row = reportsTable.getSelectedRow();
            Item selected = null;
            if (row >= 0) {
                int selectedId = (int) reports.getValueAt(reportsTable.convertRowIndexToModel(row), 0);
                selected = findItem(selectedId);
            }
            claimMatched.setEnabled(selected != null
                    && selected.getType() == ItemType.LOST
                    && selected.getStatus() == ItemStatus.MATCHED);
        });
        claimMatched.addActionListener(event -> claimMatchedReport(reportsTable, reports));

        DefaultTableModel myClaims = readOnlyModel(new String[]{
                "Item", "Proof", "Claim status", "Claimant ID", "Lost report linked",
                "Collection note", "Pickup location"
        });
        data.getClaims().stream().filter(c -> c.getClaimantId().equalsIgnoreCase(currentUser.getId()))
                .forEach(claim -> {
            Item item = findItem(claim.getItemId());
            Item lostReport = claim.getLinkedLostReportId() == null
                    ? null : findItem(claim.getLinkedLostReportId());
            myClaims.addRow(new Object[]{item == null ? "(deleted item)" : item.getName(),
                    claim.getProof(), claim.getStatus(), currentUser.getId(),
                    lostReport == null ? "" : lostReport.getName(),
                    claim.getStatus() == ClaimStatus.APPROVED
                            ? "Approved: ready to collect at the Admin Office" : "",
                    claim.getStatus() == ClaimStatus.APPROVED ? "Admin Office" : ""});
        });

        JPanel content = plain(new BorderLayout(8, 8));
        JPanel tables = plain(new GridLayout(2, 1, 16, 16));
        JPanel reportPanel = new JPanel(new BorderLayout(4, 8));
        reportPanel.setOpaque(false);
        JLabel reportsHeading = label("My Item Reports");
        reportsHeading.setFont(reportsHeading.getFont().deriveFont(Font.BOLD, 14.5f));
        reportPanel.add(reportsHeading, BorderLayout.NORTH);
        reportPanel.add(scroll(reportsTable), BorderLayout.CENTER);
        JPanel reportActions = buttonRow(claimMatched);
        reportActions.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        reportPanel.add(reportActions, BorderLayout.SOUTH);
        tables.add(reportPanel);
        tables.add(labeledTable("My Claims", myClaims));
        content.add(tables, BorderLayout.CENTER);

        JButton back = styledButton("Back", false);
        back.addActionListener(e -> showStudentHome());
        JPanel actions = buttonRow(back);
        actions.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        content.add(actions, BorderLayout.SOUTH);

        display("My Reports & Claims", "Track items you reported and claims you submitted.", content, null);
    }

    private void claimMatchedReport(JTable table, DefaultTableModel model) {
        Item lostReport = selectedItem(table, model);
        if (lostReport == null || lostReport.getType() != ItemType.LOST
                || lostReport.getStatus() != ItemStatus.MATCHED
                || lostReport.getMatchedItemId() == null) {
            JOptionPane.showMessageDialog(frame, "Select one of your Matched lost reports first.");
            return;
        }
        Item foundItem = findItem(lostReport.getMatchedItemId());
        if (foundItem == null || foundItem.getType() != ItemType.FOUND
                || foundItem.getStatus() != ItemStatus.MATCHED
                || foundItem.getMatchedItemId() == null
                || foundItem.getMatchedItemId() != lostReport.getId()) {
            JOptionPane.showMessageDialog(frame, "The matched found report is no longer available.");
            return;
        }

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Matched found item"));
        form.add(new JLabel("Name: " + foundItem.getName()));
        form.add(new JLabel("Description: " + foundItem.getDescription()));
        form.add(new JLabel("Found at: " + foundItem.getLocation()));
        form.add(new JLabel("Date: " + foundItem.getDate()));
        form.add(new JLabel("Collect at: " + currentWhereabouts(foundItem)));
        form.add(new JLabel("Proof of ownership"));
        JTextField proof = new JTextField(28);
        styleField(proof);
        form.add(proof);

        int result = JOptionPane.showConfirmDialog(frame, form, "Claim Matched Item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            PortalService.submitClaim(data, foundItem.getId(), currentUser.getId(),
                    proof.getText().trim(), lostReport.getId());
            if (!saveData()) return;
        } catch (PortalValidationException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Invalid claim",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(frame, "Claim submitted. Its status is Pending.");
        showMyReports();
    }

    private JPanel labeledTable(String title, DefaultTableModel model) {
        JPanel panel = plain(new BorderLayout(4, 8));
        JLabel heading = label(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 14.5f));
        panel.add(heading, BorderLayout.NORTH);
        JTable table = new JTable(model);
        configureTable(table);
        panel.add(scroll(table), BorderLayout.CENTER);
        return panel;
    }

    // ---------------------------------------------------------------- manage items (admin)

    private void showManageItems() {
        JTextField search = new JTextField(22);
        styleField(search);
        JPanel searchBar = plain(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        searchBar.add(label("Search:"));
        searchBar.add(search);

        DefaultTableModel model = readOnlyModel(new String[]{
                "ID", "Type", "Item", "Description", "Location", "Date", "Current location",
                "Status", "Reported by", "Reporter ID"
        });
        JTable table = new JTable(model);
        configureTable(table);
        hideIdColumn(table);

        Runnable refresh = () -> {
            model.setRowCount(0);
            String query = search.getText().trim().toLowerCase(Locale.ROOT);
            data.getItems().stream()
                    .filter(i -> (i.getName() + " " + i.getType().getLabel() + " " + i.getDescription() + " "
                            + i.getLocation() + " " + userWithRole(i.getReporterId()) + " " + i.getReporterId() + " "
                            + currentWhereabouts(i))
                            .toLowerCase(Locale.ROOT).contains(query))
                    .forEach(i -> model.addRow(new Object[]{i.getId(), i.getType().getLabel(),
                            i.getName(), i.getDescription(), i.getLocation(), i.getDate(),
                            currentWhereabouts(i), i.getStatus(),
                            userWithRole(i.getReporterId()), userIdForDisplay(i.getReporterId())}));
        };
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh.run(); }
            public void removeUpdate(DocumentEvent e) { refresh.run(); }
            public void changedUpdate(DocumentEvent e) { refresh.run(); }
        });
        refresh.run();

        JButton match = styledButton("Match Lost & Found", true);
        JButton unmatch = styledButton("Unmatch Selected", false);
        JButton edit = styledButton("Edit Selected", false);
        JButton delete = styledButton("Delete Selected", false);
        JButton back = styledButton("Back", false);

        match.addActionListener(e -> matchItems(refresh));
        unmatch.addActionListener(e -> {
            Item selected = selectedItem(table, model);
            if (selected == null) return;
            if (selected.getStatus() != ItemStatus.MATCHED) {
                JOptionPane.showMessageDialog(frame, "Select a matched report to unmatch.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(frame,
                    "Remove the match between the linked lost and found reports?",
                    "Confirm unmatch", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            try {
                PortalService.unmatchReport(data, selected);
            } catch (PortalValidationException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Cannot unmatch report",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            saveData();
            refresh.run();
        });
        edit.addActionListener(e -> {
            Item selected = selectedItem(table, model);
            if (selected == null) return;
            if (selected.getStatus() == ItemStatus.CLAIMED) {
                JOptionPane.showMessageDialog(frame, "Claimed items cannot be edited.");
                return;
            }
            if (selected.getStatus() == ItemStatus.CLAIM_REQUESTED) {
                JOptionPane.showMessageDialog(frame, "Resolve the pending claim before editing this item.");
                return;
            }
            Integer linkedItemId = selected.getMatchedItemId();
            if (linkedItemId != null && data.getClaims().stream().anyMatch(claim ->
                    claim.getItemId() == linkedItemId && claim.getStatus() == ClaimStatus.PENDING)) {
                JOptionPane.showMessageDialog(frame,
                        "Resolve the pending claim before editing a report linked to that item.");
                return;
            }
            editItem(selected);
            saveData();
            refresh.run();
        });
        delete.addActionListener(e -> {
            Item selected = selectedItem(table, model);
            if (selected == null) return;
            if (selected.getStatus() == ItemStatus.CLAIM_REQUESTED) {
                JOptionPane.showMessageDialog(frame, "Resolve the pending claim before deleting this item.");
                return;
            }
            if (selected.getStatus() == ItemStatus.CLAIMED) {
                JOptionPane.showMessageDialog(frame, "Claimed items cannot be deleted.");
                return;
            }
            if (data.getClaims().stream().anyMatch(claim ->
                    claim.getStatus() == ClaimStatus.PENDING
                            && claim.getLinkedLostReportId() != null
                            && claim.getLinkedLostReportId() == selected.getId())) {
                JOptionPane.showMessageDialog(frame,
                        "Resolve the pending claim before deleting its selected lost report.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(frame,
                    "Delete \"" + selected.getName() + "\"? Related claims will remain visible as deleted-item claims.",
                    "Confirm deletion", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (selected.getMatchedItemId() != null) {
                    try {
                        PortalService.unmatchReport(data, selected);
                    } catch (PortalValidationException ex) {
                        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Cannot delete report",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
                data.removeItem(selected);
                saveData();
                refresh.run();
            }
        });
        back.addActionListener(e -> showAdminHome());

        JPanel actions = buttonRow(match, unmatch, edit, delete, back);
        actions.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        JPanel content = plain(new BorderLayout(8, 8));
        content.add(searchBar, BorderLayout.NORTH);
        content.add(scroll(table), BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);

        display("Manage All Items", "Link matching reports, update details, or remove entries.", content, null);
    }

    private Item selectedItem(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Select an item first.");
            return null;
        }
        int itemId = (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
        return findItem(itemId);
    }

    private void matchItems(Runnable refresh) {
        List<Item> lost = data.getItems().stream()
                .filter(i -> i.getType() == ItemType.LOST && i.getStatus() == ItemStatus.OPEN)
                .collect(Collectors.toList());
        List<Item> found = data.getItems().stream()
                .filter(i -> i.getType() == ItemType.FOUND && i.getStatus() == ItemStatus.OPEN)
                .collect(Collectors.toList());
        if (lost.isEmpty() || found.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "There must be an Open lost report and an Open found report to match.");
            return;
        }
        JComboBox<Item> lostChoice = new JComboBox<>(lost.toArray(new Item[0]));
        JComboBox<Item> foundChoice = new JComboBox<>(found.toArray(new Item[0]));
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Select the lost report"));
        form.add(lostChoice);
        form.add(new JLabel("Select the found item"));
        form.add(foundChoice);
        int result = JOptionPane.showConfirmDialog(frame, form, "Match Reports",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            Item lostItem = (Item) lostChoice.getSelectedItem();
            Item foundItem = (Item) foundChoice.getSelectedItem();
            if (lostItem == foundItem) {
                JOptionPane.showMessageDialog(frame, "Choose two different reports.");
                return;
            }
            try {
                PortalService.matchReports(lostItem, foundItem);
            } catch (PortalValidationException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Cannot match reports",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            saveData();
            refresh.run();
        }
    }

    private void editItem(Item item) {
        JTextField name = new JTextField(item.getName());
        JTextField description = new JTextField(item.getDescription());
        JTextField location = new JTextField(item.getLocation());
        JTextField date = new JTextField(item.getDate());

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Item name")); form.add(name);
        form.add(new JLabel("Description")); form.add(description);
        form.add(new JLabel("Location")); form.add(location);
        form.add(new JLabel("Date (YYYY-MM-DD)")); form.add(date);
        if (item.getType() == ItemType.FOUND) {
            form.add(new JLabel("Pickup location"));
            form.add(new JLabel("Admin Office"));
        }

        int result = JOptionPane.showConfirmDialog(frame, form, "Edit Item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        Item candidate = new Item(item.getId(), item.getType(), name.getText(), description.getText(),
                location.getText(), date.getText(), item.getReporterId());
        try {
            candidate.validate();
        } catch (PortalValidationException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Invalid item", JOptionPane.WARNING_MESSAGE);
            return;
        }
        item.updateDetails(candidate.getName(), candidate.getDescription(),
                candidate.getLocation(), candidate.getDate());
    }

    // ---------------------------------------------------------------- review claims (admin)

    private void showClaims() {
        DefaultTableModel model = readOnlyModel(new String[]{
                "ID", "Item", "Claimed by", "Claimant ID", "Claimant lost report", "Proof", "Status"
        });
        JTable table = new JTable(model);
        configureTable(table);
        hideIdColumn(table);
        refreshClaims(model);

        JButton approve = styledButton("Approve Claim", true);
        JButton reject = styledButton("Reject Claim", false);
        JButton back = styledButton("Back", false);
        approve.addActionListener(e -> updateClaim(table, model, true));
        reject.addActionListener(e -> updateClaim(table, model, false));
        back.addActionListener(e -> showAdminHome());

        JPanel actions = buttonRow(approve, reject, back);
        actions.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        JPanel content = plain(new BorderLayout(8, 8));
        content.add(scroll(table), BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);

        display("Review Pending Claims", "Verify proof of ownership before approving a claim.", content, null);
    }

    private void refreshClaims(DefaultTableModel model) {
        model.setRowCount(0);
        data.getClaims().stream().filter(c -> c.getStatus() == ClaimStatus.PENDING).forEach(c -> {
            Item item = findItem(c.getItemId());
            Item lostReport = c.getLinkedLostReportId() == null
                    ? null : findItem(c.getLinkedLostReportId());
            model.addRow(new Object[]{c.getId(), item == null ? "(deleted item)" : item.getName(),
                    userWithRole(c.getClaimantId()), userIdForDisplay(c.getClaimantId()),
                    lostReport == null ? "" : lostReport.getName(), c.getProof(), c.getStatus()});
        });
    }

    private void updateClaim(JTable table, DefaultTableModel model, boolean approve) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Select a pending claim first.");
            return;
        }
        int claimId = (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
        Claim claim = data.findClaim(claimId);
        if (claim == null || claim.getStatus() != ClaimStatus.PENDING) return;
        Item item = findItem(claim.getItemId());
        if (item == null) {
            JOptionPane.showMessageDialog(frame, "This claim's item was deleted. The claim cannot be approved.");
            return;
        }
        try {
            PortalService.reviewClaim(data, claim, approve);
        } catch (PortalValidationException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Cannot review claim",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        saveData();
        refreshClaims(model);
    }

    // ---------------------------------------------------------------- statistics (admin)

    private void showStatistics() {
        long lost = data.getItems().stream().filter(i -> i.getType() == ItemType.LOST).count();
        long found = data.getItems().stream().filter(i -> i.getType() == ItemType.FOUND).count();
        long matched = data.getItems().stream()
                .filter(i -> i.getType() == ItemType.LOST && i.getStatus() == ItemStatus.MATCHED).count();
        long claimed = data.getItems().stream()
                .filter(i -> i.getType() == ItemType.FOUND && i.getStatus() == ItemStatus.CLAIMED).count();
        long pending = data.getClaims().stream().filter(c -> c.getStatus() == ClaimStatus.PENDING).count();

        JPanel grid = plain(new GridLayout(0, 3, 14, 14));
        grid.add(statCard("Lost Reports", lost));
        grid.add(statCard("Found Reports", found));
        grid.add(statCard("Matched Reports", matched));
        grid.add(statCard("Claimed Items", claimed));
        grid.add(statCard("Pending Claims", pending));

        JButton back = styledButton("Back", false);
        back.addActionListener(e -> showAdminHome());
        JPanel actions = buttonRow(back);
        actions.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        JPanel container = plain(new BorderLayout());
        container.setPreferredSize(new Dimension(560, 290));
        container.add(grid, BorderLayout.CENTER);
        container.add(actions, BorderLayout.SOUTH);

        display("Portal Statistics", "Overview of current reports and claims.", centered(container), null);
    }

    private JPanel statCard(String title, long value) {
        JPanel box = plain(null);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel num = new JLabel(String.valueOf(value));
        num.setFont(num.getFont().deriveFont(Font.BOLD, 28f));
        num.setForeground(PRIMARY);

        JLabel lbl = new JLabel(title);
        lbl.setFont(lbl.getFont().deriveFont(Font.PLAIN, 13f));
        lbl.setForeground(TEXT_MUTED);
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        box.add(num);
        box.add(lbl);
        return card(box);
    }

    // ---------------------------------------------------------------- tables

    private DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void configureTable(JTable table) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        WrappedCellRenderer renderer = new WrappedCellRenderer();
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(String.class, renderer);
        table.setDefaultRenderer(Integer.class, renderer);
        table.setBackground(Color.WHITE);
        table.setForeground(TEXT_DARK);
        table.setSelectionBackground(ROW_SELECTED);
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(BORDER_LIGHT);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setRowHeight(36);
        table.getTableHeader().setDefaultRenderer(new StyledHeaderRenderer());
        table.getTableHeader().setPreferredSize(new Dimension(
                table.getTableHeader().getPreferredSize().width, 38));
        table.getTableHeader().setReorderingAllowed(false);
        for (int column = 0; column < table.getColumnCount(); column++) {
            String name = table.getColumnName(column);
            table.getColumnModel().getColumn(column).setPreferredWidth(columnWidth(name));
        }
        table.getModel().addTableModelListener(e ->
                SwingUtilities.invokeLater(() -> adjustRowHeights(table)));
        SwingUtilities.invokeLater(() -> adjustRowHeights(table));
    }

    private int columnWidth(String name) {
        switch (name) {
            case "ID":
                return 0;
            case "Type":
                return 75;
            case "Item":
                return 160;
            case "Description":
            case "Proof":
                return 280;
            case "Location":
            case "Found at":
            case "Current location":
                return 185;
            case "Date":
                return 105;
            case "Reported by":
            case "Claimed by":
                return 165;
            case "Reporter ID":
            case "Claimant ID":
                return 105;
            case "Status":
            case "Claim status":
                return 165;
            default:
                return 130;
        }
    }

    private void adjustRowHeights(JTable table) {
        for (int row = 0; row < table.getRowCount(); row++) {
            int rowHeight = 36;
            for (int column = 0; column < table.getColumnCount(); column++) {
                Component renderer = table.prepareRenderer(table.getCellRenderer(row, column), row, column);
                renderer.setSize(table.getColumnModel().getColumn(column).getWidth(), Short.MAX_VALUE);
                rowHeight = Math.max(rowHeight, renderer.getPreferredSize().height + 10);
            }
            table.setRowHeight(row, rowHeight);
        }
    }

    private void hideIdColumn(JTable table) {
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
    }

    private static class WrappedCellRenderer extends JTextArea implements TableCellRenderer {
        private static final long serialVersionUID = 1L;

        WrappedCellRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            setText(value == null ? "" : value.toString());
            setFont(table.getFont().deriveFont(Font.PLAIN, 13f));
            Color rowBackground = row % 2 == 0 ? Color.WHITE : ROW_ALT;
            setBackground(selected ? table.getSelectionBackground() : rowBackground);
            setForeground(selected ? table.getSelectionForeground() : table.getForeground());
            return this;
        }
    }

    private static class StyledHeaderRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        StyledHeaderRenderer() {
            setOpaque(true);
            setBackground(BG_SUBTLE);
            setForeground(TEXT_DARK);
            setFont(getFont().deriveFont(Font.BOLD, 12.5f));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_INPUT),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setBackground(BG_SUBTLE);
            setForeground(TEXT_DARK);
            setHorizontalAlignment(LEFT);
            return this;
        }
    }

    // ---------------------------------------------------------------- data helpers

    private Item findItem(int id) {
        return data.findItem(id);
    }

    private String currentWhereabouts(Item item) {
        return item.getType() == ItemType.FOUND ? "Admin Office" : "N/A";
    }

    private static void linkItems(PortalData target, int lostId, int foundId, ItemStatus status) {
        Item lost = target.findItem(lostId);
        Item found = target.findItem(foundId);
        if (lost == null || found == null) {
            throw new IllegalStateException("Demo item pair is incomplete.");
        }
        lost.setStatus(status);
        found.setStatus(status);
        lost.setMatchedItemId(found.getId());
        found.setMatchedItemId(lost.getId());
    }

    private String userWithRole(String id) {
        User user = data.getUsers().stream()
                .filter(candidate -> candidate.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
        return user == null || user.getRole() == UserRole.ADMIN
                ? id : user.getName() + " (" + user.getRole().getLabel() + ")";
    }

    private String userIdForDisplay(String id) {
        User user = data.getUsers().stream()
                .filter(candidate -> candidate.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
        return user == null || user.getRole() == UserRole.ADMIN ? "N/A" : user.getId();
    }

    public static void main(String[] args) {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to the default look and feel
        }
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", ROW_SELECTED);
        UIManager.put("ComboBox.selectionForeground", TEXT_DARK);
        SwingUtilities.invokeLater(lostfound::new);
    }
}