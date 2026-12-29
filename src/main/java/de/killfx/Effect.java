package de.killfx;

public enum Effect {
    TREX("T-Rex frisst"), SHARK("Hai-Angriff"), DRAGON("Drache"), KRAKEN("Krake"), UFO("UFO-Entführung"),
    GOLD("Goldstatue"), ICE("Eis schmilzt"), DIAMOND("Diamantstatue"), HAMMER("Riesenhammer"),
    ANVIL("Amboss"), ROCKET("Raketenstart"), METEOR("Meteor"), LIGHTNING("Blitz"), HOLE("Schwarzes Loch"),
    TORNADO("Tornado"), FIRE("Feuersäule"), GRAVE("Grab und Geist"), HEARTS("Herzen"),
    CONFETTI("Konfetti"), SHATTER("Zerspringen"), NONE("Aus");

    public final String label;
    Effect(String label) { this.label = label; }
}
