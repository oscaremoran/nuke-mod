package fission;

import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.TechTree.TechNode;
import mindustry.type.ItemStack;

/**
 * Hangs the whole chain off the Thorium Reactor, which is the point in the
 * vanilla tree where the player is already handling thorium at scale.
 */
public class FissionTech{

    public static void load(){
        TechNode root = Blocks.thoriumReactor.techNode;
        if(root == null) return;

        TechNode extractor = new TechNode(root, FissionBlocks.uraniumExtractor,
            ItemStack.with(Items.thorium, 600, Items.titanium, 400));

        new TechNode(extractor, FissionItems.uranium,
            ItemStack.with(Items.thorium, 200));

        TechNode centrifuge = new TechNode(extractor, FissionBlocks.enrichmentCentrifuge,
            ItemStack.with(FissionItems.uranium, 400, Items.surgeAlloy, 250));

        new TechNode(centrifuge, FissionItems.fissile,
            ItemStack.with(FissionItems.uranium, 300));

        TechNode silo = new TechNode(centrifuge, FissionBlocks.fissionSilo,
            ItemStack.with(FissionItems.fissile, 350, Items.phaseFabric, 300, Items.surgeAlloy, 400));

        new TechNode(silo, FissionBlocks.detonator,
            ItemStack.with(FissionItems.fissile, 120, Items.plastanium, 200));

        TechNode factory = new TechNode(centrifuge, FissionBlocks.nimbusFactory,
            ItemStack.with(FissionItems.uranium, 250, FissionItems.fissile, 80));

        new TechNode(factory, FissionUnits.nimbus,
            ItemStack.with(FissionItems.fissile, 120, FissionItems.uranium, 200));
    }
}
