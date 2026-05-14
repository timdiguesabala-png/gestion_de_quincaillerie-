package Interfaces;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.io.File;
import javax.swing.JFrame;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

public class MainDashboard extends javax.swing.JFrame {

    private Connection con;
    private PreparedStatement pst;
    private ResultSet rs;

    public MainDashboard(String role) {

        initComponents();

        // Désactiver les boutons si le rôle est "Caissier"
        if (role.equalsIgnoreCase("caissière")) {
            btnProduit.setEnabled(false);
            btnFournisseur.setEnabled(false);
            btnClient.setEnabled(false);
            
            btnParametre.setVisible(false);
        }
        
        jTabbedPane1.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected void paintTabArea(Graphics g, int tabPlacement, int selectedIndex) {
                // Ne rien dessiner pour masquer les onglets
            }
        });
        jTabbedPane1.setBorder(BorderFactory.createEmptyBorder());

        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        // Connexion à la base de données
        con = DatabaseConnector.connect();
        //Connect();
        UpdateFunction();
        Fetch();
        TableauFournisseur();
        TableauClient();
        TableuTrie();
        Tableu1Trie();
        Tableu3Trie();
        Tableu4Trie();
        Tableu5Trie();
        TableProduit();
        configurerTableCible();
        TableVente();
        
        TableauFacture();
        TableFacture();
        TableauUtilisateur();
        //creerGraphique();
      
        txtSearcheF.setText("Recherche rapide...");
        txtSearcheF.setForeground(Color.GRAY);
        StockAlerte stockAlerte = new StockAlerte();
        stockAlerte.verifierSeuils();

        try {
            pst = con.prepareStatement("SELECT valeur FROM parametres WHERE cle = 'nom_quincaillerie'");
            rs = pst.executeQuery();

            if (rs.next()) {
                String nomQuincaillerie = rs.getString("valeur");
                nomQuin.setText(nomQuincaillerie);
                mettreAJourEntete(nomQuincaillerie); // Afficher dans l'en-tête
            }
        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement du nom : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }

    }

    private void mettreAJourEntete(String nomQuincaillerie) {
        jLabel1.setText(nomQuincaillerie);
    }

    
   

   
    public void TableVente() {
        try {
            int req;
            pst = con.prepareStatement("SELECT nom_produit, prix_produit, quantite_produit, nom_client, nom_achat, date_achat FROM vente");
            rs = pst.executeQuery();

            ResultSetMetaData rss = rs.getMetaData();
            req = rss.getColumnCount();

            DefaultTableModel df = (DefaultTableModel) jTable6.getModel();
            df.setRowCount(0);

            while (rs.next()) {
                Vector v2 = new Vector();
                for (int a = 1; a <= req; a++) {
                    v2.add(rs.getString("nom_produit"));
                    v2.add(rs.getString("prix_produit"));
                    v2.add(rs.getString("quantite_produit"));
                    v2.add(rs.getString("nom_client"));
                    v2.add(rs.getString("nom_achat"));
                    v2.add(rs.getString("date_achat"));
                }
                df.addRow(v2);
            }

        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

   
    //pour le champs de recherche 
     public void TableFacture() {
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(jTable8.getModel());
        jTable8.setRowSorter(sorter);
    }
    
    public void Tableu1Trie() {
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(jTable1.getModel());
        jTable1.setRowSorter(sorter);
    }

    public void TableuTrie() {
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(jTable2.getModel());
        jTable2.setRowSorter(sorter);
    }

    public void Tableu3Trie() {
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(jTable3.getModel());
        jTable3.setRowSorter(sorter);
    }

    public void Tableu4Trie() {
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(jTable4.getModel());
        jTable4.setRowSorter(sorter);
    }

    public void Tableu5Trie() {
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(jTable6.getModel());
        jTable6.setRowSorter(sorter);
    }

    public void UpdateFunction() {
        /*try {
            pst = con.prepareStatement("SELECT id_produit FROM produit");
            rs = pst.executeQuery();
            txtid.removeAllItems();
            while (rs.next()) {
                txtid.addItem(rs.getString(1));
            }
        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class.getName()).log(Level.SEVERE, null, ex);
        }*/
    }

    public void TableProduit() {
        try {
            int req;
            pst = con.prepareStatement("SELECT nom_produit, prix_produit, quantite_prod, description FROM produit");
            rs = pst.executeQuery();

            ResultSetMetaData rss = rs.getMetaData();
            req = rss.getColumnCount();

            DefaultTableModel df = (DefaultTableModel) jTable3.getModel();
            df.setRowCount(0);

            while (rs.next()) {
                Vector v2 = new Vector();
                for (int a = 1; a <= req; a++) {
                    v2.add(rs.getString("nom_produit"));
                    v2.add(rs.getString("prix_produit"));
                    v2.add(rs.getString("quantite_prod"));
                    v2.add(rs.getString("description"));
                }
                df.addRow(v2);
            }

        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void Fetch() {

        try {
            int q;
            pst = con.prepareStatement("SELECT * FROM produit");
            rs = pst.executeQuery();

            ResultSetMetaData rss = rs.getMetaData();
            q = rss.getColumnCount();

            DefaultTableModel df = (DefaultTableModel) jTable1.getModel();
            df.setRowCount(0);

            while (rs.next()) {
                Vector v2 = new Vector();
                for (int a = 1; a <= q; a++) {
                    v2.add(rs.getString("id_produit"));
                    v2.add(rs.getString("nom_produit"));
                    v2.add(rs.getString("prix_produit"));
                    v2.add(rs.getString("quantite_prod"));
                    v2.add(rs.getString("date_entree"));
                    v2.add(rs.getString("description"));
                    v2.add(rs.getString("seuil_stock"));
                }
                df.addRow(v2);
            }

        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    public void TableauFournisseur() {
        try {
            int q;
            pst = con.prepareStatement("SELECT * FROM fournisseur");
            rs = pst.executeQuery();
            ResultSetMetaData rss = rs.getMetaData();
            q = rss.getColumnCount();
            DefaultTableModel df = (DefaultTableModel) jTable2.getModel();
            df.setRowCount(0);

            while (rs.next()) {
                Vector v2 = new Vector();
                for (int a = 1; a <= q; a++) {
                    v2.add(rs.getString("id_Fournisseur"));
                    v2.add(rs.getString("nomFournisseur"));
                    v2.add(rs.getString("prenomFournisseur"));
                    v2.add(rs.getString("tel"));
                    v2.add(rs.getString("typeProduit"));
                }
                df.addRow(v2);
            }
        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void supprimerFournisseur() {
        //verifier si une ligne est selectionné
        int selectedRow = jTable2.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un Fournisseur à supprimer !");
            return;
        }

        // recuperons l'id du fournisseur
        int id = Integer.parseInt(jTable2.getValueAt(selectedRow, 0).toString());
        //demande confirmation de l'utilisateur
        int confirmation = JOptionPane.showConfirmDialog(this, "êtes vous sûr de vouloir supprimer cet fournisseur ?", "confirmation", JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            try {
                pst = con.prepareStatement("DELETE FROM fournisseur WHERE id_fournisseur =?");
                // associer l'id au parametre

                pst.setInt(1, id);

                int k = pst.executeUpdate();

                if (k == 1) {
                    JOptionPane.showMessageDialog(this, "Fournisseur supprimer avec succès!");
                    // Supprimer la ligne du tableau
                    DefaultTableModel model = (DefaultTableModel) jTable2.getModel();
                    model.removeRow(selectedRow);
                    txtnomf.setText("");
                    txtprenomf.setText("");
                    txtnumberf.setText("");
                    txttypepf.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Erreur : Fournisseur non supprimer");
                }
                // fermer la connexion 
                //pst.close();
                //con.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void supprimerProduit() {
        //verifier si une ligne est selectionné
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit à supprimer !");
            return;
        }

        // recuperons l'id du fournisseur
        int id = Integer.parseInt(jTable1.getValueAt(selectedRow, 0).toString());
        //demande confirmation de l'utilisateur
        int confirmation = JOptionPane.showConfirmDialog(this, "êtes vous sûr de vouloir supprimer cet produit ?", "confirmation", JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            try {
                pst = con.prepareStatement("DELETE FROM produit WHERE id_produit =?");
                // associer l'id au parametre

                pst.setInt(1, id);

                int k = pst.executeUpdate();

                if (k == 1) {
                    JOptionPane.showMessageDialog(this, "Produit supprimer avec succès!");
                    // Supprimer la ligne du tableau
                    DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
                    model.removeRow(selectedRow);
                    txtnomprod.setText("");
                    txtquantite.setText("");
                    txtprix.setText("");
                    txtdate.setDateFormatString(null);
                    txtdesc.setText("");
                    seuilStock.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Erreur : Produit non supprimer");
                }
                // fermer la connexion 
                // pst.close();
                // con.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void supprimerClient() {
        //verifier si une ligne est selectionné
        int selectedRow = jTable4.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un client à supprimer !");
            return;
        }

        // recuperons l'id du client
        int id = Integer.parseInt(jTable4.getValueAt(selectedRow, 0).toString());
        //demande confirmation de l'utilisateur
        int confirmation = JOptionPane.showConfirmDialog(this, "êtes vous sûr de vouloir supprimer cet client ?", "confirmation", JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            try {
                pst = con.prepareStatement("DELETE FROM client WHERE idClient =?");
                // associer l'id au parametre

                pst.setInt(1, id);

                int k = pst.executeUpdate();

                if (k == 1) {
                    JOptionPane.showMessageDialog(this, "Client supprimer avec succès!");
                    // Supprimer la ligne du tableau
                    DefaultTableModel model = (DefaultTableModel) jTable4.getModel();
                    model.removeRow(selectedRow);
                    nomclient.setText("");
                    emailclient.setText("");
                    photoclient.setText("");

                } else {
                    JOptionPane.showMessageDialog(this, "Erreur : Client non supprimer");
                }
                // fermer la connexion 
                // pst.close();
                //con.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /*  public void recupererLigneSelectionnes() {
        int[] selectedRows = jTable3.getSelectedRows();
        List<String> produitsSelectionnes = new ArrayList<>();
        for (int row : selectedRows) {
            String nomProduit = jTable3.getValueAt(row, 0).toString(); // pour le nom
            String prix = jTable3.getValueAt(row, 1).toString();
            String quantite = jTable3.getValueAt(row, 2).toString();
            //produitsSelectionnes.add(nomProduit + " - Prix:" + prix + " - Quantite: " + quantite);

            txtproduitselect.setText(nomProduit);
            txtprixselect.setText(prix);
            txtquantiteselect.setText(quantite);
        }
    }
     */
    public void transfererLigneSelectionnees() {
        if (jTable5.getModel() == null || jTable5.getRowCount() == 0) {
            configurerTableCible();
        }

        // Récupérer les lignes sélectionnées dans jTable3
        int[] selectedRows = jTable3.getSelectedRows();

        // Obtenir le modèle de la table cible
        DefaultTableModel modelCible = (DefaultTableModel) jTable5.getModel();

        // Parcourir les lignes sélectionnées
        for (int row : selectedRows) {
            // Récupérer les valeurs des colonnes
            String nomProduit = jTable3.getValueAt(row, 0).toString();
            String prix = jTable3.getValueAt(row, 1).toString();
            String quantite = jTable3.getValueAt(row, 2).toString();

            // Vérifier si la ligne existe déjà dans la table cible
            if (!ligneExisteDansTable(jTable5, nomProduit, prix, quantite)) {
                // Ajouter les données au modèle de la table cible
                modelCible.addRow(new Object[]{nomProduit, prix, quantite});
            }
        }
    }

    private boolean ligneExisteDansTable(JTable table, String nomProduit, String prix, String quantite) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();

        for (int i = 0; i < model.getRowCount(); i++) {
            String nomProduitExist = model.getValueAt(i, 0).toString();
            String prixExist = model.getValueAt(i, 1).toString();
            String quantiteExist = model.getValueAt(i, 2).toString();

            if (nomProduit.equals(nomProduitExist) && prix.equals(prixExist) && quantite.equals(quantiteExist)) {
                return true; // La ligne existe déjà
            }
        }

        return false; // La ligne n'existe pas
    }

    public void configurerTableCible() {
        DefaultTableModel modelCible = new DefaultTableModel(new Object[]{"Nom du Produit", "Prix", "Quantité"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return column != 2;
            }
        };

        jTable5.setModel(modelCible);
    }

    public void TableauClient() {
        try {
            int q;
            pst = con.prepareStatement("SELECT idClient, nomClient, email FROM client");
            rs = pst.executeQuery();
            ResultSetMetaData rss = rs.getMetaData();
            q = rss.getColumnCount();
            DefaultTableModel df = (DefaultTableModel) jTable4.getModel();
            df.setRowCount(0);


            while (rs.next()) {
                Vector v2 = new Vector();
                for (int a = 1; a <= q; a++) {
                    v2.add(rs.getString("idClient"));
                    v2.add(rs.getString("nomClient"));
                    v2.add(rs.getString("email"));
                    

                }
                df.addRow(v2);

            }
        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class
                    .getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void vendreProduit() {
        DefaultTableModel model = (DefaultTableModel) jTable5.getModel();
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Aucun produit à vendre. Veuillez ajouter des produits au tableau avant de continuer.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String NomClient = nomclientachat.getText();
        String NomAchat = nomachat.getText();
        String photo = photoclient1.getText();
        Date dateAchat = dateachat.getDate();

        if (dateAchat == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une date");
            return;
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(dateAchat);

        if (NomClient.isEmpty() || NomAchat.isEmpty() || photo.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir toutes les informations du client !");
            return;
        }

        double montantTotal = 0.0;
        boolean validationFailed = false;
        int idFacture = -1; // ID de la facture insérée

        try {
            // Étape 1 : Valider toutes les lignes avant d'insérer
            for (int i = 0; i < jTable5.getRowCount(); i++) {
                String nomPro = jTable5.getValueAt(i, 0).toString();
                int quantiteAchat = Integer.parseInt(jTable5.getValueAt(i, 2).toString());

                pst = con.prepareStatement("SELECT quantite_prod FROM produit WHERE nom_produit = ?");
                pst.setString(1, nomPro);
                rs = pst.executeQuery();

                if (rs.next()) {
                    int quantiteDansDB = rs.getInt("quantite_prod");
                    if (quantiteAchat > quantiteDansDB) {
                        JOptionPane.showMessageDialog(this, "Erreur : Quantité trop grande pour le produit : " + nomPro);
                        return; // Arrêter si une erreur est trouvée
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Erreur : Produit introuvable dans la base de données : " + nomPro);
                    return; // Arrêter si un produit n'existe pas
                }
            }

            con.setAutoCommit(false); // Début de la transaction

            // Étape 2 : Calculer le montant total
            for (int i = 0; i < jTable5.getRowCount(); i++) {
                double Prix = Double.parseDouble(jTable5.getValueAt(i, 1).toString());
                int quantiteAchat = Integer.parseInt(jTable5.getValueAt(i, 2).toString());
                montantTotal += Prix * quantiteAchat;
            }

            // Étape 3 : Insérer les données dans la table facture
            pst = con.prepareStatement(
                    "INSERT INTO facture (nom_client, nom_achat, montant_total, date_facture, photo_client) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS // Récupérer l'ID généré
            );
            pst.setString(1, NomClient);
            pst.setString(2, NomAchat);
            pst.setDouble(3, montantTotal);
            pst.setString(4, date);
            pst.setString(5, photo);
            pst.executeUpdate();

            // Récupérer l'ID de la facture insérée
            rs = pst.getGeneratedKeys();
            if (rs.next()) {
                idFacture = rs.getInt(1);
            }

            // Étape 4 : Insérer les produits vendus dans les tables `vente` et `details_facture`
            for (int i = 0; i < jTable5.getRowCount(); i++) {
                String nomPro = jTable5.getValueAt(i, 0).toString();
                double Prix = Double.parseDouble(jTable5.getValueAt(i, 1).toString());
                int quantiteAchat = Integer.parseInt(jTable5.getValueAt(i, 2).toString());

                // Insérer dans la table vente
                pst = con.prepareStatement(
                        "INSERT INTO vente (nom_produit, prix_produit, quantite_produit, nom_client, nom_achat, photo_client, date_achat, id_facture) VALUES(?,?,?,?,?,?,?,?)"
                );
                pst.setString(1, nomPro);
                pst.setDouble(2, Prix);
                pst.setInt(3, quantiteAchat);
                pst.setString(4, NomClient);
                pst.setString(5, NomAchat);
                pst.setString(6, photo);
                pst.setString(7, date);
                pst.setInt(8, idFacture);
                pst.executeUpdate();

                // Insérer dans la table details_facture
                pst = con.prepareStatement(
                        "INSERT INTO details_facture (id_facture, nom_produit, quantite, prix_unitaire, sous_total) VALUES (?, ?, ?, ?, ?)"
                );
                pst.setInt(1, idFacture);
                pst.setString(2, nomPro);
                pst.setInt(3, quantiteAchat);
                pst.setDouble(4, Prix);
                pst.setDouble(5, Prix * quantiteAchat);
                pst.executeUpdate();

                // Mettre à jour la quantité en stock
                pst = con.prepareStatement("UPDATE produit SET quantite_prod = quantite_prod - ? WHERE nom_produit = ?");
                pst.setInt(1, quantiteAchat);
                pst.setString(2, nomPro);
                pst.executeUpdate();
            }

            con.commit(); // Valider la transaction
            JOptionPane.showMessageDialog(this, "Vente validée avec succès !\nMontant total payé : " + montantTotal + " FCFA");

            // Réinitialiser les champs et les tableaux
            TableVente();
           
            nomclientachat.setText("");
            nomachat.setText("");
            photoclient1.setText("");
            cadrePhoto.setIcon(null);
            model.setRowCount(0);
            afficherRecu(NomClient, date, idFacture, montantTotal);

            TableProduit();
            Fetch();
           
            TableauFacture();
            quantitechange.setText("");

        } catch (Exception e) {
            try {
                con.rollback(); // Annuler la transaction en cas d'erreur
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(this, "Erreur SQL : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void afficherRecu(String nomClient, String date, int idFacture, double montantTotal) {
        StringBuilder recu = new StringBuilder();
        recu.append("OLiTech Quincaillerie\n")
                .append("Adresse : [Lomé-Togo]\n")
                .append("Téléphone : [+228 97240460]\n")
                .append("--------------------------------------\n")
                .append("                REÇU DE VENTE\n")
                .append("--------------------------------------\n\n")
                .append("Nom du client : ").append(nomClient).append("\n")
                .append("Date : ").append(date).append("\n\n")
                .append("Produits achetés :\n")
                .append("--------------------------------------\n")
                .append(String.format("%-15s%-10s%-15s%-10s\n", "Produit", "Quantité", "Prix Unitaire", "Sous-total"))
                .append("--------------------------------------\n");

        try {
            // Récupérer les détails des produits depuis la base
            pst = con.prepareStatement("SELECT nom_produit, quantite, prix_unitaire, sous_total FROM details_facture WHERE id_facture = ?");
            pst.setInt(1, idFacture);
            rs = pst.executeQuery();

            while (rs.next()) {
                String produit = rs.getString("nom_produit");
                int quantite = rs.getInt("quantite");
                double prixUnitaire = rs.getDouble("prix_unitaire");
                double sousTotal = rs.getDouble("sous_total");

                recu.append(String.format("%-15s%-10d%-15.2f%-10.2f\n", produit, quantite, prixUnitaire, sousTotal));
            }

            recu.append("--------------------------------------\n")
                    .append(String.format("%-15s%-10s%-15s%-10.2f\n", "", "", "Total :", montantTotal));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la récupération des détails de la facture : " + e.getMessage());
            e.printStackTrace();
            return;
        }

        // Afficher le reçu dans une fenêtre
        JTextArea textArea = new JTextArea(recu.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);

        JOptionPane.showMessageDialog(this, scrollPane, "Reçu de Vente", JOptionPane.INFORMATION_MESSAGE);
    }

    private void TableauFacture() {
        try {
            int req;
            pst = con.prepareStatement("SELECT id_facture, nom_client, nom_achat, montant_total, date_facture FROM facture");
            rs = pst.executeQuery();

            ResultSetMetaData rss = rs.getMetaData();
            req = rss.getColumnCount();

            DefaultTableModel df = (DefaultTableModel) jTable8.getModel();
            df.setRowCount(0);

            while (rs.next()) {
                Vector v2 = new Vector();
                for (int a = 1; a <= req; a++) {
                    v2.add(rs.getString("id_facture"));
                    v2.add(rs.getString("nom_client"));
                    v2.add(rs.getString("nom_achat"));
                    v2.add(rs.getString("montant_total"));
                    v2.add(rs.getString("date_facture"));
                }
                df.addRow(v2);
            }

        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void TableauUtilisateur() {
        try {
            int req;
            pst = con.prepareStatement("SELECT idLogin, username, password, role FROM connexion");
            rs = pst.executeQuery();

            ResultSetMetaData rss = rs.getMetaData();
            req = rss.getColumnCount();

            DefaultTableModel df = (DefaultTableModel) jTable9.getModel();
            df.setRowCount(0);

            while (rs.next()) {
                Vector v2 = new Vector();
                for (int a = 1; a <= req; a++) {
                    v2.add(rs.getString("username"));
                    v2.add(rs.getString("password"));
                    v2.add(rs.getString("role"));
                    v2.add(rs.getString("idLogin"));
                   
                }
                df.addRow(v2);
            }

        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jSeparator2 = new javax.swing.JSeparator();
        jSeparator3 = new javax.swing.JSeparator();
        jLabel4 = new javax.swing.JLabel();
        kButton3 = new com.k33ptoo.components.KButton();
        kButton2 = new com.k33ptoo.components.KButton();
        btnFournisseur = new com.k33ptoo.components.KButton();
        btnClient = new com.k33ptoo.components.KButton();
        kButton8 = new com.k33ptoo.components.KButton();
        btnParametre = new javax.swing.JLabel();
        btnProduit = new com.k33ptoo.components.KButton();
        jPanel2 = new javax.swing.JPanel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        txtnomprod = new javax.swing.JTextField();
        txtprix = new javax.swing.JTextField();
        txtquantite = new javax.swing.JTextField();
        btnadd = new javax.swing.JButton();
        btnupdate = new javax.swing.JButton();
        btndelete = new javax.swing.JButton();
        kGradientPanel1 = new keeptoo.KGradientPanel();
        jLabel15 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        txtdate = new com.toedter.calendar.JDateChooser();
        txtdesc = new javax.swing.JTextField();
        seuilStock = new javax.swing.JTextField();
        jLabel32 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        txtRechercheP = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jPanel14 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        txtnomf = new javax.swing.JTextField();
        txtprenomf = new javax.swing.JTextField();
        txttypepf = new javax.swing.JTextField();
        txtnumberf = new javax.swing.JTextField();
        btnUpdateF = new javax.swing.JButton();
        btnDeleteF = new javax.swing.JButton();
        btnAddF = new com.k33ptoo.components.KButton();
        kGradientPanel2 = new keeptoo.KGradientPanel();
        jLabel22 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        txtSearcheF = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jPanel18 = new javax.swing.JPanel();
        jLabel34 = new javax.swing.JLabel();
        imageclient = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        nomclient = new javax.swing.JTextField();
        emailclient = new javax.swing.JTextField();
        photoclient = new javax.swing.JTextField();
        btnajoutclient = new javax.swing.JButton();
        btnupdateclient = new javax.swing.JButton();
        btndeleteclient = new javax.swing.JButton();
        btnChoisirImg = new javax.swing.JButton();
        kGradientPanel3 = new keeptoo.KGradientPanel();
        jLabel37 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable4 = new javax.swing.JTable();
        jLabel38 = new javax.swing.JLabel();
        txtSearcheClient = new javax.swing.JTextField();
        jPanel12 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jLabel26 = new javax.swing.JLabel();
        txtSearchProduit = new javax.swing.JTextField();
        jButton9 = new javax.swing.JButton();
        kGradientPanel5 = new keeptoo.KGradientPanel();
        jLabel39 = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTable5 = new javax.swing.JTable();
        jButton12 = new javax.swing.JButton();
        jLabel27 = new javax.swing.JLabel();
        kGradientPanel4 = new com.k33ptoo.components.KGradientPanel();
        jLabel5 = new javax.swing.JLabel();
        nomclientachat = new javax.swing.JTextField();
        nomachat = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        photoclient1 = new javax.swing.JTextField();
        jLabel30 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        btnChoisirImg1 = new javax.swing.JButton();
        dateachat = new com.toedter.calendar.JDateChooser();
        kButton1 = new com.k33ptoo.components.KButton();
        kButton9 = new com.k33ptoo.components.KButton();
        jLabel29 = new javax.swing.JLabel();
        quantitechange = new javax.swing.JTextField();
        kButton10 = new com.k33ptoo.components.KButton();
        cadrePhoto = new javax.swing.JLabel();
        btn_print = new com.k33ptoo.components.KButton();
        jPanel16 = new javax.swing.JPanel();
        jScrollPane6 = new javax.swing.JScrollPane();
        jTable6 = new javax.swing.JTable();
        kButton15 = new com.k33ptoo.components.KButton();
        jPanel22 = new javax.swing.JPanel();
        jLabel35 = new javax.swing.JLabel();
        txtSearchProduit1 = new javax.swing.JTextField();
        jLabel47 = new javax.swing.JLabel();
        txtSearchProduit2 = new javax.swing.JTextField();
        jLabel48 = new javax.swing.JLabel();
        kButton17 = new com.k33ptoo.components.KButton();
        jPanel23 = new javax.swing.JPanel();
        jLabel46 = new javax.swing.JLabel();
        jScrollPane8 = new javax.swing.JScrollPane();
        jTable8 = new javax.swing.JTable();
        jPanel17 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        jLabel42 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        nomQuin = new javax.swing.JTextField();
        afficheQuin = new javax.swing.JTextField();
        kButton4 = new com.k33ptoo.components.KButton();
        kButton12 = new com.k33ptoo.components.KButton();
        jPanel9 = new javax.swing.JPanel();
        jPanel20 = new javax.swing.JPanel();
        jLabel33 = new javax.swing.JLabel();
        creerUser = new javax.swing.JTextField();
        Role = new javax.swing.JComboBox<>();
        jLabel43 = new javax.swing.JLabel();
        jLabel44 = new javax.swing.JLabel();
        jLabel45 = new javax.swing.JLabel();
        kButton13 = new com.k33ptoo.components.KButton();
        kButton14 = new com.k33ptoo.components.KButton();
        creerPass = new javax.swing.JPasswordField();
        jScrollPane9 = new javax.swing.JScrollPane();
        jTable9 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 102, 102));
        jPanel1.setPreferredSize(new java.awt.Dimension(250, 0));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Palatino Linotype", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("BRICOMAT");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 20, -1, -1));
        jPanel1.add(jSeparator1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 60, 250, 10));
        jPanel1.add(jSeparator2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 120, 250, 10));
        jPanel1.add(jSeparator3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 490, 250, 10));

        jLabel4.setFont(new java.awt.Font("Elephant", 0, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/logout1.png"))); // NOI18N
        jLabel4.setText("Déconnexion");
        jLabel4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel4MouseClicked(evt);
            }
        });
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 620, -1, -1));

        kButton3.setText("Historique de Vente");
        kButton3.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        kButton3.setkEndColor(new java.awt.Color(102, 102, 0));
        kButton3.setkHoverEndColor(new java.awt.Color(0, 102, 102));
        kButton3.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        kButton3.setkHoverStartColor(new java.awt.Color(0, 102, 204));
        kButton3.setkPressedColor(new java.awt.Color(0, 51, 255));
        kButton3.setkStartColor(new java.awt.Color(102, 102, 0));
        kButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kButton3ActionPerformed(evt);
            }
        });
        jPanel1.add(kButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 550, 180, -1));

        kButton2.setText("Acceuil");
        kButton2.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        kButton2.setkEndColor(new java.awt.Color(102, 102, 102));
        kButton2.setkHoverEndColor(new java.awt.Color(255, 255, 255));
        kButton2.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        kButton2.setkHoverStartColor(new java.awt.Color(0, 102, 204));
        kButton2.setkPressedColor(new java.awt.Color(0, 51, 255));
        kButton2.setkStartColor(new java.awt.Color(0, 102, 255));
        kButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kButton2ActionPerformed(evt);
            }
        });
        jPanel1.add(kButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 70, 180, -1));

        btnFournisseur.setText("Fournisseur");
        btnFournisseur.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        btnFournisseur.setkEndColor(new java.awt.Color(0, 0, 0));
        btnFournisseur.setkHoverEndColor(new java.awt.Color(0, 102, 102));
        btnFournisseur.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        btnFournisseur.setkHoverStartColor(new java.awt.Color(0, 102, 204));
        btnFournisseur.setkPressedColor(new java.awt.Color(0, 51, 255));
        btnFournisseur.setkStartColor(new java.awt.Color(0, 102, 255));
        btnFournisseur.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFournisseurActionPerformed(evt);
            }
        });
        jPanel1.add(btnFournisseur, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 230, 180, -1));

        btnClient.setText("Client");
        btnClient.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        btnClient.setkEndColor(new java.awt.Color(0, 0, 0));
        btnClient.setkHoverEndColor(new java.awt.Color(0, 102, 102));
        btnClient.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        btnClient.setkHoverStartColor(new java.awt.Color(0, 102, 204));
        btnClient.setkPressedColor(new java.awt.Color(0, 51, 255));
        btnClient.setkStartColor(new java.awt.Color(0, 102, 255));
        btnClient.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClientActionPerformed(evt);
            }
        });
        jPanel1.add(btnClient, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 290, 180, -1));

        kButton8.setBackground(new java.awt.Color(102, 102, 0));
        kButton8.setText("Vendre produit");
        kButton8.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        kButton8.setkBackGroundColor(new java.awt.Color(255, 153, 0));
        kButton8.setkEndColor(new java.awt.Color(102, 102, 0));
        kButton8.setkHoverEndColor(new java.awt.Color(0, 102, 102));
        kButton8.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        kButton8.setkHoverStartColor(new java.awt.Color(0, 102, 204));
        kButton8.setkPressedColor(new java.awt.Color(0, 51, 255));
        kButton8.setkStartColor(new java.awt.Color(102, 102, 0));
        kButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kButton8ActionPerformed(evt);
            }
        });
        jPanel1.add(kButton8, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 500, 180, -1));

        btnParametre.setFont(new java.awt.Font("Yu Gothic UI Light", 1, 18)); // NOI18N
        btnParametre.setForeground(new java.awt.Color(255, 255, 255));
        btnParametre.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-paramètres-50.png"))); // NOI18N
        btnParametre.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnParametreMouseClicked(evt);
            }
        });
        jPanel1.add(btnParametre, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 400, 160, -1));

        btnProduit.setBackground(new java.awt.Color(255, 153, 0));
        btnProduit.setText("Produit");
        btnProduit.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        btnProduit.setkEndColor(new java.awt.Color(0, 0, 0));
        btnProduit.setkHoverEndColor(new java.awt.Color(0, 102, 102));
        btnProduit.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        btnProduit.setkHoverStartColor(new java.awt.Color(0, 102, 204));
        btnProduit.setkPressedColor(new java.awt.Color(0, 51, 255));
        btnProduit.setkStartColor(new java.awt.Color(0, 102, 255));
        btnProduit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProduitActionPerformed(evt);
            }
        });
        jPanel1.add(btnProduit, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 170, 180, -1));

        getContentPane().add(jPanel1, java.awt.BorderLayout.LINE_START);

        jPanel2.setLayout(new java.awt.CardLayout());

        jTabbedPane1.setTabPlacement(javax.swing.JTabbedPane.RIGHT);

        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("Georgia", 1, 36)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Ameliorer votre quotidien avec notre systeme");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 90, 940, 100));

        jLabel2.setIcon(new javax.swing.ImageIcon("E:\\kellya1.jpg")); // NOI18N
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1340, 730));

        jTabbedPane1.addTab("", jPanel3);

        jPanel13.setBackground(new java.awt.Color(248, 248, 248));

        jLabel10.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 0, 0));
        jLabel10.setText("Quantité");

        jLabel11.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(0, 0, 0));
        jLabel11.setText("Nom Produit");

        jLabel14.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(0, 0, 0));
        jLabel14.setText("Prix unitaire");

        txtquantite.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtquantiteActionPerformed(evt);
            }
        });

        btnadd.setBackground(new java.awt.Color(0, 153, 102));
        btnadd.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        btnadd.setForeground(new java.awt.Color(255, 255, 255));
        btnadd.setText("AJouter");
        btnadd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnaddActionPerformed(evt);
            }
        });

        btnupdate.setBackground(new java.awt.Color(255, 255, 0));
        btnupdate.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        btnupdate.setText("Modifier");
        btnupdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnupdateActionPerformed(evt);
            }
        });

        btndelete.setBackground(new java.awt.Color(255, 51, 51));
        btndelete.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        btndelete.setForeground(new java.awt.Color(255, 255, 255));
        btndelete.setText("Supprimer");
        btndelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btndeleteActionPerformed(evt);
            }
        });

        kGradientPanel1.setEndColor(new java.awt.Color(0, 102, 102));
        kGradientPanel1.setStartColor(new java.awt.Color(0, 102, 102));

        jLabel15.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(255, 255, 255));
        jLabel15.setText("Enregistrer un nouveau produit");
        kGradientPanel1.add(jLabel15);
        jLabel15.setBounds(230, 10, 550, 43);

        jLabel13.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(0, 0, 0));
        jLabel13.setText("Date d'entrée");

        jLabel32.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(0, 0, 0));
        jLabel32.setText("Seuil de Stock");

        jLabel12.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(0, 0, 0));
        jLabel12.setText("Description");

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(kGradientPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel13Layout.createSequentialGroup()
                            .addGap(56, 56, 56)
                            .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel13Layout.createSequentialGroup()
                                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(20, 20, 20))))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel13Layout.createSequentialGroup()
                            .addContainerGap()
                            .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel13Layout.createSequentialGroup()
                                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(15, 15, 15))
                                .addComponent(jLabel13, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addGap(52, 52, 52)
                        .addComponent(jLabel32)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtdate, javax.swing.GroupLayout.PREFERRED_SIZE, 424, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtdesc, javax.swing.GroupLayout.PREFERRED_SIZE, 424, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(seuilStock, javax.swing.GroupLayout.PREFERRED_SIZE, 424, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(42, 42, 42)
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnupdate, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnadd, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btndelete, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(txtnomprod, javax.swing.GroupLayout.PREFERRED_SIZE, 424, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtquantite, javax.swing.GroupLayout.PREFERRED_SIZE, 424, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtprix, javax.swing.GroupLayout.PREFERRED_SIZE, 424, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(235, Short.MAX_VALUE))
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addComponent(kGradientPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel11)
                            .addComponent(txtnomprod, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, Short.MAX_VALUE)
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel14)
                            .addComponent(txtprix, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(19, 19, 19)
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(txtquantite, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel13Layout.createSequentialGroup()
                                .addComponent(txtdate, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel13Layout.createSequentialGroup()
                                .addComponent(jLabel13)
                                .addGap(18, 18, 18)))
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel12)
                            .addComponent(txtdesc, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(20, 20, 20)
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel32)
                            .addComponent(seuilStock, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnadd, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnupdate, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btndelete, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(32, Short.MAX_VALUE))
        );

        jTable1.setFont(new java.awt.Font("Serif", 1, 14)); // NOI18N
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Numéro Produit", "Nom du Produit", "Prix unitaire", "Quantité", "Date d'entrée", "Description", "Seuil Stock"
            }
        ));
        jTable1.setFocusTraversalPolicyProvider(true);
        jTable1.setGridColor(new java.awt.Color(0, 102, 204));
        jTable1.setSelectionBackground(new java.awt.Color(0, 102, 204));
        jTable1.setSelectionForeground(new java.awt.Color(255, 153, 0));
        jTable1.setShowGrid(false);
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable1MouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(jTable1);

        txtRechercheP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtRecherchePActionPerformed(evt);
            }
        });
        txtRechercheP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtRecherchePKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtRecherchePKeyReleased(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel8.setText("Recherche");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(99, 99, 99)
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtRechercheP, javax.swing.GroupLayout.PREFERRED_SIZE, 364, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 804, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(708, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 49, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtRechercheP, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(393, 393, 393))
        );

        jTabbedPane1.addTab("", jPanel4);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jPanel14.setBackground(new java.awt.Color(248, 248, 248));

        jLabel17.setFont(new java.awt.Font("Serif", 0, 18)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(0, 0, 0));
        jLabel17.setText("Type produit :");

        jLabel18.setFont(new java.awt.Font("Serif", 0, 18)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(0, 0, 0));
        jLabel18.setText("Nom :");

        jLabel20.setFont(new java.awt.Font("Serif", 0, 18)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(0, 0, 0));
        jLabel20.setText("Numéro tel :");

        jLabel21.setFont(new java.awt.Font("Serif", 0, 18)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(0, 0, 0));
        jLabel21.setText("Prenoms :");

        txtprenomf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtprenomfActionPerformed(evt);
            }
        });

        txttypepf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txttypepfActionPerformed(evt);
            }
        });

        btnUpdateF.setBackground(new java.awt.Color(255, 255, 0));
        btnUpdateF.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        btnUpdateF.setText("Modifier");
        btnUpdateF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateFActionPerformed(evt);
            }
        });

        btnDeleteF.setBackground(new java.awt.Color(255, 51, 51));
        btnDeleteF.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        btnDeleteF.setForeground(new java.awt.Color(255, 255, 255));
        btnDeleteF.setText("Supprimer");
        btnDeleteF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteFActionPerformed(evt);
            }
        });

        btnAddF.setText("Ajouter");
        btnAddF.setFont(new java.awt.Font("Bodoni MT", 1, 24)); // NOI18N
        btnAddF.setkBackGroundColor(new java.awt.Color(0, 102, 204));
        btnAddF.setkEndColor(new java.awt.Color(102, 0, 102));
        btnAddF.setkHoverColor(new java.awt.Color(0, 102, 102));
        btnAddF.setkHoverEndColor(new java.awt.Color(0, 102, 51));
        btnAddF.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        btnAddF.setkHoverStartColor(new java.awt.Color(0, 153, 51));
        btnAddF.setkPressedColor(new java.awt.Color(0, 51, 102));
        btnAddF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddFActionPerformed(evt);
            }
        });

        kGradientPanel2.setEndColor(new java.awt.Color(0, 102, 102));
        kGradientPanel2.setStartColor(new java.awt.Color(0, 102, 102));

        jLabel22.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(255, 255, 255));
        jLabel22.setText("Ajouter un fournisseurs");
        kGradientPanel2.add(jLabel22);
        jLabel22.setBounds(270, 20, 258, 29);

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(0, 128, Short.MAX_VALUE)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel20)
                            .addComponent(jLabel18)
                            .addComponent(jLabel17))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtnomf)
                            .addComponent(txtprenomf)
                            .addComponent(txtnumberf)
                            .addComponent(txttypepf, javax.swing.GroupLayout.PREFERRED_SIZE, 263, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(132, 132, 132)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(btnUpdateF, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnDeleteF, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnAddF, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 140, Short.MAX_VALUE))
                    .addComponent(kGradientPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(kGradientPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                            .addComponent(jLabel18)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jLabel21)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(jLabel20)
                            .addGap(34, 34, 34)
                            .addComponent(jLabel17))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                            .addComponent(btnAddF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(21, 21, 21)
                            .addComponent(btnUpdateF, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(btnDeleteF, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addComponent(txtnomf, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtprenomf, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtnumberf, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(19, 19, 19)
                        .addComponent(txttypepf, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(23, Short.MAX_VALUE))
        );

        jTable2.setFont(new java.awt.Font("Serif", 1, 14)); // NOI18N
        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Numéro Fournisseur", "Nom Fournisseur", "Prenoms Fournisseur", "telephone", "type Produit"
            }
        ));
        jTable2.setGridColor(new java.awt.Color(0, 153, 204));
        jTable2.setSelectionBackground(new java.awt.Color(0, 153, 204));
        jTable2.setSelectionForeground(new java.awt.Color(255, 153, 0));
        jTable2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable2MouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(jTable2);

        txtSearcheF.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtSearcheFFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtSearcheFFocusLost(evt);
            }
        });
        txtSearcheF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearcheFActionPerformed(evt);
            }
        });
        txtSearcheF.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearcheFKeyReleased(evt);
            }
        });

        jLabel19.setFont(new java.awt.Font("Serif", 0, 18)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(0, 0, 0));
        jLabel19.setText("Recherche  :");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtSearcheF, javax.swing.GroupLayout.PREFERRED_SIZE, 388, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(62, 62, 62)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 846, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(778, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addComponent(jLabel19))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtSearcheF, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(43, 43, 43)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 231, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(484, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("", jPanel5);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));

        jPanel18.setBackground(new java.awt.Color(248, 248, 248));

        jLabel34.setFont(new java.awt.Font("Serif", 0, 18)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(0, 0, 0));
        jLabel34.setText("Nom client:");

        imageclient.setFont(new java.awt.Font("Serif", 0, 18)); // NOI18N
        imageclient.setForeground(new java.awt.Color(0, 0, 0));
        imageclient.setText("Photo client :");

        jLabel36.setFont(new java.awt.Font("Serif", 0, 18)); // NOI18N
        jLabel36.setForeground(new java.awt.Color(0, 0, 0));
        jLabel36.setText("Email :");

        emailclient.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                emailclientActionPerformed(evt);
            }
        });

        btnajoutclient.setBackground(new java.awt.Color(0, 153, 102));
        btnajoutclient.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        btnajoutclient.setForeground(new java.awt.Color(255, 255, 255));
        btnajoutclient.setText("AJouter");
        btnajoutclient.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnajoutclientActionPerformed(evt);
            }
        });

        btnupdateclient.setBackground(new java.awt.Color(255, 255, 0));
        btnupdateclient.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        btnupdateclient.setText("Modifier");
        btnupdateclient.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnupdateclientActionPerformed(evt);
            }
        });

        btndeleteclient.setBackground(new java.awt.Color(255, 51, 51));
        btndeleteclient.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        btndeleteclient.setForeground(new java.awt.Color(255, 255, 255));
        btndeleteclient.setText("Supprimer");
        btndeleteclient.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btndeleteclientActionPerformed(evt);
            }
        });

        btnChoisirImg.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        btnChoisirImg.setText("...");
        btnChoisirImg.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChoisirImgActionPerformed(evt);
            }
        });

        kGradientPanel3.setEndColor(new java.awt.Color(0, 102, 102));
        kGradientPanel3.setStartColor(new java.awt.Color(0, 102, 102));

        jLabel37.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel37.setForeground(new java.awt.Color(255, 255, 255));
        jLabel37.setText("Ajout d'un client");
        kGradientPanel3.add(jLabel37);
        jLabel37.setBounds(270, 20, 184, 29);

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(kGradientPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addGap(65, 65, 65)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel36, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(imageclient)
                    .addComponent(jLabel34))
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(emailclient)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel18Layout.createSequentialGroup()
                        .addComponent(photoclient)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnChoisirImg, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(nomclient, javax.swing.GroupLayout.PREFERRED_SIZE, 307, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(42, 42, 42)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btndeleteclient, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(btnajoutclient, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnupdateclient, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(288, Short.MAX_VALUE))
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addComponent(kGradientPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(jPanel18Layout.createSequentialGroup()
                            .addComponent(btnajoutclient, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(btnupdateclient, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(65, 65, 65))
                        .addComponent(btndeleteclient, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(jPanel18Layout.createSequentialGroup()
                            .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(nomclient, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel34))
                            .addGap(18, 18, 18)
                            .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel36)
                                .addComponent(emailclient, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(28, 28, 28)
                            .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(imageclient)
                                .addComponent(photoclient, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addComponent(btnChoisirImg)))
                .addContainerGap(33, Short.MAX_VALUE))
        );

        jTable4.setFont(new java.awt.Font("Serif", 1, 14)); // NOI18N
        jTable4.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Numéro Client", "Nom Client", "email"
            }
        ));
        jTable4.setGridColor(new java.awt.Color(0, 153, 204));
        jTable4.setSelectionBackground(new java.awt.Color(0, 153, 204));
        jTable4.setSelectionForeground(new java.awt.Color(255, 153, 0));
        jTable4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable4MouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(jTable4);

        jLabel38.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        jLabel38.setText("Recherche  :");

        txtSearcheClient.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtSearcheClientFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtSearcheClientFocusLost(evt);
            }
        });
        txtSearcheClient.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearcheClientKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(129, 129, 129)
                        .addComponent(jLabel38)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtSearcheClient, javax.swing.GroupLayout.PREFERRED_SIZE, 435, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 838, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(759, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(48, 48, 48)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel38)
                    .addComponent(txtSearcheClient, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(462, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("", jPanel6);

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));

        jTable3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nom du produit", "Prix ", "Quantité", "Description"
            }
        ));
        jTable3.setGridColor(new java.awt.Color(0, 102, 255));
        jTable3.setSelectionForeground(new java.awt.Color(255, 153, 0));
        jTable3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable3MouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(jTable3);

        jLabel26.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(0, 0, 0));
        jLabel26.setText("Recherche  de produit :");

        txtSearchProduit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearchProduitKeyReleased(evt);
            }
        });

        jButton9.setBackground(new java.awt.Color(0, 102, 102));
        jButton9.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jButton9.setForeground(new java.awt.Color(255, 255, 255));
        jButton9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/buy1.png"))); // NOI18N
        jButton9.setText("Acheter");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        kGradientPanel5.setEndColor(new java.awt.Color(0, 102, 102));
        kGradientPanel5.setStartColor(new java.awt.Color(0, 102, 102));

        jLabel39.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel39.setForeground(new java.awt.Color(255, 255, 255));
        jLabel39.setText("chercher un produit");
        kGradientPanel5.add(jLabel39);
        jLabel39.setBounds(270, 20, 360, 29);

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel12Layout.createSequentialGroup()
                        .addGap(70, 70, 70)
                        .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel12Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 890, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel12Layout.createSequentialGroup()
                                .addComponent(jLabel26)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtSearchProduit, javax.swing.GroupLayout.PREFERRED_SIZE, 316, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(kGradientPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 1009, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(738, Short.MAX_VALUE))
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel12Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(kGradientPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(48, 48, 48)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(txtSearchProduit, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(71, 71, 71)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 326, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton9)
                .addContainerGap(508, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("", jPanel12);

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));

        jLabel28.setFont(new java.awt.Font("Times New Roman", 3, 24)); // NOI18N
        jLabel28.setText("Validation d'achat de produit");

        jTable5.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nom Produit", "Prix Produit", "Quantité Produit"
            }
        ));
        jTable5.setToolTipText("");
        jTable5.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jTable5.setGridColor(new java.awt.Color(51, 102, 255));
        jTable5.setShowVerticalLines(true);
        jTable5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable5MouseClicked(evt);
            }
        });
        jScrollPane5.setViewportView(jTable5);

        jButton12.setBackground(new java.awt.Color(0, 102, 102));
        jButton12.setFont(new java.awt.Font("Segoe UI Black", 3, 18)); // NOI18N
        jButton12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/return3.png"))); // NOI18N
        jButton12.setBorder(null);
        jButton12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton12ActionPerformed(evt);
            }
        });

        jLabel27.setFont(new java.awt.Font("Times New Roman", 3, 18)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(0, 0, 153));
        jLabel27.setText("Veillez sélectionner les produits puis ajouter la quantité voulus avant de remplir le formulaire");

        kGradientPanel4.setkEndColor(new java.awt.Color(0, 102, 102));
        kGradientPanel4.setkStartColor(new java.awt.Color(0, 102, 102));

        jLabel5.setFont(new java.awt.Font("Times New Roman", 3, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Nom client");

        nomclientachat.setBackground(new java.awt.Color(249, 249, 249));
        nomclientachat.setFont(new java.awt.Font("Times New Roman", 3, 14)); // NOI18N
        nomclientachat.setBorder(null);
        nomclientachat.setDisabledTextColor(new java.awt.Color(51, 51, 51));

        nomachat.setBackground(new java.awt.Color(249, 249, 249));
        nomachat.setFont(new java.awt.Font("Times New Roman", 3, 14)); // NOI18N
        nomachat.setBorder(null);
        nomachat.setDisabledTextColor(new java.awt.Color(51, 51, 51));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 3, 24)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Nom d'achat");

        photoclient1.setBackground(new java.awt.Color(249, 249, 249));
        photoclient1.setFont(new java.awt.Font("Times New Roman", 3, 14)); // NOI18N
        photoclient1.setBorder(null);
        photoclient1.setDisabledTextColor(new java.awt.Color(51, 51, 51));

        jLabel30.setFont(new java.awt.Font("Times New Roman", 3, 24)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(255, 255, 255));
        jLabel30.setText("Photo client");

        jLabel31.setFont(new java.awt.Font("Times New Roman", 3, 24)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(255, 255, 255));
        jLabel31.setText("Date d'achat");

        btnChoisirImg1.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        btnChoisirImg1.setText("...");
        btnChoisirImg1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChoisirImg1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout kGradientPanel4Layout = new javax.swing.GroupLayout(kGradientPanel4);
        kGradientPanel4.setLayout(kGradientPanel4Layout);
        kGradientPanel4Layout.setHorizontalGroup(
            kGradientPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kGradientPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(kGradientPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(kGradientPanel4Layout.createSequentialGroup()
                        .addGroup(kGradientPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel30, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel31, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(kGradientPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(photoclient1, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(dateachat, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(kGradientPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addGap(18, 18, 18)
                        .addComponent(nomachat, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(kGradientPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addGap(18, 18, 18)
                        .addComponent(nomclientachat, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnChoisirImg1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        kGradientPanel4Layout.setVerticalGroup(
            kGradientPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kGradientPanel4Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(kGradientPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(nomclientachat, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(32, 32, 32)
                .addGroup(kGradientPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(nomachat, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addGroup(kGradientPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel30)
                    .addComponent(photoclient1, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnChoisirImg1))
                .addGap(15, 15, 15)
                .addGroup(kGradientPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel31)
                    .addComponent(dateachat, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(34, Short.MAX_VALUE))
        );

        kButton1.setText("Valider");
        kButton1.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        kButton1.setkEndColor(new java.awt.Color(0, 102, 102));
        kButton1.setkHoverEndColor(new java.awt.Color(0, 153, 255));
        kButton1.setkHoverForeGround(new java.awt.Color(0, 0, 0));
        kButton1.setkHoverStartColor(new java.awt.Color(0, 153, 255));
        kButton1.setkStartColor(new java.awt.Color(0, 102, 102));
        kButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kButton1ActionPerformed(evt);
            }
        });

        kButton9.setText("modifier quantité");
        kButton9.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        kButton9.setkEndColor(new java.awt.Color(0, 102, 102));
        kButton9.setkHoverEndColor(new java.awt.Color(0, 153, 255));
        kButton9.setkHoverForeGround(new java.awt.Color(0, 0, 0));
        kButton9.setkHoverStartColor(new java.awt.Color(0, 153, 255));
        kButton9.setkStartColor(new java.awt.Color(0, 102, 102));
        kButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kButton9ActionPerformed(evt);
            }
        });

        jLabel29.setFont(new java.awt.Font("Times New Roman", 3, 24)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(0, 0, 0));
        jLabel29.setText("Quantité produit");

        quantitechange.setBackground(new java.awt.Color(51, 51, 51));
        quantitechange.setFont(new java.awt.Font("Times New Roman", 3, 14)); // NOI18N
        quantitechange.setBorder(null);
        quantitechange.setDisabledTextColor(new java.awt.Color(51, 51, 51));
        quantitechange.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                quantitechangeActionPerformed(evt);
            }
        });

        kButton10.setText("Rénitialiser");
        kButton10.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        kButton10.setkHoverEndColor(new java.awt.Color(0, 153, 255));
        kButton10.setkHoverForeGround(new java.awt.Color(0, 0, 0));
        kButton10.setkHoverStartColor(new java.awt.Color(0, 153, 255));
        kButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kButton10ActionPerformed(evt);
            }
        });

        cadrePhoto.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(102, 102, 102), 1, true));

        btn_print.setText("Génerer un réçu");
        btn_print.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        btn_print.setkBackGroundColor(new java.awt.Color(0, 102, 102));
        btn_print.setkHoverEndColor(new java.awt.Color(0, 102, 102));
        btn_print.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        btn_print.setkHoverStartColor(new java.awt.Color(0, 102, 102));
        btn_print.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_printActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jButton12, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(331, 331, 331)
                        .addComponent(jLabel28))
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addGap(205, 205, 205)
                        .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, 735, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addGap(90, 90, 90)
                        .addComponent(jLabel29)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(quantitechange, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 356, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(kGradientPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cadrePhoto, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addComponent(kButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(kButton10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(kButton1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_print, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 789, Short.MAX_VALUE))
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jLabel28))
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jButton12, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(17, 17, 17)
                .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(kGradientPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)))
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addGap(145, 145, 145)
                        .addComponent(cadrePhoto, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel29)
                    .addComponent(quantitechange, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(34, 34, 34)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(kButton9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(kButton10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(kButton1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_print, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(516, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("", jPanel15);

        jPanel16.setBackground(new java.awt.Color(229, 229, 229));

        jTable6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jTable6.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nom Produit", "Prix Produit", "Quantite Produit", "Nom Client", "Nom Achat", "Date d'Achat"
            }
        ));
        jTable6.setGridColor(new java.awt.Color(0, 102, 204));
        jTable6.setRowHeight(30);
        jTable6.setSelectionForeground(new java.awt.Color(255, 153, 0));
        jTable6.setShowGrid(true);
        jScrollPane6.setViewportView(jTable6);

        kButton15.setText("Générer le reçu");
        kButton15.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        kButton15.setkBackGroundColor(new java.awt.Color(0, 102, 102));
        kButton15.setkEndColor(new java.awt.Color(0, 102, 102));
        kButton15.setkHoverEndColor(new java.awt.Color(0, 102, 102));
        kButton15.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        kButton15.setkHoverStartColor(new java.awt.Color(0, 102, 102));
        kButton15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kButton15ActionPerformed(evt);
            }
        });

        jPanel22.setBackground(new java.awt.Color(0, 102, 102));

        jLabel35.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel35.setForeground(new java.awt.Color(255, 255, 255));
        jLabel35.setText("Visualiser l'historique des achats  ");

        javax.swing.GroupLayout jPanel22Layout = new javax.swing.GroupLayout(jPanel22);
        jPanel22.setLayout(jPanel22Layout);
        jPanel22Layout.setHorizontalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel22Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel35)
                .addContainerGap(85, Short.MAX_VALUE))
        );
        jPanel22Layout.setVerticalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel22Layout.createSequentialGroup()
                .addContainerGap(27, Short.MAX_VALUE)
                .addComponent(jLabel35)
                .addGap(25, 25, 25))
        );

        txtSearchProduit1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtSearchProduit1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSearchProduit1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 51, 255), 1, true));
        txtSearchProduit1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchProduit1ActionPerformed(evt);
            }
        });
        txtSearchProduit1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearchProduit1KeyReleased(evt);
            }
        });

        jLabel47.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel47.setForeground(new java.awt.Color(0, 0, 0));
        jLabel47.setText("Recherche achat :");

        txtSearchProduit2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtSearchProduit2.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSearchProduit2.setToolTipText("");
        txtSearchProduit2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 51, 255), 1, true));
        txtSearchProduit2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearchProduit2KeyReleased(evt);
            }
        });

        jLabel48.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel48.setForeground(new java.awt.Color(0, 0, 0));
        jLabel48.setText("Rechercher un réçu :");

        kButton17.setText("Annuler");
        kButton17.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        kButton17.setkBackGroundColor(new java.awt.Color(0, 102, 102));
        kButton17.setkEndColor(new java.awt.Color(0, 102, 102));
        kButton17.setkHoverEndColor(new java.awt.Color(0, 153, 204));
        kButton17.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        kButton17.setkHoverStartColor(new java.awt.Color(0, 153, 204));
        kButton17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kButton17ActionPerformed(evt);
            }
        });

        jPanel23.setBackground(new java.awt.Color(0, 102, 102));

        jLabel46.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel46.setForeground(new java.awt.Color(255, 255, 255));
        jLabel46.setText("Facturation");

        javax.swing.GroupLayout jPanel23Layout = new javax.swing.GroupLayout(jPanel23);
        jPanel23.setLayout(jPanel23Layout);
        jPanel23Layout.setHorizontalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel23Layout.createSequentialGroup()
                .addGap(85, 85, 85)
                .addComponent(jLabel46)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel23Layout.setVerticalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel23Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel46)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTable8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jTable8.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Numéro facture", "Nom client", "Nom achat", "Montant total", "Date facture"
            }
        ));
        jTable8.setGridColor(new java.awt.Color(0, 153, 204));
        jTable8.setSelectionForeground(new java.awt.Color(255, 102, 0));
        jScrollPane8.setViewportView(jTable8);

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel16Layout.createSequentialGroup()
                                .addComponent(jLabel47)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtSearchProduit1, javax.swing.GroupLayout.PREFERRED_SIZE, 222, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jPanel22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(kButton15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(490, 490, 490)
                        .addComponent(kButton17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 444, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel16Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(txtSearchProduit2, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel48))
                            .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jScrollPane8, javax.swing.GroupLayout.DEFAULT_SIZE, 521, Short.MAX_VALUE)
                                .addComponent(jPanel23, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                .addContainerGap(778, Short.MAX_VALUE))
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addComponent(jLabel47)
                        .addGap(30, 30, 30))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel16Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel16Layout.createSequentialGroup()
                                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(txtSearchProduit1, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtSearchProduit2, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel16Layout.createSequentialGroup()
                                .addComponent(jLabel48)
                                .addGap(28, 28, 28)))))
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel22, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel23, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane8, javax.swing.GroupLayout.DEFAULT_SIZE, 399, Short.MAX_VALUE)
                    .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(42, 42, 42)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(kButton15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(kButton17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(478, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("", jPanel16);

        jPanel19.setBackground(new java.awt.Color(0, 102, 102));

        jLabel42.setFont(new java.awt.Font("Lucida Fax", 1, 18)); // NOI18N
        jLabel42.setForeground(new java.awt.Color(255, 255, 255));
        jLabel42.setText("Veuillez définir le nom de la quincaillerie içi");

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jLabel42, javax.swing.GroupLayout.PREFERRED_SIZE, 458, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel42, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        jLabel40.setFont(new java.awt.Font("Times New Roman", 3, 18)); // NOI18N
        jLabel40.setText("Nom de la quincaillerie :");

        afficheQuin.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(51, 51, 51), 1, true));
        afficheQuin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                afficheQuinActionPerformed(evt);
            }
        });

        kButton4.setText("Valider");
        kButton4.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        kButton4.setkBackGroundColor(new java.awt.Color(0, 102, 102));
        kButton4.setkEndColor(new java.awt.Color(0, 102, 102));
        kButton4.setkHoverEndColor(new java.awt.Color(0, 102, 102));
        kButton4.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        kButton4.setkHoverStartColor(new java.awt.Color(0, 102, 102));
        kButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kButton4ActionPerformed(evt);
            }
        });

        kButton12.setText("Modifier Nom");
        kButton12.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        kButton12.setkBackGroundColor(new java.awt.Color(0, 153, 204));
        kButton12.setkEndColor(new java.awt.Color(0, 102, 255));
        kButton12.setkHoverEndColor(new java.awt.Color(0, 102, 102));
        kButton12.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        kButton12.setkHoverStartColor(new java.awt.Color(0, 102, 102));
        kButton12.setkStartColor(new java.awt.Color(0, 102, 102));
        kButton12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kButton12ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel40))
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGap(58, 58, 58)
                        .addComponent(kButton12, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(afficheQuin, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nomQuin, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 227, Short.MAX_VALUE)))
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addComponent(kButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addComponent(jPanel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(46, 46, 46)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel40)
                    .addComponent(nomQuin, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 34, Short.MAX_VALUE)
                .addComponent(afficheQuin, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(kButton4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(kButton12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(55, 55, 55))
        );

        jPanel20.setBackground(new java.awt.Color(0, 102, 102));

        jLabel33.setFont(new java.awt.Font("Lucida Fax", 1, 18)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(255, 255, 255));
        jLabel33.setText("Créer un utilisateur");

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addGap(153, 153, 153)
                .addComponent(jLabel33)
                .addContainerGap(122, Short.MAX_VALUE))
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        creerUser.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(51, 51, 51), 1, true));
        creerUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                creerUserActionPerformed(evt);
            }
        });

        Role.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        Role.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "directeur", "caissière", " " }));

        jLabel43.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel43.setText("Username :");

        jLabel44.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel44.setText("Rôle :");

        jLabel45.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel45.setText("Password :");

        kButton13.setText("Sauvegarder");
        kButton13.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        kButton13.setkBackGroundColor(new java.awt.Color(0, 102, 102));
        kButton13.setkEndColor(new java.awt.Color(0, 153, 204));
        kButton13.setkHoverEndColor(new java.awt.Color(0, 102, 102));
        kButton13.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        kButton13.setkHoverStartColor(new java.awt.Color(0, 102, 102));
        kButton13.setkStartColor(new java.awt.Color(0, 102, 102));
        kButton13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kButton13ActionPerformed(evt);
            }
        });

        kButton14.setText("Annuler");
        kButton14.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        kButton14.setkBackGroundColor(new java.awt.Color(0, 102, 102));
        kButton14.setkEndColor(new java.awt.Color(0, 102, 204));
        kButton14.setkHoverEndColor(new java.awt.Color(0, 102, 102));
        kButton14.setkHoverForeGround(new java.awt.Color(255, 255, 255));
        kButton14.setkHoverStartColor(new java.awt.Color(0, 102, 102));
        kButton14.setkStartColor(new java.awt.Color(0, 102, 102));
        kButton14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                kButton14ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addComponent(kButton14, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(66, 66, 66)
                .addComponent(kButton13, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(creerUser, javax.swing.GroupLayout.PREFERRED_SIZE, 332, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 118, Short.MAX_VALUE))
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel43)
                    .addComponent(jLabel44)
                    .addComponent(jLabel45))
                .addGap(29, 29, 29)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(creerPass)
                    .addComponent(Role, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(118, 118, 118))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(37, 37, 37)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel43)
                    .addComponent(creerUser, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(17, 17, 17)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel45)
                    .addComponent(creerPass, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Role, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel44))
                .addGap(28, 28, 28)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(kButton13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(kButton14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 52, Short.MAX_VALUE))
        );

        jTable9.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Username", "Password", "Role", "Numéro Utilisateur"
            }
        ));
        jScrollPane9.setViewportView(jTable9);

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17);
        jPanel17.setLayout(jPanel17Layout);
        jPanel17Layout.setHorizontalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel17Layout.createSequentialGroup()
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 917, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 671, Short.MAX_VALUE))
        );
        jPanel17Layout.setVerticalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addGroup(jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(61, 61, 61)
                .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(448, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("", jPanel17);

        jPanel2.add(jTabbedPane1, "card2");

        getContentPane().add(jPanel2, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtquantiteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtquantiteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtquantiteActionPerformed

    private void txttypepfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txttypepfActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txttypepfActionPerformed

    private void txtprenomfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtprenomfActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtprenomfActionPerformed

    private void btnaddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnaddActionPerformed
        // processuss d'ajout de produit
        String nomProd = txtnomprod.getText();
        String description = txtdesc.getText();
        String prix = txtprix.getText();
        String quantite = txtquantite.getText();
        String Seuil = seuilStock.getText();
        Date dateEntree = txtdate.getDate();
        if (dateEntree == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une date");
            return;
        }

        // Vérifier si les champs du client sont remplis
        if (nomProd.isEmpty() || description.isEmpty() || prix.isEmpty() || quantite.isEmpty() || Seuil.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir toutes les informations du produit !");
            return;
        }

        // Vérifier que le champ prix est un nombre valide
        double prixValide;
        int quantiteValide;
        int seuil;
        try {
            prixValide = Integer.parseInt(prix); // Pour des prix avec des entiers
            quantiteValide = Integer.parseInt(quantite); // Vérifie si la quantité est un entier
            seuil = Integer.parseInt(Seuil);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer un nombre valide pour le prix et la quantité !");
            return; // Stoppe le processus si l'utilisateur entre des données invalides
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String date = dateFormat.format(dateEntree);

        try {
            pst = con.prepareStatement("INSERT INTO produit (nom_produit, prix_produit, quantite_prod, seuil_stock, date_entree, description) VALUES(?,?,?,?,?,?)");
            pst.setString(1, nomProd);

            pst.setString(2, prix);
            pst.setString(3, quantite);
            pst.setInt(4, seuil);
            pst.setString(5, date);
            pst.setString(6, description);

            int k = pst.executeUpdate();

            if (k == 1) {
                JOptionPane.showMessageDialog(this, "Produit bien ajouter !");
                txtnomprod.setText("");
                txtdesc.setText("");
                txtprix.setText("");
                txtquantite.setText("");
                seuilStock.setText("");
                txtdate.setDate(null);
                Fetch();
                
                TableProduit();
                
            } else {
                JOptionPane.showMessageDialog(this, "Produit non ajouter !");

            }
        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class
                    .getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_btnaddActionPerformed

    private void btnupdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnupdateActionPerformed
        //modification d'un produit

        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow != 1) {
            if (txtnomprod.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le nom du produit est obligatoire !");
            } else if (txtdesc.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Faites une description !");
            } else if (txtprix.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Donnez un prix au produit !");
            } else if (txtquantite.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Donnez la quantité de produit !");
            } else if (seuilStock.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Donnez le seuil de produit !");
            } else if (txtdate.getDateFormatString().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Donnez la date d'entré du produit!");
            } else {
                try {
                    String nomProd = txtnomprod.getText();
                    String desc = txtdesc.getText();
                    String prix = txtprix.getText();
                    String quantite = txtquantite.getText();
                    String seuil = seuilStock.getText();
                    String date = txtdate.getDateFormatString();

                    int id = Integer.parseInt(jTable1.getValueAt(selectedRow, 0).toString());
                    // int s = Integer.parseInt(jTable1.getValueAt(selectedRow, 6).toString());
                    pst = con.prepareStatement("UPDATE produit SET nom_produit=?, prix_produit=?, quantite_prod=?, seuil_stock=?, date_entree=?, description=? WHERE id_produit=?");
                    pst.setString(1, nomProd);

                    pst.setString(2, prix);
                    pst.setString(3, quantite);
                    pst.setString(4, seuil);
                    pst.setString(5, date);
                    pst.setString(6, desc);
                    pst.setInt(7, id);

                    int k = pst.executeUpdate();
                    if (k == 1) {
                        JOptionPane.showMessageDialog(this, "Le produit a bien été modifier !");
                        txtnomprod.setText("");
                        txtdesc.setText("");
                        txtprix.setText("");
                        seuilStock.setText("");
                        txtquantite.setText("");
                        txtdate.setDate(null);
                        Fetch();

                    } else {

                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

            }
        }
    }//GEN-LAST:event_btnupdateActionPerformed

    private void btndeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btndeleteActionPerformed
        // Boutton de suppression de produit
        supprimerProduit();
    }//GEN-LAST:event_btndeleteActionPerformed


    private void btnUpdateFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateFActionPerformed
        // Update fournisseur
        int selectedRow = jTable2.getSelectedRow();
        if (selectedRow != 1) {
            if (txtnomf.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le nom du fournisseur est obligatoire !");
            } else if (txtprenomf.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Donnez le prenom du fournisseur !");
            } else if (txtnumberf.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Donnez un numéro de telephone !");
            } else if (txttypepf.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Donnez le type du produit !");
            } else {
                try {
                    String nomFour = txtnomf.getText();
                    String prenomFour = txtprenomf.getText();
                    String telFour = txtnumberf.getText();
                    String typeProduit = txttypepf.getText();

                    int id = Integer.parseInt(jTable2.getValueAt(selectedRow, 0).toString());
                    pst = con.prepareStatement("UPDATE fournisseur SET nomFournisseur=?, prenomFournisseur=?, tel=?, typeProduit=? WHERE id_fournisseur=?");
                    pst.setString(1, nomFour);
                    pst.setString(2, prenomFour);
                    pst.setString(3, telFour);
                    pst.setString(4, typeProduit);
                    pst.setInt(5, id);

                    int k = pst.executeUpdate();
                    if (k == 1) {
                        JOptionPane.showMessageDialog(this, "Le fournisseur a bien été modifier !");
                        txtnomf.setText("");
                        txtprenomf.setText("");
                        txtnumberf.setText("");
                        txtdesc.setText("");
                        txttypepf.setText("");
                        seuilStock.setText("");
                        TableauFournisseur();

                    } else {

                    }
                } catch (SQLException ex) {
                    Logger.getLogger(MainDashboard.class
                            .getName()).log(Level.SEVERE, null, ex);
                }

            }
        }

    }//GEN-LAST:event_btnUpdateFActionPerformed

    private void jTable2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable2MouseClicked
        // recuperer les elements du fournisseur depuis le tableau
        int selectedRow = jTable2.getSelectedRow();// recuperer la ligne selectionnée
        //recuperer les valeurs de la ligne selectionnée
        String nom = jTable2.getValueAt(selectedRow, 1).toString();
        String prenom = jTable2.getValueAt(selectedRow, 2).toString();
        String tel = jTable2.getValueAt(selectedRow, 3).toString();
        String typeProduit = jTable2.getValueAt(selectedRow, 4).toString();

        // Remplir les champs avec les données recupérer
        txtnomf.setText(nom);
        txtprenomf.setText(prenom);
        txtnumberf.setText(tel);
        txttypepf.setText(typeProduit);
    }//GEN-LAST:event_jTable2MouseClicked

    private void txtSearcheFKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearcheFKeyReleased
        // Champ de recherche tableau
        String texte = txtSearcheF.getText();
        TableRowSorter<TableModel> sorter = (TableRowSorter<TableModel>) jTable2.getRowSorter();

        if (texte.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?)" + texte, 1));// filtrer sur la colonne nom
        }
    }//GEN-LAST:event_txtSearcheFKeyReleased

    private void txtSearcheFFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtSearcheFFocusGained
        // TODO add your handling code here:
        if (txtSearcheF.getText().equals("Recherche rapide...")) {
            txtSearcheF.setText("");// efface le placeholder
            txtSearcheF.setForeground(Color.BLACK);// defini la couleur du texte normal
        }
    }//GEN-LAST:event_txtSearcheFFocusGained

    private void txtSearcheFFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtSearcheFFocusLost
        // TODO add your handling code here:
        if (txtSearcheF.getText().isEmpty()) {
            txtSearcheF.setText("Recherche rapide..."); // réafiche le placeholder
            txtSearcheF.setForeground(Color.GRAY);// defini la couleur du placeholder
        }
    }//GEN-LAST:event_txtSearcheFFocusLost

    private void btnDeleteFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteFActionPerformed
        // Supprimer fournisseur
        supprimerFournisseur();
    }//GEN-LAST:event_btnDeleteFActionPerformed

    private void jTable3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable3MouseClicked

        // recupererLigneSelectionnes();
        // récuperer les lignes selectionnées par le caissier
        transfererLigneSelectionnees();
    }//GEN-LAST:event_jTable3MouseClicked

    private void txtSearchProduitKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchProduitKeyReleased
        // TODO add your handling code here:
        // Champ de recherche tableau
        String texte = txtSearchProduit.getText();
        TableRowSorter<TableModel> sorter = (TableRowSorter<TableModel>) jTable3.getRowSorter();

        if (texte.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?)" + texte, 0));// filtrer sur la colonne nom
            TableProduit();
        }
    }//GEN-LAST:event_txtSearchProduitKeyReleased

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        // boutton acheter pour validation d'achat
        jTabbedPane1.setSelectedIndex(5);

    }//GEN-LAST:event_jButton9ActionPerformed

    private void emailclientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_emailclientActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_emailclientActionPerformed

    private void btnajoutclientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnajoutclientActionPerformed
        // Ajout d'un nouveau client 

        String nomClient = nomclient.getText();
        String email = emailclient.getText();
        String photo = photoclient.getText();

        try {
            pst = con.prepareStatement("INSERT INTO client (nomClient, email, photo) VALUES(?,?,?)");
            pst.setString(1, nomClient);
            pst.setString(2, email);
            pst.setString(3, photo);

            int q = pst.executeUpdate();

            if (q == 1) {
                JOptionPane.showMessageDialog(this, "Le Client est bien eregistrer");
                nomclient.setText("");
                emailclient.setText("");
                photoclient.setText("");

                TableauClient();
                
            } else {
                JOptionPane.showMessageDialog(this, "L'enregistrement du client a échouée");

            }
        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class
                    .getName()).log(Level.SEVERE, null, ex);
        }

    }//GEN-LAST:event_btnajoutclientActionPerformed

    private void btnupdateclientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnupdateclientActionPerformed
        // Modifier un client

        int selectedRow = jTable4.getSelectedRow();
        if (selectedRow != 1) {
            if (nomclient.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le nom du client est obligatoire !");
            } else if (emailclient.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Donnez un email !");
            } else if (photoclient.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Choisissez une photo !");
            } else {
                try {
                    String nomClient = nomclient.getText();
                    String emailClient = emailclient.getText();
                    String photoClient = photoclient.getText();

                    int id = Integer.parseInt(jTable4.getValueAt(selectedRow, 0).toString());
                    pst = con.prepareStatement("UPDATE client SET nomClient=?, email=?, photo=? WHERE idClient=?");
                    pst.setString(1, nomClient);
                    pst.setString(2, emailClient);
                    pst.setString(3, photoClient);

                    pst.setInt(4, id);

                    int k = pst.executeUpdate();
                    if (k == 1) {
                        JOptionPane.showMessageDialog(this, "Le client a bien été modifier !");
                        nomclient.setText("");
                        emailclient.setText("");
                        photoclient.setText("");

                        TableauClient();

                    } else {

                    }
                } catch (SQLException ex) {
                    Logger.getLogger(MainDashboard.class
                            .getName()).log(Level.SEVERE, null, ex);
                }

            }
        }
    }//GEN-LAST:event_btnupdateclientActionPerformed

    private void btndeleteclientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btndeleteclientActionPerformed
        //supprimer un client
        supprimerClient();
    }//GEN-LAST:event_btndeleteclientActionPerformed

    private void txtSearcheClientFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtSearcheClientFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearcheClientFocusGained

    private void txtSearcheClientFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtSearcheClientFocusLost
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearcheClientFocusLost

    private void txtSearcheClientKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearcheClientKeyReleased

        // Champ de recherche tableau
        String texte = txtSearcheClient.getText();
        TableRowSorter<TableModel> sorter = (TableRowSorter<TableModel>) jTable4.getRowSorter();

        if (texte.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?)" + texte, 1));// filtrer sur la colonne nom
        }
    }//GEN-LAST:event_txtSearcheClientKeyReleased

    private void jTable4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable4MouseClicked
        // Récupération des élément du tableu dans les champs 

        int selectedRow = jTable4.getSelectedRow();// recuperer la ligne selectionnée
        //recuperer les valeurs de la ligne selectionnée
        String nomClient = jTable4.getValueAt(selectedRow, 1).toString();
        String emailClient = jTable4.getValueAt(selectedRow, 2).toString();
        String photo = jTable4.getValueAt(selectedRow, 3).toString();

        // Remplir les champs avec les données recupérer
        nomclient.setText(nomClient);
        emailclient.setText(emailClient);
        photoclient.setText(photo);

    }//GEN-LAST:event_jTable4MouseClicked

    private void btnChoisirImgActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChoisirImgActionPerformed
        // choisir d'une image
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers d'images", "jpg", "jpeg", "png", "gif"));

        // ouvrir le selecteur d'image
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            // mettre le chemin du fichier dans le champ texte
            photoclient.setText(selectedFile.getAbsolutePath());
        }
    }//GEN-LAST:event_btnChoisirImgActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
        // TODO add your handling code here:
        int currentIndex = jTabbedPane1.getSelectedIndex();
        if (currentIndex > 6) {
            jTabbedPane1.setSelectedIndex(currentIndex - 1);
        }
    }//GEN-LAST:event_jButton12ActionPerformed

    private void jTable5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable5MouseClicked
        int[] selectedRows = jTable5.getSelectedRows();
        List<String> produitsSelectionnes = new ArrayList<>();
        for (int row : selectedRows) {
            String QuantiteProd = jTable5.getValueAt(row, 2).toString(); // pour le nom
            //String prix = jTable5.getValueAt(row, 1).toString();

            quantitechange.setText(QuantiteProd);
            //txtprixselect.setText(prix);

        }

    }//GEN-LAST:event_jTable5MouseClicked

    private void txtSearcheFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearcheFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearcheFActionPerformed

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseClicked

        // recuperer les elements du fournisseur depuis le tableau
        int selectedRow = jTable1.getSelectedRow();// recuperer la ligne selectionnée
        //recuperer les valeurs de la ligne selectionnée
        String nomProduit = jTable1.getValueAt(selectedRow, 1).toString();
        String prix = jTable1.getValueAt(selectedRow, 2).toString();
        String quantite = jTable1.getValueAt(selectedRow, 3).toString();
        String seuil = jTable1.getValueAt(selectedRow, 6).toString();
        String dateEntree = jTable1.getValueAt(selectedRow, 4).toString();
        String description = jTable1.getValueAt(selectedRow, 5).toString();
        // Remplir les champs avec les données recupérer
        txtnomprod.setText(nomProduit);
        txtprix.setText(prix);
        txtquantite.setText(quantite);
        seuilStock.setText(seuil);
        txtdate.setDateFormatString(dateEntree);
        txtdesc.setText(description);
    }//GEN-LAST:event_jTable1MouseClicked

    private void txtRecherchePKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtRecherchePKeyPressed

    }//GEN-LAST:event_txtRecherchePKeyPressed

    private void txtRecherchePActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtRecherchePActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtRecherchePActionPerformed

    private void txtRecherchePKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtRecherchePKeyReleased
        // 

        // Champ de recherche tableau
        String texte = txtRechercheP.getText();
        TableRowSorter<TableModel> sorter = (TableRowSorter<TableModel>) jTable1.getRowSorter();

        if (texte.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?)" + texte, 1, 2));// filtrer sur la colonne nom & prenom
        }
    }//GEN-LAST:event_txtRecherchePKeyReleased

    private void btnAddFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddFActionPerformed
        // Ajouter un fournisseur
        String nom = txtnomf.getText();
        String prenom = txtprenomf.getText();
        String tel = txtnumberf.getText();
        String type = txttypepf.getText();

        if (nom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veillez remplir le champ nom");
        } else if (prenom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veillez remplir le champ prenom");
        } else if (tel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veillez remplir le champ telephone");
        } else if (type.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veillez donner le type de produit");
        } else {
            try {
                pst = con.prepareStatement("INSERT INTO fournisseur (nomFournisseur, prenomFournisseur, tel, typeProduit) VALUES(?,?,?,?)");
                pst.setString(1, nom);
                pst.setString(2, prenom);
                pst.setString(3, tel);
                pst.setString(4, type);

                int q = pst.executeUpdate();

                if (q == 1) {
                    JOptionPane.showMessageDialog(this, "Le fournisseur est bien eregistrer");
                    txtnomf.setText("");
                    txtprenomf.setText("");
                    txtnumberf.setText("");
                    txttypepf.setText("");
                    TableauFournisseur();
                    
                } else {
                    JOptionPane.showMessageDialog(this, "L'enregistrement du fournisseur a échouée");

                }
            } catch (SQLException ex) {
                Logger.getLogger(MainDashboard.class
                        .getName()).log(Level.SEVERE, null, ex);
            }

        }

    }//GEN-LAST:event_btnAddFActionPerformed

    private void kButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kButton3ActionPerformed
        // TODO add your handling code here:
        jTabbedPane1.setSelectedIndex(6);
    }//GEN-LAST:event_kButton3ActionPerformed

    private void kButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kButton2ActionPerformed
        // TODO add your handling code here:
        jTabbedPane1.setSelectedIndex(0);
