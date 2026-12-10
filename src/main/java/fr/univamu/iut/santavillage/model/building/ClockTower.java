package fr.univamu.iut.santavillage.model.building;

import java.time.Duration;
import java.time.LocalTime;

/**
 * Tour de l'horloge : bâtiment unique ne pouvant accueillir aucun personnage.
 * Elle comptabilise le niveau total de magie de Noël du village et donne
 * l'heure. Ses méthodes sont synchronisées car l'heure avance dans un fil
 * d'exécution dédié.
 *
 * @author Tasnim Sebri
 */
public class ClockTower extends NonHostingBuilding {

    /**
     * Heure de début de la simulation.
     */
    public static final LocalTime START_TIME = LocalTime.of(8, 0);

    private LocalTime time = START_TIME;
    private int day = 1;
    private int totalMagic;

    /**
     * Construit la tour de l'horloge.
     *
     * @param area superficie en m²
     */
    public ClockTower(double area) {
        super("Tour de l'horloge", area);
    }

    @Override
    public String getKindName() {
        return "tour de l'horloge";
    }

    /**
     * Fait avancer l'horloge.
     *
     * @param duration durée écoulée (positive)
     */
    public synchronized void advance(Duration duration) {
        if (duration.isNegative()) {
            throw new IllegalArgumentException("Le temps ne peut pas reculer.");
        }
        long minutesOfDay = this.time.toSecondOfDay() / 60L + duration.toMinutes();
        this.day += (int) (minutesOfDay / (24 * 60));
        this.time = LocalTime.ofSecondOfDay((minutesOfDay % (24 * 60)) * 60L);
    }

    /**
     * Enregistre le niveau total de magie de Noël du village.
     *
     * @param totalMagic magie totale
     */
    public synchronized void recordMagic(int totalMagic) {
        this.totalMagic = totalMagic;
    }

    /**
     * @return le dernier niveau total de magie de Noël enregistré
     */
    public synchronized int getTotalMagic() {
        return this.totalMagic;
    }

    /**
     * @return l'heure courante
     */
    public synchronized LocalTime getTime() {
        return this.time;
    }

    /**
     * @return le jour courant (à partir de 1)
     */
    public synchronized int getDay() {
        return this.day;
    }

    /**
     * @return l'heure formatée, par exemple « jour 2, 14:30 »
     */
    public synchronized String tellTime() {
        return String.format("jour %d, %02d:%02d", this.day, this.time.getHour(), this.time.getMinute());
    }

    @Override
    public String describe() {
        return super.describe() + String.format("  heure : %s | magie de Noël totale : %d%n", this.tellTime(), this.getTotalMagic());
    }
}
