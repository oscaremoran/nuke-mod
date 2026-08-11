package fission;

import mindustry.entities.bullet.ArtilleryBulletType;
import mindustry.gen.Bullet;

/**
 * An artillery shell that detonates where it lands.
 *
 * Artillery bullets do not collide in flight, so {@code despawned} is the single
 * point of impact - no risk of the payload going off twice.
 */
public class NukeBulletType extends ArtilleryBulletType{
    public float blastRadius = 200f;
    public float blastDamage = 2200f;
    public float falloutMult = 1.6f;
    public float falloutTime = 60f * 90f;
    public float shakeIntensity = 14f;
    public int fireCount = 55;

    public NukeBulletType(float speed, float damage){
        super(speed, damage);
    }

    @Override
    public void despawned(Bullet b){
        super.despawned(b);
        Nuke.detonate(b.x, b.y, blastRadius, blastDamage, falloutMult, falloutTime, shakeIntensity, fireCount);
    }
}
