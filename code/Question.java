package fr.ut2j.questionnaire.modele;

import java.util.*;

/**
 * Feuille du Composite. Le titre hérité de ElementQuestionnaire
 * sert d'intitulé de la question.
 */
public abstract class Question extends ElementQuestionnaire {
    private final boolean obligatoire;

    protected Question(String id, String intitule, int ordre, boolean obligatoire) {
        super(id, intitule, ordre);
        this.obligatoire = obligatoire;
    }

    public boolean isObligatoire() { return obligatoire; }

    /**
     * Vérifie la réponse donnée à cette question (recherchée par son id).
     * Le caractère obligatoire est traité ici, le reste par chaque sous-classe.
     */
    @Override
    public List<String> valider(Map<String, Reponse> reponses) {
        List<String> erreurs = new ArrayList<>();
        Reponse reponse = reponses.get(getId());

        if (reponse == null || reponse.estVide()) {
            if (obligatoire) {
                erreurs.add("La question \"" + getTitre() + "\" est obligatoire.");
            }
            return erreurs;
        }

        String erreur = verifierContenu(reponse);
        if (erreur != null) {
            erreurs.add(erreur);
        }
        return erreurs;
    }

    @Override
    public void collecterQuestions(List<Question> out) {
        out.add(this);
    }

    /** Renvoie null si la réponse (non vide) convient, sinon le message d'erreur. */
    protected abstract String verifierContenu(Reponse reponse);

    /** Contrôle commun aux deux questions à propositions. */
    protected String verifierSelections(Reponse reponse, List<String> propositions) {
        if (!reponse.getTexteLibre().isEmpty()) {
            return "La question \"" + getTitre() + "\" attend un choix parmi les propositions.";
        }
        for (String s : reponse.getSelections()) {
            if (!propositions.contains(s)) {
                return "Proposition inexistante pour la question \"" + getTitre() + "\".";
            }
        }
        return null;
    }

    /** Copie des propositions sans les lignes vides ; il en faut au moins deux. */
    protected static List<String> nettoyerPropositions(List<String> propositions) {
        List<String> resultat = new ArrayList<>();
        if (propositions != null) {
            for (String p : propositions) {
                if (p != null && !p.trim().isEmpty() && !resultat.contains(p.trim())) {
                    resultat.add(p.trim());
                }
            }
        }
        if (resultat.size() < 2) {
            throw new IllegalArgumentException(
                    "Une question à choix doit avoir au moins deux propositions différentes.");
        }
        return resultat;
    }
}
