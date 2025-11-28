package garage.gui;

import garage.util.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.text.FieldPosition;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

public class PanelHistorique extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private final NumberFormat currencyFormat = new NumberFormat() {
        @Override
        public StringBuffer format(double value, StringBuffer buffer, FieldPosition pos) {
            buffer.append(String.format("%,.0f Ar", value));
            return buffer;
        }

        @Override
        public StringBuffer format(long value, StringBuffer buffer, FieldPosition pos) {
            buffer.append(String.format("%,d Ar", value));
            return buffer;
        }

        @Override
        public Number parse(String source, ParsePosition pos) {
            return null; // pas besoin
        }
    };

    public PanelHistorique() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // --- Table Setup ---
        tableModel = new DefaultTableModel(
                new String[] { "ID", "Immatriculation", "Nom Client", "Description", "Statut", "Date Entrée",
                        "Date Sortie", "Coût" },
                0);
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(60, 179, 113));
        table.getTableHeader().setForeground(Color.WHITE);

        // Rendu pour la colonne Coût (alignement à droite)
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(7).setCellRenderer(rightRenderer);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Buttons Panel ---
        JPanel buttons = new JPanel();
        buttons.setBackground(new Color(245, 245, 245));
        buttons.setBorder(new EmptyBorder(10, 10, 10, 10));
        buttons.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        JButton btnSearch = createButton("Recherche avancée", new Color(30, 144, 255));
        btnSearch.addActionListener(e -> searchByDatesOrClient());

        JButton btnRefresh = createButton("Actualiser \u27F3", new Color(60, 179, 113));
        btnRefresh.addActionListener(e -> refreshTable());

        buttons.add(btnSearch);
        buttons.add(btnRefresh);
        add(buttons, BorderLayout.SOUTH);

        // --- Champ recherche rapide par téléphone ---
        JTextField telField = new JTextField(15);
        telField.setToolTipText("Rechercher par téléphone en direct");
        buttons.add(new JLabel("Téléphone:"));
        buttons.add(telField);

        // Ajout DocumentListener pour recherche instantanée
        telField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void updateTable() {
                String tel = telField.getText().trim().replaceAll("[^0-9]", "");
                searchByTelephone(tel);
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                updateTable();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                updateTable();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                updateTable();
            }
        });

        // Chargement initial
        refreshTable();
    }

    // Création bouton stylé avec hover et shadow
    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Ombre
                g2.setColor(new Color(0, 0, 0, 50));
                g2.fillRoundRect(2, 3, c.getWidth() - 5, c.getHeight() - 5, 12, 12);

                // Fond du bouton
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, c.getWidth() - 4, c.getHeight() - 4, 12, 12);

                super.paint(g2, c);
                g2.dispose();
            }
        });

        // Hover
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bgColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });

        return btn;
    }

    // Rafraîchir le tableau depuis historique + toutes réparations et clients
    private void refreshTable() {
        tableModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT r.id_reparation, v.immatriculation, c.nom || ' ' || c.prenom AS nom_client, " +
                    "r.description, r.statut, r.date_entree, r.date_sortie, r.cout " +
                    "FROM Clients c " +
                    "LEFT JOIN Vehicules v ON v.id_proprietaire = c.id_client " +
                    "LEFT JOIN Reparations r ON r.id_vehicule = v.id_vehicule " +
                    "ORDER BY r.date_sortie DESC";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getObject("id_reparation") != null ? rs.getInt("id_reparation") : "");
                row.add(rs.getString("immatriculation") != null ? rs.getString("immatriculation") : "");
                row.add(rs.getString("nom_client") != null ? rs.getString("nom_client") : "");
                row.add(rs.getString("description") != null ? rs.getString("description") : "");
                row.add(rs.getString("statut") != null ? rs.getString("statut") : "");
                row.add(rs.getString("date_entree") != null ? rs.getString("date_entree") : "");
                row.add(rs.getString("date_sortie") != null ? rs.getString("date_sortie") : "");
                row.add(rs.getObject("cout") != null ? currencyFormat.format(rs.getDouble("cout")) : "");
                tableModel.addRow(row);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
        }
    }

    // Fonction recherche par téléphone en direct
    private void searchByTelephone(String tel) {
        tableModel.setRowCount(0);
        if (tel.isEmpty())
            return; // pas de recherche si vide

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT r.id_reparation, v.immatriculation, c.nom || ' ' || c.prenom AS nom_client, " +
                    "r.description, r.statut, r.date_entree, r.date_sortie, r.cout " +
                    "FROM Clients c " +
                    "LEFT JOIN Vehicules v ON v.id_proprietaire = c.id_client " +
                    "LEFT JOIN Reparations r ON r.id_vehicule = v.id_vehicule " +
                    "WHERE REPLACE(REPLACE(c.telephone, ' ', ''), '-', '') LIKE ? " +
                    "ORDER BY r.date_sortie DESC";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + tel + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getObject("id_reparation") != null ? rs.getInt("id_reparation") : "");
                row.add(rs.getString("immatriculation") != null ? rs.getString("immatriculation") : "");
                row.add(rs.getString("nom_client") != null ? rs.getString("nom_client") : "");
                row.add(rs.getString("description") != null ? rs.getString("description") : "");
                row.add(rs.getString("statut") != null ? rs.getString("statut") : "");
                row.add(rs.getString("date_entree") != null ? rs.getString("date_entree") : "");
                row.add(rs.getString("date_sortie") != null ? rs.getString("date_sortie") : "");
                row.add(rs.getObject("cout") != null ? currencyFormat.format(rs.getDouble("cout")) : "");
                tableModel.addRow(row);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
        }
    }

    // --- Recherche avancée incluant téléphone normalisé ---
    private void searchByDatesOrClient() {
        SpinnerDateModel startDateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        JSpinner startDateSpinner = new JSpinner(startDateModel);
        startDateSpinner.setEditor(new JSpinner.DateEditor(startDateSpinner, "yyyy-MM-dd"));

        SpinnerDateModel endDateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        JSpinner endDateSpinner = new JSpinner(endDateModel);
        endDateSpinner.setEditor(new JSpinner.DateEditor(endDateSpinner, "yyyy-MM-dd"));

        JTextField immField = new JTextField(15);
        JTextField clientField = new JTextField(15);
        JTextField telField = new JTextField(15);

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("Date sortie (Début):"));
        panel.add(startDateSpinner);
        panel.add(new JLabel("Date sortie (Fin):"));
        panel.add(endDateSpinner);
        panel.add(new JLabel("Immatriculation (facultatif):"));
        panel.add(immField);
        panel.add(new JLabel("Nom/Prénom client (facultatif):"));
        panel.add(clientField);
        panel.add(new JLabel("Téléphone (facultatif):"));
        panel.add(telField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Recherche avancée", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION)
            return;

        String dateStart = dateFormat.format(startDateModel.getDate());
        String dateEnd = dateFormat.format(endDateModel.getDate());
        String imm = immField.getText().trim();
        String client = clientField.getText().trim();
        String tel = telField.getText().trim().replaceAll("[^0-9]", ""); // Nettoyage du numéro

        tableModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {

            StringBuilder sql = new StringBuilder(
                    "SELECT r.id_reparation, v.immatriculation, c.nom || ' ' || c.prenom AS nom_client, " +
                            "r.description, r.statut, r.date_entree, r.date_sortie, r.cout " +
                            "FROM Clients c " +
                            "LEFT JOIN Vehicules v ON v.id_proprietaire = c.id_client " +
                            "LEFT JOIN Reparations r ON r.id_vehicule = v.id_vehicule " +
                            "WHERE 1=1");

            if (!imm.isEmpty())
                sql.append(" AND v.immatriculation LIKE ?");
            if (!client.isEmpty())
                sql.append(" AND (c.nom LIKE ? OR c.prenom LIKE ?)");
            if (!tel.isEmpty())
                sql.append(" AND REPLACE(REPLACE(c.telephone, ' ', ''), '-', '') LIKE ?");
            if (!dateStart.isEmpty() && !dateEnd.isEmpty())
                sql.append(" AND (r.date_sortie BETWEEN ? AND ?)");

            sql.append(" ORDER BY r.date_sortie DESC");

            PreparedStatement ps = conn.prepareStatement(sql.toString());
            int paramIndex = 1;
            if (!imm.isEmpty())
                ps.setString(paramIndex++, "%" + imm + "%");
            if (!client.isEmpty()) {
                ps.setString(paramIndex++, "%" + client + "%");
                ps.setString(paramIndex++, "%" + client + "%");
            }
            if (!tel.isEmpty())
                ps.setString(paramIndex++, "%" + tel + "%");
            if (!dateStart.isEmpty() && !dateEnd.isEmpty()) {
                ps.setString(paramIndex++, dateStart);
                ps.setString(paramIndex++, dateEnd);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getObject("id_reparation") != null ? rs.getInt("id_reparation") : "");
                row.add(rs.getString("immatriculation") != null ? rs.getString("immatriculation") : "");
                row.add(rs.getString("nom_client") != null ? rs.getString("nom_client") : "");
                row.add(rs.getString("description") != null ? rs.getString("description") : "");
                row.add(rs.getString("statut") != null ? rs.getString("statut") : "");
                row.add(rs.getString("date_entree") != null ? rs.getString("date_entree") : "");
                row.add(rs.getString("date_sortie") != null ? rs.getString("date_sortie") : "");
                row.add(rs.getObject("cout") != null ? currencyFormat.format(rs.getDouble("cout")) : "");
                tableModel.addRow(row);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
        }
    }
}
