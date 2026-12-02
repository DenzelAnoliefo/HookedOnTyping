package hookedontyping.model;

/**
 * The two power-ups (FR 12 to 14) and how long each one lasts.
 * Written with help from Claude Code.
 *
 * @author Denzel
 */
public enum PowerUpType {
    DOUBLE_POINTS("Double Points", 15.0),
    FREEZE_WATER("Freeze Water", 5.0);

    private final String name;
    private final double duration;

    /**
     * Stores the settings for one power-up.
     *
     * @param name     the name shown on screen
     * @param duration how long it lasts in seconds
     */
    PowerUpType(String name, double duration) {
        this.name = name;
        this.duration = duration;
    }

    /** @return the name shown on screen */
    public String getName() {
        return name;
    }

    /** @return how long it lasts in seconds */
    public double getDuration() {
        return duration;
    }
}
