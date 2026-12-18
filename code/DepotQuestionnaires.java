package fr.ut2j.questionnaire.modele;

import java.util.*;

/**
 * Conserve les questionnaires créés, dans l'ordre de création.
 */
public class DepotQuestionnaires {
    private final Map<String, Questionnaire> questionnaires = new LinkedHashMap<>();

    public void ajouter(Questionnaire questionnaire) {
        questionnaires.put(questionnaire.getId(), questionnaire);
    }

    public Questionnaire rechercher(String id) {
        Questionnaire q = questionnaires.get(id);
        if (q == null) {
            throw new IllegalArgumentException("Questionnaire introuvable : " + id);
        }
        return q;
    }

    public List<Questionnaire> getQuestionnaires() {
        return new ArrayList<>(questionnaires.values());
    }

    public List<Questionnaire> getQuestionnairesOuverts() {
        List<Questionnaire> ouverts = new ArrayList<>();
        for (Questionnaire q : questionnaires.values()) {
            if (q.estOuvert()) {
                ouverts.add(q);
            }
        }
        return ouverts;
    }
}
