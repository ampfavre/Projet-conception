package fr.ut2j.questionnaire.modele;

import java.util.*;

/**
 * Réponse à une question : les propositions sélectionnées
 * (questions à choix) ou un texte libre (question ouverte).
 */
public class Reponse {
    private final String questionId;
    private final List<String> selections;
    private final String texteLibre;

    public Reponse(String questionId, List<String> selections, String texteLibre) {
        this.questionId = Objects.requireNonNull(questionId);
        this.selections = new ArrayList<>();
        if (selections != null) {
            for (String s : selections) {
                if (s != null && !this.selections.contains(s)) {
                    this.selections.add(s);
                }
            }
        }
        this.texteLibre = texteLibre == null ? "" : texteLibre.trim();
    }

    public String getQuestionId() { return questionId; }

    public List<String> getSelections() {
        return Collections.unmodifiableList(selections);
    }

    public String getTexteLibre() { return texteLibre; }

    public boolean estVide() {
        return selections.isEmpty() && texteLibre.isEmpty();
    }
}
