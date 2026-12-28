package de.killfx;

public enum Effect {
    GOLD("Goldstatue"), ICE("Eis schmilzt"), DIAMOND("Diamantstatue"), EMERALD("Smaragdstatue"),
    NETHERITE("Netheritstatue"), LIGHTNING("Blitz"), EXPLOSION("Explosion"), FIRE("Feuersäule"),
    BLUEFIRE("Blaues Feuer"), SOUL("Seele"), HEARTS("Herzen"), BLOOD("Rote Splitter"),
    TOTEM("Totem"), PORTAL("Schwarzes Loch"), SONIC("Warden-Knall"), TORNADO("Tornado"),
    CHERRY("Kirschblüten"), MUSIC("Musik"), HELIX("Doppelhelix"), METEOR("Meteor"),
    RING("Schockwelle"), ANGEL("Engelsflügel"), RAIN("Regenwolke"), NONE("Aus");

    public final String label;
    Effect(String label) { this.label = label; }
}
