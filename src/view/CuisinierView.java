package view;

import controller.CommandeController;
import controller.PlatController;
import model.Commande;
import model.EtatCommande;
import model.Plat;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CuisinierView extends JFrame {

    
    private CommandeController commandeController = new CommandeController();
    private PlatController platController = new PlatController();

    
    private DefaultTableModel modelPlat;
    private DefaultTableModel modelDemandee;
    private DefaultTableModel modelEnCours;
    private DefaultTableModel modelPrete;
    private DefaultTableModel modelServie;

    private JTextField txtId;
    private JTextField txtNom;
    private JTextField txtPrix;
    private JTextField txtMenu;
    private JTextField txtImage;

    private JTable tablePlat;

    public CuisinierView() {

        setTitle("👨‍🍳 Interface Cuisinier");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();

        tabs.add("🍕 Gestion Menus", createMenuPanel());
        tabs.add("🟡 Commandes Demandées", createCommandePanel(EtatCommande.DEMANDEE));
        tabs.add("🟠 Commandes En Cours", createCommandePanel(EtatCommande.EN_COURS));
        tabs.add("🟢 Commandes Prêtes", createCommandePanel(EtatCommande.PRETE));
        tabs.add("✔ Commandes Servies", createCommandePanel(EtatCommande.SERVIE));

        add(tabs);
    }

   

    private JPanel createMenuPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245,235,220));

        
        modelPlat = new DefaultTableModel(
                new String[]{"ID","Nom","Prix","Menu","Image"},0);

        tablePlat = new JTable(modelPlat);

        JScrollPane sp = new JScrollPane(tablePlat);

        
        JPanel form = new JPanel(new GridLayout(5,2,10,10));
        form.setBorder(BorderFactory.createTitledBorder("Informations Plat"));

        txtId = new JTextField();
        txtNom = new JTextField();
        txtPrix = new JTextField();
        txtMenu = new JTextField();
        txtImage = new JTextField();

        form.add(new JLabel("ID"));
        form.add(txtId);

        form.add(new JLabel("Nom"));
        form.add(txtNom);

        form.add(new JLabel("Prix"));
        form.add(txtPrix);

        form.add(new JLabel("ID Menu"));
        form.add(txtMenu);

        form.add(new JLabel("Image"));
        form.add(txtImage);

     
        JPanel buttons = new JPanel(new GridLayout(1,5,10,10));

        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnEnregistrer = new JButton("Enregistrer");
        JButton btnFermer = new JButton("Fermer");

        Color beige = new Color(222,184,135);

        JButton[] btns = {
                btnAjouter,
                btnModifier,
                btnSupprimer,
                btnEnregistrer,
                btnFermer
        };

        for(JButton b : btns){
            b.setBackground(beige);
            b.setFocusPainted(false);
            buttons.add(b);
        }

        btnAjouter.addActionListener(e -> {

            Plat p = new Plat(
                    Integer.parseInt(txtId.getText()),
                    txtNom.getText(),
                    Double.parseDouble(txtPrix.getText()),
                    true,
                    Integer.parseInt(txtMenu.getText()),
                    txtImage.getText()
            );

            platController.ajouterPlat(p);

            JOptionPane.showMessageDialog(this,
                    "Plat ajouté ✔");

            loadPlats();
        });

       
        btnModifier.addActionListener(e -> {

            Plat p = new Plat(
                    Integer.parseInt(txtId.getText()),
                    txtNom.getText(),
                    Double.parseDouble(txtPrix.getText()),
                    true,
                    Integer.parseInt(txtMenu.getText()),
                    txtImage.getText()
            );

            platController.modifierPlat(p);

            JOptionPane.showMessageDialog(this,
                    "Plat modifié ✔");

            loadPlats();
        });

   
        btnSupprimer.addActionListener(e -> {

            Plat p = new Plat();
            p.setIdplat(Integer.parseInt(txtId.getText()));

            platController.supprimerPlat(p.getIdplat());

            JOptionPane.showMessageDialog(this,
                    "Plat supprimé ✔");

            loadPlats();
        });

      
        btnEnregistrer.addActionListener(e -> {

            JOptionPane.showMessageDialog(this,
                    "Données enregistrées ✔");
        });

        
        btnFermer.addActionListener(e -> dispose());

        tablePlat.getSelectionModel().addListSelectionListener(e -> {

            int row = tablePlat.getSelectedRow();

            if(row != -1){

                txtId.setText(modelPlat.getValueAt(row,0).toString());
                txtNom.setText(modelPlat.getValueAt(row,1).toString());
                txtPrix.setText(modelPlat.getValueAt(row,2).toString());
                txtMenu.setText(modelPlat.getValueAt(row,3).toString());
                txtImage.setText(modelPlat.getValueAt(row,4).toString());
            }
        });

        JPanel south = new JPanel(new BorderLayout());

        south.add(form,BorderLayout.CENTER);
        south.add(buttons,BorderLayout.SOUTH);

        panel.add(sp,BorderLayout.CENTER);
        panel.add(south,BorderLayout.SOUTH);

        loadPlats();

        return panel;
    }



    private JScrollPane createCommandePanel(EtatCommande etat) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(245,235,220));

        List<Commande> list =
                commandeController.getCommandesParEtat(etat);

        if(list.isEmpty()){

            JLabel vide = new JLabel("Aucune commande");
            vide.setFont(new Font("Arial",Font.BOLD,18));

            panel.add(vide);
        }

        for(Commande c : list){

            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(Color.WHITE);

            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            new Color(210,180,140),2),
                    BorderFactory.createEmptyBorder(10,10,10,10)
            ));

          
            JTextArea details = new JTextArea();

            details.setEditable(false);
            details.setBackground(Color.WHITE);

            String text =
                    "Commande #" + c.getIdcommande()
                    + "\nClient : " + c.getIdClient()
                    + "\n\nPlats :\n";

           
            var lignes =
                    commandeController.getLignesCommande(
                            c.getIdcommande());

            for(var l : lignes){

                text += "- Plat "
                        + l.getIdplat()
                        + " | Quantité : "
                        + l.getQuantite()
                        + "\n";
            }

            details.setText(text);

            
            JPanel right = new JPanel();
            right.setBackground(Color.WHITE);

            if(etat == EtatCommande.DEMANDEE){

                JButton commencer =
                        new JButton("▶ Commencer");

                JButton annuler =
                        new JButton("❌ Annuler");

                commencer.setBackground(
                        new Color(222,184,135));

                annuler.setBackground(
                        new Color(200,120,120));

                commencer.addActionListener(e -> {

                    commandeController.updateEtat(
                            c.getIdcommande(),
                            EtatCommande.EN_COURS);

                    JOptionPane.showMessageDialog(this,
                            "Commande en cours ✔");

                    refresh();
                });

                annuler.addActionListener(e -> {

                    commandeController.supprimerCommande(
                            c.getIdcommande());

                    JOptionPane.showMessageDialog(this,
                            "Commande annulée ✔");

                    refresh();
                });

                right.add(commencer);
                right.add(annuler);
            }

            else if(etat == EtatCommande.EN_COURS){

                JButton pret =
                        new JButton("🍽 Commande prête");

                pret.setBackground(
                        new Color(222,184,135));

                pret.addActionListener(e -> {

                    commandeController.updateEtat(
                            c.getIdcommande(),
                            EtatCommande.PRETE);

                    JOptionPane.showMessageDialog(this,
                            "Notification envoyée au serveur ✔");

                    refresh();
                });

                right.add(pret);
            }

            card.add(details,BorderLayout.CENTER);
            card.add(right,BorderLayout.EAST);

            panel.add(card);
            panel.add(Box.createVerticalStrut(10));
        }

        return new JScrollPane(panel);
    }



    private void loadPlats(){

        modelPlat.setRowCount(0);

        List<Plat> plats = platController.getAllPlats();

        for(Plat p : plats){

            modelPlat.addRow(new Object[]{
                    p.getIdplat(),
                    p.getNom(),
                    p.getPrix(),
                    p.getIdmenu(),
                    p.getImage()
            });
        }
    }



    private void refresh(){

        dispose();

        new CuisinierView().setVisible(true);
    }



    public static void main(String[] args) {

        new CuisinierView().setVisible(true);
    }
}