package fission;

import arc.Events;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.Time;
import mindustry.Vars;
import mindustry.entities.Damage;
import mindustry.game.EventType.Trigger;
import mindustry.game.EventType.WorldLoadEvent;
import mindustry.game.Team;
import mindustry.graphics.Layer;

/**
 * Lingering contamination left behind by a detonation.
 *
 * Zones are transient - they live in memory for the current session and are
 * deliberately not written into the save. A zone re-applies {@link FissionStatus#irradiated}
 * on an interval rather than every frame, and its strength decays linearly
 * until it expires.
 */
public class Fallout{
    /** ticks between status re-applications; cheap enough at this rate to scan every zone */
    private static final float applyInterval = 20f;
    /** a zone stops applying anything once decayed below this */
    private static final float minIntensity = 0.05f;
    /** hard cap so a sandbox spam session can't grind the frame rate down */
    private static final int maxZones = 64;

    private static final Color tint = Color.valueOf("a6ff7a");
    private static final Seq<Zone> zones = new Seq<>();
    private static float timer;

    public static void init(){
        Events.run(Trigger.update, Fallout::update);
        Events.run(Trigger.draw, Fallout::draw);
        // zones belong to a specific world; never let them bleed into the next map
        Events.on(WorldLoadEvent.class, e -> clear());
    }

    public static void create(float x, float y, float radius, float duration){
        if(zones.size >= maxZones) zones.remove(0);
        zones.add(new Zone(x, y, radius, duration));
    }

    public static void clear(){
        zones.clear();
        timer = 0f;
    }

    public static int count(){
        return zones.size;
    }

    private static void update(){
        if(zones.isEmpty() || Vars.state.isPaused()) return;

        timer += Time.delta;
        boolean apply = false;
        if(timer >= applyInterval){
            timer %= applyInterval;
            apply = true;
        }

        for(int i = zones.size - 1; i >= 0; i--){
            Zone z = zones.get(i);
            z.time += Time.delta;
            if(z.time >= z.duration){
                zones.remove(i);
                continue;
            }
            if(apply) z.apply();
        }
    }

    private static void draw(){
        if(zones.isEmpty()) return;

        Draw.z(Layer.blockOver);
        for(Zone z : zones){
            float f = z.intensity();
            if(f <= 0f) continue;

            // contaminated ground
            Draw.color(tint, 0.13f * f);
            Fill.circle(z.x, z.y, z.radius);

            // boundary, so the player can see exactly where it is safe to stand
            Draw.color(tint, 0.5f * f);
            Lines.stroke(1.4f);
            Lines.circle(z.x, z.y, z.radius);

            // slow inward pulse to read as "active"
            float pulse = (Time.time / 140f + z.seed) % 1f;
            Draw.color(tint, 0.28f * f * (1f - pulse));
            Lines.stroke(2f * (1f - pulse));
            Lines.circle(z.x, z.y, z.radius * (0.25f + 0.75f * (1f - pulse)));
        }
        Draw.reset();
    }

    private static class Zone{
        final float x, y, radius, duration, seed;
        float time;

        Zone(float x, float y, float radius, float duration){
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.duration = duration;
            this.seed = Mathf.random(1f);
        }

        /** 1 at detonation, 0 at expiry */
        float intensity(){
            return Mathf.clamp(1f - time / duration);
        }

        void apply(){
            float f = intensity();
            if(f < minIntensity) return;

            // Team.derelict as the source means every real team is "the enemy",
            // so fallout is indiscriminate - it irradiates the owner too.
            Damage.status(Team.derelict, x, y, radius * Mathf.lerp(0.7f, 1f, f),
                FissionStatus.irradiated, applyInterval * 2.2f, true, true);
        }
    }
}
