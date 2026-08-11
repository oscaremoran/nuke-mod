package fission;

import arc.graphics.Color;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.type.StatusEffect;

/**
 * Irradiation. Not burst damage - a slow bleed that also degrades the unit:
 * it heals worse, moves worse and shoots slower for as long as it lasts.
 */
public class FissionStatus{
    public static StatusEffect irradiated;

    public static void load(){
        irradiated = new StatusEffect("irradiated"){{
            color = Color.valueOf("a6ff7a");

            // damage is per-tick; 0.11 * 60 ~= 6.6 dps, lethal over a long exposure
            // but survivable if the unit leaves the zone.
            damage = 0.11f;

            healthMultiplier = 0.85f;
            speedMultiplier = 0.88f;
            reloadMultiplier = 0.82f;
            buildSpeedMultiplier = 0.4f;

            effect = Fx.melting;
            effectChance = 0.09f;

            // water washes fallout off; being on fire is orthogonal to it
            opposite(StatusEffects.wet);
        }};
    }
}
