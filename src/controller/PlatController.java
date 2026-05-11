package controller;

import dao.LigneCommandeDAO;  
import dao.PlatDAO;
import model.Plat;
import java.util.List;

public class PlatController {

    private PlatDAO platDAO;
    private LigneCommandeDAO ligneDAO = new LigneCommandeDAO(); 

    public PlatController() {
        this.platDAO = new PlatDAO();
    }

    public void ajouterPlat(Plat p) {
        platDAO.insert(p);
    }

    public void modifierPlat(Plat p) {
        platDAO.update(p);
    }

    public void supprimerPlat(int idPlat) {
        ligneDAO.deleteByPlat(idPlat);   
        platDAO.supprimerById(idPlat);   
    }

    public List<Plat> getAllPlats() {
        return platDAO.getAll();
    }

    public Plat getPlatById(int id) {
        return platDAO.findById(id);
    }
    
    
    
}