package fission;

import arc.graphics.Color;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;

/** Yields, from a hand-placed charge up to the silo's strategic warhead. */
public class FissionBullets{
    /** silo warhead - the big one */
    public static NukeBulletType strategic;
    /** fits in a vanilla Ripple; short-ranged and much smaller */
    public static NukeBulletType tactical;
    /** bomber payload */
    public static ContactNukeBulletType payload;
    /** emplaced charge */
    public static ContactNukeBulletType charge;

    public static void load(){
        strategic = new NukeBulletType(2.6f, 0f){{
            blastRadius = 34f * 8f;      // 34 tiles
            blastDamage = 2600f;
            falloutMult = 1.55f;
            falloutTime = 60f * 150f;    // 2.5 minutes of contamination
            shakeIntensity = 16f;
            fireCount = 70;

            // speed * lifetime must exceed the silo's 660 range or shells fall short
            lifetime = 260f;
            width = 16f;
            height = 26f;
            hitSize = 12f;
            backColor = Color.valueOf("6fbf4a");
            frontColor = Color.valueOf("d6ffbe");
            trailColor = Color.valueOf("a6ff7a");
            trailLength = 22;
            trailWidth = 4.5f;
            trailEffect = Fx.missileTrailSmoke;
            trailInterval = 3f;
            shootEffect = Fx.shootTitan;
            smokeEffect = Fx.shootSmokeTitan;
            hitEffect = Fx.none;
            despawnEffect = Fx.none;
            despawnShake = 0f;
            scaleLife = true;
        }};

        tactical = new NukeBulletType(3f, 0f){{
            blastRadius = 15f * 8f;      // 15 tiles
            blastDamage = 900f;
            falloutMult = 1.4f;
            falloutTime = 60f * 55f;
            shakeIntensity = 7f;
            fireCount = 22;

            // must cover the Ripple's ~290 range
            lifetime = 100f;
            width = 11f;
            height = 15f;
            backColor = Color.valueOf("6fbf4a");
            frontColor = Color.valueOf("d6ffbe");
            trailColor = Color.valueOf("a6ff7a");
            trailLength = 12;
            trailWidth = 2.6f;
            shootEffect = Fx.shootBig;
            smokeEffect = Fx.shootBigSmoke2;
            hitEffect = Fx.none;
            despawnEffect = Fx.none;
            scaleLife = true;
        }};

        payload = new ContactNukeBulletType(){{
            blastRadius = 17f * 8f;
            blastDamage = 1300f;
            falloutMult = 1.5f;
            falloutTime = 60f * 60f;
            shakeIntensity = 9f;
            fireCount = 28;
            killShooter = true;
        }};

        charge = new ContactNukeBulletType(){{
            blastRadius = 22f * 8f;
            blastDamage = 1800f;
            falloutMult = 1.6f;
            falloutTime = 60f * 90f;
            shakeIntensity = 12f;
            fireCount = 40;
        }};
    }

    /** exposed so the charge block can fire without owning a bullet type */
    public static BulletType chargeBullet(){
        return charge;
    }
}
