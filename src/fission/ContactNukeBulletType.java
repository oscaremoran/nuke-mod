package fission;

import mindustry.content.Fx;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;

/**
 * A payload that goes off exactly where it is released, used by the bomber unit
 * and the emplaced charge. Zero travel: it spawns, despawns on the next tick and
 * detonates in place.
 */
public class ContactNukeBulletType extends BulletType{
    public float blastRadius = 130f;
    public float blastDamage = 1100f;
    public float falloutMult = 1.5f;
    public float falloutTime = 60f * 45f;
    public float shakeIntensity = 8f;
    public int fireCount = 25;

    public ContactNukeBulletType(){
        speed = 0f;
        lifetime = 1f;
        damage = 0f;
        splashDamage = 0f;

        collides = false;
        collidesAir = false;
        collidesGround = false;
        collidesTiles = false;
        absorbable = false;
        reflectable = false;

        hitEffect = Fx.none;
        despawnEffect = Fx.none;
        shootEffect = Fx.none;
        smokeEffect = Fx.none;
    }

    @Override
    public void despawned(Bullet b){
        super.despawned(b);
        Nuke.detonate(b.x, b.y, blastRadius, blastDamage, falloutMult, falloutTime, shakeIntensity, fireCount);
    }
}
