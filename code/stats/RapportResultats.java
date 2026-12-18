package fr.ut2j.questionnaire.stats;

import java.util.*;

/**
 * Résultats d'un questionnaire. Les deux tables sont indexées
 * par id de question et gardent l'ordre d'affichage.
 */
public class RapportResultats {
    public int nombreReponses;
    // id question -> (proposition -> nombre de sélections)
    public Map<String, Map<String, Integer>> comptesParProposition = new LinkedHashMap<>();
    // id question -> textes reçus
    public Map<String, List<String>> reponsesOuvertes = new LinkedHashMap<>();
}
