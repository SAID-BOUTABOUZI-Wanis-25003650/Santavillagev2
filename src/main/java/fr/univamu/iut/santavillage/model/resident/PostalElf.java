package fr.univamu.iut.santavillage.model.resident;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;

/**
 * Elfe postier : il trie les lettres des enfants au bureau de poste.
 *
 * @author Wanis Said Boutabouzi
 */
public final class PostalElf extends Humanoid implements Worker {

    private int sortedLetters;

    /**
     * Construit un elfe postier.
     *
     * @param name nom
     * @param sex  sexe
     * @param age  âge
     */
    public PostalElf(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public String getSpeciesName() {
        return "elfe postier";
    }

    @Override
    protected String sound() {
        return "Courrier pour le Pôle Nord !";
    }

    @Override
    public void work() throws ActionNotAllowedException {
        this.performOwnActivity(Activity.WORKING, WORK_MAGIC_GAIN);
        this.sortedLetters++;
    }

    /**
     * @return le nombre de lettres triées depuis le début de la simulation
     */
    public int getSortedLetters() {
        return this.sortedLetters;
    }
}
