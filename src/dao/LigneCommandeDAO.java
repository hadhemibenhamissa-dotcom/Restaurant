package dao;

import model.LigneCommande;
import util.SingletonConnection;

import java.sql.*;
import java.util.*;

public class LigneCommandeDAO {

    Connection cnx = SingletonConnection.getConnection();

    public void insert(LigneCommande l) {

        String sql = "INSERT INTO ligcmd (idplat, idcommande, quantite, prix_unitaire) VALUES (?,?,?,?)";

        try {
            PreparedStatement ps = cnx.prepareStatement(sql);

            ps.setInt(1, l.getIdplat());
            ps.setInt(2, l.getIdcommande());
            ps.setInt(3, l.getQuantite());
            ps.setDouble(4, l.getPrixUnitaire());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void deleteByCommande(int idCommande) {
        String sql = "DELETE FROM ligcmd WHERE idcommande = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(sql);
            ps.setInt(1, idCommande);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void deleteByPlat(int idPlat) {
        String sql = "DELETE FROM ligcmd WHERE idplat = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(sql);
            ps.setInt(1, idPlat);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<LigneCommande> getAll() {

        List<LigneCommande> list = new ArrayList<>();

        try {
            Statement st = cnx.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM ligcmd");

            while (rs.next()) {

                
                list.add(new LigneCommande(
                        rs.getInt("idcommande"),
                        rs.getInt("idplat"),
                        rs.getInt("quantite"),
                        rs.getDouble("prix_unitaire")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}