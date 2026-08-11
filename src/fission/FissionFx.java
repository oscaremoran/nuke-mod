package fission;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import mindustry.entities.Effect;

/** Detonation visuals. Effect rotation is reused as "blast radius" throughout. */
public class FissionFx{

    /** Blinding white core that cools to green. Radius comes from e.rotation. */
    public static final Effect fireball = new Effect(70f, 1600f, e -> {
        float r = e.rotation;
        Draw.color(Color.white, Color.valueOf("d6ffbe"), Color.valueOf("6fbf4a"), e.fin());
        Fill.circle(e.x, e.y, r * 0.42f * e.fout(Interp.pow2Out) * Interp.pow3Out.apply(Mathf.clamp(e.fin() * 4f)));
    }).layer(mindustry.graphics.Layer.effect + 1f);

    /** Expanding overpressure ring. */
    public static final Effect shockRing = new Effect(130f, 2200f, e -> {
        float r = e.rotation;
        Draw.color(Color.valueOf("f4ffd9"), Color.valueOf("8fbf6a"), e.fin());
        Lines.stroke(9f * e.fout());
        Lines.circle(e.x, e.y, r * 1.15f * Interp.pow3Out.apply(e.fin()));

        Draw.color(Color.valueOf("ffffff"), 0.5f * e.fout());
        Lines.stroke(3f * e.fout());
        Lines.circle(e.x, e.y, r * 1.35f * Interp.pow5Out.apply(e.fin()));
    });

    /**
     * The cloud. Drawn as a stem of rising puffs plus a cap that widens as it
     * climbs, squashed vertically so it reads as a column seen from above.
     */
    public static final Effect mushroom = new Effect(230f, 2600f, e -> {
        float r = e.rotation;
        float rise = Interp.pow2Out.apply(e.fin());

        // stem
        Draw.color(Color.valueOf("cfd6c0"), Color.valueOf("6b7360"), e.fin());
        Angles.randLenVectors(e.id, 14, r * 0.22f * rise, (x, y) -> {
            Fill.circle(e.x + x * 0.55f, e.y + y * 0.55f + r * 0.30f * rise,
                r * 0.075f * e.fout(Interp.pow2Out));
        });

        // cap
        Draw.color(Color.valueOf("e8f0d8"), Color.valueOf("7d8a6b"), e.fin());
        Angles.randLenVectors(e.id + 1, 26, r * (0.35f + 0.55f * rise), (x, y) -> {
            Fill.circle(e.x + x, e.y + y * 0.62f + r * 0.55f * rise,
                r * 0.16f * e.fout(Interp.pow2Out));
        });

        // glowing underside
        Draw.color(Color.valueOf("a6ff7a"), 0.55f * e.fout());
        Angles.randLenVectors(e.id + 2, 12, r * 0.45f * rise, (x, y) -> {
            Fill.circle(e.x + x, e.y + y * 0.5f + r * 0.2f * rise, r * 0.09f * e.fout());
        });
    }).layer(mindustry.graphics.Layer.effect + 2f);

    /** Dust kicked outward along the ground. */
    public static final Effect groundWave = new Effect(90f, 2000f, e -> {
        float r = e.rotation;
        Draw.color(Color.valueOf("8a8a72"), Color.valueOf("4d4d40"), e.fin());
        Angles.randLenVectors(e.id, 30, r * 1.05f * Interp.pow3Out.apply(e.fin()), (x, y) -> {
            Fill.circle(e.x + x, e.y + y, r * 0.06f * e.fout());
        });
    });

    /** Small green flash used by the enrichment chain. */
    public static final Effect enrich = new Effect(28f, e -> {
        Draw.color(Color.valueOf("a6ff7a"), e.fout());
        Angles.randLenVectors(e.id, 5, 3f + 7f * e.fin(), (x, y) -> {
            Fill.square(e.x + x, e.y + y, 1.4f * e.fout(), 45f);
        });
    });
}
