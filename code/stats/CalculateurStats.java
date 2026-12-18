package fr.ut2j.questionnaire.stats;

import java.util.*;

import fr.ut2j.questionnaire.modele.*;

/**
 * Calcule les résultats d'un questionnaire à partir de ses soumissions.
 */
public class CalculateurStats {

    public RapportResultats calculer(Questionnaire q, List<Soumission> soumissions) {
        RapportResultats rapport = new RapportResultats();
        rapport.nombreReponses = soumissions.size();

        // Parcours du Composite pour obtenir les questions dans l'ordre
        List<Question> questions = new ArrayList<>();
        q.collecterQuestions(questions);

        for (Question question : questions) {
            if (question instanceof QuestionOuverte) {
                rapport.reponsesOuvertes.put(question.getId(),
                        textesRecus(question, soumissions));
            } else {
                rapport.comptesParProposition.put(question.getId(),
                        compterSelections(question, propositions(question), soumissions));
            }
        }
        return rapport;
    }

    private List<String> propositions(Question question) {
        if (question instanceof QuestionChoixUnique) {
            return ((QuestionChoixUnique) question).getPropositions();
        }
        return ((QuestionChoixMultiple) question).getPropositions();
    }

    private Map<String, Integer> compterSelections(Question question, List<String> propositions,
                                                   List<Soumission> soumissions) {
        Map<String, Integer> comptes = new LinkedHashMap<>();
        for (String p : propositions) {
            comptes.put(p, 0);
        }
        for (Soumission s : soumissions) {
            Reponse r = s.getReponses().get(question.getId());
            if (r != null) {
                for (String choix : r.getSelections()) {
                    if (comptes.containsKey(choix)) {
                        comptes.put(choix, comptes.get(choix) + 1);
                    }
                }
            }
        }
        return comptes;
    }

    private List<String> textesRecus(Question question, List<Soumission> soumissions) {
        List<String> textes = new ArrayList<>();
        for (Soumission s : soumissions) {
            Reponse r = s.getReponses().get(question.getId());
            if (r != null && !r.getTexteLibre().isEmpty()) {
                textes.add(r.getTexteLibre());
            }
        }
        return textes;
    }
}
