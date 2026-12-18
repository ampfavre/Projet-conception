package fr.ut2j.questionnaire.controleur;

import java.util.*;

import fr.ut2j.questionnaire.modele.*;
import fr.ut2j.questionnaire.stats.CalculateurStats;
import fr.ut2j.questionnaire.stats.RapportResultats;

/**
 * Contrôleur : reçoit les demandes de la vue, vérifie les règles
 * de gestion et agit sur le modèle. La vue utilise les valeurs
 * renvoyées (questionnaire créé, liste d'erreurs, rapport).
 * Une règle non respectée lève IllegalArgumentException ou IllegalStateException.
 */
public class QuestionnaireControleur {
    private final DepotQuestionnaires questionnaires;
    private final DepotSoumissions depot;
    private final CalculateurStats calculateur;
    private int compteurId = 1;

    public QuestionnaireControleur(DepotQuestionnaires questionnaires, DepotSoumissions depot,
                                   CalculateurStats calculateur) {
        this.questionnaires = questionnaires;
        this.depot = depot;
        this.calculateur = calculateur;
    }

    public QuestionnaireControleur() {
        this(new DepotQuestionnaires(), new DepotSoumissions(), new CalculateurStats());
    }

    // ---------- Consultation ----------

    public List<Questionnaire> getQuestionnaires() {
        return questionnaires.getQuestionnaires();
    }

    public List<Questionnaire> getQuestionnairesOuverts() {
        return questionnaires.getQuestionnairesOuverts();
    }

    public int nombreReponses(Questionnaire q) {
        return depot.nombreSoumissions(q.getId());
    }

    /**
     * État affiché : EN CONSTRUCTION (fermé, aucune réponse),
     * OUVERT, ou FERMÉ (fermé après avoir reçu des réponses).
     */
    public String getEtat(Questionnaire q) {
        if (q.estOuvert()) {
            return "OUVERT";
        }
        return nombreReponses(q) > 0 ? "FERMÉ" : "EN CONSTRUCTION";
    }

    // ---------- Conception (enquêteur) ----------

    public Questionnaire creerQuestionnaire(String titre, String description, String auteur) {
        verifierTexte(titre, "Un questionnaire doit avoir un titre.");
        verifierTexte(auteur, "L'auteur du questionnaire est inconnu.");

        Questionnaire q = new Questionnaire(nouvelId("QR"), titre.trim(),
                description == null ? "" : description.trim(), auteur.trim());
        questionnaires.ajouter(q);
        return q;
    }

    /** Ajoute une section ; si parent vaut null, elle est au premier niveau. */
    public SectionComposite ajouterSection(Questionnaire q, SectionComposite parent, String titre,
                                           String description, String auteur) {
        verifierModifiable(q, auteur);
        verifierTexte(titre, "Une section doit avoir un titre.");

        SectionComposite cible = parent == null ? q : parent;
        verifierAppartenance(q, cible);

        SectionComposite section = new SectionComposite(nouvelId("S"), titre.trim(),
                description == null ? "" : description.trim(), prochainOrdre(cible));
        cible.ajouter(section);
        return section;
    }

    /** Une question est toujours rangée dans une section. */
    public Question ajouterQuestion(Questionnaire q, SectionComposite parent, TypeQuestion type,
                                    String intitule, boolean obligatoire,
                                    List<String> propositions, String auteur) {
        verifierModifiable(q, auteur);
        verifierTexte(intitule, "Une question doit avoir un intitulé.");

        if (parent == null || parent == q) {
            throw new IllegalArgumentException("Choisissez la section qui contiendra la question.");
        }
        verifierAppartenance(q, parent);

        Question question = creerQuestion(type, intitule.trim(), prochainOrdre(parent),
                obligatoire, propositions);
        parent.ajouter(question);
        return question;
    }

    private Question creerQuestion(TypeQuestion type, String intitule, int ordre,
                                   boolean obligatoire, List<String> propositions) {
        if (type == null) {
            throw new IllegalArgumentException("Type de question manquant.");
        }
        String id = nouvelId("Q");
        switch (type) {
            case CHOIX_UNIQUE:
                return new QuestionChoixUnique(id, intitule, ordre, obligatoire, propositions);
            case CHOIX_MULTIPLE:
                return new QuestionChoixMultiple(id, intitule, ordre, obligatoire, propositions);
            default:
                return new QuestionOuverte(id, intitule, ordre, obligatoire);
        }
    }

    /**
     * Change l'ordre d'affichage (-1 : monter, +1 : descendre) en échangeant
     * l'ordre de l'élément avec celui de son voisin, puis en retriant la section.
     */
    public void deplacer(Questionnaire q, ElementQuestionnaire element, int decalage, String auteur) {
        verifierModifiable(q, auteur);
        SectionComposite parent = trouverParentObligatoire(q, element);

        List<ElementQuestionnaire> enfants = parent.getEnfants();
        int position = enfants.indexOf(element);
        int voisin = position + decalage;

        if (voisin < 0 || voisin >= enfants.size()) {
            throw new IllegalStateException("Impossible de déplacer l'élément plus loin.");
        }

        // On renumérote d'abord pour avoir des ordres distincts (0, 1, 2...)
        for (int i = 0; i < enfants.size(); i++) {
            enfants.get(i).setOrdre(i);
        }
        element.setOrdre(voisin);
        enfants.get(voisin).setOrdre(position);
        parent.trierParOrdre();
    }

