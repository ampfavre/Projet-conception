import java.util.*;

import fr.ut2j.questionnaire.controleur.QuestionnaireControleur;
import fr.ut2j.questionnaire.modele.*;
import fr.ut2j.questionnaire.stats.RapportResultats;

/**
 * Jeu de tests du modèle, du contrôleur et des statistiques.
 * Chaque vérification affiche OK ou ECHEC, puis un bilan.
 */
public class TestsQuestionnaire {

    private static int reussis = 0;
    private static int echoues = 0;

    // Données recréées avant chaque test
    private static QuestionnaireControleur c;
    private static final String DUPONT = "Dupont";
    private static final String MARTIN = "Martin";
    private static Questionnaire q;
    private static SectionComposite s1;
    private static SectionComposite s2;
    private static SectionComposite s3;
    private static Question unique;
    private static Question multiple;
    private static Question ouverte;

    public static void main(String[] args) {

        testCreation();
        testComposite();
        testOrdreAffichage();
        testSuppression();
        testSeulAuteurModifie();
        testQuestionsInvalides();
        testOuvertureFermeture();
        testValidationDesReponses();
        testSoumissionValide();
        testSoumissionInvalideNonEnregistree();
        testSoumissionQuestionnaireFerme();
        testStructureFigeeApresReponses();
        testRapport();

        System.out.println();
        System.out.println("Bilan : " + reussis + " test(s) réussi(s), " + echoues + " échec(s).");
    }

    // ---------- Outils ----------

    private static void verifier(boolean condition, String nom) {
        if (condition) {
            reussis++;
            System.out.println("OK     " + nom);
        } else {
            echoues++;
            System.out.println("ECHEC  " + nom);
        }
    }

    private static void verifierRefus(Runnable action, String nom) {
        try {
            action.run();
            verifier(false, nom);
        } catch (IllegalArgumentException | IllegalStateException e) {
            verifier(true, nom + " (" + e.getMessage() + ")");
        }
    }

    /**
     * S1 : question à choix unique obligatoire, sous-section S2 avec une
     * question à choix multiple facultative ; S3 : question ouverte obligatoire.
     */
    private static void preparer() {
        c = new QuestionnaireControleur();
        q = c.creerQuestionnaire("Test", "Questionnaire de test", DUPONT);
        s1 = c.ajouterSection(q, null, "S1", "", DUPONT);
        unique = c.ajouterQuestion(q, s1, TypeQuestion.CHOIX_UNIQUE, "Unique", true,
                Arrays.asList("A", "B", "C"), DUPONT);
        s2 = c.ajouterSection(q, s1, "S2", "", DUPONT);
        multiple = c.ajouterQuestion(q, s2, TypeQuestion.CHOIX_MULTIPLE, "Multiple", false,
                Arrays.asList("X", "Y", "Z"), DUPONT);
        s3 = c.ajouterSection(q, null, "S3", "", DUPONT);
        ouverte = c.ajouterQuestion(q, s3, TypeQuestion.OUVERTE, "Ouverte", true, null, DUPONT);
    }

    private static Reponse choix(Question question, String... selections) {
        return new Reponse(question.getId(), Arrays.asList(selections), null);
    }

    private static Reponse texte(Question question, String texte) {
        return new Reponse(question.getId(), null, texte);
    }

    private static Map<String, Reponse> reponsesCompletes() {
        Map<String, Reponse> r = new HashMap<>();
        r.put(unique.getId(), choix(unique, "B"));
        r.put(multiple.getId(), choix(multiple, "X", "Z"));
        r.put(ouverte.getId(), texte(ouverte, "Très bien"));
        return r;
    }

    private static List<Question> questions(SectionComposite section) {
        List<Question> liste = new ArrayList<>();
        section.collecterQuestions(liste);
        return liste;
    }

    // ---------- Tests ----------

    private static void testCreation() {
        preparer();
        verifier(!q.estOuvert(), "nouveau questionnaire fermé aux réponses");
        verifier(q.getAuteur().equals(DUPONT), "auteur enregistré");
        verifier(c.getEtat(q).equals("EN CONSTRUCTION"), "état affiché : EN CONSTRUCTION");
        verifierRefus(() -> c.creerQuestionnaire("  ", "x", DUPONT), "titre vide refusé");
        verifier(c.getQuestionnaires().size() == 1, "questionnaire conservé dans le dépôt");
    }

