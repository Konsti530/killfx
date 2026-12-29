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
    RAG_FALL("Umfallen"), RAG_BACK("Rückwärtssturz"), RAG_SKY("Himmelflug"), RAG_SPIN("Wirbel"), RAG_SLIDE("Rutschpartie"), RAG_CATAPULT("Katapult"), RAG_SLAM("Bodenklatscher"), RAG_FLOAT("Schwerelos"), RAG_TWIST("Salto"), RAG_BOUNCE("Flummi"),
    FUN_CAT("Katzenohren"), FUN_DOG("Hundeohren"), FUN_BUNNY("Hasenohren"), FUN_COW("Kuh"), FUN_PIG("Schweinchen"), FUN_FROG("Frosch"), FUN_DUCK("Ente"), FUN_CHICKEN("Huhn"), FUN_DEVIL("Teufelchen"), FUN_UNICORN("Einhorn"), FUN_CLOWN("Clown"), FUN_COOL("Sonnenbrille"), FUN_PARTY("Partyhut"), FUN_SLEEP("Nickerchen"),
    CATBED("Katzenbett"), DOGBOWL("Hundenapf"),
    PINK("Rosagold",0xF0A8A0), PLATINUM("Platin",0xE8F0FF), JADE("Jade",0x3FAE7A), CORAL("Koralle",0xFF7A68), MAGMA("Magma",0x8A2008), SAND("Sand",0xE0CC8A), MOSS("Moos",0x5A7A28), SAPPHIRE("Saphir",0x1040E0), PEARL("Perlmutt",0xF4ECF8), VOIDSTONE("Nachtstein",0x261040),
    PIZZA("Pizza",0xFFB830,"7f,6d,3e,2a,1c,1c,08"), BURGER("Burger",0xC88838,"1c,3e,7f,00,7f,00,3e"), DONUT("Donut",0xFF80B0,"1c,3e,77,63,77,3e,1c"), GHOSTS("Geist",0xE8F0FF,"1c,3e,6b,7f,7f,7f,55"), ALIEN("Alien",0x70F050,"22,14,3e,6b,7f,5d,14"), SWORD("Schwert",0xC8E0F0,"03,07,0e,5c,38,28,44"), TROPHY("Pokal",0xF5C518,"7f,7f,3e,1c,08,1c,3e"), FLAME("Flamme",0xFF6A10,"08,18,1c,3e,7f,77,3e"), BROKEN("Gebrochenes Herz",0xE02050,"36,6f,77,37,1e,1c,08"), ANCHOR("Anker",0x6090C0,"1c,08,3e,08,49,49,3e"), KEY("Schlüssel",0xFFD050,"1c,22,1c,08,0e,08,0e"), TREE("Tanne",0x20A050,"08,1c,3e,1c,3e,7f,08"),
    MONEY("Geldregen",0x40B050,0xD0F0A0,0), BLIZZARD("Schneesturm",0xFFFFFF,0xC0E0FF,2), ASH("Ascheregen",0x555555,0x222222,0), FIREFLIES("Glühwürmchen",0xE0FF60,0xFFF0A0,3), LAVAFOUNTAIN("Lavafontäne",0xFF4000,0xFFB000,1), PETALS("Blütenwirbel",0xFF90C0,0xFFFFFF,2), SINGULARITY("Singularität",0xFFFFFF,0x40C0FF,4), NEBULA("Nebel",0x8040D0,0x2040A0,3), RAINFALL("Platzregen",0x4080FF,0x80C0FF,0), SPARKS("Funkenflug",0xFFF060,0xFFFFFF,1), BLOODMOON("Roter Wirbel",0xC01020,0x400008,2), IMPLOSION("Implosion",0xFF8020,0x501080,4),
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
            default -> color >= 0 &&  !name().startsWith("RAG_") && rows == null && motion < 0;
        };
    }
}
