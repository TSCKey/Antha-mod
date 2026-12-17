package net.tsckey.dodo.entity.custom;

/** What Antha is doing right now. Clients use it to choose the animation. */
public enum AnthaAction {
    IDLE,
    HOVER,
    LAND,
    PUNCH,
    KICK,
    /** Horns lowered, about to charge. */
    WIND_UP,
    CHARGE,
    ROAR,
    /** Coming up out of his spawn block. */
    RISE;

    private static final AnthaAction[] VALUES = values();

    public static AnthaAction byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : IDLE;
    }
}
