package fr.ut2j.questionnaire;

import java.util.*;

import javax.swing.SwingUtilities;

import fr.ut2j.questionnaire.controleur.QuestionnaireControleur;
import fr.ut2j.questionnaire.modele.*;
import fr.ut2j.questionnaire.vue.FenetrePrincipale;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            // Le contrôleur crée le modèle (dépôts) et le calculateur de statistiques
            QuestionnaireControleur controleur = new QuestionnaireControleur();
            creerDonneesExemple(controleur);

            List<String> enqueteurs = Arrays.asList("Mme Dupont", "M. Martin");
            FenetrePrincipale fenetre = new FenetrePrincipale(controleur, enqueteurs);
            fenetre.setVisible(true);
        });
    }

    /**
     * Un questionnaire ouvert avec deux réponses et un questionnaire en construction.
     */
    static void creerDonneesExemple(QuestionnaireControleur c) {

        String dupont = "Mme Dupont";
        Questionnaire vie = c.creerQuestionnaire("Vie étudiante à l'UT2J",
                "Enquête sur les conditions d'études sur le campus du Mirail.", dupont);

        SectionComposite campus = c.ajouterSection(vie, null, "Le campus", "", dupont);
        Question transport = c.ajouterQuestion(vie, campus, TypeQuestion.CHOIX_UNIQUE,
                "Comment venez-vous à l'université ?", true,
                Arrays.asList("Métro", "Bus", "Vélo", "Voiture", "À pied"), dupont);
        SectionComposite services = c.ajouterSection(vie, campus, "Services", "", dupont);
        Question lieux = c.ajouterQuestion(vie, services, TypeQuestion.CHOIX_MULTIPLE,
                "Quels services utilisez-vous ?", false,
                Arrays.asList("Bibliothèque", "Restaurant universitaire", "Salle de sport"), dupont);

        SectionComposite avis = c.ajouterSection(vie, null, "Votre avis", "", dupont);
        Question note = c.ajouterQuestion(vie, avis, TypeQuestion.CHOIX_UNIQUE,
                "Êtes-vous satisfait de vos études ?", true,
                Arrays.asList("Oui", "Plutôt oui", "Plutôt non", "Non"), dupont);
        Question remarque = c.ajouterQuestion(vie, avis, TypeQuestion.OUVERTE,
                "Que faudrait-il améliorer ?", false, null, dupont);

        c.ouvrir(vie, dupont);

        Map<String, Reponse> r1 = new HashMap<>();
        r1.put(transport.getId(), new Reponse(transport.getId(), Arrays.asList("Métro"), null));
        r1.put(lieux.getId(), new Reponse(lieux.getId(),
                Arrays.asList("Bibliothèque", "Restaurant universitaire"), null));
        r1.put(note.getId(), new Reponse(note.getId(), Arrays.asList("Plutôt oui"), null));
        r1.put(remarque.getId(), new Reponse(remarque.getId(), null,
                "Plus de salles de travail en groupe."));
        c.soumettreQuestionnaire(vie, r1);

        Map<String, Reponse> r2 = new HashMap<>();
        r2.put(transport.getId(), new Reponse(transport.getId(), Arrays.asList("Vélo"), null));
        r2.put(note.getId(), new Reponse(note.getId(), Arrays.asList("Oui"), null));
        c.soumettreQuestionnaire(vie, r2);

        String martin = "M. Martin";
        Questionnaire teletravail = c.creerQuestionnaire("Télétravail des personnels",
                "Questionnaire en cours de préparation.", martin);
        SectionComposite organisation = c.ajouterSection(teletravail, null, "Organisation", "", martin);
        c.ajouterQuestion(teletravail, organisation, TypeQuestion.CHOIX_UNIQUE,
                "Combien de jours télétravaillez-vous par semaine ?", true,
                Arrays.asList("0", "1", "2", "3 ou plus"), martin);
    }
}
