package controller;

import dao.CommandeDAO;
import dao.LigneCommandeDAO;
import dao.PlatDAO;

import model.Commande;
import model.LigneCommande;
import model.Plat;
import model.EtatCommande;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CommandeController {

    private CommandeDAO commandeDAO = new CommandeDAO();
    private LigneCommandeDAO ligneDAO = new LigneCommandeDAO();
    private PlatDAO platDAO = new PlatDAO();

    private List<LigneCommande> panier = new ArrayList<>();

    public void ajouterPlatAuPanier(int idPlat) {

        Plat p = platDAO.findById(idPlat);

        if (p != null && p.isDisponible()) {

            for (LigneCommande l : panier) {
                if (l.getIdplat() == idPlat) {
                    l.setQuantite(l.getQuantite() + 1);
                    return;
                }
            }

            panier.add(new LigneCommande(
                    0,
                    idPlat,
                    1,
                    p.getPrix()
            ));
        }
    }


    public void supprimerPlatDuPanier(int idPlat) {

        for (int i = 0; i < panier.size(); i++) {

            LigneCommande l = panier.get(i);

            if (l.getIdplat() == idPlat) {

                if (l.getQuantite() > 1) {
                    l.setQuantite(l.getQuantite() - 1);
                } else {
                    panier.remove(i);
                }
                return;
            }
        }
    }

    public List<LigneCommande> getPanier() {
        return panier;
    }

    public Commande validerCommande(int idCommande, int idClient, int idServeur) {

        if (panier.isEmpty()) {
            System.out.println("Panier vide !");
            return null;
        }

        Commande c = new Commande(
                idCommande,
                EtatCommande.DEMANDEE,
                LocalDateTime.now(),
                idClient,
                idServeur
        );

        commandeDAO.insert(c);

        for (LigneCommande l : panier) {
            l.setIdcommande(idCommande);
            ligneDAO.insert(l);
        }

        panier.clear();

        return c;
    }

    public List<Commande> getCommandesParEtat(EtatCommande etat) {

        List<Commande> res = new ArrayList<>();

        for (Commande c : commandeDAO.getAll()) {
            if (c.getEtat() == etat) {
                res.add(c);
            }
        }

        return res;
    }

    public void updateEtat(int idCommande, EtatCommande etat) {

        Commande c = commandeDAO.findById(idCommande);

        if (c != null) {
            c.setEtat(etat);
            commandeDAO.update(c);
        }
    }


    public List<Plat> getAllPlats() {
        return platDAO.getAll();
    }

    public Plat getPlatById(int id) {
        return platDAO.findById(id);
    }

    public Commande getCommandeById(int id) {
        return commandeDAO.findById(id);
    }

 public List<LigneCommande> getLignesCommande(int idCommande) {

     List<LigneCommande> all = ligneDAO.getAll();
     List<LigneCommande> res = new ArrayList<>();

     for (LigneCommande l : all) {
         if (l.getIdcommande() == idCommande) {
             res.add(l);
         }
     }

     return res;
 }
public void supprimerCommande(int idCommande) {

  Commande c = commandeDAO.findById(idCommande);

  if (c != null) {
      commandeDAO.delete(c);
  }
}
}