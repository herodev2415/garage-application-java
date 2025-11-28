// package garage;

// import garage.gui.PanelClients;
// import garage.util.DBConnection;

// import javax.swing.*;

// public class Main {
//     public static void main(String[] args) {
//         // Fermer proprement la connexion à la fin
//         Runtime.getRuntime().addShutdownHook(new Thread(DBConnection::closeConnection));

//         SwingUtilities.invokeLater(() -> {
//             JFrame frame = new JFrame("Gestion Garage");
//             frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//             frame.setContentPane(new PanelClients());
//             frame.setSize(800, 600);
//             frame.setLocationRelativeTo(null);
//             frame.setVisible(true);
//         });
//     }
// }
