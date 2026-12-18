package fr.ut2j.questionnaire.vue;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import fr.ut2j.questionnaire.controleur.QuestionnaireControleur;
import fr.ut2j.questionnaire.modele.ElementQuestionnaire;
import fr.ut2j.questionnaire.modele.Question;
import fr.ut2j.questionnaire.modele.Questionnaire;
import fr.ut2j.questionnaire.modele.SectionComposite;
import fr.ut2j.questionnaire.stats.RapportResultats;

/**
 * Onglet des résultats : affiche le RapportResultats calculé
 * par CalculateurStats, rangé par section.
 */
public class PanneauResultats extends JPanel {

    private final QuestionnaireControleur controleur;
    private List<Questionnaire> questionnaires = new ArrayList<>();

    private final JComboBox<String> choixQuestionnaire;
    private final JTextArea zoneResultats;

    public PanneauResultats(QuestionnaireControleur controleur) {

        super(new BorderLayout(10, 10));
        this.controleur = controleur;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        choixQuestionnaire = new JComboBox<>();
        JButton boutonAfficher = new JButton("Afficher les résultats");

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Questionnaire :"));
        haut.add(choixQuestionnaire);
        haut.add(boutonAfficher);

        zoneResultats = new JTextArea();
        zoneResultats.setEditable(false);
        zoneResultats.setFont(new Font("Monospaced", Font.PLAIN, 13));

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(zoneResultats), BorderLayout.CENTER);

        boutonAfficher.addActionListener(e -> afficherResultats());
    }

    public void actualiser() {
        int selection = choixQuestionnaire.getSelectedIndex();
        questionnaires = controleur.getQuestionnaires();
        choixQuestionnaire.removeAllItems();
        for (Questionnaire q : questionnaires) {
            choixQuestionnaire.addItem(q.getTitre() + " [" + controleur.getEtat(q) + "]");
        }
        if (selection >= 0 && selection < questionnaires.size()) {
            choixQuestionnaire.setSelectedIndex(selection);
        }
    }

    private void afficherResultats() {

        int i = choixQuestionnaire.getSelectedIndex();
        if (i == -1) {
            return;
        }

        Questionnaire q = questionnaires.get(i);
        RapportResultats rapport = controleur.genererRapport(q);

        StringBuilder texte = new StringBuilder();
        texte.append(q.getTitre()).append("  (").append(controleur.getEtat(q)).append(")\n");
        texte.append("Nombre de réponses reçues : ").append(rapport.nombreReponses).append("\n\n");

        for (ElementQuestionnaire e : q.getEnfants()) {
            ecrireElement(texte, rapport, e, "");
        }

        zoneResultats.setText(texte.toString());
        zoneResultats.setCaretPosition(0);
    }

    private void ecrireElement(StringBuilder texte, RapportResultats rapport,
                               ElementQuestionnaire element, String marge) {

        if (element instanceof SectionComposite) {
            texte.append(marge).append("== ").append(element.getTitre()).append(" ==\n");
            for (ElementQuestionnaire e : ((SectionComposite) element).getEnfants()) {
                ecrireElement(texte, rapport, e, marge + "   ");
            }
            if (marge.isEmpty()) {
                texte.append("\n");
            }
            return;
        }

        Question question = (Question) element;
        texte.append(marge).append(question.getTitre())
             .append("  (").append(FenetrePrincipale.libelleType(question)).append(")\n");

        Map<String, Integer> comptes = rapport.comptesParProposition.get(question.getId());
        if (comptes != null) {
            for (Map.Entry<String, Integer> c : comptes.entrySet()) {
                texte.append(marge).append("   - ").append(c.getKey()).append(" : ")
                     .append(c.getValue()).append(" sélection(s)\n");
            }
            return;
        }

        List<String> textes = rapport.reponsesOuvertes.get(question.getId());
        if (textes == null || textes.isEmpty()) {
            texte.append(marge).append("   (aucune réponse)\n");
            return;
        }
        for (String t : textes) {
            texte.append(marge).append("   > ").append(t.replace("\n", " ")).append("\n");
        }
    }
}
