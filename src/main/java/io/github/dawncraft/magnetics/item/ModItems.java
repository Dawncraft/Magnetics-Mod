package io.github.dawncraft.magnetics.item;

import java.util.EnumMap;
import java.util.List;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.api.item.ItemArmorSuit;
import io.github.dawncraft.magnetics.block.ModBlocks;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Register mod items.
 *
 * @author QingChenW
 */
public final class ModItems
{
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, MagneticsMod.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MagneticsMod.MODID);

    public static final Tier MAGNET_TOOL = new SimpleTier(
            BlockTags.INCORRECT_FOR_IRON_TOOL,
            285,
            6.0F,
            2.0F,
            11,
            () -> Ingredient.of(ModItems.MAGNET_INGOT.get())
    );

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MAGNET_ARMOR = ARMOR_MATERIALS.register("magnet",
            () -> new ArmorMaterial(
                    Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                        map.put(ArmorItem.Type.BOOTS, 1);
                        map.put(ArmorItem.Type.LEGGINGS, 5);
                        map.put(ArmorItem.Type.CHESTPLATE, 4);
                        map.put(ArmorItem.Type.HELMET, 2);
                        map.put(ArmorItem.Type.BODY, 5);
                    }),
                    11,
                    SoundEvents.ARMOR_EQUIP_IRON,
                    () -> Ingredient.of(ModItems.MAGNET_INGOT.get()),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(MagneticsMod.MODID, "magnet"))),
                    0.0F,
                    0.0F
            ));

    // Block items
    public static final DeferredItem<Item> MAGNET_ORE = ITEMS.register("magnet_ore",
            () -> new BlockItem(ModBlocks.MAGNET_ORE.get(), new Item.Properties()));
    public static final DeferredItem<Item> MAGNET_BLOCK = ITEMS.register("magnet_block",
            () -> new BlockItem(ModBlocks.MAGNET_BLOCK.get(), new Item.Properties()));
    public static final DeferredItem<Item> MAGNET_CHEST = ITEMS.register("magnet_chest",
            () -> new BlockItem(ModBlocks.MAGNET_CHEST.get(), new Item.Properties()));
    public static final DeferredItem<Item> MAGNET_RAIL = ITEMS.register("magnet_rail",
            () -> new BlockItem(ModBlocks.MAGNET_RAIL.get(), new Item.Properties()));
    public static final DeferredItem<Item> LIGHTNING_ARRESTER = ITEMS.register("lightning_arrester",
            () -> new BlockItem(ModBlocks.LIGHTNING_ARRESTER.get(), new Item.Properties()));
    public static final DeferredItem<Item> POS_TERMINAL = ITEMS.register("pos_terminal",
            () -> new BlockItem(ModBlocks.POS_TERMINAL.get(), new Item.Properties()));

    // Redstone
    public static final DeferredItem<Item> MAGNET_DOOR = ITEMS.register("magnet_door",
            () -> new ItemMagnetDoor(new Item.Properties()));
    public static final DeferredItem<Item> MAGNET_CARD = ITEMS.register("magnet_card",
            () -> new ItemMagnetCard(new Item.Properties()));

    // Materials
    public static final DeferredItem<Item> MAGNET = ITEMS.register("magnet",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> MAGNET_INGOT = ITEMS.register("magnet_ingot",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> MAGNET_BALL = ITEMS.register("magnet_ball",
            () -> new ItemMagnetBall(new Item.Properties()));

    // Tools
    public static final DeferredItem<Item> MAGNET_AXE = ITEMS.register("magnet_axe",
            () -> new AxeItem(MAGNET_TOOL, new Item.Properties().attributes(AxeItem.createAttributes(MAGNET_TOOL, 5.0F, -3.2F))));
    public static final DeferredItem<Item> MAGNET_PICKAXE = ITEMS.register("magnet_pickaxe",
            () -> new PickaxeItem(MAGNET_TOOL, new Item.Properties().attributes(PickaxeItem.createAttributes(MAGNET_TOOL, 1.0F, -2.8F))));
    public static final DeferredItem<Item> MAGNET_SHOVEL = ITEMS.register("magnet_shovel",
            () -> new ShovelItem(MAGNET_TOOL, new Item.Properties().attributes(ShovelItem.createAttributes(MAGNET_TOOL, 1.5F, -3.0F))));
    public static final DeferredItem<Item> MAGNET_HOE = ITEMS.register("magnet_hoe",
            () -> new HoeItem(MAGNET_TOOL, new Item.Properties().attributes(HoeItem.createAttributes(MAGNET_TOOL, -2.0F, -1.0F))));

    // Combat
    public static final DeferredItem<Item> MAGNET_SWORD = ITEMS.register("magnet_sword",
            () -> new ItemMagnetSword(MAGNET_TOOL, new Item.Properties().attributes(SwordItem.createAttributes(MAGNET_TOOL, 3, -2.4F))));
    public static final DeferredItem<Item> MAGNET_WAND = ITEMS.register("magnet_wand",
            () -> new ItemMagnetWand(MAGNET_TOOL, new Item.Properties().attributes(ItemWand.createAttributes(MAGNET_TOOL))));
    public static final DeferredItem<Item> MAGNET_HELMET = ITEMS.register("magnet_helmet",
            () -> new ItemArmorSuit(MAGNET_ARMOR, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(17))));
    public static final DeferredItem<Item> MAGNET_CHESTPLATE = ITEMS.register("magnet_chestplate",
            () -> new ItemArmorSuit(MAGNET_ARMOR, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(17))));
    public static final DeferredItem<Item> MAGNET_LEGGINGS = ITEMS.register("magnet_leggings",
            () -> new ItemArmorSuit(MAGNET_ARMOR, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(17))));
    public static final DeferredItem<Item> MAGNET_BOOTS = ITEMS.register("magnet_boots",
            () -> new ItemArmorSuit(MAGNET_ARMOR, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(17))));
}
