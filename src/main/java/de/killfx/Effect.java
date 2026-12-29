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
    PET_FOX("Füchse",0xE87820,0xF8F0E0,0), PET_WOLF("Wolfsrudel",0x9A9AA0,0xD8D8DC,0), PET_PANDA("Pandas",0xF4F4F0,0x1A1A20,1), PET_BEAR("Bären",0x7A4A28,0xC89868,1), PET_BUNNIES("Häschen",0xF0ECE4,0xF4B0C0,2), PET_TIGER("Tiger",0xF09020,0x281808,1), PET_LION("Löwen",0xE0A840,0x8A4A10,1), PET_MICE("Mäuse",0xA8A0A0,0xF0A0B0,1), PET_CHICKS("Küken",0xFFE040,0xFFC010,3), PET_PENGUIN("Pinguine",0x202838,0xF4F4F4,3), PET_OWL("Eulen",0x8A6840,0xD8C098,3), PET_PARROT("Papageien",0xE02830,0x2070E0,3), PET_RACCOON("Waschbären",0x707078,0x202024,0), PET_KOALA("Koalas",0x9AA0A8,0xE8E8EC,1), PET_DEER("Rehe",0xB87838,0xF0E0C0,2),
    CIRCLE_FIRE("Feuerkreis",0xFF5010,0xFFC020,0), CIRCLE_WATER("Wasserkreis",0x2090FF,0x90E0FF,1), CIRCLE_NATURE("Naturkreis",0x40C030,0xB0F060,2), CIRCLE_LIGHT("Lichtkreis",0xFFF0A0,0xFFFFFF,3), CIRCLE_DARK("Schattenkreis",0x581890,0x200830,4), CIRCLE_FROST("Frostkreis",0xB0E8FF,0x4080E0,5), CIRCLE_BLOOD("Blutmondkreis",0xD01828,0x500810,6), CIRCLE_RUNES("Runenkreis",0x40FFD0,0x107060,7), CIRCLE_STARS("Sternenkreis",0xFFD850,0x6040C0,8), CIRCLE_STORM("Sturmkreis",0xD0D8E8,0x505870,9), CIRCLE_EARTH("Erdkreis",0xB08040,0x604020,10), CIRCLE_LOVE("Liebeskreis",0xFF5090,0xFFB0D0,11), CIRCLE_TOXIC("Giftkreis",0x90FF20,0x306010,12), CIRCLE_COSMOS("Kosmoskreis",0xC060FF,0x2040B0,13), CIRCLE_GOLDEN("Königskreis",0xF5C518,0xB02020,14),
    DROP_HEART("Riesenherz",0xF02050,"36,7f,7f,7f,3e,1c,08"), DROP_SKULL("Riesenschädel",0xE8E4D8,"3e,7f,49,7f,3e,2a,00"), DROP_STAR("Fallstern",0xFFD83A,"08,08,7f,3e,1c,36,22"), DROP_CACTUS("Kaktus",0x2E9A38,"08,58,58,7a,3e,08,08"), DROP_ICECREAM("Rieseneis",0xFFA0C0,"1c,3e,7f,3e,1c,1c,08"), DROP_MUSHROOM("Riesenpilz",0xE03028,"1c,3e,6b,7f,1c,1c,3e"), DROP_DICE("Würfel",0xF4F4F4,"7f,5f,7f,77,7f,7d,7f"), DROP_BOMB("Cartoonbombe",0x303038,"03,04,1c,3e,3e,3e,1c"), DROP_GIFT("Geschenk",0xE02860,"36,08,7f,77,00,77,77"), DROP_UMBRELLA("Riesenschirm",0x3070E0,"1c,3e,7f,08,08,28,10"), DROP_HOUSE("Haus",0xC86030,"08,1c,3e,7f,77,77,77"), DROP_APPLE("Riesenapfel",0xE01818,"04,08,36,7f,7f,7f,36"), DROP_FISH("Riesenfisch",0x30B0C8,"00,4c,7e,7f,7e,4c,00"), DROP_LOCK("Schloss",0xD8B030,"1c,22,22,7f,77,77,7f"), DROP_BELL("Riesenglocke",0xE8B820,"08,1c,3e,3e,3e,7f,08"),
    TITANIUM("Titan",0x8890A0), TOPAZ("Topas",0xFFA010), ONYX("Onyx",0x282830), MINT("Minze",0x90F0C0), LAVENDER("Lavendel",0xB8A0F0), CARAMEL("Karamell",0xC87820), ICEBLUE("Gletscher",0x70C8F0), WINE("Weinrot",0x8A1840), OLIVE("Olivstein",0x808830), PORCELAIN("Porzellan",0xF8F4F0), CHROME("Chrom",0xC0D0E0), SUNSET("Abendrot",0xFF6048), OCEAN("Ozean",0x1868A8), PLUM("Pflaume",0x703878), HONEY("Honig",0xF0B030),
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
