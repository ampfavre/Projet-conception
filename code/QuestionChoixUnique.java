package fr.ut2j.questionnaire.modele;

import java.util.*;

public class QuestionChoixUnique extends Question {
    private final List<String> propositions;

    public QuestionChoixUnique(String id, String intitule, int ordre, boolean obligatoire,
                               List<String> propositions) {
        super(id, intitule, ordre, obligatoire);
        this.propositions = nettoyerPropositions(propositions);
    }

    public List<String> getPropositions() {
        return Collections.unmodifiableList(propositions);
    }

    @Override
    protected String verifierContenu(Reponse reponse) {
        String erreur = verifierSelections(reponse, propositions);
        if (erreur == null && reponse.getSelections().size() > 1) {
            erreur = "Une seule réponse est possible pour la question \"" + getTitre() + "\".";
        }
        return erreur;
    }
}