//        jTabbedPane1.removeTabAt(9);
    }//GEN-LAST:event_kButton2ActionPerformed

    private void btnFournisseurActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFournisseurActionPerformed
        // TODO add your handling code here:
        jTabbedPane1.setSelectedIndex(2);
    }//GEN-LAST:event_btnFournisseurActionPerformed

    private void btnClientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClientActionPerformed
        // TODO add your handling code here:
        jTabbedPane1.setSelectedIndex(3);
    }//GEN-LAST:event_btnClientActionPerformed

    private void kButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kButton8ActionPerformed
        // TODO add your handling code here:
        jTabbedPane1.setSelectedIndex(4);
    }//GEN-LAST:event_kButton8ActionPerformed

    private void btnChoisirImg1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChoisirImg1ActionPerformed
// Choisir une image du client
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers d'images", "jpg", "jpeg", "png", "gif"));

// Ouvrir le sélecteur d'image
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            // Mettre le chemin du fichier dans le champ texte
            photoclient1.setText(selectedFile.getAbsolutePath());

            // Charger l'image sélectionnée
            ImageIcon imageIcon = new ImageIcon(selectedFile.getAbsolutePath());

            // Redimensionner l'image pour qu'elle s'adapte au JLabel
            Image image = imageIcon.getImage().getScaledInstance(cadrePhoto.getWidth(), cadrePhoto.getHeight(), Image.SCALE_SMOOTH);

            // Afficher l'image dans le JLabel nommé cadrePhoto
            cadrePhoto.setIcon(new ImageIcon(image));
        }


    }//GEN-LAST:event_btnChoisirImg1ActionPerformed

    private void quantitechangeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_quantitechangeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_quantitechangeActionPerformed

    private void kButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kButton9ActionPerformed
        int row = jTable5.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "Veuillez sélectionner une ligne dans la table.");
            return;
        }

        String quantiteprod = jTable5.getValueAt(row, 2).toString();

