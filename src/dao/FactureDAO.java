package dao;

import model.Facture;
import util.SingletonConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FactureDAO implements Idao<Facture> {

    Connection cnx = SingletonConnection.getConnection();

    @Override
    public void insert(Facture f) {
        String sql = "INSERT INTO facture (idfacture, montant_total, idcommande, date_facture) VALUES (?,?,?,?)";
        try {
            PreparedStatement ps = cnx.prepareStatement(sql);
            ps.setInt(1, f.getIdfacture());
            ps.setDouble(2, f.getMontantTotal());
            ps.setInt(3, f.getIdcommande());
            ps.setTimestamp(4, Timestamp.valueOf(f.getDateFacture()));
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(Facture f) {
        String sql = "UPDATE facture SET montant_total=?, idcommande=?, date_facture=? WHERE idfacture=?";
        try {
            PreparedStatement ps = cnx.prepareStatement(sql);
            ps.setDouble(1, f.getMontantTotal());
            ps.setInt(2, f.getIdcommande());
            ps.setTimestamp(3, Timestamp.valueOf(f.getDateFacture()));
            ps.setInt(4, f.getIdfacture());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Facture f) {
        String sql = "DELETE FROM facture WHERE idfacture=?";
        try {
            PreparedStatement ps = cnx.prepareStatement(sql);
            ps.setInt(1, f.getIdfacture());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Facture findById(int id) {
        String sql = "SELECT * FROM facture WHERE idfacture=?";
        try {
            PreparedStatement ps = cnx.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Facture(
                        rs.getInt("idfacture"),
                        rs.getDouble("montant_total"),
                        rs.getInt("idcommande"),
                        rs.getTimestamp("date_facture").toLocalDateTime()
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Facture> getAll() {
        List<Facture> list = new ArrayList<>();
        String sql = "SELECT * FROM facture";

        try {
            Statement st = cnx.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                list.add(new Facture(
                        rs.getInt("idfacture"),
                        rs.getDouble("montant_total"),
                        rs.getInt("idcommande"),
                        rs.getTimestamp("date_facture").toLocalDateTime()
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}


