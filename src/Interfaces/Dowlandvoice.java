/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Interfaces;
  import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.util.JRLoader;

import javax.swing.*;
import java.io.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;

/**
 *
 * @author LENOVO
 */
public class Dowlandvoice {
    

/**
 *
 * @author HP
 */

    public class DownloadInvoice {

    public static void downloadInvoice(int invoiceId, String outputFilePath) {
        // Informations de connexion à la base de données
        String url = "jdbc:mysql://localhost:3306/database";
        String user = "root";
        String password = "";

        Connection connection = null;

        try {
            // Connexion à la base de données
            connection = DriverManager.getConnection(url, user, password);

            // Requête SQL pour récupérer les données de la facture
            String query = "SELECT id_facture, nom_client,nom_achat , montant_total,date_facture,photo_client FROM facture WHERE Code = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, invoiceId);
            ResultSet rs = preparedStatement.executeQuery();

            if (rs.next()) {
                // Lecture des données
            String Nom_achat = rs.getString("nom_achat");
            int Numéro_facture = rs.getInt("id_facture");
            String Date_facture = rs.getString("date_facture");
            String Nom_client = rs.getString("nom_client");
            double Montant_total = rs.getInt("montant_total");
            

                // Chargement du fichier .jasper
                File reportFile = new File("D:\\Menu retaurant\\Quincaillerie\\src\\vue\\report1.jasper");
                JasperReport jasperReport = (JasperReport) JRLoader.loadObject(reportFile);

                // Paramètres du rapport
                HashMap<String, Object> parameters = new HashMap<>();
                parameters.put(" Nom_achat ", Nom_achat);
                parameters.put("id_facture", Numéro_facture);
                parameters.put("date_facture", Date_facture);
                parameters.put(" Nom_client ", Nom_client);
                parameters.put("montant_total", Montant_total);
               
               
                // Génération du rapport
                JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, connection);

                // Exportation en PDF
                JasperExportManager.exportReportToPdfFile(jasperPrint, outputFilePath);

                JOptionPane.showMessageDialog(null, "Facture téléchargée avec succès à : " + outputFilePath);
            } else {
                JOptionPane.showMessageDialog(null, "Facture introuvable !");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erreur lors du téléchargement de la facture : " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

}
}