    private static void testComposite() {
        preparer();
        verifier(questions(q).size() == 3, "3 questions collectées dans l'arborescence");
        verifier(questions(s1).size() == 2, "S1 collecte aussi la question de sa sous-section");
        verifier(questions(q).get(0) == unique && questions(q).get(2) == ouverte,
                "questions collectées dans l'ordre d'affichage");
        verifier(q.getEnfants().size() == 2, "2 sections de premier niveau");
        verifier(q.valider(new HashMap<>()).size() == 2,
                "validation récursive : les 2 questions obligatoires sont signalées");
    }

    private static void testOrdreAffichage() {
        preparer();
        // Dans S1 : [Unique, S2] -> on descend Unique
        c.deplacer(q, unique, 1, DUPONT);
        verifier(s1.getEnfants().get(1) == unique, "question descendue d'un rang");
        c.deplacer(q, s1, 1, DUPONT);
        verifier(q.getEnfants().get(1) == s1, "section de premier niveau déplacée");
        verifierRefus(() -> c.deplacer(q, unique, 1, DUPONT), "déplacement au-delà de la fin refusé");
        verifierRefus(() -> c.deplacer(q, s3, -1, DUPONT), "déplacement avant le début refusé");
    }

    private static void testSuppression() {
        preparer();
        c.supprimer(q, s2, DUPONT);
        verifier(questions(q).size() == 2, "supprimer une sous-section supprime son contenu");
        verifierRefus(() -> c.supprimer(q, s2, DUPONT), "élément déjà supprimé refusé");
    }

    private static void testSeulAuteurModifie() {
        preparer();
        verifierRefus(() -> c.ajouterSection(q, null, "Autre", "", MARTIN),
                "un autre enquêteur ne peut pas ajouter de section");
        verifierRefus(() -> c.ouvrir(q, MARTIN), "un autre enquêteur ne peut pas ouvrir");
        verifier(q.getEnfants().size() == 2, "structure inchangée après les refus");
    }

    private static void testQuestionsInvalides() {
        preparer();
        verifierRefus(() -> c.ajouterQuestion(q, s1, TypeQuestion.CHOIX_UNIQUE, "Q", true,
                Arrays.asList("Seule"), DUPONT), "question à choix avec une proposition refusée");
        verifierRefus(() -> c.ajouterQuestion(q, s1, TypeQuestion.OUVERTE, "", true, null, DUPONT),
                "intitulé vide refusé");
        verifierRefus(() -> c.ajouterQuestion(q, null, TypeQuestion.OUVERTE, "Q", true, null, DUPONT),
                "question hors section refusée");

        Questionnaire autre = c.creerQuestionnaire("Autre", "", DUPONT);
        verifierRefus(() -> c.ajouterQuestion(autre, s1, TypeQuestion.OUVERTE, "Q", false, null, DUPONT),
                "section d'un autre questionnaire refusée");
    }

    private static void testOuvertureFermeture() {
        preparer();
        Questionnaire vide = c.creerQuestionnaire("Vide", "", DUPONT);
        verifierRefus(() -> c.ouvrir(vide, DUPONT), "ouverture sans question refusée");
        verifierRefus(() -> c.fermer(q, DUPONT), "fermeture d'un questionnaire non ouvert refusée");

        c.ouvrir(q, DUPONT);
        verifier(q.estOuvert() && c.getEtat(q).equals("OUVERT"), "questionnaire ouvert");
        verifier(c.getQuestionnairesOuverts().contains(q), "visible dans les questionnaires ouverts");
        verifierRefus(() -> c.ajouterSection(q, null, "Tard", "", DUPONT),
                "modification d'un questionnaire ouvert refusée");

        c.fermer(q, DUPONT);
        verifier(!q.estOuvert(), "questionnaire fermé");
    }

    private static void testValidationDesReponses() {
        preparer();
        Map<String, Reponse> r = new HashMap<>();

        r.put(unique.getId(), choix(unique, "A"));
        verifier(unique.valider(r).isEmpty(), "choix unique : un choix accepté");
        r.put(unique.getId(), choix(unique, "A", "B"));
        verifier(!unique.valider(r).isEmpty(), "choix unique : deux choix refusés");
        r.put(unique.getId(), choix(unique, "D"));
        verifier(!unique.valider(r).isEmpty(), "proposition inexistante refusée");
        r.put(unique.getId(), texte(unique, "A"));
        verifier(!unique.valider(r).isEmpty(), "texte donné à une question à choix refusé");

        r.put(multiple.getId(), choix(multiple, "X", "Y", "Z"));
        verifier(multiple.valider(r).isEmpty(), "choix multiple : plusieurs choix acceptés");
        r.remove(multiple.getId());
        verifier(multiple.valider(r).isEmpty(), "question facultative sans réponse acceptée");

        r.put(ouverte.getId(), texte(ouverte, "   "));
        verifier(!ouverte.valider(r).isEmpty(), "texte vide sur question obligatoire refusé");
        r.put(ouverte.getId(), choix(ouverte, "X"));
        verifier(!ouverte.valider(r).isEmpty(), "choix donné à une question ouverte refusé");

        verifier(choix(unique, "A", "A").getSelections().size() == 1,
                "doublons supprimés dans une réponse");
    }

