package view;

import controller.CommandeController;
import model.LigneCommande;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.print.PrinterException;
import java.util.List;

public class FactureView extends JFrame {

    private static final Color BG        = new Color(245, 222, 179);
    private static final Color BROWN     = new Color(120, 80,  40);
    private static final Color DARK      = new Color(60,  40,  20);
    private static final Color BTN_COLOR = new Color(160, 120, 80);
    private static final Color WHITE     = Color.WHITE;

    public FactureView(int idCommande, CommandeController controller) {

        setTitle("🧾 Facture #" + idCommande);
        setSize(420, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(root);

        
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 180, 140), 2),
                new EmptyBorder(20, 25, 20, 25)
        ));

        
        JPanel header = new JPanel();
        header.setBackground(WHITE);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel("🧾", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titre = new JLabel("FACTURE", SwingConstants.CENTER);
        titre.setFont(new Font("Arial", Font.BOLD, 22));
        titre.setForeground(DARK);
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel numCmd = new JLabel("Commande  #" + idCommande, SwingConstants.CENTER);
        numCmd.setFont(new Font("Arial", Font.PLAIN, 13));
        numCmd.setForeground(BROWN);
        numCmd.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator sep1 = new JSeparator();
        sep1.setForeground(new Color(210, 180, 140));
        sep1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        header.add(icon);
        header.add(Box.createVerticalStrut(4));
        header.add(titre);
        header.add(Box.createVerticalStrut(4));
        header.add(numCmd);
        header.add(Box.createVerticalStrut(12));
        header.add(sep1);

        
        JPanel lignesPanel = new JPanel();
        lignesPanel.setBackground(WHITE);
        lignesPanel.setLayout(new BoxLayout(lignesPanel, BoxLayout.Y_AXIS));

        List<LigneCommande> lignes = controller.getLignesCommande(idCommande);
        double total = 0;

        for (LigneCommande l : lignes) {

            double prix = l.getQuantite() * l.getPrixUnitaire();
            total += prix;

            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(WHITE);
            row.setBorder(new EmptyBorder(6, 0, 6, 0));

            JLabel platLabel = new JLabel("🍽  Plat " + l.getIdplat()
                    + "  ×" + l.getQuantite());
            platLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            platLabel.setForeground(DARK);

            JLabel prixLabel = new JLabel(String.format("%.2f DT", prix));
            prixLabel.setFont(new Font("Arial", Font.BOLD, 14));
            prixLabel.setForeground(BROWN);

            row.add(platLabel, BorderLayout.WEST);
            row.add(prixLabel, BorderLayout.EAST);

            lignesPanel.add(row);

            JSeparator sep = new JSeparator();
            sep.setForeground(new Color(230, 210, 190));
            lignesPanel.add(sep);
        }

        JScrollPane scroll = new JScrollPane(lignesPanel);
        scroll.setBorder(null);
        scroll.setBackground(WHITE);

      
        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setBackground(new Color(245, 235, 220));
        totalPanel.setBorder(new EmptyBorder(12, 10, 12, 10));

        JLabel totalTitre = new JLabel("TOTAL");
        totalTitre.setFont(new Font("Arial", Font.BOLD, 16));
        totalTitre.setForeground(DARK);

        JLabel totalVal = new JLabel(String.format("%.2f DT", total));
        totalVal.setFont(new Font("Arial", Font.BOLD, 18));
        totalVal.setForeground(new Color(160, 80, 20));

        totalPanel.add(totalTitre, BorderLayout.WEST);
        totalPanel.add(totalVal,   BorderLayout.EAST);

        card.add(header,     BorderLayout.NORTH);
        card.add(scroll,     BorderLayout.CENTER);
        card.add(totalPanel, BorderLayout.SOUTH);

       
        JButton btnImprimer = new JButton("🖨  Imprimer");
        btnImprimer.setBackground(BTN_COLOR);
        btnImprimer.setForeground(WHITE);
        btnImprimer.setFont(new Font("Arial", Font.BOLD, 14));
        btnImprimer.setFocusPainted(false);
        btnImprimer.setBorder(new EmptyBorder(10, 20, 10, 20));
        btnImprimer.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        
        JTextArea printArea = new JTextArea();
        printArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        StringBuilder sb = new StringBuilder();
        sb.append("=== FACTURE ===\n");
        sb.append("Commande #").append(idCommande).append("\n\n");
        for (LigneCommande l : lignes) {
            double p = l.getQuantite() * l.getPrixUnitaire();
            sb.append(String.format("Plat %-4d x%d = %.2f DT%n",
                    l.getIdplat(), l.getQuantite(), p));
        }
        sb.append("\n===============\n");
        sb.append(String.format("TOTAL : %.2f DT", total));
        printArea.setText(sb.toString());

        btnImprimer.addActionListener(e -> {
            try {
                printArea.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Erreur impression : " + ex.getMessage());
            }
        });

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnBar.setBackground(BG);
        btnBar.add(btnImprimer);

        root.add(card,   BorderLayout.CENTER);
        root.add(btnBar, BorderLayout.SOUTH);
    }
}