package fission;

import arc.util.Log;
import mindustry.mod.Mod;

public class FissionMod extends Mod{

    @Override
    public void init(){
        // runs after the world/renderer exist, which the fallout overlay needs
        Fallout.init();
        Log.info("[fission] loaded");
    }

    @Override
    public void loadContent(){
        // order matters: units must exist before blocks, since the Nimbus
        // Factory references the unit in its build plans
        FissionItems.load();
        FissionStatus.load();
        FissionBullets.load();
        FissionUnits.load();
        FissionBlocks.load();
        FissionTech.load();
    }
}
