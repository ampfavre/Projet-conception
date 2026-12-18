package fr.ut2j.questionnaire.modele;

import java.util.*;

public class QuestionChoixMultiple extends Question {
    private final List<String> propositions;

    public QuestionChoixMultiple(String id, String intitule, int ordre, boolean obligatoire,
                                 List<String> propositions) {
        super(id, intitule, ordre, obligatoire);
        this.propositions = nettoyerPropositions(propositions);
    }

    public List<String> getPropositions() {
        return Collections.unmodifiableList(propositions);
    }

    @Override
    protected String verifierContenu(Reponse reponse) {
        // Toutes les combinaisons de propositions sont acceptées
        return verifierSelections(reponse, propositions);
    }
}
