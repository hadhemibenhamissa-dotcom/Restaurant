package view;

import controller.CommandeController;
import controller.PlatController;
import model.Commande;
import model.EtatCommande;
import model.LigneCommande;
import model.Plat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class CuisinierView extends JFrame {

    private CommandeController commandeController = new CommandeController();
    private PlatController     platController     = new PlatController();

    private DefaultTableModel modelPlat;
    private JTable            tablePlat;

    private JTextField txtId    = new JTextField();
    private JTextField txtNom   = new JTextField();
    private JTextField txtPrix  = new JTextField();
    private JTextField txtMenu  = new JTextField();
    private JTextField txtImage = new JTextField();

    private static final Color BG_COLOR  = new Color(245, 222, 179);
    private static final Color BROWN     = new Color(120,  80,  40);
    private static final Color DARK      = new Color( 60,  40,  20);
    private static final Color BEIGE_BTN = new Color(222, 184, 135);
    private static final Color GREEN_BTN = new Color(100, 160,  80);
    private static final Color RED_BTN   = new Color(200, 80,   80);

    public CuisinierView() {

        setTitle("👨‍🍳 Interface Cuisinier");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        UIManager.put("TabbedPane.contentAreaColor", BG_COLOR);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_COLOR);
        tabs.setOpaque(true);
        tabs.setFont(new Font("Arial", Font.BOLD, 13));

        tabs.add("🍕 Gestion Menus",        createMenuPanel());
        tabs.add("🟡 Demandées",             createCommandePanel(EtatCommande.DEMANDEE));
        tabs.add("🟠 En Cours",              createCommandePanel(EtatCommande.EN_COURS));
        tabs.add("🟢 Prêtes",                createCommandePanel(EtatCommande.PRETE));
        tabs.add("✔ Servies",               createCommandePanel(EtatCommande.SERVIE));

        add(tabs);
    }

    
    	private JPanel createMenuPanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(BG_COLOR);

       
        modelPlat = new DefaultTableModel(
                new String[]{"ID", "Nom", "Prix (DT)", "Menu", "Image"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tablePlat = new JTable(modelPlat);
        tablePlat.setRowHeight(30);
        tablePlat.setFont(new Font("Arial", Font.PLAIN, 13));
        tablePlat.setSelectionBackground(new Color(255, 235, 200));
        tablePlat.setSelectionForeground(DARK);
        tablePlat.setGridColor(new Color(230, 210, 185));
        tablePlat.setShowHorizontalLines(true);
        tablePlat.setShowVerticalLines(false);

        JTableHeader header = tablePlat.getTableHeader();
        header.setBackground(new Color(210, 180, 140));
        header.setForeground(DARK);
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 35));

      
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < tablePlat.getColumnCount(); i++)
            tablePlat.getColumnModel().getColumn(i).setCellRenderer(center);

        JScrollPane sp = new JScrollPane(tablePlat);
        sp.setBorder(BorderFactory.createLineBorder(new Color(210, 180, 140), 1));

        
        JPanel formCard = new JPanel(new BorderLayout(0, 12));
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 180, 140), 2),
                new EmptyBorder(15, 20, 15, 20)
        ));

        JLabel formTitle = new JLabel("📋  Informations du plat");
        formTitle.setFont(new Font("Arial", Font.BOLD, 15));
        formTitle.setForeground(DARK);

        JPanel fields = new JPanel(new GridLayout(5, 2, 10, 8));
        fields.setBackground(Color.WHITE);

        String[] labels = {"ID", "Nom", "Prix", "ID Menu", "Image"};
        JTextField[] inputs = {txtId, txtNom, txtPrix, txtMenu, txtImage};

        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Arial", Font.BOLD, 13));
            lbl.setForeground(BROWN);
            inputs[i].setFont(new Font("Arial", Font.PLAIN, 13));
            inputs[i].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(210, 180, 140)),
                    new EmptyBorder(4, 6, 4, 6)
            ));
            fields.add(lbl);
            fields.add(inputs[i]);
        }

        
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setBackground(Color.WHITE);

        JButton btnAjouter     = styledBtn("➕ Ajouter",      GREEN_BTN, Color.WHITE);
        JButton btnModifier    = styledBtn("✏ Modifier",      BEIGE_BTN, DARK);
        JButton btnSupprimer   = styledBtn("🗑 Supprimer",    RED_BTN,   Color.WHITE);
        JButton btnEnregistrer = styledBtn("💾 Enregistrer",  BEIGE_BTN, DARK);
        JButton btnFermer      = styledBtn("✖ Fermer",        new Color(180, 180, 180), DARK);

        buttons.add(btnAjouter);
        buttons.add(btnModifier);
        buttons.add(btnSupprimer);
        buttons.add(btnEnregistrer);
        buttons.add(btnFermer);

        formCard.add(formTitle, BorderLayout.NORTH);
        formCard.add(fields,    BorderLayout.CENTER);
        formCard.add(buttons,   BorderLayout.SOUTH);

        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(BG_COLOR);
        south.setBorder(new EmptyBorder(10, 10, 10, 10));
        south.add(formCard);

        panel.add(sp,    BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);

        
        btnAjouter.addActionListener(e -> {
            try {
                Plat p = buildPlatFromForm();
                platController.ajouterPlat(p);
                JOptionPane.showMessageDialog(this, "Plat ajouté ✔");
                loadPlats();
                clearForm();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
            }
        });

        btnModifier.addActionListener(e -> {
            try {
                Plat p = buildPlatFromForm();
                platController.modifierPlat(p);
                JOptionPane.showMessageDialog(this, "Plat modifié ✔");
                loadPlats();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
            }
        });

        btnSupprimer.addActionListener(e -> {
            try {
                int id = Integer.parseInt(txtId.getText());
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Supprimer le plat #" + id + " ?", "Confirmation",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    platController.supprimerPlat(id);
                    JOptionPane.showMessageDialog(this, "Plat supprimé ✔");
                    loadPlats();
                    clearForm();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
            }
        });

        btnEnregistrer.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "Données enregistrées ✔"));

        btnFermer.addActionListener(e -> dispose());

        tablePlat.getSelectionModel().addListSelectionListener(e -> {
            int row = tablePlat.getSelectedRow();
            if (row != -1) {
                txtId.setText(modelPlat.getValueAt(row, 0).toString());
                txtNom.setText(modelPlat.getValueAt(row, 1).toString());
                txtPrix.setText(modelPlat.getValueAt(row, 2).toString());
                txtMenu.setText(modelPlat.getValueAt(row, 3).toString());
                txtImage.setText(modelPlat.getValueAt(row, 4).toString());
            }
        });

        loadPlats();
        return panel;
    }

    private Plat buildPlatFromForm() {
        return new Plat(
                Integer.parseInt(txtId.getText()),
                txtNom.getText(),
                Double.parseDouble(txtPrix.getText()),
                true,
                Integer.parseInt(txtMenu.getText()),
                txtImage.getText()
        );
    }

    private void clearForm() {
        txtId.setText(""); txtNom.setText(""); txtPrix.setText("");
        txtMenu.setText(""); txtImage.setText("");
    }

    
    private JScrollPane createCommandePanel(EtatCommande etat) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        List<Commande> list = commandeController.getCommandesParEtat(etat);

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
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(borderColorEtat(etat), 2),
                    new EmptyBorder(10, 15, 10, 15)
            ));

            
            JPanel left = new JPanel(new BorderLayout(10, 0));
            left.setBackground(Color.WHITE);

            JLabel badge = new JLabel(emojiEtat(etat), SwingConstants.CENTER);
            badge.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
            badge.setOpaque(true);
            badge.setBackground(badgeBg(etat));
            badge.setBorder(new EmptyBorder(6, 12, 6, 12));

            JPanel info = new JPanel();
            info.setBackground(Color.WHITE);
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

            JLabel cmdLabel = new JLabel("Commande  #" + c.getIdcommande());
            cmdLabel.setFont(new Font("Arial", Font.BOLD, 14));
            cmdLabel.setForeground(DARK);

            JLabel clientLabel = new JLabel("Client : " + c.getIdClient());
            clientLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            clientLabel.setForeground(BROWN);

            List<LigneCommande> lignes = commandeController.getLignesCommande(c.getIdcommande());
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

            if (etat == EtatCommande.DEMANDEE) {
                JButton commencer = styledBtn("▶ Commencer", GREEN_BTN, Color.WHITE);
                JButton annuler   = styledBtn("❌ Annuler",  RED_BTN,   Color.WHITE);

                commencer.addActionListener(e -> {
                    commandeController.updateEtat(c.getIdcommande(), EtatCommande.EN_COURS);
                    JOptionPane.showMessageDialog(this, "Commande en cours ✔");
                    refresh();
                });
                annuler.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(this,
                            "Annuler la commande #" + c.getIdcommande() + " ?",
                            "Confirmation", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        commandeController.supprimerCommande(c.getIdcommande());
                        JOptionPane.showMessageDialog(this, "Commande annulée ✔");
                        refresh();
                    }
                });
                right.add(commencer);
                right.add(annuler);
            }

            if (etat == EtatCommande.EN_COURS) {
                JButton prete = styledBtn("🍽 Marquer Prête", GREEN_BTN, Color.WHITE);
                prete.addActionListener(e -> {
                    commandeController.updateEtat(c.getIdcommande(), EtatCommande.PRETE);
                    JOptionPane.showMessageDialog(this, "Notification envoyée au serveur ✔");
                    refresh();
                });
                right.add(prete);
            }

            
            if (etat == EtatCommande.PRETE || etat == EtatCommande.SERVIE) {
                JLabel info2 = new JLabel(etat == EtatCommande.PRETE
                        ? "En attente du serveur…" : "Commande livrée ✔");
                info2.setFont(new Font("Arial", Font.ITALIC, 12));
                info2.setForeground(etat == EtatCommande.PRETE
                        ? new Color(100, 160, 80) : new Color(150, 150, 150));
                right.add(info2);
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

   
    private void loadPlats() {
        modelPlat.setRowCount(0);
        for (Plat p : platController.getAllPlats()) {
            modelPlat.addRow(new Object[]{
                    p.getIdplat(), p.getNom(),
                    String.format("%.2f", p.getPrix()),
                    p.getIdmenu(), p.getImage()
            });
        }
    }

    private JButton styledBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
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
        dispose();
        new CuisinierView().setVisible(true);
    }

    public static void main(String[] args) {
        new CuisinierView().setVisible(true);
    }
}