package garage.gui;

import garage.util.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
//import javax.swing.table.TableRowSorter;// POUR ACTIVER LE TRIAGE*********************************

import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class PanelClients extends JPanel {

    private JTable table; // Table pour afficher les clients
    private DefaultTableModel tableModel; // Modèle de données pour la table

    public PanelClients() {
        // Définir le layout principal du panel comme BorderLayout
        setLayout(new BorderLayout());

        // Définir la couleur de fond du panel (gris clair)
        setBackground(new Color(245, 245, 245));

        // --- Titre de la page ---
        JLabel titleLabel = new JLabel("Gestion des Clients", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20)); // Police du titre
        titleLabel.setBorder(new EmptyBorder(10, 0, 10, 0)); // Marge autour du titre
        add(titleLabel, BorderLayout.NORTH); // Ajouter le titre en haut du panel

        // --- Création du modèle de la table ---
        tableModel = new DefaultTableModel(
                new String[] { "ID", "Nom", "Prénom", "Téléphone", "Adresse", /* "sexe" */ }, 0);
        table = new JTable(tableModel);
        table.setRowHeight(28); // Hauteur des lignes
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Police du contenu

        // ----------------------- TRIAGE
        // -----------------------*********************************
        // Activer le tri automatique sur toutes les colonnes
    //      table.setAutoCreateRowSorter(true);

    //     // // // OPTIONNEL: tri initial sur la colonne "Nom" (colonne 1)
    //      TableRowSorter<DefaultTableModel> sorter = new
    //      TableRowSorter<>(tableModel);
    //      table.setRowSorter(sorter);
    //      ArrayList<RowSorter.SortKey> sortKeys = new ArrayList<>();
    //      sortKeys.add(new RowSorter.SortKey(1, SortOrder.DESCENDING)); // Trier par
    //     // // //Nom
    //  sorter.setSortKeys(sortKeys);
    //      sorter.sort();

        // --- Style des en-têtes de table ---
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(60, 179, 113)); // Fond vert
        table.getTableHeader().setForeground(Color.WHITE); // Texte blanc

        // --- Ajouter la table dans un JScrollPane pour le défilement ---
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Charger les clients depuis la base de données dans la table
        refreshTable();

        // --- Panel pour les boutons en bas ---
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.setBackground(new Color(245, 245, 245)); // Couleur de fond
        buttons.setBorder(new EmptyBorder(10, 10, 10, 10)); // Marge interne

        // --- CREATION DES BOUTTONS --- **************************/****************/
        JButton btnAdd = createButton("Ajouter", new Color(30, 144, 255)); // Bleu
        JButton btnEdit = createButton("Modifier", new Color(255, 165, 0)); // Orange
        JButton btnDelete = createButton("Supprimer", new Color(220, 20, 60)); // Rouge

        // --- Définir les actions des boutons ---
        btnAdd.addActionListener(e -> addClient()); // Ajouter un client
        btnEdit.addActionListener(e -> editClient()); // Modifier le client sélectionné
        btnDelete.addActionListener(e -> deleteClient()); // Supprimer le client sélectionné
        // Ajouter les boutons au panel de boutons
        buttons.add(btnAdd);
        buttons.add(btnEdit);
        buttons.add(btnDelete);

        // Ajouter le panel de boutons en bas du BorderLayout
        add(buttons, BorderLayout.SOUTH);
    }

    // --- Méthode pour créer un bouton stylé ---
    // --- METHODE POUR CREER UN BOUTON STYLE ---
    private JButton createButton(String text, Color bgColor) {
        // Créer un nouveau JButton avec le texte fourni
        JButton btn = new JButton(text);

        // Couleur du texte du bouton
        btn.setForeground(Color.WHITE);

        // Police du texte : Segoe UI, gras, taille 14
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));

        // Couleur de fond du bouton
        btn.setBackground(bgColor);

        // Désactiver le focus visuel (bordure bleue par défaut lors du clic)
        btn.setFocusPainted(false);

        // Ajouter un petit padding interne au bouton
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        // --- Effet hover (changer la couleur au passage de la souris) ---
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                // Lorsque la souris survole le bouton, éclaircir la couleur
                btn.setBackground(bgColor.brighter());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                // Lorsque la souris quitte le bouton, remettre la couleur d'origine
                btn.setBackground(bgColor);
            }
        });

        // Retourner le bouton prêt à être ajouté à l'interface
        return btn;
    }

    // --- Rafraîchir la table depuis la base ---
    private void refreshTable() {
        // Vider toutes les lignes actuelles de la table pour éviter les doublons
        tableModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection();
                // Créer un objet Statement pour exécuter des requêtes SQL
                Statement stmt = conn.createStatement();
                // Exécuter une requête SQL pour récupérer tous les clients
                ResultSet rs = stmt.executeQuery("SELECT * FROM Clients")) {

            // Parcourir tous les résultats de la requête
            while (rs.next()) {
                // Créer une liste pour stocker les valeurs de la ligne
                ArrayList<Object> row = new ArrayList<>();
                row.add(rs.getInt("id_client")); // Ajouter l'ID du client
                row.add(rs.getString("nom")); // Ajouter le nom
                row.add(rs.getString("prenom")); // Ajouter le prénom
                row.add(rs.getString("telephone")); // Ajouter le téléphone
                row.add(rs.getString("adresse")); // Ajouter l'adresse
                // row.add(rs.getString("sexe")); // Ajouter le sexe

                // Ajouter la ligne dans le modèle de table
                tableModel.addRow(row.toArray());
            }

        } catch (SQLException e) {
            // Afficher un message d'erreur si la connexion ou la requête échoue
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
        }
    }

    // --- Ajouter un client ---
    private void addClient() {
        // Créer les champs de saisie pour les informations du client
        JTextField nom = new JTextField();
        JTextField prenom = new JTextField();
        JTextField tel = new JTextField();
        JTextField adresse = new JTextField();
        // JTextField sexe = new JTextField();

        // Organiser les champs dans un panneau pour la boîte de dialogue
        Object[] message = {
                "Nom:", nom,
                "Prénom:", prenom,
                "Téléphone:", tel,
                "Adresse:", adresse,
                // "sexe:", sexe, //*ALTER TABLE Clients
                // ADD COLUMN sexe TEXT;: rehefa hicéer azy anaty base de donnée*

        };

        // Afficher une boîte de dialogue pour ajouter un nouveau client
        int option = JOptionPane.showConfirmDialog(this, message, "Ajouter Client", JOptionPane.OK_CANCEL_OPTION);

        // Si l'utilisateur clique sur OK
        if (option == JOptionPane.OK_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                    // Préparer la requête SQL pour insérer le nouveau client
                    PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO Clients(nom, prenom, telephone, adresse) VALUES(?,?,?,?)")) {

                // Remplir les paramètres avec les valeurs saisies
                ps.setString(1, nom.getText());
                ps.setString(2, prenom.getText());
                ps.setString(3, tel.getText());
                ps.setString(4, adresse.getText());

                // Exécuter l'insertion dans la base
                ps.executeUpdate();

                // Rafraîchir le tableau pour afficher le nouveau client
                refreshTable();

            } catch (SQLException e) {
                // Afficher un message en cas d'erreur SQL
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }

    // --- Modifier un client ---
    private void editClient() {
        // Récupérer la ligne sélectionnée dans le tableau
        int row = table.getSelectedRow();

        // Vérifier si une ligne est sélectionnée, sinon afficher un message
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un client");
            return;
        }

        // Récupérer l'ID du client à modifier depuis le tableau
        int id = (int) tableModel.getValueAt(row, 0);

        // Créer des champs de texte pré-remplis avec les données actuelles du client
        JTextField nom = new JTextField((String) tableModel.getValueAt(row, 1));
        JTextField prenom = new JTextField((String) tableModel.getValueAt(row, 2));
        JTextField tel = new JTextField((String) tableModel.getValueAt(row, 3));
        JTextField adresse = new JTextField((String) tableModel.getValueAt(row, 4));

        // Construire le panneau du formulaire de modification
        Object[] message = { "Nom:", nom, "Prénom:", prenom, "Téléphone:", tel, "Adresse:", adresse };

        // Afficher une boîte de dialogue pour modifier le client
        int option = JOptionPane.showConfirmDialog(this, message, "Modifier Client", JOptionPane.OK_CANCEL_OPTION);

        // Si l'utilisateur confirme les modifications
        if (option == JOptionPane.OK_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                    // Préparer la requête SQL pour mettre à jour le client
                    PreparedStatement ps = conn.prepareStatement(
                            "UPDATE Clients SET nom=?, prenom=?, telephone=?, adresse=? WHERE id_client=?")) {

                // Remplir les paramètres de la requête avec les nouvelles valeurs
                ps.setString(1, nom.getText());
                ps.setString(2, prenom.getText());
                ps.setString(3, tel.getText());
                ps.setString(4, adresse.getText());
                ps.setInt(5, id);

                // Exécuter la mise à jour
                ps.executeUpdate();

                // Rafraîchir le tableau pour mettre à jour l'affichage
                refreshTable();

            } catch (SQLException e) {
                // Afficher un message en cas d'erreur SQL
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }

    // --- Supprimer client ---
    private void deleteClient() {
        // Récupérer la ligne sélectionnée dans le tableau
        int row = table.getSelectedRow();

        // Vérifier si une ligne est sélectionnée, sinon afficher un message
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un client");
            return;
        }

        // Récupérer l'ID du client à supprimer depuis le tableau
        int id = (int) tableModel.getValueAt(row, 0);

        // Demander confirmation à l'utilisateur avant suppression
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous vraiment supprimer ?",
                "Confirmer",
                JOptionPane.YES_NO_OPTION);

        // Si l'utilisateur confirme
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                    // Préparer la requête SQL pour supprimer le client
                    PreparedStatement ps = conn.prepareStatement("DELETE FROM Clients WHERE id_client=?")) {

                // Associer l'ID du client à la requête
                ps.setInt(1, id);

                // Exécuter la suppression
                ps.executeUpdate();

                // Rafraîchir le tableau pour mettre à jour l'affichage
                refreshTable();

            } catch (SQLException e) {
                // Afficher un message en cas d'erreur SQL
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }
}
