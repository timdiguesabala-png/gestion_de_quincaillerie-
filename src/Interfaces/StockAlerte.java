package Interfaces;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import java.util.ArrayList;
import java.util.List;

public class StockAlerte {

    private Connection con;
    private PreparedStatement pst;
    private ResultSet rs;

    public StockAlerte() {
        con = DatabaseConnector.connect();
    }

    // Méthode pour vérifier les seuils
    public void verifierSeuils() {
        List<String> produitsSousSeuil = new ArrayList<>();
        String sql = "SELECT nom_produit, quantite_prod, seuil_stock FROM produit WHERE quantite_prod < seuil_stock";

        try {
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();

            while (rs.next()) {
                String nomProduit = rs.getString("nom_produit");
                int quantite = rs.getInt("quantite_prod");
                int seuil = rs.getInt("seuil_stock");

                // Ajout du produit sous seuil dans la liste
                produitsSousSeuil.add("Produit : " + nomProduit + " | Stock : " + quantite + " | Seuil : " + seuil);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Si des produits sont sous le seuil, afficher une alerte
        if (!produitsSousSeuil.isEmpty()) {
            String message = "Attention ! Les produits suivants sont sous le seuil de stock :\n\n";
            for (String produit : produitsSousSeuil) {
                message += produit + "\n";
            }

            // Afficher une boîte de dialogue
            JOptionPane.showMessageDialog(null, message, "Alerte Stock", JOptionPane.WARNING_MESSAGE);
        }
    }
}
