package controller;

import dao.MenuDAO;
import model.Menu;

import java.util.List;

public class MenuController {

    private MenuDAO menuDAO;

    public MenuController() {
        menuDAO = new MenuDAO();
    }

    public void ajouterMenu(Menu m) {

        if (m.getNom().isEmpty()) {
            System.out.println("Nom du menu vide !");
            return;
        }

        menuDAO.insert(m);
    }


    public void modifierMenu(Menu m) {

        if (m.getIdMenu() <= 0) {
            System.out.println("ID invalide !");
            return;
        }

        menuDAO.update(m);
    }

    public void supprimerMenu(Menu m) {
        menuDAO.delete(m);
    }

    
    public Menu getMenuById(int id) {
        return menuDAO.findById(id);
    }

 
    public List<Menu> getAllMenus() {
        return menuDAO.getAll();
    }
}