package view;

import controller.CommandeController;
import model.Commande;
import model.EtatCommande;
import model.LigneCommande;
import model.Plat;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ServeurView extends JFrame {

    private CommandeController controller = new CommandeController();

    private JTextArea panierArea = new JTextArea();
    private JLabel totalLabel = new JLabel("Total : 0 DT");

    public ServeurView() {

        setTitle("🧑‍🍽 Interface Serveur");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

   
        JTabbedPane tabs = new JTabbedPane();

        tabs.add("🍕 Commander", createCommanderPanel());

 
        tabs.add("🟡 Demandées",
                createCommandePanel(EtatCommande.DEMANDEE));

     
        tabs.add("🟠 En cours",
                createCommandePanel(EtatCommande.EN_COURS));

        
        tabs.add("🟢 Prêtes",
                createCommandePanel(EtatCommande.PRETE));

      
        tabs.add("✔ Servies",
                createCommandePanel(EtatCommande.SERVIE));

        add(tabs);
    }

    private JPanel createCommanderPanel() {

        JPanel main = new JPanel(new BorderLayout());

     
        JTabbedPane menuTabs = new JTabbedPane();

        menuTabs.add("🍕 Pizza", createMenuPanel(1));
        menuTabs.add("🍝 Pâtes", createMenuPanel(2));

        
        JPanel panier = createPanierPanel();

        main.add(menuTabs, BorderLayout.CENTER);
        main.add(panier, BorderLayout.EAST);

        return main;
    }



    private JScrollPane createMenuPanel(int idmenu) {

        JPanel panel = new JPanel(new GridLayout(0,3,15,15));

        panel.setBackground(new Color(245,235,220));

        List<Plat> plats = controller.getAllPlats();

        for(Plat p : plats){

            if(p.getIdmenu() != idmenu)
                continue;

            JPanel card = new JPanel();

            card.setLayout(new BoxLayout(card,
                    BoxLayout.Y_AXIS));

            card.setBackground(Color.WHITE);

            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            new Color(210,180,140),2),
                    BorderFactory.createEmptyBorder(
                            10,10,10,10)
            ));

           
            JLabel img = new JLabel();

            try{

                ImageIcon icon =
                        new ImageIcon(
                                getClass().getResource(
                                        "/images/" + p.getImage()
                                ));

                Image scaled =
                        icon.getImage().getScaledInstance(
                                140,
                                100,
                                Image.SCALE_SMOOTH
                        );

                img.setIcon(new ImageIcon(scaled));

            }catch(Exception ex){

                img.setText("Image");
            }

            img.setAlignmentX(Component.CENTER_ALIGNMENT);

         
            JLabel nom =
                    new JLabel(p.getNom());

            nom.setAlignmentX(Component.CENTER_ALIGNMENT);

            nom.setFont(new Font(
                    "Arial",
                    Font.BOLD,
                    15
            ));

            
            JLabel prix =
                    new JLabel(p.getPrix() + " DT");

            prix.setAlignmentX(Component.CENTER_ALIGNMENT);

            prix.setForeground(
                    new Color(120,80,40));

            
            JTextField qty = new JTextField("0");

            qty.setHorizontalAlignment(
                    JTextField.CENTER);

            qty.setEditable(false);

            JButton plus = new JButton("+");
            JButton minus = new JButton("-");

            Color beige = new Color(222,184,135);

            plus.setBackground(beige);
            minus.setBackground(beige);

            plus.setFocusPainted(false);
            minus.setFocusPainted(false);

            JPanel btnPanel = new JPanel();

            btnPanel.setBackground(Color.WHITE);

            btnPanel.add(minus);
            btnPanel.add(qty);
            btnPanel.add(plus);

          
            plus.addActionListener(e -> {

                int q =
                        Integer.parseInt(qty.getText());

                q++;

                qty.setText(String.valueOf(q));

                controller.ajouterPlatAuPanier(
                        p.getIdplat());

                updatePanier();
            });

          
            minus.addActionListener(e -> {

                int q =
                        Integer.parseInt(qty.getText());

                if(q > 0){

                    q--;

                    qty.setText(String.valueOf(q));

                    controller.supprimerPlatDuPanier(
                            p.getIdplat());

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

        return new JScrollPane(panel);
    }



    private JPanel createPanierPanel(){

        JPanel right =
                new JPanel(new BorderLayout());

        right.setPreferredSize(
                new Dimension(300,0));

        right.setBackground(
                new Color(245,235,220));

        JLabel title =
                new JLabel(
                        "🛒 PANIER",
                        SwingConstants.CENTER);

        title.setFont(
                new Font("Arial",
                        Font.BOLD,
                        18));

     
        panierArea.setEditable(false);

        panierArea.setFont(
                new Font("Arial",
                        Font.PLAIN,
                        14));

        JButton commander =
                new JButton("Commander ✔");

        commander.setBackground(
                new Color(160,120,80));

        commander.setForeground(Color.WHITE);

        commander.setFocusPainted(false);

        commander.addActionListener(e -> {

            controller.validerCommande(0,1,1);

            JOptionPane.showMessageDialog(
                    this,
                    "Commande envoyée ✔");

            panierArea.setText("");
            totalLabel.setText("Total : 0 DT");
        });

        JPanel bottom =
                new JPanel(new GridLayout(2,1));

        bottom.add(totalLabel);
        bottom.add(commander);

        right.add(title,BorderLayout.NORTH);
        right.add(new JScrollPane(panierArea),
                BorderLayout.CENTER);
        right.add(bottom,BorderLayout.SOUTH);

        return right;
    }


    private void updatePanier(){

        String text = "";

        double total = 0;

        for(LigneCommande l :
                controller.getPanier()){

            double prix =
                    l.getQuantite()
                    * l.getPrixUnitaire();

            text +=
                    "Plat "
                    + l.getIdplat()
                    + " x"
                    + l.getQuantite()
                    + " = "
                    + prix
                    + " DT\n";

            total += prix;
        }

        panierArea.setText(text);

        totalLabel.setText(
                "Total : " + total + " DT");
    }

  

    private JScrollPane createCommandePanel(
            EtatCommande etat){

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel,
                        BoxLayout.Y_AXIS));

        panel.setBackground(
                new Color(245,235,220));

        List<Commande> list =
                controller.getCommandesParEtat(etat);

        if(list.isEmpty()){

            panel.add(
                    new JLabel("Aucune commande"));
        }

        for(Commande c : list){

            JPanel card =
                    new JPanel(new BorderLayout());

            card.setBackground(Color.WHITE);

            card.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    new Color(210,180,140),2),
                            BorderFactory.createEmptyBorder(
                                    10,10,10,10)
                    ));

         
            JTextArea details =
                    new JTextArea();

            details.setEditable(false);

            String text =
                    "Commande #"
                    + c.getIdcommande()
                    + "\nClient : "
                    + c.getIdClient()
                    + "\n\n";

            List<LigneCommande> lignes =
                    controller.getLignesCommande(
                            c.getIdcommande());

            for(LigneCommande l : lignes){

                text +=
                        "Plat "
                        + l.getIdplat()
                        + " x"
                        + l.getQuantite()
                        + "\n";
            }

            details.setText(text);

            
            JPanel right =
                    new JPanel();

            right.setBackground(Color.WHITE);

         
            if(etat == EtatCommande.PRETE){

                JButton servir =
                        new JButton("Servir ✔");

                JButton facture =
                        new JButton("Facture 🧾");

                servir.setBackground(
                        new Color(222,184,135));

                facture.setBackground(
                        new Color(210,180,140));

               
                servir.addActionListener(e -> {

                    controller.updateEtat(
                            c.getIdcommande(),
                            EtatCommande.SERVIE);

                    JOptionPane.showMessageDialog(
                            this,
                            "Commande servie ✔");

                    refresh();
                });

                
                facture.addActionListener(e -> {

                    new FactureView(
                            c.getIdcommande(),
                            controller
                    ).setVisible(true);
                });

                right.add(servir);
                right.add(facture);
            }

            
            if(etat == EtatCommande.SERVIE){

                JButton facture =
                        new JButton("Voir Facture 🧾");

                facture.setBackground(
                        new Color(222,184,135));

                facture.addActionListener(e -> {

                    new FactureView(
                            c.getIdcommande(),
                            controller
                    ).setVisible(true);
                });

                right.add(facture);
            }

            card.add(details,BorderLayout.CENTER);
            card.add(right,BorderLayout.EAST);

            panel.add(card);
            panel.add(Box.createVerticalStrut(10));
        }

        return new JScrollPane(panel);
    }



    private void refresh(){

        dispose();

        new ServeurView().setVisible(true);
    }


    public static void main(String[] args) {

        new ServeurView().setVisible(true);
    }
}