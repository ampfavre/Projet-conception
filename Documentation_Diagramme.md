# Projet COO 2026 : questionnaires en ligne de l'UT2J

L3 MIASHS parcours informatique. Trinôme : ROUMAGNAC Hugo, FAVRE Awa Marie Paulette, MOUDJALOU MOMBO Yowan Steph.

Ps: Un certain GANDA-TE-GREMBOMBO Eric étais avec nous mais nous avons jamais pu prendre contact.

Ce document présente notre démarche, les diagrammes UML dans l'ordre de réalisation qui nous à paru le plus adapté pour faire la modélisation ainsi que le code.

Objectif : Présenter l'ordre retenu pour produire 1) la modélisation du système et 2) le code Java, en explicitant le rôle de chaque diagramme.

## 1. Le diagramme d'utilisation

Le cas d'utilisation nous permet de délimiter le périmètre fonctionnel et les rôles (Enquêteur / Participant) à partir de l'expression des besoins, sans préjuger de l'implémentation. Cela permet d'avoir une meilleur vison des attentes de chaque acteurs.

## 2.Les diagrammes de sequances

Ils permettent de vérifier qui orchestre quoi lors des opérations critiques (notamment la soumission et la validation des contraintes).

## 3.Les etats-transitions et activités

Qui permettent de sécuriser les règles métier dynamiques (transitions Brouillon -> Ouvert -> Ferme, boucle de navigation entre sections, blocage si une question obligatoire est vide).

## 4. Le diagramme de classe

Formaliser les types de questions (QCU, QCM, ouverte), l'imbrication des sections via le patron Composite et les structures de réponses/statistiques, ce qui sert de squelette direct au code Java.
