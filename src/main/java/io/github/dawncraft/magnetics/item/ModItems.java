package io.github.dawncraft.magnetics.item;

import java.util.function.Consumer;
import java.util.function.Supplier;

import com.google.common.base.Suppliers;

import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.api.item.ItemArmorSuit;
import io.github.dawncraft.magnetics.block.ModBlocks;
import io.github.dawncraft.magnetics.client.renderer.tileentity.ModTileEntityItemStackRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Register mod items.
 *
 * @author QingChenW
 */
public final class ModItems
{
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MagneticsMod.MODID);

    public static final Tier MAGNET_TOOL = new MagnetItemTier(2, 285, 6.0F, 2.0F, 11, () -> Ingredient.of(ModItems.MAGNET_INGOT.get()));
    public static final ArmorMaterial MAGNET_ARMOR = new MagnetArmorMaterial(MagneticsMod.MODID + ":magnet", 17, new int[] { 1, 5, 4, 2 }, 11, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F, () -> Ingredient.of(ModItems.MAGNET_INGOT.get()));

    // Block items
    public static final RegistryObject<Item> MAGNET_ORE = ITEMS.register("magnet_ore",
            () -> new BlockItem(ModBlocks.MAGNET_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_BLOCK = ITEMS.register("magnet_block",
            () -> new BlockItem(ModBlocks.MAGNET_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_CHEST = ITEMS.register("magnet_chest",
            () -> new BlockItem(ModBlocks.MAGNET_CHEST.get(), new Item.Properties())
            {
                @Override
                public void initializeClient(Consumer<IClientItemExtensions> consumer)
                {
                    consumer.accept(new IClientItemExtensions()
                    {
                        @Override
                        public BlockEntityWithoutLevelRenderer getCustomRenderer()
                        {
                            return ModTileEntityItemStackRenderer.getInstance();
                        }
                    });
                }
            });
    public static final RegistryObject<Item> MAGNET_RAIL = ITEMS.register("magnet_rail",
            () -> new BlockItem(ModBlocks.MAGNET_RAIL.get(), new Item.Properties()));
    public static final RegistryObject<Item> LIGHTNING_ARRESTER = ITEMS.register("lightning_arrester",
            () -> new BlockItem(ModBlocks.LIGHTNING_ARRESTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> POS_TERMINAL = ITEMS.register("pos_terminal",
            () -> new BlockItem(ModBlocks.POS_TERMINAL.get(), new Item.Properties()));

    // Redstone
    public static final RegistryObject<Item> MAGNET_DOOR = ITEMS.register("magnet_door",
            () -> new ItemMagnetDoor(new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_CARD = ITEMS.register("magnet_card",
            () -> new ItemMagnetCard(new Item.Properties()));

    // Materials
    public static final RegistryObject<Item> MAGNET = ITEMS.register("magnet",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_INGOT = ITEMS.register("magnet_ingot",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_BALL = ITEMS.register("magnet_ball",
            () -> new ItemMagnetBall(new Item.Properties()));

    // Tools
    public static final RegistryObject<Item> MAGNET_AXE = ITEMS.register("magnet_axe",
            () -> new AxeItem(MAGNET_TOOL, 5.0F, -3.2F, new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_PICKAXE = ITEMS.register("magnet_pickaxe",
            () -> new PickaxeItem(MAGNET_TOOL, 1, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_SHOVEL = ITEMS.register("magnet_shovel",
            () -> new ShovelItem(MAGNET_TOOL, 1.5F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_HOE = ITEMS.register("magnet_hoe",
            () -> new HoeItem(MAGNET_TOOL, -2, -1.0F, new Item.Properties()));

    // Combat
    public static final RegistryObject<Item> MAGNET_SWORD = ITEMS.register("magnet_sword",
            () -> new ItemMagnetSword(MAGNET_TOOL, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_WAND = ITEMS.register("magnet_wand",
            () -> new ItemMagnetWand(MAGNET_TOOL, new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_HELMET = ITEMS.register("magnet_helmet",
            () -> new ItemArmorSuit(MAGNET_ARMOR, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_CHESTPLATE = ITEMS.register("magnet_chestplate",
            () -> new ItemArmorSuit(MAGNET_ARMOR, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_LEGGINGS = ITEMS.register("magnet_leggings",
            () -> new ItemArmorSuit(MAGNET_ARMOR, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> MAGNET_BOOTS = ITEMS.register("magnet_boots",
            () -> new ItemArmorSuit(MAGNET_ARMOR, ArmorItem.Type.BOOTS, new Item.Properties()));

    private static class MagnetItemTier implements Tier
    {
        private final int level;
        private final int uses;
        private final float speed;
        private final float damage;
        private final int enchantmentValue;
        private final Supplier<Ingredient> repairIngredient;

        public MagnetItemTier(int level, int uses, float speed, float damage, int enchantmentValue, Supplier<Ingredient> repairIngredient)
        {
            this.level = level;
            this.uses = uses;
            this.speed = speed;
            this.damage = damage;
            this.enchantmentValue = enchantmentValue;
            this.repairIngredient = Suppliers.memoize(repairIngredient::get);
        }

        @Override
        public int getUses()
        {
            return this.uses;
        }

        @Override
        public float getSpeed()
        {
            return this.speed;
        }

        @Override
        public float getAttackDamageBonus()
        {
            return this.damage;
        }

        @Override
        public int getLevel()
        {
            return this.level;
        }

        @Override
        public int getEnchantmentValue()
        {
            return this.enchantmentValue;
        }

        @Override
        public Ingredient getRepairIngredient()
        {
            return this.repairIngredient.get();
        }
    }

    private static class MagnetArmorMaterial implements ArmorMaterial
    {
        // Indexed by EquipmentSlot.getIndex(): FEET=0, LEGS=1, CHEST=2, HEAD=3
        private static final int[] HEALTH_PER_SLOT = new int[] { 13, 15, 16, 11 };

        private final String name;
        private final int durabilityMultiplier;
        private final int[] slotProtections;
        private final int enchantmentValue;
        private final SoundEvent sound;
        private final float toughness;
        private final float knockbackResistance;
        private final Supplier<Ingredient> repairIngredient;

        public MagnetArmorMaterial(String name, int durabilityMultiplier, int[] slotProtections, int enchantmentValue,
                SoundEvent sound, float toughness, float knockbackResistance, Supplier<Ingredient> repairIngredient)
        {
            this.name = name;
            this.durabilityMultiplier = durabilityMultiplier;
            this.slotProtections = slotProtections;
            this.enchantmentValue = enchantmentValue;
            this.sound = sound;
            this.toughness = toughness;
            this.knockbackResistance = knockbackResistance;
            this.repairIngredient = Suppliers.memoize(repairIngredient::get);
        }

        @Override
        public int getDurabilityForType(ArmorItem.Type type)
        {
            return HEALTH_PER_SLOT[type.getSlot().getIndex()] * this.durabilityMultiplier;
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type)
        {
            return this.slotProtections[type.getSlot().getIndex()];
        }

        @Override
        public int getEnchantmentValue()
        {
            return this.enchantmentValue;
        }

        @Override
        public SoundEvent getEquipSound()
        {
            return this.sound;
        }

        @Override
        public Ingredient getRepairIngredient()
        {
            return this.repairIngredient.get();
        }

        @Override
        public String getName()
        {
            return this.name;
        }

        @Override
        public float getToughness()
        {
            return this.toughness;
        }

        @Override
        public float getKnockbackResistance()
        {
            return this.knockbackResistance;
        }
    }
}
