# Projet COO 2026 : questionnaires en ligne de l'UT2J

L3 MIASHS parcours informatique. Trinôme : NOM Prénom, NOM Prénom, NOM Prénom.

Ce document présente notre démarche, les diagrammes UML dans l'ordre de réalisation, le passage au code Java et les tests.

## 1. Point de départ et répartition

Une première partie du travail avait déjà été faite :

- **Diagrammes** (dossier `Diagramme/`) : cas d'utilisation, classes, séquence de la soumission d'un questionnaire.
- **Code** (dossier `code/`) : les classes `ElementQuestionnaire`, `SectionComposite` et `Questionnaire`, qui forment le cœur du patron Composite.

Le reste du projet a été construit à partir de ces choix, sans les remettre en cause :

- les autres classes du modèle, le contrôleur, la vue Swing et le paquetage `stats` du diagramme de classes ;
- les diagrammes manquants (paquetages, séquences, états-transitions, activités), dans `diagrammes_complementaires/` ;
- le jeu de tests et ce document.

Les noms de classes, d'attributs et de méthodes sont ceux du diagramme de classes existant.

Pour que le code existant compile, trois corrections techniques ont été nécessaires. Le contenu des classes n'a pas changé :

- `Composite.java` renommé en `SectionComposite.java` : en Java, une classe publique doit être dans un fichier du même nom ;
- `questionnaire.java` renommé en `Questionnaire.java`, pour la même raison (la casse compte) ;
- ajout de la ligne `package fr.ut2j.questionnaire.modele;` en tête de `ElementQuestionnaire.java`, sans quoi les deux autres classes du paquetage ne la trouvent pas.

Les diagrammes complémentaires sont écrits en PlantUML, comme les diagrammes existants. Ils peuvent être exportés en PNG, PDF ou XMI avec PlantUML.

## 2. Ordre de la démarche

1. Analyse du sujet et des points flous.
2. Diagramme de cas d'utilisation, scénarios et fiche de description d'un cas.
3. Diagramme de paquetages, qui fixe le découpage MVC et le paquetage `stats`.
4. Diagramme de classes (puis son complément).
5. Diagrammes de séquence des scénarios principaux.
6. Diagramme d'états-transitions de Questionnaire.
7. Diagramme d'activités du cas « Répondre à un questionnaire ».
8. Développement Java, puis tests.

## 3. Analyse du sujet

Acteurs :

