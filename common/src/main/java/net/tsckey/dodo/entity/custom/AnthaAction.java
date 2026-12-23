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
    /** Coming up out of his spawn block, or the Nasnas out of the floor. */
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
    SPIT,
    // Only Al-Mi'raj does the rest. He lowers his horn with WIND_UP and leaps onto ribs with LEAP.
    /** A harmless hare, until someone feeds it. */
    HARE,
    EAT,
    /** Growing into the beast. */
    CHANGE,
    /** About to hop. */
    CROUCH,
    HOP,
    /** Showing his back, about to kick. */
    TURN,
    /** His horn is stuck in a rib. */
    STUCK,
    DIG,
    /** Under the ground. */
    BURROW,
    BURST,
    SCREAM,
    /** On top of a rib. */
    PERCH,
    DIVE,
    DAZED,
    // Only the Nasnas does the rest, and his shadow some of it. They hop with CROUCH and HOP.
    /** The same, but quickly. */
    APPEAR,
    SLASH,
    /** His arm grows until it reaches someone. */
    REACH,
    /** Pulling them to him. */
    DRAG,
    /** It gets dark, and he and his shadow change places. */
    TRADE,
    /** Nowhere to be seen. */
    HIDDEN,
    /** Sinking into the floor. */
    SINK,
    /** Only a dark spot on the floor. */
    SUNK,
    /** On top of someone. */
    PIN,
    /** Becoming one with his shadow. */
    FUSE,
    /** Two wide slashes with both arms. */
    SWEEP;

    private static final AnthaAction[] VALUES = values();

    public static AnthaAction byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : IDLE;
    }
}
