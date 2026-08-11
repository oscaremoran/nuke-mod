package fission;

import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.entities.Effect;
import mindustry.gen.Sounds;
import mindustry.gen.UnitEntity;
import mindustry.type.ItemStack;
import mindustry.type.UnitType;
import mindustry.type.Weapon;
import mindustry.world.blocks.units.UnitFactory;

/**
 * Nimbus: a slow, heavily armoured flying bomber that carries its payload into
 * the target and does not come back. It cannot hit air, so it needs an escort.
 */
public class FissionUnits{
    public static UnitType nimbus;

    public static void load(){
        nimbus = new UnitType("nimbus"){{
            constructor = UnitEntity::create;
            flying = true;

            health = 2800f;
            armor = 9f;
            speed = 1.15f;
            accel = 0.04f;
            drag = 0.018f;
            hitSize = 26f;
            engineSize = 4.6f;
            engineOffset = 13f;

            targetAir = false;
            targetGround = true;
            faceTarget = true;
            circleTarget = false;
            lowAltitude = false;

            range = 24f;
            maxRange = 24f;

            weapons.add(new Weapon(){{
                bullet = FissionBullets.payload;
                shootOnDeath = true;
                reload = 24f;
                shootCone = 180f;
                mirror = false;
                display = false;
                x = 0f;
                y = 0f;
                shootSound = Sounds.none;
                ejectEffect = Fx.none;
                shake = 4f;
            }});
        }};

        // Built at the dedicated Nimbus Factory (see FissionBlocks), not the
        // vanilla Air Factory - a nuclear bomber should need its own line.
    }
}
