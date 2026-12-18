package fr.ut2j.questionnaire.modele;

public class QuestionOuverte extends Question {

    public QuestionOuverte(String id, String intitule, int ordre, boolean obligatoire) {
        super(id, intitule, ordre, obligatoire);
    }

    @Override
    protected String verifierContenu(Reponse reponse) {
        if (!reponse.getSelections().isEmpty()) {
            return "La question \"" + getTitre() + "\" attend une réponse sous forme de texte.";
        }
        return null;
    }
}
