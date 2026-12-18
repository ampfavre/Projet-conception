package fr.ut2j.questionnaire.modele;

import java.util.*;

public abstract class ElementQuestionnaire {
    private final String id;
    private String titre;
    private int ordre;

    protected ElementQuestionnaire(String id, String titre, int ordre) {
        this.id = Objects.requireNonNull(id);
        this.titre = Objects.requireNonNull(titre);
        this.ordre = ordre;
    }

    public String getId() { return id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public int getOrdre() { return ordre; }
    public void setOrdre(int ordre) { this.ordre = ordre; }

    public abstract List<String> valider(Map<String, Reponse> reponses);
    public abstract void collecterQuestions(List<Question> out);
}