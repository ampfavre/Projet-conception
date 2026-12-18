package fr.ut2j.questionnaire.modele;

import java.util.*;

public class SectionComposite extends ElementQuestionnaire {
    private String description;
    private final List<ElementQuestionnaire> enfants = new ArrayList<>();

    public SectionComposite(String id, String titre, String description, int ordre) {
        super(id, titre, ordre);
        this.description = description;
    }

    public String getDescription() { return description; }

    public void ajouter(ElementQuestionnaire element) {
        enfants.add(element);
        trierParOrdre();
    }

    public void retirer(ElementQuestionnaire element) {
        enfants.remove(element);
    }

    public List<ElementQuestionnaire> getEnfants() {
        return Collections.unmodifiableList(enfants);
    }

    public void trierParOrdre() {
        enfants.sort(Comparator.comparingInt(ElementQuestionnaire::getOrdre));
    }

    @Override
    public List<String> valider(Map<String, Reponse> reponses) {
        List<String> erreurs = new ArrayList<>();
        for (ElementQuestionnaire enfant : enfants) {
            erreurs.addAll(enfant.valider(reponses));
        }
        return erreurs;
    }

    @Override
    public void collecterQuestions(List<Question> out) {
        for (ElementQuestionnaire enfant : enfants) {
            enfant.collecterQuestions(out);
        }
    }
}