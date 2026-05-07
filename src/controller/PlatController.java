package controller;

import dao.PlatDAO;
import model.Plat;

import java.util.List;

public class PlatController {

    private PlatDAO platDAO;

    public PlatController() {
        this.platDAO = new PlatDAO();
    }

    public void ajouterPlat(Plat p) {
        platDAO.insert(p);
    }

    public void modifierPlat(Plat p) {
        platDAO.update(p);
    }

    public void supprimerPlat(int idplat) {
        Plat p = platDAO.findById(idplat);
        if (p != null) {
            platDAO.delete(p);
        }
    }


    public List<Plat> getAllPlats() {
        return platDAO.getAll();
    }


    public Plat getPlatById(int id) {
        return platDAO.findById(id);
    }

}