package view;

import controller.CommandeController;

import model.Commande;
import model.EtatCommande;
import model.LigneCommande;
import model.Plat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.awt.Toolkit;

public class ServeurView extends JFrame {

    private CommandeController controller = new CommandeController();
    private JTextArea panierArea = new JTextArea();
    private JLabel totalLabel = new JLabel("Total : 0 DT");

    private static final Color BG_COLOR   = new Color(245, 222, 179);
    private static final Color BROWN      = new Color(120,  80,  40);
    private static final Color DARK       = new Color( 60,  40,  20);
    private static final Color BEIGE_BTN  = new Color(222, 184, 135);
    private static final Color GREEN_BTN  = new Color(100, 160,  80);
    private static final Color BLUE_BTN   = new Color( 80, 130, 190);

    private javax.swing.Timer notifTimer;
    private List<Integer> commandesNotifiees = new ArrayList<>();
    
    public ServeurView() {

        setTitle("🧑‍🍽 Interface Serveur");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        UIManager.put("TabbedPane.contentAreaColor", BG_COLOR);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_COLOR);
        tabs.setOpaque(true);
        tabs.setFont(new Font("Arial", Font.BOLD, 13));

        tabs.add("🍕 Commander",  createCommanderPanel());
        tabs.add("🟡 Demandées",  createCommandePanel(EtatCommande.DEMANDEE));
        tabs.add("🟠 En cours",   createCommandePanel(EtatCommande.EN_COURS));
        tabs.add("🟢 Prêtes",     createCommandePanel(EtatCommande.PRETE));
        tabs.add("✔ Servies",     createCommandePanel(EtatCommande.SERVIE));
        
        

        add(tabs);
        
        
    
