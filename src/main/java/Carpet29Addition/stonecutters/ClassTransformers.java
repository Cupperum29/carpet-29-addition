package Carpet29Addition.stonecutters;

import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >= 1.21.11
import net.minecraft.resources.Identifier;
//? else
//import net.minecraft.resources.ResourceLocation;

public class ClassTransformers
{
    //? if >= 1.21.11
    public static Identifier itemInputToIdentifier(ItemInput itemId)
    //? else
    //public static ResourceLocation itemInputToIdentifier(ItemInput itemId)
    {
        //? if > 1.21.11
        return BuiltInRegistries.ITEM.getKey(itemId.item().value());
        //? else
        //return BuiltInRegistries.ITEM.getKey(itemId.getItem());
    }
}