// Convertir quantiteprod en entier
        try {
            int quantiteExistante = Integer.parseInt(quantiteprod);
            int nouvelleQuantite = Integer.parseInt(quantitechange.getText());

            // Comparer les quantités
            if (nouvelleQuantite > quantiteExistante) {
                // Ajoutez votre logique ici
                JOptionPane.showMessageDialog(this, "La nouvelle quantité ne doit pas être supérieure à la quantité existante.");
            } else {
                jTable5.setValueAt(nouvelleQuantite, row, 2);
                txtquantite.setText("");
                quantitechange.setText("");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Veuillez entrer une quantité valide.");
        }

    }//GEN-LAST:event_kButton9ActionPerformed

    private void kButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kButton1ActionPerformed
        // validations de produit
        vendreProduit();
        DefaultTableModel model = (DefaultTableModel) jTable5.getModel();


    }//GEN-LAST:event_kButton1ActionPerformed

    private void kButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kButton10ActionPerformed
        // rénitialiser tous les champs
        nomclientachat.setText("");
        nomachat.setText("");
        photoclient1.setText("");
        cadrePhoto.setIcon(null);
        // Vider le tableau après la vente
        DefaultTableModel model = (DefaultTableModel) jTable5.getModel();
        model.setRowCount(0);
        quantitechange.setText("");
    }//GEN-LAST:event_kButton10ActionPerformed

    private void jLabel4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel4MouseClicked
        //se déconnecter
        this.dispose();
        LoginApp logout = new LoginApp();
        logout.setVisible(true);
    }//GEN-LAST:event_jLabel4MouseClicked

    private void btnProduitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProduitActionPerformed
        // TODO add your handling code here:
        jTabbedPane1.setSelectedIndex(1);
    }//GEN-LAST:event_btnProduitActionPerformed

    private void kButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kButton4ActionPerformed

        String nomQuincaillerie = nomQuin.getText();

        try {
            pst = con.prepareStatement("INSERT INTO parametres (cle, valeur) VALUES ('nom_quincaillerie', ?) ON DUPLICATE KEY UPDATE valeur = ?");
            pst.setString(1, nomQuincaillerie);
            pst.setString(2, nomQuincaillerie);

            int q = pst.executeUpdate();

            if (q == 1) {
                JOptionPane.showMessageDialog(this, "Le nom de la quincaillerie a été enregistré avec succès.");
                nomQuin.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "L'enregistrement du nom a échoué.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Erreur lors de l'enregistrement : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }


    }//GEN-LAST:event_kButton4ActionPerformed

    private void afficheQuinActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_afficheQuinActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_afficheQuinActionPerformed

    private void kButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kButton12ActionPerformed
        // TODO add your handling code here:

        String nouveauNom = nomQuin.getText();

        if (nouveauNom.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer un nom valide.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            pst = con.prepareStatement("UPDATE parametres SET valeur = ? WHERE cle = 'nom_quincaillerie'");
            pst.setString(1, nouveauNom);

            int q = pst.executeUpdate();

            if (q == 1) {
                JOptionPane.showMessageDialog(this, "Le nom de la quincaillerie a été modifié avec succès.");
                mettreAJourEntete(nouveauNom); // Mettre à jour l'en-tête
            } else {
                JOptionPane.showMessageDialog(this, "La modification a échoué.");
            }
        } catch (SQLException ex) {
            Logger.getLogger(MainDashboard.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Erreur lors de la modification : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }


    }//GEN-LAST:event_kButton12ActionPerformed

    private void creerUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_creerUserActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_creerUserActionPerformed

    private void kButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kButton13ActionPerformed
        // Créer un utilisateur
        String user = creerUser.getText();
        String pass = new String(creerPass.getPassword());

        String role = Role.getSelectedItem().toString();
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs ", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        } else {
            try {
                pst = con.prepareStatement("INSERT INTO connexion(username, password, role) VALUES(?,?,?)");
                pst.setString(1, user);
                pst.setString(2, pass);
                pst.setString(3, role);

                int result = pst.executeUpdate();
                if (result == 1) {
                    JOptionPane.showMessageDialog(this, "Utilisateur créer avec succès ", "Brovo", JOptionPane.INFORMATION_MESSAGE);
                    creerUser.setText("");
                    creerPass.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "L'enregistrement de l'utilisateur a échoué ", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }
    }//GEN-LAST:event_kButton13ActionPerformed

    private void kButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kButton14ActionPerformed
        // 
        creerUser.setText("");
        creerPass.setText("");
    }//GEN-LAST:event_kButton14ActionPerformed

    private void txtSearchProduit1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchProduit1KeyReleased
        // txtSearchProduit1
        String texte = txtSearchProduit1.getText();
        TableRowSorter<TableModel> sorter = (TableRowSorter<TableModel>) jTable6.getRowSorter();

        if (texte.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?)" + texte, 0, 3, 4));// filtrer sur la colonne nom
            
        }
    }//GEN-LAST:event_txtSearchProduit1KeyReleased

    private void txtSearchProduit2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSearchProduit2KeyReleased
        // txtSearchProduit1
        String texte = txtSearchProduit2.getText();
        TableRowSorter<TableModel> sorter = (TableRowSorter<TableModel>) jTable8.getRowSorter();

        if (texte.trim().isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?)" + texte, 0, 1, 2));// filtrer sur la colonne nom
            TableauFacture();
        }
    }//GEN-LAST:event_txtSearchProduit2KeyReleased

    private void txtSearchProduit1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchProduit1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchProduit1ActionPerformed

    private void btn_printActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_printActionPerformed
        jTabbedPane1.setSelectedIndex(6);
    }//GEN-LAST:event_btn_printActionPerformed

    private void kButton15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kButton15ActionPerformed
        // Bouton d'impression
        try {
            // Demander l'ID de la facture via une boîte de dialogue
            String idFactureStr = JOptionPane.showInputDialog(this, "Entrez l'ID de la facture :", "ID Facture", JOptionPane.QUESTION_MESSAGE);

            // Vérifier si l'utilisateur a annulé ou laissé vide
            if (idFactureStr == null || idFactureStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Aucun ID de facture fourni. Action annulée.", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Convertir l'ID en entier
            int idFacture = Integer.parseInt(idFactureStr.trim());

            // Spécifier le chemin du fichier .jrxml
            String reportPath = "C:\\Users\\hp\\Documents\\document_L2\\LaFacture.jrxml";

            // Compiler le rapport
            JasperReport jr = JasperCompileManager.compileReport(reportPath);

            // Préparer les paramètres du rapport
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("id_facture", idFacture);

            // Générer le rapport
            JasperPrint jp = JasperFillManager.fillReport(jr, parameters, con);

            // Afficher le rapport
            if (jp.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le document ne contient aucune donnée pour l'ID de facture fourni.", "Aucune donnée", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JasperViewer.viewReport(jp, false);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID de facture invalide. Veuillez entrer un nombre.", "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Une erreur s'est produite lors de la génération du rapport.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_kButton15ActionPerformed

    private void kButton17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_kButton17ActionPerformed
       txtSearchProduit2.setText("");
    }//GEN-LAST:event_kButton17ActionPerformed

    private void btnParametreMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnParametreMouseClicked
        // TODO add your handling code here:
        jTabbedPane1.setSelectedIndex(7);
    }//GEN-LAST:event_btnParametreMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;

                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MainDashboard.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);

        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MainDashboard.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);

        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MainDashboard.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);

        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MainDashboard.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                //new MainDashboard("caissière").setVisible(true);
                LoginApp app = new LoginApp();
                app.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> Role;
    private javax.swing.JTextField afficheQuin;
    private com.k33ptoo.components.KButton btnAddF;
    private javax.swing.JButton btnChoisirImg;
    private javax.swing.JButton btnChoisirImg1;
    private com.k33ptoo.components.KButton btnClient;
    private javax.swing.JButton btnDeleteF;
    private com.k33ptoo.components.KButton btnFournisseur;
    private javax.swing.JLabel btnParametre;
    private com.k33ptoo.components.KButton btnProduit;
    private javax.swing.JButton btnUpdateF;
    private com.k33ptoo.components.KButton btn_print;
    private javax.swing.JButton btnadd;
    private javax.swing.JButton btnajoutclient;
    private javax.swing.JButton btndelete;
    private javax.swing.JButton btndeleteclient;
    private javax.swing.JButton btnupdate;
    private javax.swing.JButton btnupdateclient;
    private javax.swing.JLabel cadrePhoto;
    private javax.swing.JPasswordField creerPass;
    private javax.swing.JTextField creerUser;
    private com.toedter.calendar.JDateChooser dateachat;
    private javax.swing.JTextField emailclient;
    private javax.swing.JLabel imageclient;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton9;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTable4;
    private javax.swing.JTable jTable5;
    private javax.swing.JTable jTable6;
    private javax.swing.JTable jTable8;
    private javax.swing.JTable jTable9;
    private com.k33ptoo.components.KButton kButton1;
    private com.k33ptoo.components.KButton kButton10;
    private com.k33ptoo.components.KButton kButton12;
    private com.k33ptoo.components.KButton kButton13;
    private com.k33ptoo.components.KButton kButton14;
    private com.k33ptoo.components.KButton kButton15;
    private com.k33ptoo.components.KButton kButton17;
    private com.k33ptoo.components.KButton kButton2;
    private com.k33ptoo.components.KButton kButton3;
    private com.k33ptoo.components.KButton kButton4;
    private com.k33ptoo.components.KButton kButton8;
    private com.k33ptoo.components.KButton kButton9;
    private keeptoo.KGradientPanel kGradientPanel1;
    private keeptoo.KGradientPanel kGradientPanel2;
    private keeptoo.KGradientPanel kGradientPanel3;
    private com.k33ptoo.components.KGradientPanel kGradientPanel4;
    private keeptoo.KGradientPanel kGradientPanel5;
    private javax.swing.JTextField nomQuin;
    private javax.swing.JTextField nomachat;
    private javax.swing.JTextField nomclient;
    private javax.swing.JTextField nomclientachat;
    private javax.swing.JTextField photoclient;
    private javax.swing.JTextField photoclient1;
    private javax.swing.JTextField quantitechange;
    private javax.swing.JTextField seuilStock;
    private javax.swing.JTextField txtRechercheP;
    private javax.swing.JTextField txtSearchProduit;
    private javax.swing.JTextField txtSearchProduit1;
    private javax.swing.JTextField txtSearchProduit2;
    private javax.swing.JTextField txtSearcheClient;
    private javax.swing.JTextField txtSearcheF;
    private com.toedter.calendar.JDateChooser txtdate;
    private javax.swing.JTextField txtdesc;
    private javax.swing.JTextField txtnomf;
    private javax.swing.JTextField txtnomprod;
    private javax.swing.JTextField txtnumberf;
    private javax.swing.JTextField txtprenomf;
    private javax.swing.JTextField txtprix;
    private javax.swing.JTextField txtquantite;
    private javax.swing.JTextField txttypepf;
    // End of variables declaration//GEN-END:variables
}
