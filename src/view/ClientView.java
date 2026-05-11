package view;

import controller.CommandeController;
import model.Plat;
import model.LigneCommande;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ClientView extends JFrame {

    private CommandeController controller = new CommandeController();

    private JTextArea panierArea = new JTextArea();
    private JLabel totalLabel = new JLabel("Total: 0 DT");

    private static final Color BG_COLOR  = new Color(245, 222, 179);
    private static final Color BROWN     = new Color(120,  80,  40);
    private static final Color BEIGE_BTN = new Color(222, 184, 135);

    public ClientView() {

        setTitle("Client");
        setSize(1100, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        UIManager.put("TabbedPane.contentAreaColor", BG_COLOR);

        JPanel bg = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(245, 222, 179),
                        0, getHeight(), new Color(210, 180, 140)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        bg.setLayout(new BorderLayout());
        setContentPane(bg);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setOpaque(false);
        tabs.setBackground(BG_COLOR);
        UIManager.put("TabbedPane.contentAreaColor", BG_COLOR);

        JScrollPane scroll1 = new JScrollPane(createMenuPanel(1));
        scroll1.setOpaque(false);
        scroll1.getViewport().setBackground(BG_COLOR);

        JScrollPane scroll2 = new JScrollPane(createMenuPanel(2));
        scroll2.setOpaque(false);
        scroll2.getViewport().setBackground(BG_COLOR);

        tabs.add("🍕 Pizza", scroll1);
        tabs.add("🍝 Pâtes", scroll2);

        bg.add(tabs, BorderLayout.CENTER);
        bg.add(createPanierPanel(), BorderLayout.EAST);
    }

    private JPanel createMenuPanel(int idmenu) {

        JPanel panel = new JPanel(new GridLayout(0, 3, 15, 15));
        panel.setBackground(BG_COLOR);
        panel.setOpaque(true);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        for (Plat p : controller.getAllPlats()) {

            if (p.getIdmenu() != idmenu) continue;

            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(210, 180, 140), 2),
                    new EmptyBorder(10, 10, 10, 10)
            ));

            JLabel img = new JLabel();
            try {
                ImageIcon icon = new ImageIcon(getClass().getResource("/images/" + p.getImage()));
                Image scaled = icon.getImage().getScaledInstance(120, 100, Image.SCALE_SMOOTH);
                img.setIcon(new ImageIcon(scaled));
            } catch (Exception e) {
                img.setText("🍽");
            }
            img.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel nom = new JLabel(p.getNom());
            nom.setAlignmentX(Component.CENTER_ALIGNMENT);
            nom.setFont(new Font("Arial", Font.BOLD, 14));

            JLabel prix = new JLabel(p.getPrix() + " DT");
            prix.setAlignmentX(Component.CENTER_ALIGNMENT);
            prix.setForeground(BROWN);

            JTextField qty = new JTextField("0");
            qty.setHorizontalAlignment(JTextField.CENTER);

            JButton plus  = styledBtn("+", BEIGE_BTN);
            JButton minus = styledBtn("-", BEIGE_BTN);

            JPanel btnPanel = new JPanel();
            btnPanel.setBackground(Color.WHITE);
            btnPanel.add(minus);
            btnPanel.add(qty);
            btnPanel.add(plus);

            plus.addActionListener(e -> {
                int q = Integer.parseInt(qty.getText());
                qty.setText(String.valueOf(++q));
                controller.ajouterPlatAuPanier(p.getIdplat());
                updatePanier();
            });

            minus.addActionListener(e -> {
                int q = Integer.parseInt(qty.getText());
                if (q > 0) {
                    qty.setText(String.valueOf(--q));
                    controller.supprimerPlatDuPanier(p.getIdplat());
                    updatePanier();
                }
            });

            card.add(img);
            card.add(Box.createVerticalStrut(5));
            card.add(nom);
            card.add(prix);
            card.add(btnPanel);

            panel.add(card);
        }

        return panel;
    }

    private JPanel createPanierPanel() {

        JPanel right = new JPanel(new BorderLayout());
        right.setPreferredSize(new Dimension(300, 0));
        right.setBackground(new Color(245, 235, 220));
        right.setBorder(BorderFactory.createMatteBorder(0, 2, 0, 0, new Color(210, 180, 140)));

        JLabel title = new JLabel(" 🛒  PANIER ", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        panierArea.setEditable(false);
        panierArea.setBackground(Color.WHITE);
        panierArea.setFont(new Font("Arial", Font.PLAIN, 13));

        JButton passer = new JButton("Passer commande");
        passer.setBackground(new Color(160, 120, 80));
        passer.setForeground(Color.WHITE);
        passer.setFocusPainted(false);

        passer.addActionListener(e -> {

            if (controller.getPanier().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Votre panier est vide !");
                return;
            }

            // ✔ Utilise validerCommande(idClient, idServeur) — ID auto généré
            controller.validerCommande(1, 1);

            JOptionPane.showMessageDialog(this, "Commande envoyée ✔");

            panierArea.setText("");
            totalLabel.setText("Total: 0 DT");
        });

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.setBackground(new Color(245, 235, 220));
        bottom.add(totalLabel);
        bottom.add(passer);

        right.add(title,                       BorderLayout.NORTH);
        right.add(new JScrollPane(panierArea), BorderLayout.CENTER);
        right.add(bottom,                      BorderLayout.SOUTH);

        return right;
    }

    private void updatePanier() {

        StringBuilder text = new StringBuilder();
        double total = 0;

        for (LigneCommande l : controller.getPanier()) {
            double prix = l.getQuantite() * l.getPrixUnitaire();
            text.append("Plat ").append(l.getIdplat())
                .append(" x").append(l.getQuantite())
                .append(" = ").append(String.format("%.2f", prix)).append(" DT\n");
            total += prix;
        }

        panierArea.setText(text.toString());
        totalLabel.setText(String.format("Total: %.2f DT", total));
    }

    private JButton styledBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(5, 10, 5, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}