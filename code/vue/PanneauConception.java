package fr.ut2j.questionnaire.vue;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.ListSelectionModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

import fr.ut2j.questionnaire.controleur.QuestionnaireControleur;
import fr.ut2j.questionnaire.modele.ElementQuestionnaire;
import fr.ut2j.questionnaire.modele.Question;
import fr.ut2j.questionnaire.modele.Questionnaire;
import fr.ut2j.questionnaire.modele.SectionComposite;
import fr.ut2j.questionnaire.modele.TypeQuestion;

/**
 * Onglet de l'enquêteur : création des questionnaires et de leur
 * structure, affichée dans un arbre construit à partir du Composite.
 */
public class PanneauConception extends JPanel {

    private final FenetrePrincipale fenetre;
    private final QuestionnaireControleur controleur;
    private List<Questionnaire> questionnaires = new ArrayList<>();

    private final JComboBox<String> choixEnqueteur;
    private final DefaultListModel<String> modeleListe;
    private final JList<String> listeQuestionnaires;
    private final DefaultTreeModel modeleArbre;
    private final JTree arbre;
    private final JLabel informations;

    public PanneauConception(FenetrePrincipale fenetre, QuestionnaireControleur controleur,
                             List<String> enqueteurs) {

        super(new BorderLayout(10, 10));
        this.fenetre = fenetre;
        this.controleur = controleur;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Enquêteur connecté
        choixEnqueteur = new JComboBox<>();
        for (String nom : enqueteurs) {
            choixEnqueteur.addItem(nom);
        }
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Enquêteur connecté :"));
        haut.add(choixEnqueteur);

        // Liste des questionnaires
        modeleListe = new DefaultListModel<>();
        listeQuestionnaires = new JList<>(modeleListe);
        listeQuestionnaires.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listeQuestionnaires.addListSelectionListener(e -> afficherStructure());

        JButton boutonNouveau = new JButton("Nouveau questionnaire");
        JButton boutonOuvrir = new JButton("Ouvrir aux réponses");
        JButton boutonFermer = new JButton("Fermer aux réponses");

        JPanel boutonsListe = new JPanel(new GridLayout(0, 1, 5, 5));
        boutonsListe.add(boutonNouveau);
        boutonsListe.add(boutonOuvrir);
        boutonsListe.add(boutonFermer);

        JScrollPane defilementListe = new JScrollPane(listeQuestionnaires);
        defilementListe.setPreferredSize(new Dimension(380, 0));

        JPanel gauche = new JPanel(new BorderLayout(5, 5));
        gauche.add(new JLabel("Questionnaires"), BorderLayout.NORTH);
        gauche.add(defilementListe, BorderLayout.CENTER);
        gauche.add(boutonsListe, BorderLayout.SOUTH);

        // Structure du questionnaire sélectionné
        modeleArbre = new DefaultTreeModel(new DefaultMutableTreeNode());
        arbre = new JTree(modeleArbre);
        informations = new JLabel(" ");

        JButton boutonSection = new JButton("Ajouter une section");
        JButton boutonQuestion = new JButton("Ajouter une question");
        JButton boutonMonter = new JButton("Monter");
        JButton boutonDescendre = new JButton("Descendre");
        JButton boutonSupprimer = new JButton("Supprimer");

        JPanel boutonsArbre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boutonsArbre.add(boutonSection);
        boutonsArbre.add(boutonQuestion);
        boutonsArbre.add(boutonMonter);
        boutonsArbre.add(boutonDescendre);
        boutonsArbre.add(boutonSupprimer);

        JPanel centre = new JPanel(new BorderLayout(5, 5));
        centre.add(informations, BorderLayout.NORTH);
        centre.add(new JScrollPane(arbre), BorderLayout.CENTER);
        centre.add(boutonsArbre, BorderLayout.SOUTH);

        add(haut, BorderLayout.NORTH);
        add(gauche, BorderLayout.WEST);
        add(centre, BorderLayout.CENTER);

        boutonNouveau.addActionListener(e -> nouveauQuestionnaire());
        boutonOuvrir.addActionListener(e -> ouvrirOuFermer(true));
        boutonFermer.addActionListener(e -> ouvrirOuFermer(false));
        boutonSection.addActionListener(e -> ajouterSection());
        boutonQuestion.addActionListener(e -> ajouterQuestion());
        boutonMonter.addActionListener(e -> deplacer(-1));
        boutonDescendre.addActionListener(e -> deplacer(1));
        boutonSupprimer.addActionListener(e -> supprimer());
    }

    // ---------- Affichage ----------

    public void actualiser() {

        Questionnaire selection = getQuestionnaireSelectionne();
        questionnaires = controleur.getQuestionnaires();
        modeleListe.clear();

        for (Questionnaire q : questionnaires) {
            modeleListe.addElement(q.getTitre() + "  [" + controleur.getEtat(q) + "]  - "
                    + q.getAuteur());
        }

        if (selection != null) {
            selectionner(selection);
        }
        afficherStructure();
    }

