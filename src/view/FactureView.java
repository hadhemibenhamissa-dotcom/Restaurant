package view;

import controller.CommandeController;
import model.LigneCommande;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class FactureView extends JFrame {

    public FactureView(int idCommande, CommandeController controller) {

        setTitle("🧾 Facture");
        setSize(400, 500);
        setLocationRelativeTo(null);

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));

        List<LigneCommande> lignes = controller.getLignesCommande(idCommande);

        double total = 0;

        String text = "🧾 FACTURE\n";
        text += "----------------------\n";
        text += "Commande #" + idCommande + "\n\n";

        for (LigneCommande l : lignes) {

            double prix = l.getQuantite() * l.getPrixUnitaire();

            text += "Plat " + l.getIdplat()
                    + " x" + l.getQuantite()
                    + " = " + prix + " DT\n";

            total += prix;
        }

        text += "\n----------------------\n";
        text += "TOTAL : " + total + " DT";

        area.setText(text);

        add(new JScrollPane(area));
    }
}