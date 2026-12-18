package fr.ut2j.questionnaire.vue;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import fr.ut2j.questionnaire.controleur.QuestionnaireControleur;
import fr.ut2j.questionnaire.modele.Question;
import fr.ut2j.questionnaire.modele.QuestionChoixMultiple;
import fr.ut2j.questionnaire.modele.QuestionChoixUnique;

/**
 * Fenêtre principale : un onglet par activité et une zone de message.
 * Les panneaux passent par le contrôleur pour toute modification,
 * puis demandent à la fenêtre d'actualiser l'affichage.
 */
public class FenetrePrincipale extends JFrame {

    private final JTabbedPane onglets;
    private final PanneauConception conception;
    private final QuestionnaireVue reponse;
    private final PanneauResultats resultats;
    private final JLabel message;

    public FenetrePrincipale(QuestionnaireControleur controleur, List<String> enqueteurs) {

        super("UT2J - Questionnaires en ligne");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        conception = new PanneauConception(this, controleur, enqueteurs);
        reponse = new QuestionnaireVue(this, controleur);
        resultats = new PanneauResultats(controleur);

        onglets = new JTabbedPane();
        onglets.addTab("Conception (enquêteur)", conception);
        onglets.addTab("Répondre (participant)", reponse);
        onglets.addTab("Résultats", resultats);

        message = new JLabel("Bienvenue.");
        message.setFont(new Font("SansSerif", Font.PLAIN, 14));
        message.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel contenu = new JPanel(new BorderLayout());
        contenu.add(onglets, BorderLayout.CENTER);
        contenu.add(message, BorderLayout.SOUTH);
        setContentPane(contenu);

        actualiser();
    }

    /** Recharge les listes de questionnaires de tous les onglets. */
    public void actualiser() {
        conception.actualiser();
        reponse.actualiser();
        resultats.actualiser();
    }

    public void afficherOngletReponse() {
        onglets.setSelectedComponent(reponse);
    }

    public void afficherMessage(String texte) {
        message.setText(texte);
    }

    public void afficherErreur(String texte) {
        message.setText("Action refusée.");
        JOptionPane.showMessageDialog(this, texte, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    /** Libellé lisible du type d'une question. */
    static String libelleType(Question question) {
        if (question instanceof QuestionChoixUnique) {
            return "Choix unique";
        }
        if (question instanceof QuestionChoixMultiple) {
            return "Choix multiple";
        }
        return "Question ouverte";
    }

    /** Propositions d'une question à choix (liste vide pour une question ouverte). */
    static List<String> propositions(Question question) {
        if (question instanceof QuestionChoixUnique) {
            return ((QuestionChoixUnique) question).getPropositions();
        }
        if (question instanceof QuestionChoixMultiple) {
            return ((QuestionChoixMultiple) question).getPropositions();
        }
        return new ArrayList<>();
    }
}
