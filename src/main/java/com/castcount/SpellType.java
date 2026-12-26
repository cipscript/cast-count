package com.castcount;

enum SpellType
{
    COMBAT,
    UTILITY,
    TELEPORT;

    boolean enabled(CastCountConfig config)
    {
        switch (this)
        {
            case COMBAT: return config.showCombat();
            case UTILITY: return config.showUtility();
            case TELEPORT: return config.showTeleports();
            default: throw new IllegalStateException("Unknown spell type: " + this);
        }
    }
}
