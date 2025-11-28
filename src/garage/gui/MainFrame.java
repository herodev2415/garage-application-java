package garage.gui;

import javax.swing.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("GarageApp");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane mainTabs = new JTabbedPane();

        // Page 1 : Gestion Clients / Véhicules
        mainTabs.addTab("Gestion Clients / Véhicules", new PanelClientsVehiculesPage());

        // Page 2 : Gestion des Réparations
        mainTabs.addTab("Réparations", new PanelReparations());

        // Page 3 : Recherche / Historique
        mainTabs.addTab("Recherche / Historique", new PanelHistorique());

        add(mainTabs);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
