package model;

import java.time.LocalDateTime;
import java.util.Date;

public class Facture {
    private int idfacture;
    private double montantTotal;
    private LocalDateTime dateFacture;
    private int idcommande;

    public Facture() {}

    public Facture(int idfacture, double montantTotal, int i, LocalDateTime localDateTime) {
        this.idfacture = idfacture;
        this.montantTotal = montantTotal;
        this.dateFacture = localDateTime;
        this.idcommande = i;
    }

    public int getIdfacture() { return idfacture; }
    public void setIdfacture(int idfacture) { this.idfacture = idfacture; }
    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }

    public LocalDateTime getDateFacture() { return dateFacture; }
    public void setDateFacture(LocalDateTime dateFacture) { this.dateFacture = dateFacture; }

    public int getIdcommande() { return idcommande; }
    public void setIdcommande(int idcommande) { this.idcommande = idcommande; }
}
