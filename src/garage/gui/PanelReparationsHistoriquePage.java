package garage.gui;

import javax.swing.*;
import java.awt.*;

public class PanelReparationsHistoriquePage extends JPanel {

    public PanelReparationsHistoriquePage() {
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Réparations", new PanelReparations());
        tabs.addTab("Historique", new PanelHistorique());

        add(tabs, BorderLayout.CENTER);
    }
}
