package fission;

import arc.graphics.Color;
import mindustry.type.Item;

/** The fissile material chain: raw uranium, refined into weapons-grade cores. */
public class FissionItems{
    public static Item uranium, fissile;

    public static void load(){
        uranium = new Item("uranium", Color.valueOf("8fbf6a")){{
            explosiveness = 0.2f;
            radioactivity = 1.4f;
            hardness = 5;
            cost = 1.4f;
        }};

        fissile = new Item("fissile", Color.valueOf("a6ff7a")){{
            explosiveness = 1.1f;
            radioactivity = 3f;
            charge = 0.4f;
            hardness = 6;
            cost = 2.4f;
        }};
    }
}
