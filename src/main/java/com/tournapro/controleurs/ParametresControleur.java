package com.tournapro.controleurs;

import com.tournapro.persistance.HibernateUtil;
import com.tournapro.services.Parametres;
import com.tournapro.services.ParametresService;
import com.tournapro.taches.Taches;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

/** Page « Paramètres » : profil, thème (appliqué immédiatement) et informations de connexion. */
public class ParametresControleur {

    private final ParametresService service = new ParametresService();

    @FXML private ProgressIndicator chargement;
    @FXML private Label messageErreur;
    @FXML private HBox bandeauSucces;
    @FXML private Label texteSucces;
    @FXML private TextField champNom;
    @FXML private TextField champCourriel;
    @FXML private ComboBox<String> choixTheme;
    @FXML private Label infoBase;
    @FXML private Label infoUtilisateur;

    private Parametres chargés;

    @FXML
    public void initialize() {
        choixTheme.getItems().setAll(ParametresService.THEME_CLAIR, ParametresService.THEME_SOMBRE);
        choixTheme.setConverter(new StringConverter<>() {
            @Override
            public String toString(String theme) {
                return ParametresService.THEME_SOMBRE.equals(theme) ? "Sombre" : "Clair";
            }

            @Override
            public String fromString(String texte) {
                return "Sombre".equals(texte) ? ParametresService.THEME_SOMBRE : ParametresService.THEME_CLAIR;
            }
        });
        choixTheme.valueProperty().addListener((obs, ancien, nouveau) -> {
            if (nouveau != null && choixTheme.getScene() != null) {
                service.appliquerTheme(choixTheme.getScene(), nouveau);
            }
        });

        infoBase.setText(HibernateUtil.getPropriete("hibernate.connection.url"));
        infoUtilisateur.setText(HibernateUtil.getPropriete("hibernate.connection.username"));

        charger();
    }

    private void charger() {
        chargement.setVisible(true);
        Taches.lancer(service::charger, this::remplir,
                erreur -> {
                    chargement.setVisible(false);
                    afficherErreur("Paramètres illisibles : " + erreur.getMessage());
                });
    }

    private void remplir(Parametres parametres) {
        chargement.setVisible(false);
        chargés = parametres;
        champNom.setText(parametres.nomAdmin());
        champCourriel.setText(parametres.courriel());
        choixTheme.setValue(parametres.theme());
    }

    @FXML
    private void enregistrer() {
        String nom = champNom.getText() == null ? "" : champNom.getText().trim();
        if (nom.isEmpty()) {
            afficherErreur("Le nom affiché est obligatoire.");
            return;
        }
        Parametres nouveaux = new Parametres(nom,
                champCourriel.getText() == null ? "" : champCourriel.getText().trim(),
                choixTheme.getValue());
        messageErreur.setManaged(false);
        messageErreur.setVisible(false);
        chargement.setVisible(true);
        Taches.lancer(() -> {
            service.enregistrer(nouveaux);
            return null;
        }, ignore -> {
            chargement.setVisible(false);
            chargés = nouveaux;
            afficherSucces("Paramètres enregistrés.");
        }, erreur -> {
            chargement.setVisible(false);
            afficherErreur("Enregistrement impossible : " + erreur.getMessage());
        });
    }

    @FXML
    private void annuler() {
        if (chargés != null) {
            remplir(chargés);
            if (choixTheme.getScene() != null) {
                service.appliquerTheme(choixTheme.getScene(), chargés.theme());
            }
        }
        bandeauSucces.setManaged(false);
        bandeauSucces.setVisible(false);
    }

    private void afficherSucces(String message) {
        texteSucces.setText(message);
        bandeauSucces.setManaged(true);
        bandeauSucces.setVisible(true);
    }

    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setManaged(true);
        messageErreur.setVisible(true);
    }
}
