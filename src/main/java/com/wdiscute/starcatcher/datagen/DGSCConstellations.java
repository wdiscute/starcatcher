package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.sky.StarData;
import com.wdiscute.starcatcher.sky.StarSky;
import com.wdiscute.utils.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec2;
import net.neoforged.neoforge.common.data.DataMapProvider;
import org.joml.Vector2d;
import org.joml.Vector3d;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DGSCConstellations
{
    //which nights each star map shows, two nights per map
    public static final List<Integer> MAP_1 = List.of(0, 1);
    public static final List<Integer> MAP_2 = List.of(2, 3);
    public static final List<Integer> MAP_3 = List.of(4, 5);
    public static final List<Integer> MAP_4 = List.of(6, 7);

    //degrees between the two farthest stars of every constellation
    public static final double CONSTELLATION_WIDTH = 12;

    public static final int BLUE = 0x9BB0FF;
    public static final int BLUE_WHITE = 0xAABFFF;
    public static final int WHITE = 0xCAD7FF;
    public static final int YELLOW_WHITE = 0xF8F7FF;
    public static final int YELLOW = 0xFFF4EA;
    public static final int ORANGE = 0xFFD2A1;
    public static final int RED = 0xFFB56C;

    public record Star(String name, String fish, float ra, float dec, int color)
    {
    }

    public static class Constellation
    {
        public final String name;
        public final List<Integer> moonPhases;
        public final float angle;
        public final float height;
        public final List<Star> stars = new ArrayList<>();
        public final List<Utils.Duo<String, String>> lines = new ArrayList<>();

        public Constellation(String name, List<Integer> moonPhases, float angle, float height)
        {
            this.name = name;
            this.moonPhases = moonPhases;
            this.angle = angle;
            this.height = height;
        }

        public Constellation star(String name, String fish, float ra, float dec, int color)
        {
            stars.add(new Star(name, fish, ra, dec, color));
            return this;
        }

        public Constellation line(String from, String to)
        {
            lines.add(new Utils.Duo<>(from, to));
            return this;
        }

        public ResourceLocation fishOf(String starName)
        {
            for (Star star : stars)
                if (star.name().equals(starName)) return Starcatcher.rl(star.fish());

            throw new IllegalStateException("No star " + starName + " in constellation " + name);
        }

        //real positions turned and scaled so the constellation is CONSTELLATION_WIDTH degrees wide and centered on angle and height
        public Map<String, Vec2> place()
        {
            //real positions as unit vectors
            List<Vector3d> real = new ArrayList<>();
            for (Star star : stars)
            {
                double ra = Math.toRadians(star.ra());
                double dec = Math.toRadians(star.dec());
                real.add(new Vector3d(Math.cos(dec) * Math.cos(ra), Math.cos(dec) * Math.sin(ra), Math.sin(dec)));
            }

            //real center and its east and north directions
            Vector3d center = new Vector3d();
            real.forEach(center::add);
            center.normalize();
            double centerRa = Math.atan2(center.y, center.x);
            Vector3d east = new Vector3d(-Math.sin(centerRa), Math.cos(centerRa), 0);
            Vector3d north = new Vector3d(center).cross(east);

            //flat positions around the center
            List<Vector2d> flat = new ArrayList<>();
            for (Vector3d o : real)
                flat.add(new Vector2d(o.dot(east) / o.dot(center), o.dot(north) / o.dot(center)));

            //scale the widest two stars to CONSTELLATION_WIDTH degrees
            double widest = 0;
            for (Vector2d a : flat)
                for (Vector2d b : flat)
                    widest = Math.max(widest, a.distance(b));
            double scale = widest == 0 ? 0 : Math.toRadians(CONSTELLATION_WIDTH) / widest;

            //target center and its directions in the sky frame
            double a = Math.toRadians(angle);
            double h = Math.toRadians(height);
            Vector3f t = StarSky.toSkyFrame(angle, height);
            Vector3d target = new Vector3d(t.x, t.y, t.z);
            Vector3d targetEast = new Vector3d(0, -Math.sin(a), Math.cos(a));
            Vector3d targetNorth = new Vector3d(Math.cos(h), -Math.sin(h) * Math.cos(a), -Math.sin(h) * Math.sin(a));

            Map<String, Vec2> placed = new HashMap<>();
            for (int i = 0; i < stars.size(); i++)
            {
                Vector3d v = new Vector3d(target)
                        .add(new Vector3d(targetEast).mul(flat.get(i).x * scale))
                        .add(new Vector3d(targetNorth).mul(flat.get(i).y * scale))
                        .normalize();
                placed.put(stars.get(i).name(), StarSky.fromSkyFrame(v.x, v.y, v.z));
            }
            return placed;
        }
    }

    public static float sizeOf(Rarity rarity)
    {
        return switch (rarity)
        {
            case UNCOMMON -> 0.8f;
            case RARE -> 1f;
            case EPIC -> 1.3f;
            case LEGENDARY -> 1.7f;
            default -> 0.6f;
        };
    }

    public static void addStars(DataMapProvider.Builder<StarData, FishProperties> builder, HolderLookup.Provider provider)
    {
        HolderLookup.RegistryLookup<FishProperties> fishes = provider.lookupOrThrow(Starcatcher.FISH_REGISTRY_KEY);

        for (Constellation constellation : ALL)
        {
            Map<String, Vec2> placed = constellation.place();
            for (Star star : constellation.stars)
            {
                ResourceLocation fish = Starcatcher.rl(star.fish());
                FishProperties fp = fishes.getOrThrow(ResourceKey.create(Starcatcher.FISH_REGISTRY_KEY, fish)).value();
                Vec2 pos = placed.get(star.name());

                builder.add(fish, new StarData(
                        Math.round(pos.x * 100) / 100f,
                        Math.round(pos.y * 100) / 100f,
                        sizeOf(fp.rarity()),
                        star.color(),
                        Optional.of(Starcatcher.rl(constellation.name)),
                        constellation.moonPhases), false);
            }
        }
    }

    public static List<Utils.Duo<ResourceLocation, ResourceLocation>> lines()
    {
        List<Utils.Duo<ResourceLocation, ResourceLocation>> list = new ArrayList<>();
        for (Constellation constellation : ALL)
            for (Utils.Duo<String, String> line : constellation.lines)
                list.add(new Utils.Duo<>(constellation.fishOf(line.first()), constellation.fishOf(line.second())));
        return list;
    }

    //normal ocean
    public static final Constellation CETUS = new Constellation("cetus", MAP_1, 145, -14)
            .star("diphda", "joel", 10.90f, -17.99f, ORANGE)
            .star("menkar", "bigeye_tuna", 45.57f, 4.09f, RED)
            .star("eta", "blue_herring", 17.15f, -10.18f, ORANGE)
            .star("kaffaljidhma", "ironjaw_herring", 40.83f, 3.24f, WHITE)
            .star("tau", "redscaled_tuna", 26.02f, -15.94f, YELLOW)
            .star("iota", "deepjaw_herring", 4.86f, -8.82f, ORANGE)
            .star("theta", "dusktail_snapper", 21.01f, -8.18f, ORANGE)
            .star("baten_kaitos", "sea_bass", 27.87f, -10.34f, ORANGE)
            .star("mira", "clam", 34.84f, -2.98f, RED)
            .star("delta", "conch", 39.87f, 0.33f, BLUE_WHITE)
            .line("iota", "diphda")
            .line("diphda", "tau")
            .line("tau", "baten_kaitos")
            .line("baten_kaitos", "theta")
            .line("theta", "eta")
            .line("eta", "iota")
            .line("baten_kaitos", "mira")
            .line("mira", "delta")
            .line("delta", "kaffaljidhma")
            .line("kaffaljidhma", "menkar");

    //frozen ocean
    public static final Constellation DELPHINUS = new Constellation("delphinus", MAP_1, 150, 18)
            .star("rotanev", "king_of_the_frost", 309.39f, 14.60f, YELLOW_WHITE)
            .star("sualocin", "frostbit_jelly", 309.91f, 15.91f, BLUE_WHITE)
            .star("aldulfin", "lilac_minnow", 308.30f, 11.30f, BLUE_WHITE)
            .star("gamma", "cryospine", 311.66f, 16.12f, ORANGE)
            .star("delta", "glimmergill", 310.86f, 15.07f, WHITE)
            .line("aldulfin", "rotanev")
            .line("rotanev", "sualocin")
            .line("sualocin", "gamma")
            .line("gamma", "delta")
            .line("delta", "rotanev");

    //cold river and ice spikes
    public static final Constellation PISCES = new Constellation("pisces", MAP_1, 180, -25)
            .star("alpherg", "aurora", 22.87f, 15.35f, YELLOW)
            .star("gamma", "azure_crystalback_minnow", 349.29f, 3.28f, YELLOW)
            .star("alrescha", "blue_crystal_fin", 30.51f, 2.76f, WHITE)
            .star("omega", "mothfish", 359.83f, 6.86f, YELLOW_WHITE)
            .star("iota", "crystalback_minnow", 355.01f, 5.63f, YELLOW_WHITE)
            .star("omicron", "frostgill_chub", 26.35f, 9.16f, ORANGE)
            .line("gamma", "iota")
            .line("iota", "omega")
            .line("omega", "alrescha")
            .line("alrescha", "omicron")
            .line("omicron", "alpherg");

    //warm lake
    public static final Constellation PISCIS_AUSTRINUS = new Constellation("piscis_austrinus", MAP_1, 210, 16)
            .star("fomalhaut", "oasis_sturgeon", 344.41f, -29.62f, WHITE)
            .star("epsilon", "cactifish", 340.16f, -27.04f, BLUE_WHITE)
            .star("delta", "agave_bream", 343.99f, -32.54f, YELLOW)
            .star("beta", "mirage_carp", 337.88f, -32.35f, WHITE)
            .star("iota", "sandtail", 326.24f, -33.03f, WHITE)
            .star("gamma", "scorchfish", 343.13f, -32.88f, WHITE)
            .line("fomalhaut", "epsilon")
            .line("epsilon", "iota")
            .line("iota", "beta")
            .line("beta", "gamma")
            .line("gamma", "delta")
            .line("delta", "fomalhaut");

    //cherry grove
    public static final Constellation DORADO = new Constellation("dorado", MAP_1, 214, -14)
            .star("alpha", "vesani", 68.50f, -55.04f, WHITE)
            .star("beta", "rose_siamese_fish", 83.41f, -62.49f, YELLOW_WHITE)
            .star("gamma", "petaldrift_carp", 64.01f, -51.49f, YELLOW_WHITE)
            .star("delta", "blossomfish", 86.19f, -65.74f, WHITE)
            .star("zeta", "pink_koi", 76.38f, -57.47f, YELLOW_WHITE)
            .line("gamma", "alpha")
            .line("alpha", "zeta")
            .line("zeta", "beta")
            .line("beta", "delta");

    //cold lake
    public static final Constellation URSA_MAJOR = new Constellation("ursa_major", MAP_2, 150, -15)
            .star("alioth", "blue_ice_pike", 193.51f, 55.96f, WHITE)
            .star("dubhe", "boreal", 165.93f, 61.75f, ORANGE)
            .star("alkaid", "crystalback_boreal", 206.89f, 49.31f, BLUE_WHITE)
            .star("mizar", "wintery_pike", 200.98f, 54.93f, WHITE)
            .star("merak", "crystalback_trout", 165.46f, 56.38f, WHITE)
            .star("phecda", "icetooth_sturgeon", 178.46f, 53.69f, WHITE)
            .star("megrez", "crystalback_sturgeon", 183.86f, 57.03f, WHITE)
            .star("muscida", "frostjaw_trout", 127.57f, 60.72f, YELLOW)
            .line("alkaid", "mizar")
            .line("mizar", "alioth")
            .line("alioth", "megrez")
            .line("megrez", "dubhe")
            .line("dubhe", "merak")
            .line("merak", "phecda")
            .line("phecda", "megrez")
            .line("dubhe", "muscida");

    //rivers
    public static final Constellation GEMINI = new Constellation("gemini", MAP_2, 155, 18)
            .star("pollux", "carpenjoe", 116.33f, 28.03f, ORANGE)
            .star("castor", "willow_bream", 113.65f, 31.89f, WHITE)
            .star("alhena", "bluegigi", 99.43f, 16.40f, WHITE)
            .star("tejat", "downfall_bream", 95.74f, 22.51f, RED)
            .star("mebsuta", "silverfin_pike", 100.98f, 25.13f, YELLOW)
            .star("propus", "drifting_bream", 93.72f, 22.51f, RED)
            .star("wasat", "hollowbelly_darter", 110.03f, 21.98f, YELLOW_WHITE)
            .star("mekbuda", "mistback_chub", 106.03f, 20.57f, YELLOW)
            .line("castor", "pollux")
            .line("castor", "mebsuta")
            .line("mebsuta", "tejat")
            .line("tejat", "propus")
            .line("pollux", "wasat")
            .line("wasat", "mekbuda")
            .line("mekbuda", "alhena");

    //swamp and dark forest
    public static final Constellation VOLANS = new Constellation("volans", MAP_2, 205, -18)
            .star("gamma", "sage_catfish", 107.19f, -70.50f, ORANGE)
            .star("beta", "lily_snapper", 126.43f, -66.14f, ORANGE)
            .star("zeta", "pale_pinfish", 115.46f, -72.61f, ORANGE)
            .star("delta", "sludge_catfish", 109.21f, -67.96f, YELLOW_WHITE)
            .star("alpha", "pinfish", 135.61f, -66.40f, WHITE)
            .star("epsilon", "pale_carp", 121.98f, -68.62f, BLUE_WHITE)
            .line("gamma", "delta")
            .line("delta", "epsilon")
            .line("epsilon", "zeta")
            .line("zeta", "gamma")
            .line("epsilon", "beta")
            .line("beta", "alpha")
            .line("alpha", "epsilon");

    //mushroom fields, flower forest, sunflower plains and bamboo jungle
    public static final Constellation BOOTES = new Constellation("bootes", MAP_2, 210, 15)
            .star("arcturus", "pure_strain", 213.92f, 19.18f, ORANGE)
            .star("izar", "shroomfish", 221.25f, 27.07f, ORANGE)
            .star("muphrid", "livid_bamboo", 208.67f, 18.40f, YELLOW)
            .star("seginus", "sporefish", 218.02f, 38.31f, WHITE)
            .star("delta", "petal_bass", 228.88f, 33.31f, YELLOW)
            .star("nekkar", "sunflower_carp", 225.49f, 40.39f, YELLOW)
            .line("arcturus", "izar")
            .line("izar", "delta")
            .line("delta", "nekkar")
            .line("nekkar", "seginus")
            .line("seginus", "arcturus")
            .line("arcturus", "muphrid");

    //overworld lava
    public static final Constellation ORION = new Constellation("orion", MAP_3, 145, -14)
            .star("rigel", "obsidian_eel", 78.63f, -8.20f, BLUE_WHITE)
            .star("betelgeuse", "scorched_bloodsucker", 88.79f, 7.41f, RED)
            .star("bellatrix", "molten_deepslate_crab", 81.28f, 6.35f, BLUE_WHITE)
            .star("alnilam", "obsidian_crab", 84.05f, -1.20f, BLUE_WHITE)
            .star("alnitak", "molten_shrimp", 85.19f, -1.94f, BLUE)
            .star("saiph", "suneater", 86.94f, -9.67f, BLUE_WHITE)
            .star("mintaka", "pyrotrout", 83.00f, -0.30f, BLUE_WHITE)
            .line("betelgeuse", "bellatrix")
            .line("betelgeuse", "alnitak")
            .line("bellatrix", "mintaka")
            .line("mintaka", "alnilam")
            .line("alnilam", "alnitak")
            .line("alnitak", "saiph")
            .line("mintaka", "rigel");

    //caves and dripstone caves
    public static final Constellation LEO = new Constellation("leo", MAP_3, 150, 18)
            .star("regulus", "stonefish", 152.09f, 11.97f, BLUE_WHITE)
            .star("algieba", "geode_eel", 154.99f, 19.84f, ORANGE)
            .star("denebola", "fossilized_angelfish", 177.26f, 14.57f, WHITE)
            .star("zosma", "black_eel", 168.53f, 20.52f, WHITE)
            .star("algenubi", "morganite", 146.46f, 23.77f, YELLOW)
            .star("chertan", "yellowstone_fish", 168.56f, 15.43f, WHITE)
            .star("adhafera", "gold_fan", 154.17f, 23.42f, YELLOW_WHITE)
            .star("eta", "whiteveil", 151.83f, 16.76f, WHITE)
            .star("rasalas", "dripfin", 148.19f, 26.01f, ORANGE)
            .line("regulus", "eta")
            .line("eta", "algieba")
            .line("algieba", "adhafera")
            .line("adhafera", "rasalas")
            .line("rasalas", "algenubi")
            .line("algieba", "zosma")
            .line("zosma", "denebola")
            .line("denebola", "chertan")
            .line("chertan", "regulus");

    //deep caves
    public static final Constellation PERSEUS = new Constellation("perseus", MAP_3, 180, -25)
            .star("mirfak", "deepslatefish", 51.08f, 49.86f, YELLOW_WHITE)
            .star("algol", "amethystback", 47.04f, 40.96f, BLUE_WHITE)
            .star("zeta", "bright_amethyst_snapper", 58.53f, 31.88f, BLUE_WHITE)
            .star("epsilon", "dark_amethyst_snapper", 59.46f, 40.01f, BLUE_WHITE)
            .star("gamma", "ghostly_pike", 46.20f, 53.51f, YELLOW)
            .star("delta", "aquamarine_pike", 55.73f, 47.79f, BLUE_WHITE)
            .star("gorgonea_tertia", "garnet_mackerel", 46.29f, 38.84f, RED)
            .line("gamma", "mirfak")
            .line("mirfak", "delta")
            .line("delta", "epsilon")
            .line("epsilon", "zeta")
            .line("mirfak", "algol")
            .line("algol", "gorgonea_tertia");

    //deep dark
    public static final Constellation AQUILA = new Constellation("aquila", MAP_3, 205, 22)
            .star("altair", "ward", 297.70f, 8.87f, WHITE)
            .star("tarazed", "sculkfish", 296.56f, 10.61f, ORANGE)
            .star("alshain", "glowing_dark", 298.83f, 6.41f, YELLOW)
            .line("tarazed", "altair")
            .line("altair", "alshain");

    //peaks, sun, twilight and sky
    public static final Constellation CYGNUS = new Constellation("cygnus", MAP_3, 214, -12)
            .star("deneb", "cloudfin", 310.36f, 45.28f, WHITE)
            .star("sadr", "sun_seeking_carp", 305.56f, 40.26f, YELLOW_WHITE)
            .star("gienah", "twilight_koi", 311.55f, 33.97f, ORANGE)
            .star("delta", "sunny_sturgeon", 296.24f, 45.13f, BLUE_WHITE)
            .star("albireo", "peakdweller", 292.68f, 27.96f, ORANGE)
            .star("zeta", "rockgill", 318.23f, 30.23f, YELLOW)
            .line("deneb", "sadr")
            .line("sadr", "albireo")
            .line("sadr", "delta")
            .line("sadr", "gienah")
            .line("gienah", "zeta");

    //the end
    public static final Constellation DRACO = new Constellation("draco", MAP_4, 150, -16)
            .star("eltanin", "voidbiter", 269.15f, 51.49f, ORANGE)
            .star("athebyne", "chorus_crab", 245.99f, 61.51f, YELLOW)
            .star("rastaban", "nebula_squid", 262.61f, 52.30f, YELLOW)
            .star("altais", "purple_carp", 288.14f, 67.66f, YELLOW)
            .star("aldhibah", "voidfin", 257.20f, 65.71f, BLUE_WHITE)
            .star("edasich", "charfish", 231.23f, 58.97f, ORANGE)
            .star("thuban", "spacejelly", 211.10f, 64.38f, WHITE)
            .star("grumium", "chorus_minnow", 268.38f, 56.87f, ORANGE)
            .star("giausar", "dreamliner", 172.85f, 69.33f, RED)
            .star("kappa", "end_glow", 188.37f, 69.79f, BLUE_WHITE)
            .line("rastaban", "eltanin")
            .line("eltanin", "grumium")
            .line("grumium", "rastaban")
            .line("grumium", "altais")
            .line("altais", "aldhibah")
            .line("aldhibah", "athebyne")
            .line("athebyne", "edasich")
            .line("edasich", "thuban")
            .line("thuban", "kappa")
            .line("kappa", "giausar");

    //the nether
    public static final Constellation SCORPIUS = new Constellation("scorpius", MAP_4, 155, 18)
            .star("antares", "cerberay", 247.35f, -26.43f, RED)
            .star("shaula", "lava_crab", 263.40f, -37.10f, BLUE_WHITE)
            .star("sargas", "cinder_squid", 264.33f, -43.00f, YELLOW_WHITE)
            .star("dschubba", "glowstone_pufferfish", 240.08f, -22.62f, BLUE_WHITE)
            .star("larawag", "magma_fish", 252.54f, -34.29f, ORANGE)
            .star("kappa", "scalding_pike", 265.62f, -39.03f, BLUE_WHITE)
            .star("acrab", "willish", 241.36f, -19.81f, BLUE_WHITE)
            .star("pi", "embergill", 239.71f, -26.11f, BLUE_WHITE)
            .star("mu", "glowstone_seeker", 252.97f, -38.05f, BLUE_WHITE)
            .line("acrab", "dschubba")
            .line("dschubba", "pi")
            .line("dschubba", "antares")
            .line("antares", "larawag")
            .line("larawag", "mu")
            .line("mu", "sargas")
            .line("sargas", "kappa")
            .line("kappa", "shaula");

    //surface lakes, rain and thunder
    public static final Constellation PEGASUS = new Constellation("pegasus", MAP_4, 205, -18)
            .star("alpheratz", "lightning_bass", 2.10f, 29.09f, BLUE_WHITE)
            .star("enif", "thunder_bass", 326.05f, 9.88f, ORANGE)
            .star("scheat", "ripple_catfish", 345.94f, 28.08f, RED)
            .star("markab", "elderscale", 346.19f, 15.21f, BLUE_WHITE)
            .star("algenib", "silverveil_perch", 3.31f, 15.18f, BLUE_WHITE)
            .star("matar", "driftfin", 340.75f, 30.22f, YELLOW)
            .star("homam", "obidontiee", 340.37f, 10.83f, BLUE_WHITE)
            .star("biham", "rainfin", 332.55f, 6.20f, WHITE)
            .line("alpheratz", "scheat")
            .line("scheat", "markab")
            .line("markab", "algenib")
            .line("algenib", "alpheratz")
            .line("markab", "homam")
            .line("homam", "biham")
            .line("biham", "enif")
            .line("scheat", "matar");

    //lush caves
    public static final Constellation LYRA = new Constellation("lyra", MAP_4, 212, 16)
            .star("vega", "lush_pike", 279.23f, 38.78f, WHITE)
            .star("sulafat", "the_quarrish", 284.74f, 32.69f, BLUE_WHITE)
            .star("sheliak", "mossfin", 282.52f, 33.36f, BLUE_WHITE)
            .star("delta", "shadowfin", 283.63f, 36.90f, RED)
            .star("zeta", "vivid_moss", 281.19f, 37.61f, WHITE)
            .line("vega", "zeta")
            .line("zeta", "sheliak")
            .line("sheliak", "sulafat")
            .line("sulafat", "delta")
            .line("delta", "zeta");

    public static final List<Constellation> ALL = List.of(
            CETUS, DELPHINUS, PISCES, PISCIS_AUSTRINUS, DORADO,
            URSA_MAJOR, GEMINI, VOLANS, BOOTES,
            ORION, LEO, PERSEUS, AQUILA, CYGNUS,
            DRACO, SCORPIUS, PEGASUS, LYRA
    );
}
