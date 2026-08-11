package fission;

import arc.math.Mathf;
import mindustry.Vars;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Fires;
import mindustry.game.Team;
import mindustry.gen.Sounds;
import mindustry.world.Tile;

/**
 * One detonation, used by every delivery method in the mod (silo shell,
 * artillery shell, bomber unit, emplaced charge) so they all behave identically
 * and only differ in yield.
 */
public class Nuke{

    /**
     * @param blastRadius   world units of lethal blast
     * @param blastDamage   damage at the centre; falls off with distance
     * @param falloutMult   fallout radius as a multiple of blast radius
     * @param falloutTime   ticks the contamination lasts
     * @param shake         screen shake intensity
     * @param fires         number of fires seeded inside the crater
     */
    public static void detonate(float x, float y, float blastRadius, float blastDamage,
                                float falloutMult, float falloutTime, float shake, int fires){

        // Team.derelict as the source: nothing is friendly to a nuke, including
        // the base that fired it.
        Damage.damage(Team.derelict, x, y, blastRadius, blastDamage);

        // prompt irradiation for anything that lived through the blast
        Damage.status(Team.derelict, x, y, blastRadius * falloutMult,
            FissionStatus.irradiated, 60f * 12f, true, true);

        Fallout.create(x, y, blastRadius * falloutMult, falloutTime);

        FissionFx.fireball.at(x, y, blastRadius);
        FissionFx.shockRing.at(x, y, blastRadius);
        FissionFx.groundWave.at(x, y, blastRadius);
        FissionFx.mushroom.at(x, y, blastRadius);

        Effect.shake(shake, shake * 7f, x, y);
        Sounds.explosionTitan.at(x, y, 0.55f);
        Sounds.explosionReactor.at(x, y, 0.7f);

        seedFires(x, y, blastRadius, fires);
    }

    private static void seedFires(float x, float y, float radius, int count){
        if(Vars.world == null) return;
        for(int i = 0; i < count; i++){
            float ang = Mathf.random(360f);
            // bias toward the centre so the crater burns hardest
            float len = radius * Mathf.sqrt(Mathf.random(1f)) * 0.9f;
            Tile tile = Vars.world.tileWorld(x + Mathf.cosDeg(ang) * len, y + Mathf.sinDeg(ang) * len);
            if(tile != null) Fires.create(tile);
        }
    }
}
