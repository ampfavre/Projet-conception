# Projet-conception

Projet COO 2026, L3 MIASHS parcours informatique : application Java/Swing de questionnaires en ligne pour l'UT2J. Un enquêteur crée des questionnaires organisés en sections et sous-sections, un participant y répond, et les résultats peuvent être consultés. Le projet utilise les patrons MVC et Composite.

La démarche et tous les diagrammes sont présentés dans `RAPPORT.md`.

## Organisation des fichiers

```
code/                        paquetage fr.ut2j.questionnaire.modele (+ Main)
  ElementQuestionnaire.java  composant du Composite
  SectionComposite.java      composite (sections et sous-sections)
  Questionnaire.java         racine du Composite
  Question.java, QuestionChoixUnique.java, QuestionChoixMultiple.java, QuestionOuverte.java
  Reponse.java, Soumission.java, TypeQuestion.java
  DepotSoumissions.java, DepotQuestionnaires.java
  Main.java                  lancement et données d'exemple
  controleur/                QuestionnaireControleur
  stats/                     CalculateurStats, RapportResultats
  vue/                       FenetrePrincipale, PanneauConception, QuestionnaireVue, PanneauResultats
tests/                       TestsQuestionnaire.java et sortie obtenue
Diagramme/                   cas d'utilisation, classes, séquence de la soumission
diagrammes_complementaires/  paquetages, complément de classes, séquences, états, activités (PlantUML)
captures/                    captures d'écran de l'application
RAPPORT.md                   document de démarche
```

## Lancement

Il faut un JDK 11 ou plus récent. Depuis la racine du projet :

```
javac -encoding UTF-8 -d out $(find code -name "*.java")
java -cp out fr.ut2j.questionnaire.Main
```

Sous Windows, ou avec IntelliJ, il suffit de marquer `code` comme dossier source et de lancer `fr.ut2j.questionnaire.Main`.

Au démarrage, deux enquêteurs sont disponibles : Mme Dupont et M. Martin. Il existe aussi un questionnaire ouvert qui a déjà reçu deux réponses, et un questionnaire en construction.

## Tests

```
javac -encoding UTF-8 -d out $(find code tests -name "*.java")
java -cp out TestsQuestionnaire
```

Chaque vérification affiche OK ou ECHEC, puis un bilan (51 vérifications). Les tests manuels de l'interface sont décrits dans `RAPPORT.md`, partie 11.

## Diagrammes

Les fichiers `.puml` s'ouvrent avec PlantUML (plugin IntelliJ ou `java -jar plantuml.jar fichier.puml`). PlantUML peut aussi produire un PDF (`-tpdf`) ou un XMI (`-txmi`).

## Choix principaux

- **MVC.** La vue appelle le contrôleur et utilise ses valeurs de retour : questionnaire créé, liste d'erreurs ou rapport. Le contrôleur vérifie les règles de gestion et lève une exception quand une action est refusée.
- **Composite.** `SectionComposite` contient des `ElementQuestionnaire`, qui peuvent être des sections ou des questions. La validation des réponses et la collecte des questions sont récursives.
- **États.** Un questionnaire est en construction, ouvert ou fermé. Seul son auteur peut le modifier, et seulement tant qu'il n'est pas ouvert et n'a reçu aucune réponse.

## Limites connues

- Les données restent en mémoire et sont perdues à la fermeture de l'application.
- Il n'y a pas d'authentification, et un participant peut répondre plusieurs fois.
- Une question ne peut pas être modifiée après sa création, seulement supprimée puis recréée.
- On ne peut pas déplacer un élément d'une section à une autre.
