package model;

public class Menu {

    private int idMenu;
    private String nom;
    private String description;
   

    public Menu(int idMenu, String nom, String description) {
        this.idMenu = idMenu;
        this.nom = nom;
        this.description = description;
        
    }
    
    public Menu() {}

    public int getIdMenu() { return idMenu; }
    public void setIdMenu(int idMenu) { this.idMenu = idMenu; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }


}
