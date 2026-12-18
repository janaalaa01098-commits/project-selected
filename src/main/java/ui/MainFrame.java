package ui;

import factory.AccommodationFactory;
import model.*;
import singleton.*;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;

public class MainFrame extends JFrame {

    static {
        Locale.setDefault(Locale.ENGLISH);   // keep digits 0-9 on Arabic systems
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
    }

    // ---------- Colors & fonts ----------
    private static final Color TEAL = new Color(0x287C83);
    private static final Color TEAL_DARK = new Color(0x173B4A);
    private static final Color SAND = new Color(0xF3F7F7);
    private static final Color PAPER = new Color(0xFFFFFF);
    private static final Color ORANGE = new Color(0xD99A55);
    private static final Color BRICK = new Color(0xB85C55);
    private static final Color INK = new Color(0x263640);
    private static final Color MUTED = new Color(0x7B8A91);
    private static final Color LINE = new Color(0xDCE6E5);

    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BODY_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);
    private static final Font HEADING = new Font("Segoe UI", Font.BOLD, 27);
    private static final Font BIG_NUMBER = new Font("Segoe UI", Font.BOLD, 40);

    private final BookingManager bookingManager = BookingManager.getInstance();
    private final UserProfileManager userManager = UserProfileManager.getInstance();

    // Navigation
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final TabButton[] tabs = new TabButton[3];
    private final String[] pageNames = {"profile", "booking", "history"};
    private final JLabel headerInfo = new JLabel();

    // Profile page
    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JComboBox<PackageType> prefPackage = new JComboBox<>(PackageType.values());
    private final JComboBox<AccommodationType> prefAcc = new JComboBox<>(AccommodationType.values());
    private final JLabel pointsBig = new JLabel("0");
    private final JLabel discountLabel = new JLabel();

    // Booking page
    private final JTextField fromField = new JTextField(10);
    private final JTextField toField = new JTextField(10);
    private final JTextField dateField = new JTextField("2027-01-01", 10);
    private final JComboBox<PackageType> packageBox = new JComboBox<>(PackageType.values());
    private final JComboBox<AccommodationType> accBox = new JComboBox<>(AccommodationType.values());
    private final JSpinner nightsSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 60, 1));
    private final JCheckBox insuranceBox = new JCheckBox("Travel insurance (+80)");
    private final JCheckBox transferBox = new JCheckBox("Airport transfer (+50)");
    private final JCheckBox mealsBox = new JCheckBox("Full meal plan (+120)");
    private final JTextArea summaryArea = new JTextArea();
    private final JLabel totalLabel = new JLabel();

    // History page
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Customer", "Route", "Date", "Package", "Stay", "Nights", "Discount", "Total"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    public MainFrame() {
        super("Travel Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1020, 660);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildHeader(), BorderLayout.NORTH);

        content.setBackground(SAND);
        content.add(buildProfilePage(), "profile");
        content.add(buildBookingPage(), "booking");
        content.add(buildHistoryPage(), "history");
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        showPage(1);
    }

    // =====================================================================
    //  Header with tabs
    // =====================================================================
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, TEAL_DARK, getWidth(), 0, TEAL));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        h.setOpaque(false);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(14, 26, 4, 26));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        left.add(new PlaneIcon());
        JLabel title = new JLabel("Travel Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        title.setForeground(Color.WHITE);
        left.add(title);

        headerInfo.setFont(BODY);
        headerInfo.setForeground(new Color(0xD7E9EA));
        top.add(left, BorderLayout.WEST);
        top.add(headerInfo, BorderLayout.EAST);

        JPanel strip = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        strip.setOpaque(false);
        strip.setBorder(BorderFactory.createEmptyBorder(6, 20, 0, 20));
        String[] labels = {"Profile", "New Booking", "My Bookings"};
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            tabs[i] = new TabButton(labels[i]);
            tabs[i].addActionListener(e -> showPage(idx));
            strip.add(tabs[i]);
        }

        h.add(top, BorderLayout.NORTH);
        h.add(strip, BorderLayout.SOUTH);
        return h;
    }

    private void showPage(int idx) {
        for (int i = 0; i < tabs.length; i++) tabs[i].setSelected(i == idx);
        refreshProfile(); refreshTable(); updateSummary(); updateHeader();
        cards.show(content, pageNames[idx]);
    }

    private void updateHeader() {
        UserProfile u = userManager.getProfile();
        headerInfo.setText(u.getName() + "  \u00B7  " + u.getLoyaltyPoints() + " points");
    }

    // =====================================================================
    //  Profile page
    // =====================================================================
    private JPanel buildProfilePage() {
        JPanel page = pageWrapper("Your profile", "Personal details and travel preferences");

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JPanel personal = section("Personal details");
        JPanel row1 = new JPanel(new GridLayout(1, 2, 14, 0));
        row1.setOpaque(false);
        row1.add(labeled("Full name", styleField(nameField)));
        row1.add(labeled("Email", styleField(emailField)));
        personal.add(row1);

        JPanel prefs = section("Preferences");
        JPanel row2 = new JPanel(new GridLayout(1, 2, 14, 0));
        row2.setOpaque(false);
        row2.add(labeled("Favourite package", styleCombo(prefPackage)));
        row2.add(labeled("Favourite stay", styleCombo(prefAcc)));
        prefs.add(row2);

        RoundButton save = new RoundButton("Save profile", ORANGE);
        save.addActionListener(e -> {
            try {
                userManager.updateProfile(nameField.getText(), emailField.getText(),
                        (PackageType) prefPackage.getSelectedItem(),
                        (AccommodationType) prefAcc.getSelectedItem());
                packageBox.setSelectedItem(prefPackage.getSelectedItem());
                accBox.setSelectedItem(prefAcc.getSelectedItem());
                updateHeader();
                JOptionPane.showMessageDialog(this, "Profile saved.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JPanel saveRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        saveRow.setOpaque(false);
        saveRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveRow.add(save);

        left.add(personal);
        left.add(prefs);
        left.add(saveRow);
        left.add(Box.createVerticalGlue());

        // membership card
        MemberCard card = new MemberCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        JLabel cap = new JLabel("MEMBER POINTS");
        cap.setFont(SMALL_BOLD); cap.setForeground(new Color(0xB9D7D9));
        pointsBig.setFont(BIG_NUMBER); pointsBig.setForeground(Color.WHITE);
        discountLabel.setFont(BODY_BOLD); discountLabel.setForeground(new Color(0xF7D8B5));
        JLabel rules = new JLabel("<html>1 point for every 10 spent<br>500+ points: 5% off<br>1000+ points: 10% off</html>");
        rules.setFont(SMALL); rules.setForeground(new Color(0xD7E9EA));
        card.add(cap);
        card.add(Box.createVerticalStrut(6));
        card.add(pointsBig);
        card.add(Box.createVerticalStrut(4));
        card.add(discountLabel);
        card.add(Box.createVerticalGlue());
        card.add(rules);
        card.setPreferredSize(new Dimension(300, 190));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        right.setOpaque(false);
        right.add(card);

        JPanel row = new JPanel(new BorderLayout(30, 0));
        row.setOpaque(false);
        row.add(left, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        page.add(row, BorderLayout.CENTER);
        return page;
    }

    private void refreshProfile() {
        UserProfile u = userManager.getProfile();
        nameField.setText(u.getName());
        emailField.setText(u.getEmail());
        prefPackage.setSelectedItem(u.getPreferredPackage());
        prefAcc.setSelectedItem(u.getPreferredAccommodation());
        pointsBig.setText(String.valueOf(u.getLoyaltyPoints()));
        discountLabel.setText("Discount: " + (int) (userManager.getDiscountRate() * 100) + "%");
    }

    // =====================================================================
    //  Booking page
    // =====================================================================
    private JPanel buildBookingPage() {
        JPanel page = pageWrapper("Plan a trip", "Pick your flight, package and where to stay");

        styleField(fromField); styleField(toField); styleField(dateField);
        styleCombo(packageBox); styleCombo(accBox);
        nightsSpinner.setFont(BODY);
        nightsSpinner.setPreferredSize(new Dimension(nightsSpinner.getPreferredSize().width, 38));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JPanel flight = section("Flight");
        flight.add(rowOf(labeled("From", fromField), labeled("To", toField), labeled("Date (yyyy-mm-dd)", dateField)));

        JPanel stay = section("Package and stay");
        stay.add(rowOf(labeled("Package", packageBox), labeled("Accommodation", accBox), labeled("Nights", nightsSpinner)));

        JPanel extras = section("Extras");
        JPanel ex = new JPanel(new GridLayout(1, 3, 10, 0));
        ex.setOpaque(false);
        for (JCheckBox cb : new JCheckBox[]{insuranceBox, transferBox, mealsBox}) {
            cb.setOpaque(false); cb.setFont(BODY); cb.setForeground(INK); cb.setFocusPainted(false);
            ex.add(cb);
        }
        extras.add(ex);

        left.add(flight);
        left.add(stay);
        left.add(extras);
        left.add(Box.createVerticalGlue());

        // ticket-style summary
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        JLabel tcap = new JLabel("TOTAL");
        tcap.setFont(SMALL_BOLD); tcap.setForeground(MUTED);
        totalLabel.setFont(BIG_NUMBER); totalLabel.setForeground(TEAL);
        RoundButton book = new RoundButton("Confirm booking", ORANGE);
        book.addActionListener(e -> doBook());
        tcap.setAlignmentX(Component.LEFT_ALIGNMENT);
        totalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        book.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(tcap); bottom.add(totalLabel); bottom.add(Box.createVerticalStrut(10)); bottom.add(book);

        JLabel tt = new JLabel("TRIP SUMMARY");
        tt.setFont(SMALL_BOLD); tt.setForeground(ORANGE);
        summaryArea.setEditable(false); summaryArea.setOpaque(false);
        summaryArea.setFont(BODY); summaryArea.setForeground(INK);
        summaryArea.setLineWrap(true); summaryArea.setWrapStyleWord(true);

        Ticket ticket = new Ticket(bottom);
        ticket.setLayout(new BorderLayout(0, 10));
        ticket.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        ticket.add(tt, BorderLayout.NORTH);
        ticket.add(summaryArea, BorderLayout.CENTER);
        ticket.add(bottom, BorderLayout.SOUTH);
        ticket.setPreferredSize(new Dimension(300, 0));

        JPanel row = new JPanel(new BorderLayout(26, 0));
        row.setOpaque(false);
        row.add(left, BorderLayout.CENTER);
        row.add(ticket, BorderLayout.EAST);
        page.add(row, BorderLayout.CENTER);

        java.awt.event.ActionListener upd = e -> updateSummary();
        packageBox.addActionListener(upd); accBox.addActionListener(upd);
        insuranceBox.addActionListener(upd); transferBox.addActionListener(upd); mealsBox.addActionListener(upd);
        nightsSpinner.addChangeListener(e -> updateSummary());
        return page;
    }

    private void updateSummary() {
        int nights = (Integer) nightsSpinner.getValue();
        TravelPackage pkg = bookingManager.buildPackage((PackageType) packageBox.getSelectedItem(),
                insuranceBox.isSelected(), transferBox.isSelected(), mealsBox.isSelected());
        Accommodation acc = AccommodationFactory.create((AccommodationType) accBox.getSelectedItem());
        double total = bookingManager.calculateTotal(pkg, acc, nights);
        summaryArea.setText(pkg.getName() + "\n" + pkg.getDescription() + "\n\n"
                + "Package: " + String.format("%.2f", pkg.getPrice()) + "\n"
                + acc.getType() + ": " + acc.getPricePerNight() + " x " + nights + " nights\n"
                + "Member discount: " + (int) (userManager.getDiscountRate() * 100) + "%");
        totalLabel.setText(String.format("%.2f", total));
    }

    private void doBook() {
        try {
            Booking b = bookingManager.createBooking(fromField.getText(), toField.getText(), dateField.getText(),
                    (PackageType) packageBox.getSelectedItem(), (AccommodationType) accBox.getSelectedItem(),
                    (Integer) nightsSpinner.getValue(),
                    insuranceBox.isSelected(), transferBox.isSelected(), mealsBox.isSelected());
            JOptionPane.showMessageDialog(this, "Booking #" + b.getId() + " confirmed!\nTotal: "
                    + String.format("%.2f", b.getTotal()));
            refreshProfile(); updateSummary(); updateHeader();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================================
    //  History page
    // =====================================================================
    private JPanel buildHistoryPage() {
        JPanel page = pageWrapper("Your bookings", "Everything you have booked so far");

        table.setRowHeight(36);
        table.setFont(BODY);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(0xE3F0EF));
        table.setSelectionForeground(INK);
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer body = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                                     boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, false, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!sel) setBackground(row % 2 == 0 ? PAPER : new Color(0xF4F8F8));
                setForeground(INK);
                return this;
            }
        };
        DefaultTableCellRenderer head = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                                     boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBackground(TEAL); setForeground(Color.WHITE); setOpaque(true);
                setFont(BODY_BOLD);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, body);
        table.getTableHeader().setDefaultRenderer(head);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setReorderingAllowed(false);
        int[] widths = {40, 110, 170, 100, 150, 90, 60, 80, 90};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(LINE));
        sp.getViewport().setBackground(PAPER);

        RoundButton cancel = new RoundButton("Cancel selected booking", BRICK);
        cancel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a booking first."); return; }
            int id = (Integer) tableModel.getValueAt(row, 0);
            bookingManager.cancelBooking(id);
            refreshTable(); refreshProfile(); updateHeader();
        });

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 12));
        south.setOpaque(false);
        south.add(cancel);

        JPanel box = new JPanel(new BorderLayout());
        box.setOpaque(false);
        box.add(sp, BorderLayout.CENTER);
        box.add(south, BorderLayout.SOUTH);
        page.add(box, BorderLayout.CENTER);
        return page;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Booking b : bookingManager.getBookings()) {
            tableModel.addRow(new Object[]{b.getId(), b.getCustomerName(),
                    b.getFlightFrom() + " -> " + b.getFlightTo(), b.getDate(),
                    b.getTravelPackage().getName(), b.getAccommodation().getType(), b.getNights(),
                    String.format("%.2f", b.getDiscount()), String.format("%.2f", b.getTotal())});
        }
    }

    // =====================================================================
    //  Helpers
    // =====================================================================
    private JPanel pageWrapper(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(SAND);
        page.setBorder(BorderFactory.createEmptyBorder(22, 30, 24, 30));
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(HEADING); t.setForeground(INK);
        JLabel s = new JLabel(subtitle);
        s.setFont(BODY); s.setForeground(MUTED);
        head.add(t); head.add(Box.createVerticalStrut(2)); head.add(s);
        page.add(head, BorderLayout.NORTH);
        return page;
    }

    /** A titled group of fields, like a fieldset: thin line on top with a small teal caption. */
    private JPanel section(String title) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override public Dimension getMaximumSize() {   // don't stretch vertically inside BoxLayout
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINE),
                        "  " + title.toUpperCase() + "  ", TitledBorder.LEFT, TitledBorder.TOP, SMALL_BOLD, TEAL),
                BorderFactory.createEmptyBorder(8, 0, 16, 0)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private JPanel rowOf(JComponent... items) {
        JPanel r = new JPanel(new GridLayout(1, items.length, 14, 0));
        r.setOpaque(false);
        for (JComponent c : items) r.add(c);
        return r;
    }

    private JPanel labeled(String text, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        JLabel l = new JLabel(text);
        l.setFont(SMALL); l.setForeground(MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JTextField styleField(JTextField f) {
        f.setFont(BODY);
        f.setBackground(PAPER);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(8, 11, 8, 11)));
        f.setPreferredSize(new Dimension(f.getPreferredSize().width, 40));
        return f;
    }

    private <T> JComboBox<T> styleCombo(JComboBox<T> b) {
        b.setFont(BODY);
        b.setBackground(PAPER);
        b.setPreferredSize(new Dimension(b.getPreferredSize().width, 40));
        return b;
    }

    // ---------- Custom components ----------
    static class RoundButton extends JButton {
        private final Color base;
        private boolean over;

        RoundButton(String text, Color base) {
            super(text);
            this.base = base;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(BODY_BOLD);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { over = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { over = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(over ? base.darker() : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Top navigation tab: light text, orange underline when selected. */
    static class TabButton extends JButton {
        private boolean selected;

        TabButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(BODY_BOLD);
            setForeground(new Color(0xB9D7D9));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 18, 12, 18));
        }

        @Override public void setSelected(boolean s) {
            selected = s;
            setForeground(s ? Color.WHITE : new Color(0xB9D7D9));
            repaint();
        }
        @Override public boolean isSelected() { return selected; }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (selected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(ORANGE);
                g2.fillRect(10, getHeight() - 4, getWidth() - 20, 4);
                g2.dispose();
            }
        }
    }

    /** Small paper-plane icon drawn with Java2D. */
    static class PlaneIcon extends JComponent {
        PlaneIcon() { setPreferredSize(new Dimension(34, 30)); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(ORANGE);
            g2.fillPolygon(new int[]{2, 32, 21, 14}, new int[]{14, 2, 27, 17}, 4);
            g2.setColor(new Color(0xA96F35));
            g2.fillPolygon(new int[]{14, 21, 17}, new int[]{17, 27, 20}, 3);
            g2.dispose();
        }
    }

    /** Membership card with a teal gradient. */
    static class MemberCard extends JPanel {
        MemberCard() { setOpaque(false); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, TEAL_DARK, getWidth(), getHeight(), TEAL));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g2.setColor(new Color(255, 255, 255, 25));
            g2.fillOval(getWidth() - 90, -40, 150, 150);
            g2.dispose();
        }
    }

    /** Boarding-pass style panel: dashed outline and a perforation above the total. */
    static class Ticket extends JPanel {
        private final Component bottomRef;

        Ticket(Component bottomRef) {
            this.bottomRef = bottomRef;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(PAPER);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
            g2.setColor(LINE);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{6f, 4f}, 0f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

            int y = bottomRef.getY() - 12;
            g2.drawLine(18, y, w - 18, y);
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(SAND);
            g2.fillOval(-10, y - 10, 20, 20);
            g2.fillOval(w - 10, y - 10, 20, 20);
            g2.dispose();
        }
    }
}