    public void supprimer(Questionnaire q, ElementQuestionnaire element, String auteur) {
        verifierModifiable(q, auteur);
        trouverParentObligatoire(q, element).retirer(element);
    }

    public void ouvrir(Questionnaire q, String auteur) {
        verifierAuteur(q, auteur);
        if (q.estOuvert()) {
            throw new IllegalStateException("Le questionnaire est déjà ouvert.");
        }
        List<Question> questions = new ArrayList<>();
        q.collecterQuestions(questions);
        if (questions.isEmpty()) {
            throw new IllegalStateException("Impossible d'ouvrir un questionnaire sans question.");
        }
        q.setOuvert(true);
    }

    public void fermer(Questionnaire q, String auteur) {
        verifierAuteur(q, auteur);
        if (!q.estOuvert()) {
            throw new IllegalStateException("Le questionnaire n'est pas ouvert.");
        }
        q.setOuvert(false);
    }

    // ---------- Réponses (participant) ----------

    /** Opération appelée par la vue dans le diagramme de séquence. */
    public List<String> soumettreQuestionnaire(Questionnaire q, Map<String, Reponse> reponses) {
        return soumettre(q, new Soumission(q.getId(), reponses));
    }

    /**
     * Valide la soumission grâce au Composite et l'enregistre si elle est correcte.
     * Renvoie la liste des erreurs (vide si la soumission est enregistrée).
     */
    public List<String> soumettre(Questionnaire q, Soumission s) {
        List<String> erreurs = new ArrayList<>();

        if (!q.estOuvert()) {
            erreurs.add("Ce questionnaire n'est pas ouvert aux réponses.");
            return erreurs;
        }
        if (!q.getId().equals(s.getQuestionnaireId())) {
            erreurs.add("Ces réponses ne correspondent pas à ce questionnaire.");
            return erreurs;
        }

        erreurs.addAll(q.valider(s.getReponses()));
        if (erreurs.isEmpty()) {
            depot.enregistrer(s);
        }
        return erreurs;
    }

    // ---------- Résultats ----------

    public RapportResultats genererRapport(Questionnaire q) {
        return calculateur.calculer(q, depot.getSoumissions(q.getId()));
    }

    // ---------- Outils ----------

    private String nouvelId(String prefixe) {
        return prefixe + (compteurId++);
    }

    private void verifierTexte(String texte, String message) {
        if (texte == null || texte.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    private void verifierAuteur(Questionnaire q, String auteur) {
        if (!q.getAuteur().equals(auteur)) {
            throw new IllegalStateException("Seul l'auteur du questionnaire peut le modifier.");
        }
    }

    /**
     * Seul l'auteur modifie la structure, et seulement tant que le questionnaire
     * n'est pas ouvert et n'a reçu aucune réponse.
     */
    private void verifierModifiable(Questionnaire q, String auteur) {
        verifierAuteur(q, auteur);
        if (q.estOuvert()) {
            throw new IllegalStateException("Un questionnaire ouvert ne peut pas être modifié.");
        }
        if (nombreReponses(q) > 0) {
            throw new IllegalStateException(
                    "Le questionnaire a déjà reçu des réponses : sa structure ne peut plus changer.");
        }
    }

    private void verifierAppartenance(Questionnaire q, ElementQuestionnaire element) {
        if (element != q && trouverParent(q, element) == null) {
            throw new IllegalArgumentException("Cet élément n'appartient pas au questionnaire.");
        }
    }

    private SectionComposite trouverParentObligatoire(Questionnaire q, ElementQuestionnaire element) {
        SectionComposite parent = trouverParent(q, element);
        if (parent == null) {
            throw new IllegalArgumentException("Cet élément n'appartient pas au questionnaire.");
        }
        return parent;
    }

    /** Recherche récursive de la section qui contient directement l'élément. */
    private SectionComposite trouverParent(SectionComposite section, ElementQuestionnaire element) {
        for (ElementQuestionnaire enfant : section.getEnfants()) {
            if (enfant == element) {
                return section;
            }
            if (enfant instanceof SectionComposite) {
                SectionComposite parent = trouverParent((SectionComposite) enfant, element);
                if (parent != null) {
                    return parent;
                }
            }
        }
        return null;
    }

    private int prochainOrdre(SectionComposite section) {
        List<ElementQuestionnaire> enfants = section.getEnfants();
        if (enfants.isEmpty()) {
            return 0;
        }
        return enfants.get(enfants.size() - 1).getOrdre() + 1;
    }
}