    private void selectionner(Questionnaire q) {
        listeQuestionnaires.setSelectedIndex(questionnaires.indexOf(q));
    }

    private void afficherStructure() {

        Questionnaire q = getQuestionnaireSelectionne();

        if (q == null) {
            modeleArbre.setRoot(new DefaultMutableTreeNode(
                    new Noeud(null, "Aucun questionnaire sélectionné")));
            informations.setText(" ");
            return;
        }

        // Le questionnaire est lui-même la racine du Composite
        DefaultMutableTreeNode racine = new DefaultMutableTreeNode(new Noeud(q, q.getTitre()));
        for (ElementQuestionnaire e : q.getEnfants()) {
            racine.add(creerNoeud(e));
        }
        modeleArbre.setRoot(racine);

        for (int i = 0; i < arbre.getRowCount(); i++) {
            arbre.expandRow(i);
        }

        List<Question> questions = new ArrayList<>();
        q.collecterQuestions(questions);
        informations.setText(q.getDescription() + "   (" + questions.size()
                + " question(s), * = obligatoire)");
    }

    private DefaultMutableTreeNode creerNoeud(ElementQuestionnaire element) {

        if (element instanceof SectionComposite) {
            SectionComposite section = (SectionComposite) element;
            DefaultMutableTreeNode noeud = new DefaultMutableTreeNode(
                    new Noeud(section, "Section : " + section.getTitre()));
            for (ElementQuestionnaire e : section.getEnfants()) {
                noeud.add(creerNoeud(e));
            }
            return noeud;
        }

        Question question = (Question) element;
        DefaultMutableTreeNode noeud = new DefaultMutableTreeNode(new Noeud(question,
                "[" + FenetrePrincipale.libelleType(question) + "] " + question.getTitre()
                        + (question.isObligatoire() ? " *" : "")));

        // Les propositions sont affichées mais ne sont pas des éléments
        for (String p : FenetrePrincipale.propositions(question)) {
            noeud.add(new DefaultMutableTreeNode(new Noeud(null, "- " + p)));
        }
        return noeud;
    }

    // ---------- Sélections ----------

    private String getEnqueteurConnecte() {
        return (String) choixEnqueteur.getSelectedItem();
    }

    private Questionnaire getQuestionnaireSelectionne() {
        int i = listeQuestionnaires.getSelectedIndex();
        return (i == -1 || i >= questionnaires.size()) ? null : questionnaires.get(i);
    }

    private ElementQuestionnaire getElementSelectionne() {
        TreePath chemin = arbre.getSelectionPath();
        if (chemin == null) {
            return null;
        }
        DefaultMutableTreeNode noeud = (DefaultMutableTreeNode) chemin.getLastPathComponent();
        return ((Noeud) noeud.getUserObject()).element;
    }

    private boolean verifierSelection() {
        if (getQuestionnaireSelectionne() == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un questionnaire.");
            return false;
        }
        return true;
    }

    // ---------- Actions ----------

