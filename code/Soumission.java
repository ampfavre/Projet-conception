package fr.ut2j.questionnaire.modele;

import java.util.*;

/**
 * Ensemble des réponses d'un participant, indexées par id de question.
 */
public class Soumission {
    private final String questionnaireId;
    private final Map<String, Reponse> reponses;

    public Soumission(String questionnaireId, Map<String, Reponse> reponses) {
        this.questionnaireId = Objects.requireNonNull(questionnaireId);
        this.reponses = new HashMap<>(reponses);
    }

    public String getQuestionnaireId() { return questionnaireId; }

    public Map<String, Reponse> getReponses() {
        return Collections.unmodifiableMap(reponses);
    }
}
