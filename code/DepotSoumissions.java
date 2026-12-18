package fr.ut2j.questionnaire.modele;

import java.util.*;

/**
 * Conserve les soumissions validées, rangées par questionnaire
 * (participant DepotSoumissions du diagramme de séquence).
 */
public class DepotSoumissions {
    private final Map<String, List<Soumission>> soumissions = new HashMap<>();

    public void enregistrer(Soumission soumission) {
        String id = soumission.getQuestionnaireId();
        if (!soumissions.containsKey(id)) {
            soumissions.put(id, new ArrayList<>());
        }
        soumissions.get(id).add(soumission);
    }

    public List<Soumission> getSoumissions(String questionnaireId) {
        List<Soumission> liste = soumissions.get(questionnaireId);
        return liste == null ? new ArrayList<>() : new ArrayList<>(liste);
    }

    public int nombreSoumissions(String questionnaireId) {
        return getSoumissions(questionnaireId).size();
    }
}