- **l'enquêteur** crée et organise les questionnaires, les ouvre ou les ferme aux réponses, et consulte les résultats ;
- **le participant** répond aux questionnaires ouverts et peut aussi consulter les résultats (cas présent dans le diagramme de cas d'utilisation).

Points flous et réponses retenues :

- **Ouvert ou fermé.** `Questionnaire` a un attribut booléen `ouvert`. Un questionnaire non ouvert est soit en construction, soit fermé après avoir reçu des réponses. Le contrôleur distingue les deux cas grâce au nombre de soumissions enregistrées.
- **Modifications.** On ne peut pas modifier un questionnaire ouvert, ni un questionnaire qui a déjà reçu des réponses : sinon les réponses ne correspondraient plus aux questions. Seul l'auteur peut le modifier, l'ouvrir ou le fermer.
- **Place des questions.** Une question est toujours rangée dans une section. Chaque section de premier niveau correspond à une page pour le participant, ce qui donne la navigation entre sections.
- **Questions à choix.** Il faut au moins deux propositions différentes.
- **Réponses anonymes.** Il n'y a pas de comptes, donc un participant peut répondre plusieurs fois.

## 4. Diagramme de cas d'utilisation

Ce diagramme faisait partie du travail existant.

![Diagramme de cas d'utilisation](Diagramme/Use%20case.png)

### Scénarios retenus

- **S1 – Créer un questionnaire.** L'enquêteur crée un questionnaire (titre, description). Il ajoute une section, une sous-section et des questions des trois types, change leur ordre d'affichage, puis l'ouvre.
- **S2 – Soumettre (nominal).** Le participant choisit un questionnaire ouvert. Il saisit ses réponses en naviguant entre les sections, puis soumet. La soumission est enregistrée.
- **S2-E1 – Contraintes invalides.** Une question obligatoire est vide, ou un choix ne respecte pas sa question : la liste des erreurs est affichée et rien n'est enregistré.
- **S3 – Consulter les résultats.** On affiche le nombre de réponses, le nombre de sélections par proposition et les réponses textuelles.
- **S4 – Modification interdite.** Un autre enquêteur, ou l'auteur sur un questionnaire ouvert, essaie d'ajouter une question : l'action est refusée.

### Fiche de description : « Soumettre le questionnaire »

- **Acteur principal :** Participant.
- **Pré-condition :** le questionnaire est ouvert.
- **Post-condition :** la soumission est enregistrée dans le dépôt des soumissions.

Scénario nominal :

1. Le participant choisit un questionnaire ouvert.
2. Le système affiche le titre, la description et la première section.
3. Le participant saisit ses réponses et passe d'une section à l'autre.
4. Le participant clique sur Soumettre.
5. Le système vérifie les contraintes de chaque question (cas inclus « Vérifier les contraintes »).
6. Le système enregistre la soumission et affiche une confirmation.

Enchaînements alternatifs et d'erreur :

- **A1 (commence en 3).** Le participant revient à une section précédente. Ses saisies sont conservées.
- **E1 (commence en 5).** Des contraintes ne sont pas respectées. Le système affiche toutes les erreurs et n'enregistre rien. Reprise en 3.
- **E2 (commence en 5).** Le questionnaire a été fermé entre-temps. La soumission est refusée.

Règles de gestion :

- **R1.** Une question obligatoire doit avoir une réponse non vide.
- **R2.** Une question à choix unique accepte au plus une proposition, une question à choix multiple en accepte plusieurs.
- **R3.** Les propositions choisies doivent exister. Une question ouverte attend un texte.

## 5. Diagramme de paquetages

Les classes sont réparties dans quatre paquetages, ceux du diagramme de classes existant.

- **`modele`** contient les données et le Composite. Il ne dépend d'aucun autre paquetage.
- **`controleur`** applique les règles de gestion et agit sur le modèle.
- **`vue`** contient l'IHM Swing. Elle appelle le contrôleur et lit le modèle pour l'affichage.
- **`stats`** calcule les résultats à partir du modèle.

```plantuml
@startuml
title Diagramme de paquetages

package "fr.ut2j.questionnaire" {
  class Main
  package "vue" {
    class FenetrePrincipale
    class PanneauConception
    class QuestionnaireVue
    class PanneauResultats
  }
  package "controleur" {
    class QuestionnaireControleur
  }
  package "modele" {
    abstract class ElementQuestionnaire
    class SectionComposite
    class Questionnaire
    abstract class Question
    class DepotSoumissions
    class DepotQuestionnaires
  }
  package "stats" {
    class CalculateurStats
    class RapportResultats
  }
}

Main ..> controleur
Main ..> vue
vue ..> controleur : appelle
vue ..> modele : lit pour afficher
vue ..> stats : affiche le rapport
controleur ..> modele : modifie
controleur ..> stats : demande le calcul
stats ..> modele : lit
caption Diagramme réalisé avec l'IA
@enduml
```
Diagramme réalisé avec l'IA

## 6. Diagramme de classes

Le diagramme existant fixe le modèle.

- **Patron Composite.**
  - `ElementQuestionnaire` est le composant (id, titre, ordre). Il déclare `valider()` et `collecterQuestions()`.
  - `Question` est la feuille, avec trois sous-classes.
  - `SectionComposite` est le composite : ses enfants sont triés par ordre d'affichage.
  - `Questionnaire` hérite de `SectionComposite`, si bien que le questionnaire est lui-même la racine de l'arbre.
- **Autres classes.** `Soumission` et `Reponse` portent les réponses. Le contrôleur et le paquetage `stats` complètent l'ensemble.

![Diagramme de classes](Diagramme/diagramme%20de%20classe.png)

Le complément ci-dessous détaille ce qui a été ajouté pour finir le projet :

- **Questions.** Le corps des classes `Question` et de leurs sous-classes. `valider()` traite le caractère obligatoire, puis délègue la vérification du contenu à chaque sous-classe.
- **Dépôts.** `DepotSoumissions`, qui apparaît dans le diagramme de séquence existant, et `DepotQuestionnaires`, qui conserve les questionnaires créés.
- **Énumération.** `TypeQuestion`, pour choisir le type d'une nouvelle question.
- **Contrôleur.** Toutes les opérations de `QuestionnaireControleur`.
- **Vue.** Les panneaux contenus dans `FenetrePrincipale`. Le panneau de réponse s'appelle `QuestionnaireVue`, comme dans le diagramme de séquence.

```plantuml
@startuml
title Complément du diagramme de classes (classes ajoutées pour finir le projet)
skinparam classAttributeIconSize 0

package modele {
  abstract class ElementQuestionnaire
  class SectionComposite
  class Questionnaire
  abstract class Question {
    - obligatoire : boolean
    + isObligatoire() : boolean
    + valider(reponses : Map<String, Reponse>) : List<String>
    + collecterQuestions(out : List<Question>) : void
    # {abstract} verifierContenu(r : Reponse) : String
    # verifierSelections(r : Reponse, propositions : List<String>) : String
  }
  class QuestionChoixUnique {
    - propositions : List<String>
    + getPropositions() : List<String>
    # verifierContenu(r : Reponse) : String
  }
  class QuestionChoixMultiple {
    - propositions : List<String>
    + getPropositions() : List<String>
    # verifierContenu(r : Reponse) : String
  }
  class QuestionOuverte {
    # verifierContenu(r : Reponse) : String
  }
  class Reponse {
    - questionId : String
    - selections : List<String>
    - texteLibre : String
    + estVide() : boolean
  }
  class Soumission {
    - questionnaireId : String
    - reponses : Map<String, Reponse>
    + getReponses() : Map<String, Reponse>
  }
  class DepotSoumissions {
    - soumissions : Map<String, List<Soumission>>
    + enregistrer(s : Soumission) : void
    + getSoumissions(questionnaireId : String) : List<Soumission>
    + nombreSoumissions(questionnaireId : String) : int
  }
  class DepotQuestionnaires {
    - questionnaires : Map<String, Questionnaire>
    + ajouter(q : Questionnaire) : void
    + rechercher(id : String) : Questionnaire
    + getQuestionnaires() : List<Questionnaire>
    + getQuestionnairesOuverts() : List<Questionnaire>
  }
  enum TypeQuestion {
    CHOIX_UNIQUE
    CHOIX_MULTIPLE
    OUVERTE
  }
}

package controleur {
  class QuestionnaireControleur {
    - compteurId : int
    + creerQuestionnaire(titre : String, description : String, auteur : String) : Questionnaire
    + ajouterSection(q : Questionnaire, parent : SectionComposite, titre : String, description : String, auteur : String) : SectionComposite
    + ajouterQuestion(q : Questionnaire, parent : SectionComposite, type : TypeQuestion, intitule : String, obligatoire : boolean, propositions : List<String>, auteur : String) : Question
    + deplacer(q : Questionnaire, e : ElementQuestionnaire, decalage : int, auteur : String) : void
    + supprimer(q : Questionnaire, e : ElementQuestionnaire, auteur : String) : void
    + ouvrir(q : Questionnaire, auteur : String) : void
    + fermer(q : Questionnaire, auteur : String) : void
    + soumettreQuestionnaire(q : Questionnaire, reponses : Map<String, Reponse>) : List<String>
    + soumettre(q : Questionnaire, s : Soumission) : List<String>
    + genererRapport(q : Questionnaire) : RapportResultats
    + getEtat(q : Questionnaire) : String
    - verifierModifiable(q : Questionnaire, auteur : String) : void
    - trouverParent(section : SectionComposite, e : ElementQuestionnaire) : SectionComposite
  }
}

package stats {
  class CalculateurStats
  class RapportResultats
}

package vue {
  class FenetrePrincipale {
    + actualiser() : void
    + afficherMessage(texte : String) : void
    + afficherErreur(texte : String) : void
  }
  class PanneauConception
  class QuestionnaireVue {
    - cliquerSoumettre() : void
    - collecterReponses() : Map<String, Reponse>
    - afficherErreurs(erreurs : List<String>) : void
    - afficherConfirmation() : void
  }
  class PanneauResultats
}

ElementQuestionnaire <|-- Question
ElementQuestionnaire <|-- SectionComposite
SectionComposite <|-- Questionnaire
Question <|-- QuestionChoixUnique
Question <|-- QuestionChoixMultiple
Question <|-- QuestionOuverte
Soumission "1" *-- "*" Reponse
DepotSoumissions "1" o-- "*" Soumission
DepotQuestionnaires "1" o-- "*" Questionnaire

QuestionnaireControleur --> "1" DepotQuestionnaires
QuestionnaireControleur --> "1" DepotSoumissions
QuestionnaireControleur --> "1" CalculateurStats
QuestionnaireControleur ..> TypeQuestion
CalculateurStats ..> RapportResultats : crée

FenetrePrincipale *-- PanneauConception
FenetrePrincipale *-- QuestionnaireVue
FenetrePrincipale *-- PanneauResultats
FenetrePrincipale --> QuestionnaireControleur
PanneauConception --> QuestionnaireControleur
QuestionnaireVue --> QuestionnaireControleur
PanneauResultats --> QuestionnaireControleur
caption Diagramme réalisé avec l'IA
@enduml
```
Diagramme réalisé avec l'IA

## 7. Diagrammes de séquence

### Soumission d'un questionnaire (scénarios S2 et S2-E1)

Ce diagramme faisait partie du travail existant. Le code suit les mêmes messages :

- `cliquerSoumettre()`, `afficherErreurs()` et `afficherConfirmation()` dans `QuestionnaireVue` ;
- `soumettreQuestionnaire(questionnaire, reponses)` dans le contrôleur ;
- `enregistrer(soumission)` dans `DepotSoumissions`.

Seul le message `validerReponses(reponses)` correspond, dans le code, à la méthode `valider(reponses)` héritée de `ElementQuestionnaire`, définie dans le diagramme de classes. Nous n'avons pas ajouté de méthode à `Questionnaire` pour ne pas modifier le code existant.

![Diagramme de séquence de la soumission](Diagramme/diagramme%20s%C3%A9quance-questionnaire.png)

### Ajout d'une question (scénarios S1 et S4)

```plantuml
@startuml
title Diagramme de séquence - L'enquêteur ajoute une question dans une section

actor "Enquêteur" as E
participant "PanneauConception" as V
participant "QuestionnaireControleur" as C
participant "q : Questionnaire" as Q
participant "parent : SectionComposite" as S
participant "FenetrePrincipale" as F

E -> V : sélectionner une section, remplir le formulaire
V -> C : ajouterQuestion(q, parent, type, intitule, obligatoire, propositions, auteur)
C -> C : verifierModifiable(q, auteur)
alt auteur différent, questionnaire ouvert ou déjà répondu
  C --> V : IllegalStateException
  V -> F : afficherErreur(message)
else modification autorisée
  C -> C : trouverParent(q, parent)
  create participant "question : Question" as QU
  C -> QU : new QuestionChoixUnique(id, intitule, ordre, obligatoire, propositions)
  C -> S : ajouter(question)
  S -> S : trierParOrdre()
  C --> V : question
  V -> F : actualiser()
  V -> F : afficherMessage("Question ajoutée.")
end
caption Diagramme réalisé avec l'IA
@enduml
```
Diagramme réalisé avec l'IA

### Consultation des résultats (scénario S3)

```plantuml
@startuml
title Diagramme de séquence - Consulter les résultats d'un questionnaire

actor "Enquêteur" as E
participant "PanneauResultats" as V
participant "QuestionnaireControleur" as C
participant "DepotSoumissions" as D
participant "CalculateurStats" as K
participant "q : Questionnaire (Composite)" as Q

E -> V : choisir un questionnaire, cliquer sur Afficher
V -> C : genererRapport(q)
C -> D : getSoumissions(q.getId())
D --> C : soumissions
C -> K : calculer(q, soumissions)
K -> Q : collecterQuestions(questions)
note right of Q : parcours récursif\ndes sections
Q --> K : questions dans l'ordre
loop pour chaque question
  alt question à choix
    K -> K : compterSelections(question, propositions, soumissions)
  else question ouverte
    K -> K : textesRecus(question, soumissions)
  end
end
create participant "rapport : RapportResultats" as R
K -> R : new RapportResultats()
K --> C : rapport
C --> V : rapport
V -> V : afficher le rapport par section
caption Diagramme réalisé avec l'IA
@enduml
```
Diagramme réalisé avec l'IA

## 8. Diagramme d'états-transitions de Questionnaire

Le booléen `ouvert` et le nombre de soumissions donnent trois états. Ces règles sont vérifiées dans `QuestionnaireControleur` (`verifierModifiable()`, `ouvrir()`, `fermer()`, `soumettre()`). L'état affiché dans l'IHM est donné par `getEtat()`.

```plantuml
@startuml
title Diagramme d'états-transitions - Questionnaire

[*] --> EnConstruction : creerQuestionnaire()

state "En construction" as EnConstruction : ouvert = false, aucune réponse\nstructure modifiable par l'auteur
state "Ouvert" as Ouvert : ouvert = true\naccepte les réponses, structure figée
state "Fermé" as Ferme : ouvert = false, au moins une réponse\nrésultats consultables, structure figée

EnConstruction --> EnConstruction : ajouter / déplacer / supprimer\n[auteur]
EnConstruction --> Ouvert : ouvrir()\n[auteur et au moins une question]
Ouvert --> Ouvert : soumission valide / enregistrer(soumission)
Ouvert --> EnConstruction : fermer() [aucune réponse reçue]
Ouvert --> Ferme : fermer() [au moins une réponse reçue]
Ferme --> Ouvert : ouvrir() [auteur]
caption Diagramme réalisé avec l'IA
@enduml
```
Diagramme réalisé avec l'IA

## 9. Diagramme d'activités : « Répondre à un questionnaire »

Ce diagramme décrit les deux boucles du processus : la navigation entre sections, puis la correction des erreurs après une soumission refusée. Il a guidé la conception du panneau de réponse.

```plantuml
@startuml
title Diagramme d'activités - Répondre à un questionnaire

|Participant|
start
:Choisir un questionnaire ouvert;
|Système|
:Afficher la première section;
|Participant|
repeat
  repeat
    :Saisir les réponses de la section affichée;
    if (Changer de section ?) then (oui)
      :Passer à la section suivante ou précédente
      (les saisies sont conservées);
    else (non)
    endif
  repeat while (Prêt à soumettre ?) is (non) not (oui)
  :Soumettre le questionnaire;
  |Système|
  :Valider les réponses
  (obligatoires, nombre de choix, type de réponse);
  if (Erreurs ?) then (oui)
    :Afficher la liste des erreurs;
  else (non)
  endif
  |Participant|
repeat while (Erreurs ?) is (oui) not (non)
|Système|
:Enregistrer la soumission dans le dépôt;
:Afficher la confirmation;
stop
caption Diagramme réalisé avec l'IA
@enduml
```
Diagramme réalisé avec l'IA

## 10. Passage au code Java

Le code est dans `code/`. Les classes du modèle sont à la racine du dossier, à côté des trois classes existantes. Les paquetages `vue`, `controleur` et `stats` sont dans des sous-dossiers. `Main` crée le contrôleur, des données d'exemple et la fenêtre.

**Organisation MVC.** Comme dans le diagramme de classes existant, la vue connaît le contrôleur, et non l'inverse.

- La vue appelle une opération du contrôleur et utilise sa valeur de retour : questionnaire créé, liste d'erreurs ou rapport.
- Quand une règle n'est pas respectée, le contrôleur lève une exception. La vue l'attrape et affiche le message.
- Après chaque modification, la vue demande à `FenetrePrincipale` d'actualiser les trois onglets.
- La vue ne modifie jamais le modèle directement.

**Ordre d'affichage.**

- Un nouvel élément reçoit un ordre supérieur au dernier élément de sa section.
- Pour monter ou descendre un élément, le contrôleur échange son ordre avec celui de son voisin, puis appelle `trierParOrdre()` de `SectionComposite`.

**Calcul des résultats.** `CalculateurStats` parcourt les questions avec `collecterQuestions()`, puis remplit les deux tables de `RapportResultats`, indexées par id de question.

L'IHM comporte trois onglets :

- **Conception.** On choisit l'enquêteur connecté. La structure du questionnaire sélectionné apparaît dans un arbre. Les boutons servent à ajouter une section ou une question, à monter, descendre ou supprimer un élément, et à ouvrir ou fermer le questionnaire.
- **Répondre.** Il y a une page par section de premier niveau. Le choix unique utilise des boutons radio, le choix multiple des cases à cocher, et la question ouverte une zone de texte.
- **Résultats.** Le rapport est affiché, rangé par section.

![Onglet conception](captures/conception.png)

![Onglet réponse](captures/reponse.png)

![Onglet résultats](captures/resultats.png)

## 11. Tests

### Tests automatiques

`tests/TestsQuestionnaire.java` contient 51 vérifications réparties en 13 tests. JUnit n'a pas été vu en TD, nous avons donc écrit une classe avec un `main` qui affiche OK ou ECHEC pour chaque vérification, puis un bilan. La sortie obtenue est dans `tests/resultat_tests.txt` (51 réussis, 0 échec).

Cas couverts :

- création d'un questionnaire et titre vide ;
- Composite : collecte des questions dans l'ordre, validation récursive ;
- ordre d'affichage : déplacement d'une question et d'une section, refus aux bornes ;
- suppression d'une sous-section avec son contenu ;
- droits de l'auteur ;
- questions invalides : une seule proposition, intitulé vide, question hors section, section d'un autre questionnaire ;
- ouverture et fermeture ;
- validation des réponses pour chaque type de question ;
- soumission valide enregistrée, soumission invalide non enregistrée ;
- soumission refusée sur un questionnaire fermé ou pour un autre questionnaire ;
- structure figée après réception de réponses ;
- rapport de résultats : nombre de réponses, sélections, réponses textuelles.

### Tests manuels de l'IHM

Ces tests se font à la main avec les données d'exemple. Pour chacun, on indique le résultat attendu.

1. **Créer un questionnaire.** On ajoute deux sections, une sous-section et une question de chaque type, on monte et descend des éléments, puis on l'ouvre. Il apparaît dans l'onglet Répondre.
2. **Modifier le questionnaire d'un autre.** Avec « M. Martin » connecté, on ajoute une question au questionnaire de « Mme Dupont » : un message d'erreur s'affiche.
3. **Ouvrir un questionnaire vide.** Un message d'erreur s'affiche.
4. **Soumettre sans réponse obligatoire.** On soumet « Vie étudiante » sans répondre à la question obligatoire : les erreurs s'affichent et le nombre de réponses ne change pas.
5. **Naviguer entre sections.** On passe à la section suivante puis on revient : les saisies sont conservées.
6. **Soumettre puis consulter.** On soumet un questionnaire complet : une confirmation s'affiche, et dans l'onglet Résultats le nombre de réponses passe de 2 à 3.
7. **Fermer un questionnaire.** Il disparaît de l'onglet Répondre, son état devient FERMÉ et ses résultats restent consultables.

## 12. Limites connues

- Les données sont en mémoire : elles sont perdues à la fermeture de l'application.
- Il n'y a pas d'authentification. L'enquêteur est choisi dans une liste et un participant peut répondre plusieurs fois.
- Une question ne peut pas être modifiée après sa création, seulement supprimée puis recréée tant que le questionnaire est en construction.
- On ne peut pas déplacer un élément d'une section à une autre.
- Le code existant utilise quelques outils Java non vus en TD (`Objects.requireNonNull`, `Comparator.comparingInt`, `Collections.unmodifiableList`). Nous les avons gardés, et réutilisés dans les classes ajoutées au modèle pour garder le même style.
