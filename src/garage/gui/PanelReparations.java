package garage.gui;

import garage.util.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Vector;

public class PanelReparations extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> comboFilterStatut; // Filtre statut
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public PanelReparations() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245)); // Fond clair

        // --- Table Setup ---
        tableModel = new DefaultTableModel(
                new String[] { "ID", "Véhicule", "Description", "Date entrée", "Date sortie", "Statut", "Coût" }, 0);
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Header stylé
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(60, 179, 113));
        table.getTableHeader().setForeground(Color.WHITE);

        // Colonne coût alignée à droite
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(6).setCellRenderer(rightRenderer);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Buttons Panel ---
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.setBackground(new Color(245, 245, 245));
        buttons.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnAdd = createButton("Ajouter", new Color(30, 144, 255));
        JButton btnEdit = createButton("Modifier", new Color(255, 165, 0));
        JButton btnDelete = createButton("Supprimer", new Color(220, 20, 60));
        // *******************************************************************************
        // */
        btnAdd.addActionListener(e -> addReparation());
        btnEdit.addActionListener(e -> editReparation());
        btnDelete.addActionListener(e -> deleteReparation());

        // Filtre statut
        comboFilterStatut = new JComboBox<>(new String[] { "Toutes", "En cours", "Termine" });
        comboFilterStatut.addActionListener(e -> filterByStatut());

        buttons.add(btnAdd);
        buttons.add(btnEdit);
        buttons.add(btnDelete);
        buttons.add(comboFilterStatut);

        add(buttons, BorderLayout.SOUTH);

        refreshTable();
    }

    // --- Méthode création boutons stylés ---
    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        // Shadow
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 50));
                g2.fillRoundRect(2, 3, c.getWidth() - 5, c.getHeight() - 5, 12, 12);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, c.getWidth() - 4, c.getHeight() - 4, 12, 12);
                super.paint(g2, c);
                g2.dispose();
            }
        });

        // Hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(bgColor.brighter());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });

        return btn;
    }

    // --- Rafraîchir tableau ---
    private void refreshTable() {
        tableModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT r.id_reparation, v.immatriculation, r.description, r.date_entree, r.date_sortie, r.statut, r.cout "
                    +
                    "FROM reparations r LEFT JOIN Vehicules v ON v.id_vehicule = r.id_vehicule " +
                    "ORDER BY r.date_sortie DESC";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            java.sql.Date today = new java.sql.Date(System.currentTimeMillis());

            while (rs.next()) {

                int idReparation = rs.getInt("id_reparation");
                String imm = rs.getString("immatriculation");
                String description = rs.getString("description");
                String dateEntree = rs.getString("date_entree");
                String dateSortie = rs.getString("date_sortie");
                String statut = rs.getString("statut");
                double cout = rs.getDouble("cout");

                // --- Calcul automatique du statut pour affichage ---
                String statutAffichage;
                if ("Termine".equals(statut)) {
                    statutAffichage = "Terminé"; // confirmé par l'utilisateur
                } else if (dateSortie != null && !dateSortie.isEmpty()) {
                    java.sql.Date dSortie = java.sql.Date.valueOf(dateSortie);
                    if (dSortie.before(today)) {
                        statutAffichage = "En retard";
                    } else {
                        statutAffichage = "En cours";
                    }
                } else {
                    statutAffichage = "En cours"; // si pas de date de sortie
                }

                // --- Ajouter les lignes dans le tableau ---
                Vector<Object> row = new Vector<>();
                row.add(idReparation);
                row.add(imm);
                row.add(description);
                row.add(dateEntree != null ? dateEntree : "");
                row.add(dateSortie != null ? dateSortie : "");
                row.add(statutAffichage);
                row.add(String.format("%,.0f Ar", cout));

                tableModel.addRow(row);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
        }
    }

    private int getIdVehiculeByImmat(String imm) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn
                        .prepareStatement("SELECT id_vehicule FROM Vehicules WHERE immatriculation=?")) {
            ps.setString(1, imm);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt("id_vehicule");
        }
        return -1;
    }

    // --- Ajouter réparation ---
    private void addReparation() {
        JTextArea description = new JTextArea(3, 20);
        JTextField coutField = new JTextField();

        Vector<String> vehicules = new Vector<>();
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT immatriculation FROM Vehicules")) {
            while (rs.next())
                vehicules.add(rs.getString("immatriculation"));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur véhicules: " + e.getMessage());
            return;
        }
        JComboBox<String> comboVehicules = new JComboBox<>(vehicules);

        SpinnerDateModel dateEntreeModel = new SpinnerDateModel();
        JSpinner dateEntreeSpinner = new JSpinner(dateEntreeModel);
        dateEntreeSpinner.setEditor(new JSpinner.DateEditor(dateEntreeSpinner, "yyyy-MM-dd"));

        SpinnerDateModel dateSortieModel = new SpinnerDateModel();
        JSpinner dateSortieSpinner = new JSpinner(dateSortieModel);
        dateSortieSpinner.setEditor(new JSpinner.DateEditor(dateSortieSpinner, "yyyy-MM-dd"));

        JComboBox<String> comboStatut = new JComboBox<>(new String[] { "En cours", "Termine" });

        Object[] message = {
                "Véhicule:", comboVehicules,
                "Description:", new JScrollPane(description),
                "Date entrée:", dateEntreeSpinner,
                "Date sortie:", dateSortieSpinner,
                "Statut:", comboStatut,
                "Coût:", coutField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Ajouter Réparation", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                int idVehicule = getIdVehiculeByImmat((String) comboVehicules.getSelectedItem());
                try (Connection conn = DBConnection.getConnection();
                        PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO reparations(id_vehicule, description, date_entree, date_sortie, statut, cout) VALUES(?,?,?,?,?,?)")) {
                    ps.setInt(1, idVehicule);
                    ps.setString(2, description.getText());
                    ps.setString(3, dateFormat.format(dateEntreeModel.getDate()));
                    ps.setString(4, dateFormat.format(dateSortieModel.getDate()));
                    ps.setString(5, (String) comboStatut.getSelectedItem());
                    ps.setDouble(6, Double.parseDouble(coutField.getText()));
                    ps.executeUpdate();
                }
                refreshTable();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }

    // --- Modifier réparation ---

    // Cette méthode permet de modifier les informations d'une réparation
    // sélectionnée dans la table
    private void editReparation() {
        // Récupérer l'index de la ligne sélectionnée dans le tableau
        int row = table.getSelectedRow();
        // Vérifier si aucune ligne n'est sélectionnée et afficher un message si c'est
        // le cas
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une réparation");
            return;
        }

        // Récupérer l'ID de la réparation à partir de la ligne sélectionnée
        int idReparation = (int) tableModel.getValueAt(row, 0);

        // Créer un JTextArea pré-rempli avec la description actuelle de la réparation
        JTextArea description = new JTextArea((String) tableModel.getValueAt(row, 2), 3, 20);

        // Récupérer le coût actuel, supprimer les caractères non numériques pour
        // pouvoir convertir en double
        String coutText = tableModel.getValueAt(row, 6).toString();
        coutText = coutText.replaceAll("[^0-9.]", "");
        JTextField coutField = new JTextField(coutText);

        // Charger la liste des véhicules depuis la base pour le JComboBox
        Vector<String> vehicules = new Vector<>();
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT immatriculation FROM Vehicules")) {
            while (rs.next())
                vehicules.add(rs.getString("immatriculation"));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            return;
        }

        // Créer un JComboBox avec les véhicules et sélectionner celui correspondant à
        // la réparation
        JComboBox<String> comboVehicules = new JComboBox<>(vehicules);
        comboVehicules.setSelectedItem(tableModel.getValueAt(row, 1));

        // Créer un JSpinner pour la date d'entrée et définir le format "yyyy-MM-dd"
        SpinnerDateModel dateEntreeModel = new SpinnerDateModel();
        JSpinner dateEntreeSpinner = new JSpinner(dateEntreeModel);
        dateEntreeSpinner.setEditor(new JSpinner.DateEditor(dateEntreeSpinner, "yyyy-MM-dd"));
        dateEntreeSpinner.setValue(java.sql.Date.valueOf((String) tableModel.getValueAt(row, 3)));

        // Créer un JSpinner pour la date de sortie et définir le format "yyyy-MM-dd"
        SpinnerDateModel dateSortieModel = new SpinnerDateModel();
        JSpinner dateSortieSpinner = new JSpinner(dateSortieModel);
        dateSortieSpinner.setEditor(new JSpinner.DateEditor(dateSortieSpinner, "yyyy-MM-dd"));
        dateSortieSpinner.setValue(java.sql.Date.valueOf((String) tableModel.getValueAt(row, 4)));

        // Créer un JComboBox pour le statut de la réparation et sélectionner le statut
        // actuel
        JComboBox<String> comboStatut = new JComboBox<>(new String[] { "En cours", "Termine" });
        comboStatut.setSelectedItem(tableModel.getValueAt(row, 5));

        // Construire le panneau avec tous les champs pour la boîte de dialogue
        Object[] message = {
                "Véhicule:", comboVehicules,
                "Description:", new JScrollPane(description),
                "Date entrée:", dateEntreeSpinner,
                "Date sortie:", dateSortieSpinner,
                "Statut:", comboStatut,
                "Coût:", coutField
        };

        // Afficher la boîte de dialogue pour modifier la réparation
        int option = JOptionPane.showConfirmDialog(this, message, "Modifier Réparation", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                // Récupérer l'ID du véhicule sélectionné depuis le JComboBox
                int idVehicule = getIdVehiculeByImmat((String) comboVehicules.getSelectedItem());
                try (Connection conn = DBConnection.getConnection();
                        PreparedStatement ps = conn.prepareStatement(
                                "UPDATE reparations SET id_vehicule=?, description=?, date_entree=?, date_sortie=?, statut=?, cout=? WHERE id_reparation=?")) {
                    // Remplir les paramètres de la requête avec les nouvelles valeurs saisies
                    ps.setInt(1, idVehicule);
                    ps.setString(2, description.getText());
                    ps.setString(3, dateFormat.format(dateEntreeModel.getDate()));
                    ps.setString(4, dateFormat.format(dateSortieSpinner.getValue()));
                    ps.setString(5, (String) comboStatut.getSelectedItem());

                    // Convertir le coût en double après avoir nettoyé les caractères non numériques
                    String coutInput = coutField.getText().replaceAll("[^0-9.]", "");
                    ps.setDouble(6, Double.parseDouble(coutInput));

                    // ID de la réparation à mettre à jour
                    ps.setInt(7, idReparation);
                    // Exécuter la mise à jour dans la base de données
                    ps.executeUpdate();
                }
                // Rafraîchir la table pour refléter les modifications
                refreshTable();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }

    // --- Supprimer réparation ---
    private void deleteReparation() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une réparation");
            return;
        }

        int idReparation = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Supprimer cette réparation ?", "Confirmation",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement("DELETE FROM reparations WHERE id_reparation=?")) {
                ps.setInt(1, idReparation);
                ps.executeUpdate();
                refreshTable();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
            }
        }
    }

    // --- Filtrer par statut ---
    // Cette méthode filtre les lignes de la table en fonction du statut sélectionné
    // dans le comboBox
    private void filterByStatut() {
        // Récupérer l'élément sélectionné dans le comboBox des statuts
        String selected = (String) comboFilterStatut.getSelectedItem();

        // Si "Toutes" est sélectionné, on recharge toutes les lignes sans filtrer
        if (selected.equals("Toutes")) {
            refreshTable(); // recharge l'intégralité des données dans la table
            return; // sortir de la méthode
        }

        // Vider le tableau avant de charger les résultats filtrés
        tableModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) { // Se connecter à la base de données
            // Requête SQL pour récupérer les réparations correspondant au statut
            // sélectionné
            String sql = "SELECT r.id_reparation, v.immatriculation, r.description, r.date_entree, r.date_sortie, r.statut, r.cout "
                    +
                    "FROM reparations r LEFT JOIN Vehicules v ON v.id_vehicule = r.id_vehicule " +
                    "WHERE r.statut = ?";
            PreparedStatement ps = conn.prepareStatement(sql); // Préparer la requête SQL
            ps.setString(1, selected); // Remplacer le paramètre ? par le statut sélectionné
            ResultSet rs = ps.executeQuery(); // Exécuter la requête

            // Parcourir les résultats et ajouter chaque ligne au modèle de la table
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id_reparation")); // ID de la réparation
                row.add(rs.getString("immatriculation")); // Immatriculation du véhicule
                row.add(rs.getString("description")); // Description de la réparation
                row.add(rs.getString("date_entree")); // Date d'entrée du véhicule
                row.add(rs.getString("date_sortie")); // Date de sortie du véhicule
                row.add(rs.getString("statut")); // Statut de la réparation
                row.add(rs.getDouble("cout")); // Coût de la réparation
                tableModel.addRow(row); // Ajouter la ligne dans la table
            }

        } catch (SQLException e) { // Gérer les erreurs SQL
            JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
        }
    }
}