    private void nouveauQuestionnaire() {

        JTextField champTitre = new JTextField(25);
        JTextArea champDescription = new JTextArea(4, 25);
        champDescription.setLineWrap(true);

        JPanel formulaire = new JPanel(new BorderLayout(5, 5));
        JPanel ligneTitre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ligneTitre.add(new JLabel("Titre :"));
        ligneTitre.add(champTitre);
        formulaire.add(ligneTitre, BorderLayout.NORTH);
        formulaire.add(new JLabel("Description :"), BorderLayout.CENTER);
        formulaire.add(new JScrollPane(champDescription), BorderLayout.SOUTH);

        int resultat = JOptionPane.showConfirmDialog(this, formulaire, "Nouveau questionnaire",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resultat != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Questionnaire q = controleur.creerQuestionnaire(champTitre.getText(),
                    champDescription.getText(), getEnqueteurConnecte());
            fenetre.actualiser();
            selectionner(q);
            fenetre.afficherMessage("Questionnaire créé.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            fenetre.afficherErreur(e.getMessage());
        }
    }

    private void ouvrirOuFermer(boolean ouvrir) {

        if (!verifierSelection()) {
            return;
        }

        try {
            if (ouvrir) {
                controleur.ouvrir(getQuestionnaireSelectionne(), getEnqueteurConnecte());
                fenetre.afficherMessage("Le questionnaire est ouvert aux réponses.");
            } else {
                controleur.fermer(getQuestionnaireSelectionne(), getEnqueteurConnecte());
                fenetre.afficherMessage("Le questionnaire est fermé aux réponses.");
            }
            fenetre.actualiser();
        } catch (IllegalArgumentException | IllegalStateException e) {
            fenetre.afficherErreur(e.getMessage());
        }
    }

    private void ajouterSection() {

        if (!verifierSelection()) {
            return;
        }

        Questionnaire q = getQuestionnaireSelectionne();
        ElementQuestionnaire element = getElementSelectionne();

        // Rien ou le questionnaire sélectionné : section de premier niveau
        SectionComposite parent = null;
        if (element instanceof SectionComposite && element != q) {
            parent = (SectionComposite) element;
        } else if (element instanceof Question) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez une section (pour une sous-section) ou le titre du questionnaire.");
            return;
        }

        JTextField champTitre = new JTextField(25);
        JTextField champDescription = new JTextField(25);
        JPanel formulaire = new JPanel(new GridLayout(0, 1, 5, 5));
        formulaire.add(new JLabel(parent == null ? "Titre de la section :" : "Titre de la sous-section :"));
        formulaire.add(champTitre);
        formulaire.add(new JLabel("Description (facultative) :"));
        formulaire.add(champDescription);

        int resultat = JOptionPane.showConfirmDialog(this, formulaire, "Nouvelle section",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resultat != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            controleur.ajouterSection(q, parent, champTitre.getText(),
                    champDescription.getText(), getEnqueteurConnecte());
            fenetre.actualiser();
            fenetre.afficherMessage("Section ajoutée.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            fenetre.afficherErreur(e.getMessage());
        }
    }

    private void ajouterQuestion() {

        if (!verifierSelection()) {
            return;
        }

        Questionnaire q = getQuestionnaireSelectionne();
        ElementQuestionnaire element = getElementSelectionne();

        if (!(element instanceof SectionComposite) || element == q) {
            JOptionPane.showMessageDialog(this, "Sélectionnez la section qui contiendra la question.");
            return;
        }

        TypeQuestion[] types = TypeQuestion.values();
        JComboBox<String> choixType = new JComboBox<>();
        choixType.addItem("Choix unique");
        choixType.addItem("Choix multiple");
        choixType.addItem("Question ouverte");

        JTextField champIntitule = new JTextField(25);
        JCheckBox caseObligatoire = new JCheckBox("Réponse obligatoire");
        JTextArea champPropositions = new JTextArea(5, 25);

        JPanel formulaire = new JPanel(new GridLayout(0, 1, 5, 5));
        formulaire.add(new JLabel("Type de question :"));
        formulaire.add(choixType);
        formulaire.add(new JLabel("Intitulé :"));
        formulaire.add(champIntitule);
        formulaire.add(caseObligatoire);
        formulaire.add(new JLabel("Propositions (une par ligne, sauf question ouverte) :"));

        JPanel conteneur = new JPanel(new BorderLayout(5, 5));
        conteneur.add(formulaire, BorderLayout.NORTH);
        conteneur.add(new JScrollPane(champPropositions), BorderLayout.CENTER);

        int resultat = JOptionPane.showConfirmDialog(this, conteneur, "Nouvelle question",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resultat != JOptionPane.OK_OPTION) {
            return;
        }

        List<String> propositions = new ArrayList<>();
        for (String ligne : champPropositions.getText().split("\n")) {
            propositions.add(ligne);
        }

        try {
            controleur.ajouterQuestion(q, (SectionComposite) element,
                    types[choixType.getSelectedIndex()], champIntitule.getText(),
                    caseObligatoire.isSelected(), propositions, getEnqueteurConnecte());
            fenetre.actualiser();
            fenetre.afficherMessage("Question ajoutée.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            fenetre.afficherErreur(e.getMessage());
        }
    }

    private void deplacer(int decalage) {

        if (!verifierSelection()) {
            return;
        }

        ElementQuestionnaire element = getElementSelectionne();
        if (element == null || element == getQuestionnaireSelectionne()) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une section ou une question.");
            return;
        }

        try {
            controleur.deplacer(getQuestionnaireSelectionne(), element, decalage,
                    getEnqueteurConnecte());
            fenetre.actualiser();
            fenetre.afficherMessage("Ordre d'affichage modifié.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            fenetre.afficherErreur(e.getMessage());
        }
    }

    private void supprimer() {

        if (!verifierSelection()) {
            return;
        }

        ElementQuestionnaire element = getElementSelectionne();
        if (element == null || element == getQuestionnaireSelectionne()) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une section ou une question.");
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(this,
                "Supprimer \"" + element.getTitre() + "\" et tout son contenu ?",
                "Suppression", JOptionPane.YES_NO_OPTION);

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            controleur.supprimer(getQuestionnaireSelectionne(), element, getEnqueteurConnecte());
            fenetre.actualiser();
            fenetre.afficherMessage("Élément supprimé.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            fenetre.afficherErreur(e.getMessage());
        }
    }

    /**
     * Contenu d'un nœud de l'arbre : l'élément représenté
     * (null pour les propositions) et son libellé.
     */
    private static class Noeud {
        private final ElementQuestionnaire element;
        private final String libelle;

        Noeud(ElementQuestionnaire element, String libelle) {
            this.element = element;
            this.libelle = libelle;
        }

        @Override
        public String toString() {
            return libelle;
        }
    }
}
