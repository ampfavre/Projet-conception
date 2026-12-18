package fr.ut2j.questionnaire.vue;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;

import fr.ut2j.questionnaire.controleur.QuestionnaireControleur;
import fr.ut2j.questionnaire.modele.ElementQuestionnaire;
import fr.ut2j.questionnaire.modele.Question;
import fr.ut2j.questionnaire.modele.QuestionChoixUnique;
import fr.ut2j.questionnaire.modele.QuestionOuverte;
import fr.ut2j.questionnaire.modele.Questionnaire;
import fr.ut2j.questionnaire.modele.Reponse;
import fr.ut2j.questionnaire.modele.SectionComposite;

/**
 * Onglet du participant (QuestionnaireVue du diagramme de séquence) :
 * une page par section de premier niveau, navigation entre sections,
 * puis soumission au contrôleur.
 */
public class QuestionnaireVue extends JPanel {

    private final FenetrePrincipale fenetre;
    private final QuestionnaireControleur controleur;

    private List<Questionnaire> ouverts = new ArrayList<>();
    private Questionnaire enCours;
    private int pageCourante;
    private int nombrePages;

    // Composants de saisie associés à chaque question
    private final Map<Question, List<JToggleButton>> boutons = new HashMap<>();
    private final Map<Question, JTextArea> zonesTexte = new HashMap<>();

    private final JComboBox<String> choixQuestionnaire;
    private final JLabel titre;
    private final CardLayout cartes;
    private final JPanel pages;
    private final JLabel numeroPage;
    private final JButton boutonPrecedent;
    private final JButton boutonSuivant;
    private final JButton boutonSoumettre;

