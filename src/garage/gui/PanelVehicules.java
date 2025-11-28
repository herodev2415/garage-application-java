package garage.gui;

import garage.util.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
// import javax.swing.table.DefaultTableCellRenderer;**************
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Vector;

public class PanelVehicules extends JPanel {

    private JTable table; // Tableau pour afficher les véhicules
    private DefaultTableModel tableModel; // Modèle de données du tableau
    private TableRowSorter<DefaultTableModel> sorter; // Tri automatique pour le tableau

    public PanelVehicules() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245)); // Couleur de fond claire

        // Titre de la section
        JLabel titleLabel = new JLabel("Gestion des Véhicules", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setBorder(new EmptyBorder(10, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Création du modèle de tableau avec les colonnes
        tableModel = new DefaultTableModel(
                new String[] { "Immatriculation", "Marque", "Modèle", "Année", "Propriétaire ID" }, 0);
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Style de l'entête du tableau
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(60, 179, 113));
        table.getTableHeader().setForeground(Color.WHITE);

        // // ----------------------- TRIAGE
        // -----------------------**********************
        // // Initialiser le TableRowSorter une seule fois pour le tableau
        // sorter = new TableRowSorter<>(tableModel);
        // table.setRowSorter(sorter); // Associer le tri au JTable
        // // -----------------------------------------------------

        // // Aligner la colonne "Année" à droite
        // DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        // rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        // table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        // // Ajouter le tableau dans un scroll pane
        // add(new JScrollPane(table), BorderLayout.CENTER);

        // // Charger les données depuis la base de données
        // refreshTable();

        // Panel pour les boutons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.setBackground(new Color(245, 245, 245));
        buttons.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Création des boutons Ajouter, Modifier, Supprimer
        JButton btnAdd = createButton("Ajouter", new Color(30, 144, 255));
        JButton btnEdit = createButton("Modifier", new Color(255, 165, 0));
        JButton btnDelete = createButton("Supprimer", new Color(220, 20, 60));

        // Ajouter les actions aux boutons
        btnAdd.addActionListener(e -> addVehicule());
        btnEdit.addActionListener(e -> editVehicule());
        btnDelete.addActionListener(e -> deleteVehicule());

        buttons.add(btnAdd);
        buttons.add(btnEdit);
        buttons.add(btnDelete);

        add(buttons, BorderLayout.SOUTH);
    }

    // Méthode pour créer un bouton stylisé
    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        // Effet visuel au survol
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

    // Rafraîchir le tableau depuis la base de données
    private void refreshTable() {
        tableModel.setRowCount(0); // Vider le tableau avant de le remplir

        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM Vehicules"); // Récupérer tous les véhicules
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("immatriculation"));
                row.add(rs.getString("marque"));
                row.add(rs.getString("modele"));
                row.add(rs.getInt("annee")); // Integer → tri correct pour colonne numérique
                row.add(rs.getInt("id_proprietaire"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
        }

        // ----------------------- TRIAGE -----------------------
        // Optionnel : définir un tri initial par "Marque" (colonne 1)
        ArrayList<RowSorter.SortKey> sortKeys = new ArrayList<>();
        sortKeys.add(new RowSorter.SortKey(1, SortOrder.ASCENDING));
        sorter.setSortKeys(sortKeys);
        sorter.sort();
        // -----------------------------------------------------
    }

    // Ajouter un véhicule
    private void addVehicule() {
        JTextField imm = new JTextField();
        JTextField marque = new JTextField();
        JTextField modele = new JTextField();
        JTextField annee = new JTextField();
        JTextField propId = new JTextField();
        Object[] message = {
                "Immatriculation:", imm,
                "Marque:", marque,
                "Modèle:", modele,
                "Année:", annee,
                "ID Propriétaire:", propId
        };
        int option = JOptionPane.showConfirmDialog(this, message, "Ajouter Véhicule", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO Vehicules(immatriculation, marque, modele, annee, id_proprietaire) VALUES(?,?,?,?,?)");
                ps.setString(1, imm.getText());
                ps.setString(2, marque.getText());
                ps.setString(3, modele.getText());
                ps.setInt(4, Integer.parseInt(annee.getText()));
                ps.setInt(5, Integer.parseInt(propId.getText()));
                ps.executeUpdate();
                refreshTable(); // Rafraîchir le tableau après ajout
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }

    // Modifier un véhicule existant
    private void editVehicule() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un véhicule");
            return;
        }

        String imm = (String) tableModel.getValueAt(row, 0); // Immatriculation (clé)
        JTextField marque = new JTextField((String) tableModel.getValueAt(row, 1));
        JTextField modele = new JTextField((String) tableModel.getValueAt(row, 2));
        JTextField annee = new JTextField(String.valueOf(tableModel.getValueAt(row, 3)));
        JTextField propId = new JTextField(String.valueOf(tableModel.getValueAt(row, 4)));
        Object[] message = {
                "Marque:", marque,
                "Modèle:", modele,
                "Année:", annee,
                "ID Propriétaire:", propId
        };
        int option = JOptionPane.showConfirmDialog(this, message, "Modifier Véhicule", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE Vehicules SET marque=?, modele=?, annee=?, id_proprietaire=? WHERE immatriculation=?");
                ps.setString(1, marque.getText());
                ps.setString(2, modele.getText());
                ps.setInt(3, Integer.parseInt(annee.getText()));
                ps.setInt(4, Integer.parseInt(propId.getText()));
                ps.setString(5, imm);
                ps.executeUpdate();
                refreshTable(); // Rafraîchir le tableau après modification
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }

    // Supprimer un véhicule
    private void deleteVehicule() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un véhicule");
            return;
        }

        String imm = (String) tableModel.getValueAt(row, 0); // Immatriculation
        int confirm = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment supprimer ?", "Confirmer",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM Vehicules WHERE immatriculation=?");
                ps.setString(1, imm);
                ps.executeUpdate();
                refreshTable(); // Rafraîchir le tableau après suppression
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }
}