        notifTimer = new javax.swing.Timer(5000, e -> checkNouvellesCommandesPrêtes());
        notifTimer.start();
    }
    
    private void checkNouvellesCommandesPrêtes() {
        List<Commande> pretes = controller.getCommandesParEtat(EtatCommande.PRETE);
        
        for (Commande c : pretes) {
            
            if (!commandesNotifiees.contains(c.getIdcommande())) {
                commandesNotifiees.add(c.getIdcommande());
                
               
                Toolkit.getDefaultToolkit().beep();
                
                JOptionPane.showMessageDialog(
                    this,
                    "🟢 Commande #" + c.getIdcommande() + " est PRÊTE à servir !",
                    "Commande Prête",
                    JOptionPane.INFORMATION_MESSAGE
                );
                
                refresh(); 
            }
        }
    }


    private JPanel createCommanderPanel() {

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG_COLOR);

        UIManager.put("TabbedPane.contentAreaColor", BG_COLOR);

        JTabbedPane menuTabs = new JTabbedPane();
        menuTabs.setBackground(BG_COLOR);
        menuTabs.setOpaque(true);

        menuTabs.add("🍕 Pizza", createMenuPanel(1));
        menuTabs.add("🍝 Pâtes", createMenuPanel(2));

        main.add(menuTabs,            BorderLayout.CENTER);
        main.add(createPanierPanel(), BorderLayout.EAST);

        return main;
    }


    private JScrollPane createMenuPanel(int idmenu) {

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
                img.setIcon(new ImageIcon(icon.getImage().getScaledInstance(140, 100, Image.SCALE_SMOOTH)));
            } catch (Exception ex) { img.setText("🍽"); }
            img.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel nom = new JLabel(p.getNom());
            nom.setAlignmentX(Component.CENTER_ALIGNMENT);
            nom.setFont(new Font("Arial", Font.BOLD, 15));

            JLabel prix = new JLabel(p.getPrix() + " DT");
            prix.setAlignmentX(Component.CENTER_ALIGNMENT);
            prix.setForeground(BROWN);

            JTextField qty = new JTextField("0");
            qty.setHorizontalAlignment(JTextField.CENTER);
            qty.setEditable(false);

            JButton plus  = styledBtn("+", BEIGE_BTN, DARK);
            JButton minus = styledBtn("-", BEIGE_BTN, DARK);

            JPanel btnPanel = new JPanel();
            btnPanel.setBackground(Color.WHITE);
            btnPanel.add(minus); btnPanel.add(qty); btnPanel.add(plus);

            plus.addActionListener(e -> {
                qty.setText(String.valueOf(Integer.parseInt(qty.getText()) + 1));
                controller.ajouterPlatAuPanier(p.getIdplat());
                updatePanier();
            });
            minus.addActionListener(e -> {
                int q = Integer.parseInt(qty.getText());
                if (q > 0) {
                    qty.setText(String.valueOf(q - 1));
                    controller.supprimerPlatDuPanier(p.getIdplat());
                    updatePanier();
                }
            });

            card.add(img);
            card.add(Box.createVerticalStrut(5));
            card.add(nom);
            card.add(prix);
            card.add(Box.createVerticalStrut(5));
            card.add(btnPanel);
            panel.add(card);
        }

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(BG_COLOR);
        return scroll;
    }

 
    private JPanel createPanierPanel() {

        JPanel right = new JPanel(new BorderLayout());
        right.setPreferredSize(new Dimension(300, 0));
        right.setBackground(new Color(245, 235, 220));

        JLabel title = new JLabel("🛒 PANIER", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));

        panierArea.setEditable(false);
        panierArea.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton commander = styledBtn("Commander ✔", new Color(160, 120, 80), Color.WHITE);
     
        commander.addActionListener(e -> {
            if (controller.getPanier().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Votre panier est vide !");
                return;
            }
            controller.validerCommande(1, 1);
            JOptionPane.showMessageDialog(this, "Commande envoyée ✔");
            refresh();
        });

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(totalLabel);
        bottom.add(commander);

        right.add(title,                       BorderLayout.NORTH);
        right.add(new JScrollPane(panierArea), BorderLayout.CENTER);
        right.add(bottom,                      BorderLayout.SOUTH);

        return right;
    }

    private void updatePanier() {
        StringBuilder text = new StringBuilder();
        double total = 0;
        for (LigneCommande l : controller.getPanier()) {
            double p = l.getQuantite() * l.getPrixUnitaire();
            text.append("Plat ").append(l.getIdplat())
                .append(" x").append(l.getQuantite())
                .append(" = ").append(String.format("%.2f", p)).append(" DT\n");
            total += p;
        }
        panierArea.setText(text.toString());
        totalLabel.setText(String.format("Total : %.2f DT", total));
    }

   
    private JScrollPane createCommandePanel(EtatCommande etat) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        List<Commande> list = controller.getCommandesParEtat(etat);

        if (list.isEmpty()) {
            JLabel empty = new JLabel("Aucune commande " + labelEtat(etat));
            empty.setFont(new Font("Arial", Font.ITALIC, 15));
            empty.setForeground(BROWN);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(Box.createVerticalStrut(30));
            panel.add(empty);
        }

        for (Commande c : list) {

            JPanel card = new JPanel(new BorderLayout(10, 0));
            card.setBackground(Color.WHITE);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(borderColorEtat(etat), 2),
                    new EmptyBorder(10, 15, 10, 15)
            ));

            
            JPanel left = new JPanel(new BorderLayout(10, 0));
            left.setBackground(Color.WHITE);

            JLabel badge = new JLabel(emojiEtat(etat), SwingConstants.CENTER);
            badge.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
            badge.setOpaque(true);
            badge.setBackground(badgeBg(etat));
            badge.setBorder(new EmptyBorder(6, 10, 6, 10));

            JPanel info = new JPanel();
            info.setBackground(Color.WHITE);
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

            JLabel cmdLabel = new JLabel("Commande  #" + c.getIdcommande());
            cmdLabel.setFont(new Font("Arial", Font.BOLD, 14));
            cmdLabel.setForeground(DARK);

            JLabel clientLabel = new JLabel("Client : " + c.getIdClient());
            clientLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            clientLabel.setForeground(BROWN);

            List<LigneCommande> lignes = controller.getLignesCommande(c.getIdcommande());
            StringBuilder sb = new StringBuilder("<html><span style='color:#999;font-size:11px;'>");
            for (LigneCommande l : lignes) {
                sb.append("🍽 Plat ").append(l.getIdplat())
                  .append(" ×").append(l.getQuantite()).append(" &nbsp; ");
            }
            sb.append("</span></html>");
            JLabel platsLabel = new JLabel(sb.toString());

            info.add(cmdLabel);
            info.add(Box.createVerticalStrut(3));
            info.add(clientLabel);
            info.add(Box.createVerticalStrut(4));
            info.add(platsLabel);

            left.add(badge, BorderLayout.WEST);
            left.add(info,  BorderLayout.CENTER);

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            right.setBackground(Color.WHITE);

            if (etat == EtatCommande.DEMANDEE || etat == EtatCommande.EN_COURS) {
             
                JLabel attente = new JLabel(etat == EtatCommande.DEMANDEE
                        ? "⏳ En attente du cuisinier…"
                        : "👨‍🍳 En préparation…");
                attente.setFont(new Font("Arial", Font.ITALIC, 12));
                attente.setForeground(new Color(180, 130, 60));
                right.add(attente);
            }

            if (etat == EtatCommande.PRETE) {
                JButton servir  = styledBtn("Servir ✔",   GREEN_BTN, Color.WHITE);
                JButton facture = styledBtn("Facture 🧾", BLUE_BTN,  Color.WHITE);

                servir.addActionListener(e -> {
                    controller.updateEtat(c.getIdcommande(), EtatCommande.SERVIE);
                    JOptionPane.showMessageDialog(this, "Commande servie ✔");
                    refresh();
                });
                facture.addActionListener(e ->
                    new FactureView(c.getIdcommande(), controller).setVisible(true));

                right.add(servir);
                right.add(facture);
            }

            if (etat == EtatCommande.SERVIE) {
                JButton facture = styledBtn("Voir Facture 🧾", BLUE_BTN, Color.WHITE);
                facture.addActionListener(e ->
                    new FactureView(c.getIdcommande(), controller).setVisible(true));
                right.add(facture);
            }

            card.add(left,  BorderLayout.CENTER);
            card.add(right, BorderLayout.EAST);

            panel.add(card);
            panel.add(Box.createVerticalStrut(10));
        }

        panel.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(BG_COLOR);
        scroll.setBorder(null);
        return scroll;
    }


    private JButton styledBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(7, 12, 7, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        return btn;
    }

    private String emojiEtat(EtatCommande etat) {
        return switch (etat) {
            case DEMANDEE -> "🟡";
            case EN_COURS -> "🟠";
            case PRETE    -> "🟢";
            case SERVIE   -> "✔";
        };
    }

    private String labelEtat(EtatCommande etat) {
        return switch (etat) {
            case DEMANDEE -> "en attente";
            case EN_COURS -> "en cours";
            case PRETE    -> "prête";
            case SERVIE   -> "servie";
        };
    }

    private Color borderColorEtat(EtatCommande etat) {
        return switch (etat) {
            case DEMANDEE -> new Color(255, 210,  80);
            case EN_COURS -> new Color(255, 160,  60);
            case PRETE    -> new Color( 80, 180,  80);
            case SERVIE   -> new Color(180, 180, 180);
        };
    }

    private Color badgeBg(EtatCommande etat) {
        return switch (etat) {
            case DEMANDEE -> new Color(255, 248, 220);
            case EN_COURS -> new Color(255, 235, 200);
            case PRETE    -> new Color(220, 255, 220);
            case SERVIE   -> new Color(235, 235, 235);
        };
    }

    private void refresh() {
    	if (notifTimer != null) notifTimer.stop();
        dispose();
        new ServeurView().setVisible(true);
    }

    public static void main(String[] args) {
        new ServeurView().setVisible(true);
    }
}