    public QuestionnaireVue(FenetrePrincipale fenetre, QuestionnaireControleur controleur) {

        super(new BorderLayout(10, 10));
        this.fenetre = fenetre;
        this.controleur = controleur;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        choixQuestionnaire = new JComboBox<>();
        JButton boutonCommencer = new JButton("Répondre");

        titre = new JLabel(" ");
        titre.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel choix = new JPanel(new FlowLayout(FlowLayout.LEFT));
        choix.add(new JLabel("Questionnaires ouverts :"));
        choix.add(choixQuestionnaire);
        choix.add(boutonCommencer);

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(choix, BorderLayout.NORTH);
        haut.add(titre, BorderLayout.SOUTH);

        cartes = new CardLayout();
        pages = new JPanel(cartes);

        numeroPage = new JLabel(" ");
        boutonPrecedent = new JButton("< Section précédente");
        boutonSuivant = new JButton("Section suivante >");
        boutonSoumettre = new JButton("Soumettre");

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        bas.add(boutonPrecedent);
        bas.add(numeroPage);
        bas.add(boutonSuivant);
        bas.add(boutonSoumettre);

        add(haut, BorderLayout.NORTH);
        add(pages, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        boutonCommencer.addActionListener(e -> commencer());
        boutonPrecedent.addActionListener(e -> changerPage(-1));
        boutonSuivant.addActionListener(e -> changerPage(1));
        boutonSoumettre.addActionListener(e -> cliquerSoumettre());

        viderFormulaire();
    }

    public void actualiser() {
        ouverts = controleur.getQuestionnairesOuverts();
        choixQuestionnaire.removeAllItems();
        for (Questionnaire q : ouverts) {
            choixQuestionnaire.addItem(q.getTitre());
        }
        // Un questionnaire fermé entre-temps n'est plus proposé
        if (enCours != null && !enCours.estOuvert()) {
            viderFormulaire();
        }
    }

    // ---------- Construction du formulaire ----------

    private void commencer() {
        int i = choixQuestionnaire.getSelectedIndex();
        if (i != -1) {
            afficherFormulaire(ouverts.get(i));
        }
    }

    public void afficherFormulaire(Questionnaire questionnaire) {

        enCours = questionnaire;
        boutons.clear();
        zonesTexte.clear();
        pages.removeAll();

        titre.setText("<html>" + questionnaire.getTitre() + "<br/><small>"
                + questionnaire.getDescription() + "</small></html>");

        List<ElementQuestionnaire> sections = questionnaire.getEnfants();
        nombrePages = sections.size();

        for (int i = 0; i < sections.size(); i++) {
            JPanel page = new JPanel();
            page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
            ajouterElement(page, sections.get(i));
            pages.add(new JScrollPane(page), "page" + i);
        }

        pageCourante = 0;
        cartes.first(pages);
        mettreAJourNavigation();
        pages.revalidate();
        pages.repaint();
        fenetre.afficherOngletReponse();
    }

    /**
     * Parcours récursif du Composite : une section devient un cadre titré,
     * une question devient un bloc de saisie.
     */
    private void ajouterElement(JPanel conteneur, ElementQuestionnaire element) {

        if (element instanceof SectionComposite) {
            SectionComposite section = (SectionComposite) element;
            JPanel cadre = new JPanel();
            cadre.setLayout(new BoxLayout(cadre, BoxLayout.Y_AXIS));
            cadre.setBorder(BorderFactory.createTitledBorder(section.getTitre()));

            if (section.getDescription() != null && !section.getDescription().isEmpty()) {
                ajouterAligne(cadre, new JLabel(section.getDescription()));
            }
            for (ElementQuestionnaire e : section.getEnfants()) {
                ajouterElement(cadre, e);
            }
            ajouterAligne(conteneur, cadre);
        } else {
            ajouterAligne(conteneur, creerBlocQuestion((Question) element));
        }
    }

    private JPanel creerBlocQuestion(Question question) {

        JPanel bloc = new JPanel();
        bloc.setLayout(new BoxLayout(bloc, BoxLayout.Y_AXIS));
        bloc.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

        JLabel intitule = new JLabel(question.getTitre() + (question.isObligatoire() ? " *" : ""));
        intitule.setFont(new Font("SansSerif", Font.BOLD, 13));
        ajouterAligne(bloc, intitule);

        if (question instanceof QuestionOuverte) {
            JTextArea zone = new JTextArea(3, 40);
            zone.setLineWrap(true);
            zonesTexte.put(question, zone);
            ajouterAligne(bloc, new JScrollPane(zone));
            return bloc;
        }

        boolean unique = question instanceof QuestionChoixUnique;
        ButtonGroup groupe = new ButtonGroup();
        List<JToggleButton> liste = new ArrayList<>();

        for (String p : FenetrePrincipale.propositions(question)) {
            JToggleButton bouton = unique ? new JRadioButton(p) : new JCheckBox(p);
            if (unique) {
                groupe.add(bouton);
            }
            liste.add(bouton);
            ajouterAligne(bloc, bouton);
        }

        // Permet de revenir sur un choix unique facultatif
        if (unique && !question.isObligatoire()) {
            JButton effacer = new JButton("Effacer la sélection");
            effacer.addActionListener(e -> groupe.clearSelection());
            ajouterAligne(bloc, effacer);
        }

        boutons.put(question, liste);
        return bloc;
    }

    private void ajouterAligne(JPanel conteneur, JComponent composant) {
        composant.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteneur.add(composant);
        conteneur.add(Box.createVerticalStrut(4));
    }

    public void viderFormulaire() {
        enCours = null;
        boutons.clear();
        zonesTexte.clear();
        pages.removeAll();
        nombrePages = 0;
        pageCourante = 0;
        titre.setText("Choisissez un questionnaire puis cliquez sur Répondre.");
        mettreAJourNavigation();
        pages.revalidate();
        pages.repaint();
    }

    // ---------- Navigation et soumission ----------

    private void changerPage(int sens) {
        int nouvellePage = pageCourante + sens;
        if (nouvellePage < 0 || nouvellePage >= nombrePages) {
            return;
        }
        pageCourante = nouvellePage;
        cartes.show(pages, "page" + pageCourante);
        mettreAJourNavigation();
    }

    private void mettreAJourNavigation() {
        boolean actif = enCours != null;
        boutonPrecedent.setEnabled(actif && pageCourante > 0);
        boutonSuivant.setEnabled(actif && pageCourante < nombrePages - 1);
        boutonSoumettre.setEnabled(actif);
        numeroPage.setText(actif ? "Section " + (pageCourante + 1) + " / " + nombrePages : " ");
    }

    /** Transforme les saisies en réponses indexées par id de question. */
    private Map<String, Reponse> collecterReponses() {

        Map<String, Reponse> reponses = new HashMap<>();

        for (Map.Entry<Question, List<JToggleButton>> entree : boutons.entrySet()) {
            List<String> selections = new ArrayList<>();
            for (JToggleButton b : entree.getValue()) {
                if (b.isSelected()) {
                    selections.add(b.getText());
                }
            }
            String id = entree.getKey().getId();
            reponses.put(id, new Reponse(id, selections, ""));
        }

        for (Map.Entry<Question, JTextArea> entree : zonesTexte.entrySet()) {
            String id = entree.getKey().getId();
            reponses.put(id, new Reponse(id, null, entree.getValue().getText()));
        }

        return reponses;
    }

    /** Scénario du diagramme de séquence « soumettre un questionnaire ». */
    private void cliquerSoumettre() {

        if (enCours == null) {
            return;
        }

        List<String> erreurs = controleur.soumettreQuestionnaire(enCours, collecterReponses());

        if (erreurs.isEmpty()) {
            afficherConfirmation();
        } else {
            afficherErreurs(erreurs);
        }
    }

    private void afficherErreurs(List<String> erreurs) {
        fenetre.afficherErreur(String.join("\n", erreurs));
    }

    private void afficherConfirmation() {
        viderFormulaire();
        fenetre.actualiser();
        fenetre.afficherMessage("Merci, vos réponses ont été enregistrées.");
        JOptionPane.showMessageDialog(this, "Vos réponses ont été enregistrées.");
    }
}
