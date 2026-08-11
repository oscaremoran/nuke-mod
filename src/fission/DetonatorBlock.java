package fission;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.gen.Sounds;
import mindustry.gen.Unit;
import mindustry.graphics.Pal;
import mindustry.ui.Bar;
import mindustry.world.Block;

/**
 * An emplaced warhead. Placed cold and inert; arming it starts a countdown that
 * cannot be called off, and destroying an armed charge sets it off immediately.
 *
 * Its yield is fixed - this is a demolition tool, not a turret.
 */
public class DetonatorBlock extends Block{
    /** player-settable countdown bounds, in seconds */
    public static final int minSeconds = 15, maxSeconds = 300;
    /** what a freshly placed charge defaults to */
    public int defaultSeconds = 60;

    public float blastRadius = 22f * 8f;
    public float blastDamage = 1800f;
    public float falloutMult = 1.6f;
    public float falloutTime = 60f * 90f;
    public float shakeIntensity = 12f;
    public int fireCount = 40;

    public DetonatorBlock(String name){
        super(name);
        update = true;
        solid = true;
        destructible = true;
        configurable = true;
        saveConfig = true;
        // so a schematic/copy-paste carries the chosen fuse length
        config(Integer.class, (DetonatorBuild b, Integer value) -> b.handleConfig(value));
        group = mindustry.world.meta.BlockGroup.none;
    }

    @Override
    public void setBars(){
        super.setBars();
        addBar("fission-countdown", (DetonatorBuild b) -> new Bar(
            () -> b.armed ? "T-" + b.remainingSeconds() + "s" : b.seconds + "s fuse",
            () -> b.armed ? Pal.remove : Pal.accent,
            () -> b.armed ? 1f - Mathf.clamp(b.timer / b.countdown()) : 1f
        ));
    }

    public class DetonatorBuild extends Building{
        public boolean armed;
        public float timer;
        /** fuse length in seconds, set by the player before arming */
        public int seconds = defaultSeconds;
        /** guards against onDestroyed -> detonate -> kill -> onDestroyed */
        private boolean spent;

        public float countdown(){
            return seconds * 60f;
        }

        public int remainingSeconds(){
            return Math.max(0, (int)((countdown() - timer) / 60f));
        }

        @Override
        public void updateTile(){
            if(!armed) return;
            timer += Time.delta;
            if(timer >= countdown()) detonate();
        }

        /**
         * Single config channel: a positive value sets the fuse, -1 arms.
         * Routing both through configure() keeps it synced in multiplayer.
         */
        public void handleConfig(Integer value){
            if(value == null) return;
            if(value == -1){
                arm();
            }else if(!armed){
                seconds = Mathf.clamp(value, minSeconds, maxSeconds);
            }
        }

        public void arm(){
            if(armed) return;
            armed = true;
            timer = 0f;
            Sounds.click.at(this);
        }

        public void detonate(){
            if(spent) return;
            spent = true;
            Nuke.detonate(x, y, blastRadius, blastDamage, falloutMult, falloutTime, shakeIntensity, fireCount);
            kill();
        }

        @Override
        public void onDestroyed(){
            super.onDestroyed();
            // a destroyed armed charge cooks off; an unarmed one is just rubble
            if(armed) detonate();
        }

        @Override
        public void draw(){
            super.draw();
            if(!armed) return;

            // faster blink as the timer runs out
            float f = 1f - Mathf.clamp(timer / countdown());
            float blink = Mathf.absin(Time.time, Mathf.lerp(9f, 1.6f, 1f - f), 1f);

            Draw.color(Pal.remove, blink * 0.9f);
            Lines.stroke(1.2f);
            Lines.square(x, y, size * 4f - 1f);
            Draw.reset();
        }

        @Override
        public void buildConfiguration(Table table){
            if(armed){
                // nothing to configure once the fuse is burning
                table.label(() -> "T-" + remainingSeconds() + "s").color(Pal.remove).pad(8f);
                return;
            }

            table.table(t -> {
                t.label(() -> "Fuse: " + seconds + "s").padBottom(4f).row();

                t.slider(minSeconds, maxSeconds, 5f, seconds, v -> configure((int)v))
                    .width(220f).padBottom(4f).row();

                // presets, because dragging to exactly 15s is fiddly
                t.table(p -> {
                    for(int s : new int[]{15, 30, 60, 120, 300}){
                        int val = s;
                        p.button(val >= 60 ? (val / 60) + "m" : val + "s", () -> configure(val))
                            .size(44f, 32f).pad(2f);
                    }
                }).row();

                t.button("ARM", () -> configure(-1)).size(120f, 40f).padTop(6f)
                    .color(Pal.remove);
            }).pad(6f);
        }

        @Override
        public Object config(){
            return seconds;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.bool(armed);
            write.f(timer);
            write.i(seconds);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            armed = read.bool();
            timer = read.f();
            seconds = read.i();
        }
    }
}
