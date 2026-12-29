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
    TRAIN("Zugunglück"), SUNBEAM("Sonnenstrahl"), TREASURE("Schatztruhe"), FIREWORKS("Feuerwerk"), COPPER("Kupfer",0xC8734A), IRON("Eisen",0xD0D4D8), NETHERITE("Netherit",0x4A4048), AMETHYST("Amethyst",0xA66CE0),
    LAPIS("Lapislazuli",0x2450C8), REDSTONE("Redstone",0xD01010), QUARTZ("Quarz",0xF2EDE4), LAVA("Lava",0xC82A08),
    CHOCOLATE("Schokolade",0x7A4A28), CANDY("Zuckerstange",0xF03048), GALAXY("Galaxie",0x241860), SLIME("Schleim",0x70D050),
    WOOD("Holz",0x9A6B38), SHADOW("Schatten",0x16121C), NEON("Neon",0x20F0D0),
    STAR("Stern",0xFFD83A,"08,08,7f,3e,1c,36,22"), CROWN("Krone",0xF5C518,"00,49,6b,7f,7f,00,7f"), SKULL("Totenkopf",0xEDEDE4,"3e,7f,49,7f,3e,2a,00"), COIN("Münze",0xFFC400,"1c,3e,6b,6b,6b,3e,1c"), MOON("Mond",0xC8D8FF,"1c,30,60,60,60,30,1c"), ZAP("Blitzsymbol",0xFFF040,"07,0e,1c,3e,0c,18,10"), CLOVER("Kleeblatt",0x30C850,"36,7f,3e,08,3e,7f,36"), GEM("Juwel",0x40E8F0,"1c,3e,7f,7f,3e,1c,08"), NOTE("Riesennote",0xC060FF,"0f,09,09,09,39,7b,30"), GG("GG",0x40FF70,"00,77,44,55,55,77,00"), SNOWFLAKE("Schneeflocke",0xD8F4FF,"49,2a,1c,7f,1c,2a,49"), SUN("Sonne",0xFFA820,"49,3e,3e,7f,3e,3e,49"), SMILEY("Smiley",0xFFE030,"3e,7f,5b,7f,5d,63,3e"), QUESTION("Fragezeichen",0xFF6AC0,"3e,63,03,0e,0c,00,0c"), ARROW("Pfeil",0xFF5030,"08,1c,3e,7f,1c,1c,1c"),
    GOLDRAIN("Goldregen",0xFFC400,0xFFF0A0,0), ICESTORM("Eissturm",0xBFE8FF,0x5AA8FF,2), EMBERS("Glutfunken",0xFF5A10,0xFFC020,1), LEAVES("Herbstlaub",0xD06A18,0xA83018,0), BUBBLES("Seifenblasen",0x90E8FF,0xF0C0FF,1), STARFALL("Sternenfall",0xFFFFFF,0xFFE070,0), VOID("Leere",0x2A0A40,0x9B30FF,4), TOXIC("Giftwolke",0x60D020,0x2A7010,2), ATOMS("Atomorbit",0x30D0FF,0xFF40A0,3), PIXELS("Pixelsturm",0xFF3060,0x30FFC0,3),
    NONE("Aus");

    public final String label;
    public int color = -1, color2 = -1, motion = -1;
    public String rows;

    Effect(String label) { this.label = label; }
    Effect(String label, int color) { this.label = label; this.color = color; }
    Effect(String label, int color, String rows) { this(label, color); this.rows = rows; }
    Effect(String label, int color, int color2, int motion) { this(label, color); this.color2 = color2; this.motion = motion; }

    public boolean isStatue() {
        return switch (this) {
            case GOLD, DIAMOND, ICE, EMERALD, RUBY, OBSIDIAN, STONE, RAINBOW -> true;
            default -> color >= 0 && rows == null && motion < 0;
        };
    }
}
