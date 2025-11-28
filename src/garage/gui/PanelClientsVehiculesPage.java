package garage.gui;

import garage.util.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter; // Pour le tri des tableaux
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class PanelClientsVehiculesPage extends JPanel {

    public PanelClientsVehiculesPage() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245)); // Couleur de fond claire

        // Onglets pour Clients et Véhicules
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Clients", new PanelClientsAvecTri()); // Tableau clients triable
        tabs.addTab("Véhicules", new PanelVehiculesAvecProprio()); // Tableau véhicules triable
        add(tabs, BorderLayout.CENTER);
    }

    // -----------------------------
    // PANEL CLIENTS AVEC TRI
    // -----------------------------
    static class PanelClientsAvecTri extends JPanel {

        private JTable table;
        private DefaultTableModel tableModel;
        private TableRowSorter<DefaultTableModel> sorter; // Pour activer le tri

        public PanelClientsAvecTri() {
            setLayout(new BorderLayout());
            setBackground(new Color(245, 245, 245));

            JLabel title = new JLabel("Gestion des Clients", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 20));
            title.setBorder(new EmptyBorder(10, 0, 10, 10));
            add(title, BorderLayout.NORTH);

            // ------------------- Colonnes -------------------
            tableModel = new DefaultTableModel(
                    new String[] { "ID", "Nom", "Prénom", "Téléphone", "Adresse" }, 0);

            table = new JTable(tableModel);
            table.setRowHeight(28);
            table.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
            table.getTableHeader().setBackground(new Color(60, 179, 113));
            table.getTableHeader().setForeground(Color.WHITE);

            // ----------------------- TRI -----------------------
            // Crée un TableRowSorter pour le modèle de la table afin d'activer le tri des
            // lignes
            sorter = new TableRowSorter<>(tableModel);

            // Associe le TableRowSorter au JTable pour que le tri soit effectif
            table.setRowSorter(sorter);

            // Définit un tri initial : ici, la colonne 1 ("Nom") sera triée par ordre
            // croissant
            sorter.setSortKeys(java.util.Collections.singletonList(
                    new RowSorter.SortKey(1, SortOrder.ASCENDING)));
            
              TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
              
              java.util.List<RowSorter.SortKey> sortKeys = new java.util.ArrayList<>();
              sortKeys.add(new RowSorter.SortKey(1, SortOrder.ASCENDING)); // Nom
              sortKeys.add(new RowSorter.SortKey(2, SortOrder.ASCENDING)); // Prénom
              sortKeys.add(new RowSorter.SortKey(3, SortOrder.ASCENDING)); // Téléphone
              sortKeys.add(new RowSorter.SortKey(4, SortOrder.ASCENDING)); // Adresse
              
              sorter.setSortKeys(sortKeys);
              table.setRowSorter(sorter);
             

            // Ajoute le tableau dans un JScrollPane pour permettre le défilement vertical
            // et horizontal
            // et place ce JScrollPane au centre du BorderLayout du panel
            add(new JScrollPane(table), BorderLayout.CENTER);

            // -------------------------------------------------------
            // AJOUT DES BOUTONS CLIENTS
            // -------------------------------------------------------
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
            buttons.setBackground(new Color(245, 245, 245));
            buttons.setBorder(new EmptyBorder(10, 10, 10, 10));

            JButton btnAdd = createButton("Ajouter", new Color(30, 144, 255));
            JButton btnEdit = createButton("Modifier", new Color(255, 165, 0));
            JButton btnDelete = createButton("Supprimer", new Color(220, 20, 60));
            /******************************************************* */
            btnAdd.addActionListener(e -> addClient());
            btnEdit.addActionListener(e -> editClient());
            btnDelete.addActionListener(e -> deleteClient());

            buttons.add(btnAdd);
            buttons.add(btnEdit);
            buttons.add(btnDelete);

            add(buttons, BorderLayout.SOUTH);

            refreshTable(); // Charger les données clients
        }

        // --- Méthode pour créer un bouton stylé ---
        private JButton createButton(String text, Color bgColor) {
            JButton btn = new JButton(text);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btn.setBackground(bgColor);
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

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

        // Charger les clients depuis la base
        private void refreshTable() {
            tableModel.setRowCount(0);
            try (Connection conn = DBConnection.getConnection();
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(
                            "SELECT id_client, nom, prenom, telephone, adresse FROM Clients")) {

                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("id_client"));
                    row.add(rs.getString("nom"));
                    row.add(rs.getString("prenom"));
                    row.add(rs.getString("telephone"));
                    row.add(rs.getString("adresse"));
                    tableModel.addRow(row);
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
            }

            if (sorter != null)
                sorter.sort();
        }

        // -------------------------------------------------------
        // FONCTIONS CRUD CLIENTS
        // -------------------------------------------------------

        private void addClient() {
            JTextField nom = new JTextField();
            JTextField prenom = new JTextField();
            JTextField tel = new JTextField();
            JTextField adresse = new JTextField();

            Object[] message = {
                    "Nom:", nom,
                    "Prénom:", prenom,
                    "Téléphone:", tel,
                    "Adresse:", adresse
            };

            if (JOptionPane.showConfirmDialog(this, message, "Ajouter Client",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

                try (Connection conn = DBConnection.getConnection();
                        PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO Clients(nom, prenom, telephone, adresse) VALUES(?,?,?,?)")) {

                    ps.setString(1, nom.getText());
                    ps.setString(2, prenom.getText());
                    ps.setString(3, tel.getText());
                    ps.setString(4, adresse.getText());
                    ps.executeUpdate();

                    refreshTable();
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
                }
            }
        }

        private void editClient() {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un client");
                return;
            }

            int id = (int) tableModel.getValueAt(row, 0);

            JTextField nom = new JTextField((String) tableModel.getValueAt(row, 1));
            JTextField prenom = new JTextField((String) tableModel.getValueAt(row, 2));
            JTextField tel = new JTextField((String) tableModel.getValueAt(row, 3));
            JTextField adresse = new JTextField((String) tableModel.getValueAt(row, 4));

            Object[] message = {
                    "Nom:", nom,
                    "Prénom:", prenom,
                    "Téléphone:", tel,
                    "Adresse:", adresse
            };

            if (JOptionPane.showConfirmDialog(this, message, "Modifier Client",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

                try (Connection conn = DBConnection.getConnection();
                        PreparedStatement ps = conn.prepareStatement(
                                "UPDATE Clients SET nom=?, prenom=?, telephone=?, adresse=? WHERE id_client=?")) {

                    ps.setString(1, nom.getText());
                    ps.setString(2, prenom.getText());
                    ps.setString(3, tel.getText());
                    ps.setString(4, adresse.getText());
                    ps.setInt(5, id);

                    ps.executeUpdate();
                    refreshTable();

                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
                }
            }
        }

        private void deleteClient() {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un client");
                return;
            }

            int id = (int) tableModel.getValueAt(row, 0);

            if (JOptionPane.showConfirmDialog(this, "Supprimer ce client ?", "Confirmation",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {

                try (Connection conn = DBConnection.getConnection();
                        PreparedStatement ps = conn.prepareStatement("DELETE FROM Clients WHERE id_client=?")) {

                    ps.setInt(1, id);
                    ps.executeUpdate();
                    refreshTable();

                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
                }
            }
        }
    }

    // -----------------------------
    // PANEL VÉHICULES AVEC PROPRIÉTAIRE
    // -----------------------------
    static class PanelVehiculesAvecProprio extends JPanel {

        private JTable table;
        private DefaultTableModel tableModel;
        private TableRowSorter<DefaultTableModel> sorter; // Pour activer le tri*******************************

        public PanelVehiculesAvecProprio() {
            setLayout(new BorderLayout());
            setBackground(new Color(245, 245, 245));

            JLabel title = new JLabel("Gestion des Véhicules", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 20));
            title.setBorder(new EmptyBorder(10, 0, 10, 0));
            add(title, BorderLayout.NORTH);

            tableModel = new DefaultTableModel(
                    new String[] { "Immatriculation", "Marque", "Modèle", "Année", "Propriétaire" }, 0);
            table = new JTable(tableModel);
            table.setRowHeight(28);
            table.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
            table.getTableHeader().setBackground(new Color(60, 179, 113));
            table.getTableHeader().setForeground(Color.WHITE);

            // Alignement colonne Année à droite
            DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
            rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
            table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

            // ----------------------- TRI -----------------------**********
            sorter = new TableRowSorter<>(tableModel);
            table.setRowSorter(sorter);
            // // Tri initial sur la colonne "Année" du plus récent au plus ancien
            sorter.setSortKeys(java.util.Collections.singletonList(
                    new RowSorter.SortKey(3, SortOrder.DESCENDING)));

            add(new JScrollPane(table), BorderLayout.CENTER);

            refreshTable(); // Charger les données véhicules

            // Panel des boutons
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
            buttons.setBackground(new Color(245, 245, 245));
            buttons.setBorder(new EmptyBorder(10, 10, 10, 10));

            JButton btnAdd = createButton("Ajouter", new Color(30, 144, 255));
            JButton btnEdit = createButton("Modifier", new Color(255, 165, 0));
            JButton btnDelete = createButton("Supprimer", new Color(220, 20, 60));

            btnAdd.addActionListener(e -> addVehicule());
            btnEdit.addActionListener(e -> editVehicule());
            btnDelete.addActionListener(e -> deleteVehicule());

            buttons.add(btnAdd);
            buttons.add(btnEdit);
            buttons.add(btnDelete);
            add(buttons, BorderLayout.SOUTH);
        }

        // --- Méthode pour créer un bouton stylé ---
        private JButton createButton(String text, Color bgColor) {
            JButton btn = new JButton(text);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btn.setBackground(bgColor);
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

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

        // --- Charger les véhicules avec le nom complet du propriétaire ---
        private void refreshTable() {
            tableModel.setRowCount(0); // Vider le tableau
            try (Connection conn = DBConnection.getConnection();
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(
                            "SELECT v.immatriculation, v.marque, v.modele, v.annee, " +
                                    "c.nom || ' ' || c.prenom AS proprietaire " +
                                    "FROM Vehicules v " +
                                    "JOIN Clients c ON v.id_proprietaire = c.id_client")) {

                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getString("immatriculation"));
                    row.add(rs.getString("marque"));
                    row.add(rs.getString("modele"));
                    row.add(rs.getInt("annee"));
                    row.add(rs.getString("proprietaire"));
                    tableModel.addRow(row);
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
            }

            // Réappliquer le tri après rafraîchissement
            if (sorter != null)
                sorter.sort();
        }

        // --- Récupérer l'ID client à partir du nom complet ---
        private int getClientIdByFullName(String fullName) throws SQLException {
            try (Connection conn = DBConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement(
                            "SELECT id_client FROM Clients WHERE nom || ' ' || prenom = ?")) {
                ps.setString(1, fullName);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next())
                        return rs.getInt("id_client");
                }
            }
            return -1; // Client non trouvé
        }

        // --- Récupérer l'ID véhicule à partir de l'immatriculation ---
        private int getIdVehiculeByImmat(String imm) throws SQLException {
            try (Connection conn = DBConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement(
                            "SELECT id_vehicule FROM Vehicules WHERE immatriculation=?")) {
                ps.setString(1, imm);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next())
                        return rs.getInt("id_vehicule");
                }
            }
            return -1; // Véhicule non trouvé
        }

        // --- Ajouter un véhicule ---
        private void addVehicule() {
            JTextField imm = new JTextField();
            JTextField marque = new JTextField();
            JTextField modele = new JTextField();
            JTextField annee = new JTextField();

            // Récupérer la liste des clients
            Vector<String> clients = new Vector<>();
            try (Connection conn = DBConnection.getConnection();
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(
                            "SELECT nom || ' ' || prenom AS fullName FROM Clients")) {
                while (rs.next())
                    clients.add(rs.getString("fullName"));
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur chargement clients: " + e.getMessage());
                return;
            }

            JComboBox<String> comboClients = new JComboBox<>(clients);

            Object[] message = {
                    "Immatriculation:", imm,
                    "Marque:", marque,
                    "Modèle:", modele,
                    "Année:", annee,
                    "Propriétaire:", comboClients
            };

            int option = JOptionPane.showConfirmDialog(this, message, "Ajouter Véhicule", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                try {
                    int clientId = getClientIdByFullName((String) comboClients.getSelectedItem());
                    if (clientId == -1) {
                        JOptionPane.showMessageDialog(this, "Client invalide !");
                        return;
                    }

                    try (Connection conn = DBConnection.getConnection();
                            PreparedStatement ps = conn.prepareStatement(
                                    "INSERT INTO Vehicules(immatriculation, marque, modele, annee, id_proprietaire) VALUES(?,?,?,?,?)")) {

                        ps.setString(1, imm.getText());
                        ps.setString(2, marque.getText());
                        ps.setString(3, modele.getText());
                        ps.setInt(4, Integer.parseInt(annee.getText()));
                        ps.setInt(5, clientId);

                        ps.executeUpdate();
                        refreshTable();
                    }

                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Année invalide !");
                }
            }
        }

        // --- Modifier un véhicule ---
        private void editVehicule() {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un véhicule");
                return;
            }

            String imm = (String) tableModel.getValueAt(row, 0);
            JTextField immField = new JTextField(imm);

            JTextField marque = new JTextField((String) tableModel.getValueAt(row, 1));
            JTextField modele = new JTextField((String) tableModel.getValueAt(row, 2));
            JTextField annee = new JTextField(String.valueOf(tableModel.getValueAt(row, 3)));

            // Liste des clients
            Vector<String> clients = new Vector<>();
            try (Connection conn = DBConnection.getConnection();
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(
                            "SELECT nom || ' ' || prenom AS fullName FROM Clients")) {
                while (rs.next())
                    clients.add(rs.getString("fullName"));
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur SQL clients: " + e.getMessage());
                return;
            }

            JComboBox<String> comboClients = new JComboBox<>(clients);
            comboClients.setSelectedItem((String) tableModel.getValueAt(row, 4));

            Object[] message = {
                    "Immatriculation:", immField,
                    "Marque:", marque,
                    "Modèle:", modele,
                    "Année:", annee,
                    "Propriétaire:", comboClients
            };

            int option = JOptionPane.showConfirmDialog(this, message, "Modifier Véhicule",
                    JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                try {
                    int clientId = getClientIdByFullName((String) comboClients.getSelectedItem());
                    if (clientId == -1) {
                        JOptionPane.showMessageDialog(this, "Client invalide !");
                        return;
                    }

                    int idVehicule = getIdVehiculeByImmat(imm);

                    try (Connection conn = DBConnection.getConnection();
                            PreparedStatement ps = conn.prepareStatement(
                                    "UPDATE Vehicules SET immatriculation=?, marque=?, modele=?, annee=?, id_proprietaire=? WHERE id_vehicule=?")) {

                        ps.setString(1, immField.getText());
                        ps.setString(2, marque.getText());
                        ps.setString(3, modele.getText());
                        ps.setInt(4, Integer.parseInt(annee.getText()));
                        ps.setInt(5, clientId);
                        ps.setInt(6, idVehicule);

                        ps.executeUpdate();
                        refreshTable();
                    }

                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Année invalide !");
                }
            }
        }

        // --- Supprimer un véhicule ---
        private void deleteVehicule() {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un véhicule");
                return;
            }

            String imm = (String) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Supprimer ce véhicule ?", "Confirmation",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DBConnection.getConnection();
                        PreparedStatement ps = conn.prepareStatement(
                                "DELETE FROM Vehicules WHERE immatriculation=?")) {
                    ps.setString(1, imm);
                    ps.executeUpdate();
                    refreshTable();
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
                }
            }
        }
    }

}
