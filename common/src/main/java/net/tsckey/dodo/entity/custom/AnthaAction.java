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
    RISE,
    // Only the Slain does the rest.
    /** Kneeling in his chains until someone wakes him. */
    CHAINED,
    BREAK_FREE,
    /** Throwing a chain and reeling someone in. */
    PULL,
    /** Crushing the player he caught. */
    HOLD,
    /** A thin line from his eye follows a player. */
    AIM,
    /** The line stopped moving: last chance to step aside. */
    LOCK,
    BEAM,
    // Only Kalkabot does the rest. He bites with PUNCH, crouches with WIND_UP and pins players with HOLD.
    /** Hidden in his shell until a Slayed Staff cracks it. */
    SHELLED,
    HATCH,
    /** In the air, towards a player or the next wall. */
    LEAP,
    SPIT;

    private static final AnthaAction[] VALUES = values();

    public static AnthaAction byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : IDLE;
    }
}