    private static void testSoumissionValide() {
        preparer();
        c.ouvrir(q, DUPONT);
        Map<String, Reponse> r = reponsesCompletes();
        r.remove(multiple.getId());
        verifier(c.soumettreQuestionnaire(q, r).isEmpty(), "soumission valide sans erreur");
        verifier(c.nombreReponses(q) == 1, "soumission enregistrée dans le dépôt");
    }

    private static void testSoumissionInvalideNonEnregistree() {
        preparer();
        c.ouvrir(q, DUPONT);
        Map<String, Reponse> r = reponsesCompletes();
        r.remove(unique.getId());
        r.remove(ouverte.getId());
        List<String> erreurs = c.soumettreQuestionnaire(q, r);
        verifier(erreurs.size() == 2, "les deux questions obligatoires manquantes sont signalées");
        verifier(c.nombreReponses(q) == 0, "soumission refusée non enregistrée");
    }

    private static void testSoumissionQuestionnaireFerme() {
        preparer();
        verifier(!c.soumettreQuestionnaire(q, reponsesCompletes()).isEmpty(),
                "réponse à un questionnaire jamais ouvert refusée");
        c.ouvrir(q, DUPONT);
        c.fermer(q, DUPONT);
        verifier(!c.soumettreQuestionnaire(q, reponsesCompletes()).isEmpty(),
                "réponse à un questionnaire fermé refusée");

        c.ouvrir(q, DUPONT);
        Soumission autre = new Soumission("AUTRE", reponsesCompletes());
        verifier(!c.soumettre(q, autre).isEmpty(), "soumission d'un autre questionnaire refusée");
    }

    private static void testStructureFigeeApresReponses() {
        preparer();
        c.ouvrir(q, DUPONT);
        c.soumettreQuestionnaire(q, reponsesCompletes());
        c.fermer(q, DUPONT);
        verifier(c.getEtat(q).equals("FERMÉ"), "état affiché : FERMÉ après réponses");
        verifierRefus(() -> c.ajouterSection(q, null, "Nouvelle", "", DUPONT),
                "structure figée après réception de réponses");
    }

    private static void testRapport() {
        preparer();
        c.ouvrir(q, DUPONT);
        c.soumettreQuestionnaire(q, reponsesCompletes()); // B ; X, Z ; "Très bien"

        Map<String, Reponse> r2 = new HashMap<>();
        r2.put(unique.getId(), choix(unique, "B"));
        r2.put(multiple.getId(), choix(multiple, "X"));
        r2.put(ouverte.getId(), texte(ouverte, "Moyen"));
        c.soumettreQuestionnaire(q, r2);

        Map<String, Reponse> r3 = new HashMap<>();
        r3.put(unique.getId(), choix(unique, "A"));
        r3.put(ouverte.getId(), texte(ouverte, "Bof"));
        c.soumettreQuestionnaire(q, r3);

        RapportResultats rapport = c.genererRapport(q);
        Map<String, Integer> comptesUnique = rapport.comptesParProposition.get(unique.getId());
        Map<String, Integer> comptesMultiple = rapport.comptesParProposition.get(multiple.getId());

        verifier(rapport.nombreReponses == 3, "3 réponses reçues");
        verifier(comptesUnique.get("A") == 1 && comptesUnique.get("B") == 2 && comptesUnique.get("C") == 0,
                "sélections choix unique : A=1, B=2, C=0");
        verifier(comptesMultiple.get("X") == 2 && comptesMultiple.get("Y") == 0 && comptesMultiple.get("Z") == 1,
                "sélections choix multiple : X=2, Y=0, Z=1");
        verifier(rapport.reponsesOuvertes.get(ouverte.getId())
                        .equals(Arrays.asList("Très bien", "Moyen", "Bof")),
                "réponses textuelles dans l'ordre de réception");
    }
}
