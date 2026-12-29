package de.killfx;

public enum Effect {
    TREX("T-Rex frisst"), SHARK("Hai-Angriff"), DRAGON("Drache"), KRAKEN("Krake"), UFO("UFO-Entführung"),
    GOLD("Goldstatue"), ICE("Eis schmilzt"), DIAMOND("Diamantstatue"), HAMMER("Riesenhammer"),
    ANVIL("Amboss"), ROCKET("Raketenstart"), METEOR("Meteor"), LIGHTNING("Blitz"), HOLE("Schwarzes Loch"),
    TORNADO("Tornado"), FIRE("Feuersäule"), GRAVE("Grab und Geist"), HEARTS("Herzen"),
    CONFETTI("Konfetti"), SHATTER("Zerspringen"), EMERALD("Smaragdstatue"), RUBY("Rubinstatue"), OBSIDIAN("Obsidianstatue"), STONE("Versteinern"),
    RAINBOW("Regenbogenstatue"), PHOENIX("Phönix"), ANGEL("Engel"), DEMON("Dämonenhände"), SNAKE("Riesenschlange"),
    WHALE("Walsprung"), LASER("Laser"), SWORDS("Schwerterregen"), BALLOONS("Luftballons"), VOLCANO("Vulkan"),
    CAGE("Käfig"), BUTTERFLIES("Schmetterlinge"), CHERRY("Kirschbaum"), MATRIX("Matrix"), PIANO("Klavier"),
    PORTAL("Portal"), SPIDER("Riesenspinne"), CROCODILE("Krokodil"), EAGLE("Adlerraub"), FIST("Riesenfaust"), NUKE("Atompilz"),
    TRAIN("Zugunglück"), SUNBEAM("Sonnenstrahl"), TREASURE("Schatztruhe"), FIREWORKS("Feuerwerk"), NONE("Aus");

    public final String label;
    Effect(String label) { this.label = label; }
}
