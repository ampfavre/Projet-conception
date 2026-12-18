package fr.ut2j.questionnaire.modele;

import java.util.*;

public class Questionnaire extends SectionComposite {
    private boolean ouvert;
    private final String auteur;

    public Questionnaire(String id, String titre, String description, String auteur) {
        super(id, titre, description, 0);
        this.auteur = auteur;
    }

    public boolean estOuvert() { return ouvert; }
    public void setOuvert(boolean ouvert) { this.ouvert = ouvert; }
    public String getAuteur() { return auteur; }
}