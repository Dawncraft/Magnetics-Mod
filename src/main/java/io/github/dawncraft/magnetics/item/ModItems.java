package io.github.dawncraft.magnetics.item;

import java.util.function.Supplier;

import io.github.dawncraft.magnetics.ConfigLoader;
import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.api.item.ItemArmorSuit;
import io.github.dawncraft.magnetics.block.ModBlocks;
import io.github.dawncraft.magnetics.client.renderer.tileentity.ModTileEntityItemStackRenderer;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.LazyValue;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Register mod items.
 *
 * @author QingChenW
 */
public final class ModItems
{
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MagneticsMod.MODID);

    public static final IItemTier MAGNET_TOOL = new MagnetItemTier(2, 285, 6.0F, 2.0F, 11, () -> Ingredient.of(ModItems.MAGNET_INGOT.get()));
    public static final IArmorMaterial MAGNET_ARMOR = new MagnetArmorMaterial(MagneticsMod.MODID + ":magnet", 17, new int[] { 1, 5, 4, 2 }, 11, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F, () -> Ingredient.of(ModItems.MAGNET_INGOT.get()));

    // Block items
    public static final RegistryObject<Item> MAGNET_ORE = ITEMS.register("magnet_ore",
            () -> new BlockItem(ModBlocks.MAGNET_ORE.get(), props(ItemGroup.TAB_BUILDING_BLOCKS)));
    public static final RegistryObject<Item> MAGNET_BLOCK = ITEMS.register("magnet_block",
            () -> new BlockItem(ModBlocks.MAGNET_BLOCK.get(), props(ItemGroup.TAB_BUILDING_BLOCKS)));
    public static final RegistryObject<Item> MAGNET_CHEST = ITEMS.register("magnet_chest",
            () -> new BlockItem(ModBlocks.MAGNET_CHEST.get(), props(ItemGroup.TAB_DECORATIONS).setISTER(() -> ModTileEntityItemStackRenderer::new)));
    public static final RegistryObject<Item> MAGNET_RAIL = ITEMS.register("magnet_rail",
            () -> new BlockItem(ModBlocks.MAGNET_RAIL.get(), props(ItemGroup.TAB_TRANSPORTATION)));
    public static final RegistryObject<Item> LIGHTNING_ARRESTER = ITEMS.register("lightning_arrester",
            () -> new BlockItem(ModBlocks.LIGHTNING_ARRESTER.get(), props(ItemGroup.TAB_DECORATIONS)));
    public static final RegistryObject<Item> POS_TERMINAL = ITEMS.register("pos_terminal",
            () -> new BlockItem(ModBlocks.POS_TERMINAL.get(), props(ItemGroup.TAB_REDSTONE)));

    // Redstone
    public static final RegistryObject<Item> MAGNET_DOOR = ITEMS.register("magnet_door",
            () -> new ItemMagnetDoor(props(ItemGroup.TAB_REDSTONE)));
    public static final RegistryObject<Item> MAGNET_CARD = ITEMS.register("magnet_card",
            () -> new ItemMagnetCard(props(ItemGroup.TAB_REDSTONE)));

    // Materials
    public static final RegistryObject<Item> MAGNET = ITEMS.register("magnet",
            () -> new Item(props(ItemGroup.TAB_MATERIALS)));
    public static final RegistryObject<Item> MAGNET_INGOT = ITEMS.register("magnet_ingot",
            () -> new Item(props(ItemGroup.TAB_MATERIALS)));
    public static final RegistryObject<Item> MAGNET_BALL = ITEMS.register("magnet_ball",
            () -> new ItemMagnetBall(props(ItemGroup.TAB_MISC)));

    // Tools
    public static final RegistryObject<Item> MAGNET_AXE = ITEMS.register("magnet_axe",
            () -> new AxeItem(MAGNET_TOOL, 5.0F, -3.2F, props(ItemGroup.TAB_TOOLS)));
    public static final RegistryObject<Item> MAGNET_PICKAXE = ITEMS.register("magnet_pickaxe",
            () -> new PickaxeItem(MAGNET_TOOL, 1, -2.8F, props(ItemGroup.TAB_TOOLS)));
    public static final RegistryObject<Item> MAGNET_SHOVEL = ITEMS.register("magnet_shovel",
            () -> new ShovelItem(MAGNET_TOOL, 1.5F, -3.0F, props(ItemGroup.TAB_TOOLS)));
    public static final RegistryObject<Item> MAGNET_HOE = ITEMS.register("magnet_hoe",
            () -> new HoeItem(MAGNET_TOOL, -2, -1.0F, props(ItemGroup.TAB_TOOLS)));

    // Combat
    public static final RegistryObject<Item> MAGNET_SWORD = ITEMS.register("magnet_sword",
            () -> new ItemMagnetSword(MAGNET_TOOL, 3, -2.4F, props(ItemGroup.TAB_COMBAT)));
    public static final RegistryObject<Item> MAGNET_WAND = ITEMS.register("magnet_wand",
            () -> new ItemMagnetWand(MAGNET_TOOL, props(ItemGroup.TAB_COMBAT)));
    public static final RegistryObject<Item> MAGNET_HELMET = ITEMS.register("magnet_helmet",
            () -> new ItemArmorSuit(MAGNET_ARMOR, EquipmentSlotType.HEAD, props(ItemGroup.TAB_COMBAT)));
    public static final RegistryObject<Item> MAGNET_CHESTPLATE = ITEMS.register("magnet_chestplate",
            () -> new ItemArmorSuit(MAGNET_ARMOR, EquipmentSlotType.CHEST, props(ItemGroup.TAB_COMBAT)));
    public static final RegistryObject<Item> MAGNET_LEGGINGS = ITEMS.register("magnet_leggings",
            () -> new ItemArmorSuit(MAGNET_ARMOR, EquipmentSlotType.LEGS, props(ItemGroup.TAB_COMBAT)));
    public static final RegistryObject<Item> MAGNET_BOOTS = ITEMS.register("magnet_boots",
            () -> new ItemArmorSuit(MAGNET_ARMOR, EquipmentSlotType.FEET, props(ItemGroup.TAB_COMBAT)));

    private static Item.Properties props(ItemGroup fallbackTab)
    {
        return new Item.Properties().tab(ConfigLoader.useSeparateCreativeTab() ? ModCreativeTabs.MAGNETICS : fallbackTab);
    }

    private static class MagnetItemTier implements IItemTier
    {
        private final int level;
        private final int uses;
        private final float speed;
        private final float damage;
        private final int enchantmentValue;
        private final LazyValue<Ingredient> repairIngredient;

        public MagnetItemTier(int level, int uses, float speed, float damage, int enchantmentValue, Supplier<Ingredient> repairIngredient)
        {
            this.level = level;
            this.uses = uses;
            this.speed = speed;
            this.damage = damage;
            this.enchantmentValue = enchantmentValue;
            this.repairIngredient = new LazyValue<>(repairIngredient);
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

    private static class MagnetArmorMaterial implements IArmorMaterial
    {
        private static final int[] HEALTH_PER_SLOT = new int[] { 13, 15, 16, 11 };

        private final String name;
        private final int durabilityMultiplier;
        private final int[] slotProtections;
        private final int enchantmentValue;
        private final SoundEvent sound;
        private final float toughness;
        private final float knockbackResistance;
        private final LazyValue<Ingredient> repairIngredient;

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
            this.repairIngredient = new LazyValue<>(repairIngredient);
        }

        @Override
        public int getDurabilityForSlot(EquipmentSlotType slot)
        {
            return HEALTH_PER_SLOT[slot.getIndex()] * this.durabilityMultiplier;
        }

        @Override
        public int getDefenseForSlot(EquipmentSlotType slot)
        {
            return this.slotProtections[slot.getIndex()];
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
        @OnlyIn(Dist.CLIENT)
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
