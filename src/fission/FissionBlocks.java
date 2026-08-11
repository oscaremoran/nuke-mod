package fission;

import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Sounds;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.environment.OreBlock;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.blocks.units.UnitFactory;
import mindustry.world.meta.BuildVisibility;

public class FissionBlocks{
    public static Block oreUranium, uraniumExtractor, enrichmentCentrifuge,
        fissionSilo, nimbusFactory, detonator;

    public static void load(){

        // ---------------------------------------------------------- resource

        // Placeable in the map editor. Campaign maps have no uranium seams, so
        // the extractor below is the path that works in an existing save.
        oreUranium = new OreBlock("ore-uranium", FissionItems.uranium){{
            oreDefault = false;
            variants = 3;
        }};

        // ---------------------------------------------------------- refining

        // Copper only, deliberately: this is the block that *produces* uranium,
        // so it cannot cost uranium without being unbuildable on a fresh map.
        uraniumExtractor = new GenericCrafter("uranium-extractor"){{
            requirements(Category.crafting, ItemStack.with(Items.copper, 250));

            outputItem = new ItemStack(FissionItems.uranium, 1);
            craftTime = 90f;
            size = 2;
            hasPower = true;
            hasLiquids = false;
            craftEffect = FissionFx.enrich;
            itemCapacity = 20;

            consumeItems(ItemStack.with(Items.thorium, 2, Items.sand, 4));
            consumePower(2.6f);
        }};

        enrichmentCentrifuge = new GenericCrafter("enrichment-centrifuge"){{
            requirements(Category.crafting, ItemStack.with(
                Items.copper, 400, FissionItems.uranium, 80));

            outputItem = new ItemStack(FissionItems.fissile, 1);
            craftTime = 60f * 4f;
            size = 3;
            hasPower = true;
            hasLiquids = true;
            craftEffect = FissionFx.enrich;
            updateEffect = FissionFx.enrich;
            updateEffectChance = 0.03f;
            itemCapacity = 24;

            consumeItems(ItemStack.with(FissionItems.uranium, 6, Items.graphite, 2));
            consumeLiquid(Liquids.cryofluid, 0.18f);
            consumePower(9f);
        }};

        // ---------------------------------------------------------- delivery

        fissionSilo = new ItemTurret("fission-silo"){{
            requirements(Category.turret, ItemStack.with(
                Items.copper, 900, FissionItems.uranium, 250, FissionItems.fissile, 60));

            ammo(FissionItems.fissile, FissionBullets.strategic);

            size = 5;
            scaledHealth = 240;
            range = 400f;                 // 50 tiles - was 82, well outside most base footprints
            reload = 60f * 24f;           // one shot every 24 seconds
            maxAmmo = 12;
            ammoPerShot = 4;
            inaccuracy = 2f;
            shootCone = 2f;
            rotateSpeed = 0.7f;
            recoil = 5f;
            shake = 7f;
            shootSound = Sounds.shootMissileLong;
            targetAir = false;
            targetGround = true;
            consumePower(5f);             // was 14

            coolantMultiplier = 1.5f;
            consumeCoolant(0.6f);
        }};

        nimbusFactory = new UnitFactory("nimbus-factory"){{
            requirements(Category.units, ItemStack.with(
                Items.copper, 350, FissionItems.uranium, 90, FissionItems.fissile, 20));

            size = 3;
            scaledHealth = 90;
            consumePower(3.5f);
            consumeLiquid(Liquids.cryofluid, 0.12f);

            plans.add(new UnitFactory.UnitPlan(FissionUnits.nimbus, 60f * 45f, ItemStack.with(
                Items.copper, 180, FissionItems.uranium, 60, FissionItems.fissile, 8)));
        }};

        detonator = new DetonatorBlock("detonator"){{
            requirements(Category.effect, ItemStack.with(
                Items.copper, 150, FissionItems.uranium, 40, FissionItems.fissile, 10));

            size = 2;
            scaledHealth = 60;
            buildVisibility = BuildVisibility.shown;

            defaultSeconds = 60;
        }};

        injectVanillaAmmo();
    }

    /**
     * The Ripple already lobs shells over a long arc, so a compact fissile round
     * slots straight into it. Its range is deliberately kept under the Ripple's
     * own so the turret's range is unchanged.
     */
    private static void injectVanillaAmmo(){
        BulletType tactical = FissionBullets.tactical;
        if(Blocks.ripple instanceof ItemTurret turret){
            turret.ammoTypes.put(FissionItems.fissile, tactical);
        }
    }
}
