package eu.pb4.polyfactory.datagen;

import com.mojang.datafixers.util.Pair;
import eu.pb4.factorytools.api.recipe.CountedIngredient;
import eu.pb4.factorytools.api.recipe.OutputStack;
import eu.pb4.polyfactory.block.BlockHeat;
import eu.pb4.polyfactory.fluid.*;
import eu.pb4.polyfactory.item.FactoryDataComponents;
import eu.pb4.polyfactory.item.FactoryItemTags;
import eu.pb4.polyfactory.item.FactoryItems;
import eu.pb4.polyfactory.item.tool.SpoutMolds;
import eu.pb4.polyfactory.item.util.ColoredItem;
import eu.pb4.polyfactory.mixin.ShapedRecipeBuilderAccessor;
import eu.pb4.polyfactory.other.FactoryRegistries;
import eu.pb4.polyfactory.other.FactorySoundEvents;
import eu.pb4.polyfactory.recipe.*;
import eu.pb4.polyfactory.recipe.casting.SimpleCastingRecipe;
import eu.pb4.polyfactory.recipe.casting.SimpleCauldronCastingRecipe;
import eu.pb4.polyfactory.recipe.drain.ContainerEmptyDrainRecipe;
import eu.pb4.polyfactory.recipe.drain.PotionAddDrainRecipe;
import eu.pb4.polyfactory.recipe.drain.PotionRemoveDrainRecipe;
import eu.pb4.polyfactory.recipe.drain.SimpleDrainRecipe;
import eu.pb4.polyfactory.recipe.fermenting.SimpleFermentingRecipe;
import eu.pb4.polyfactory.recipe.fluid.RemovingFluidInteractionRecipe;
import eu.pb4.polyfactory.recipe.fluid.SimpleFluidInteractionRecipe;
import eu.pb4.polyfactory.recipe.fluid.effects.ExplodeFluidInteractionEffect;
import eu.pb4.polyfactory.recipe.fluid.effects.FluidInteractionEffect;
import eu.pb4.polyfactory.recipe.grinding.SimpleGrindingRecipe;
import eu.pb4.polyfactory.recipe.input.FluidInputStack;
import eu.pb4.polyfactory.recipe.mixing.*;
import eu.pb4.polyfactory.recipe.press.FillSprayCanPressRecipe;
import eu.pb4.polyfactory.recipe.press.GenericPressRecipe;
import eu.pb4.polyfactory.recipe.sawmill.SimpleSawmillRecipe;
import eu.pb4.polyfactory.recipe.smeltery.SimpleSmelteryRecipe;
import eu.pb4.polyfactory.recipe.spout.ContainerFillSpoutRecipe;
import eu.pb4.polyfactory.recipe.spout.PotionSpoutRecipe;
import eu.pb4.polyfactory.recipe.spout.RepairSpoutRecipe;
import eu.pb4.polyfactory.recipe.spout.SimpleSpoutRecipe;
import eu.pb4.polyfactory.recipe.trommel.SimpleTrommelRecipe;
import eu.pb4.polyfactory.util.DyeColorExtra;
import eu.pb4.polyfactory.util.WoodTypeValues;
import eu.pb4.polyfactory.util.WoodUtil;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.state.properties.WoodType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static eu.pb4.polyfactory.util.FactoryUtil.recipeKey;

class RecipesProvider extends FabricRecipeProvider {
    public RecipesProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }


    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        return new RecipeProvider(recipes, advancements) {
            @Override
            public void buildRecipes() {
                var itemWrap = this.output.lookup(Registries.ITEM);

                nineBlockStorageRecipes(RecipeCategory.MISC, FactoryItems.STEEL_INGOT, RecipeCategory.MISC, FactoryItems.STEEL_BLOCK, "steel_block", null, "steel_ingot_from_block", null);

                //noinspection unchecked
                var dyes = (List<DyeItem>) (Object) Items.DYE.asList();

                this.shapeless(RecipeCategory.TOOLS, FactoryItems.STEEL_ALLOY_MIXTURE)
                        .requires(Items.IRON_INGOT, 2).requires(FactoryItems.COAL_DUST).requires(Items.REDSTONE)
                        .unlockedBy("get_iron", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.STEEL_BUTTON)
                        .pattern("##")
                        .pattern("##")
                        .define('#', FactoryItems.STEEL_NUGGET)
                        .unlockedBy("get_s", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                SimpleCookingRecipeBuilder.smelting(
                                Ingredient.of(FactoryItems.STEEL_ALLOY_MIXTURE), RecipeCategory.MISC, CookingBookCategory.MISC, FactoryItems.STEEL_INGOT, 0.4f, 80)
                        .unlockedBy("get_steel_mixture", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_ALLOY_MIXTURE))
                        .save(output);

                SimpleCookingRecipeBuilder.blasting(
                                Ingredient.of(FactoryItems.STEEL_ALLOY_MIXTURE), RecipeCategory.MISC, CookingBookCategory.MISC, FactoryItems.STEEL_INGOT, 0.4f, 40)
                        .unlockedBy("get_steel_mixture", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_ALLOY_MIXTURE))
                        .save(output, recipeKey("steel_ingot_blasting"));

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.METAL_GRID, 1)
                        .pattern(" w ")
                        .pattern("www")
                        .pattern(" w ")
                        .define('w', Items.IRON_BARS)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.GRINDER, 1)
                        .pattern(" i ")
                        .pattern("www")
                        .pattern("ppp")
                        .define('i', Items.STONE_SLAB)
                        .define('w', Items.SMOOTH_STONE_SLAB)
                        .define('p', ItemTags.PLANKS)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.TROMMEL, 1)
                        .pattern("sgs")
                        .pattern("scs")
                        .pattern("wsw")
                        .define('w', Items.SMOOTH_STONE_SLAB)
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('g', FactoryItems.STEEL_MACHINE_GEARBOX)
                        .define('c', FactoryItems.METAL_GRID)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.SAWMILL, 1)
                        .pattern(" i ")
                        .pattern("sas")
                        .pattern("pwp")
                        .define('i', Items.IRON_INGOT)
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('a', FactoryItems.AXLE)
                        .define('w', Items.SMOOTH_STONE)
                        .define('p', ItemTags.PLANKS)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.STEEL_MACHINE_GEARBOX, 1)
                        .pattern("sss")
                        .pattern("g g")
                        .pattern("s s")
                        .define('s', FactoryItems.STEEL_INGOT)
                        .define('g', FactoryItems.STEEL_GEAR)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);


                this.shaped(RecipeCategory.REDSTONE, FactoryItems.MIXER, 1)
                        .pattern("g")
                        .pattern("i")
                        .pattern("c")
                        .define('i', Items.IRON_SHOVEL)
                        .define('c', Items.CAULDRON)
                        .define('g', FactoryItems.STEEL_MACHINE_GEARBOX)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.FERMENTER, 1)
                        .pattern(" g ")
                        .pattern("sbs")
                        .pattern(" s ")
                        .define('s', Items.SMOOTH_STONE_SLAB)
                        .define('b', Items.BARREL)
                        .define('g', FactoryItems.STEEL_MACHINE_GEARBOX)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.CABLE, 8)
                        .pattern("iii")
                        .pattern("ccc")
                        .pattern("iii")
                        .define('i', FactoryItems.TREATED_DRIED_KELP)
                        .define('c', Items.COPPER_INGOT)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.TREATED_DRIED_KELP))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.GATED_CABLE, 1)
                        .pattern("rsr")
                        .pattern("cxc")
                        .pattern("rsr")
                        .define('s', Items.SMOOTH_STONE_SLAB)
                        .define('x', Items.COPPER_INGOT)
                        .define('r', Items.REDSTONE)
                        .define('c', FactoryItems.CABLE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.CABLE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.PRESS, 1)
                        .pattern(" g ")
                        .pattern("sis")
                        .pattern("wcw")
                        .define('i', Items.ANVIL)
                        .define('c', Items.SMOOTH_STONE)
                        .define('s', FactoryItems.STEEL_INGOT)
                        .define('w', ItemTags.PLANKS)
                        .define('g', FactoryItems.STEEL_MACHINE_GEARBOX)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.MINER, 1)
                        .pattern(" i ")
                        .pattern("wsw")
                        .pattern("waw")
                        .define('i', Items.IRON_INGOT).define('s', FactoryItems.STEEL_GEAR)
                        .define('w', FactoryItems.STEEL_PLATE).define('a', FactoryItems.AXLE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.PLACER, 1)
                        .pattern("wsw")
                        .pattern("gig")
                        .pattern("waw")
                        .define('i', FactoryItems.INTEGRATED_CIRCUIT)
                        .define('s', FactoryItems.STEEL_GEAR)
                        .define('g', Items.GOLD_BLOCK)
                        .define('w', FactoryItems.STEEL_PLATE).define('a', FactoryItems.MINER)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);


                this.shaped(RecipeCategory.REDSTONE, FactoryItems.STEAM_ENGINE, 1)
                        .pattern("www")
                        .pattern("wbw")
                        .pattern("aaa")
                        .define('b', Items.BLAST_FURNACE)
                        .define('w', FactoryItems.STEEL_PLATE).define('a', Items.DEEPSLATE_BRICKS)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.DIESEL_ENGINE, 1)
                        .pattern("wpw")
                        .pattern("abc")
                        .pattern("wpw")
                        .define('p', Items.PISTON)
                        .define('b', Items.BLAST_FURNACE)
                        .define('w', FactoryItems.STEEL_PLATE)
                        .define('a', FactoryItems.AXLE)
                        .define('c', FactoryItems.PIPE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);


                this.shaped(RecipeCategory.REDSTONE, FactoryItems.EJECTOR, 1)
                        .pattern("iii")
                        .pattern("wgw")
                        .pattern("waw")
                        .define('i', FactoryItems.WOODEN_PLATE)
                        .define('g', FactoryItems.STEEL_GEAR)
                        .define('w', FactoryItems.STEEL_PLATE).define('a', FactoryItems.AXLE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.FAN, 1)
                        .pattern("iii")
                        .pattern("wsw")
                        .pattern("waw")
                        .define('i', Items.IRON_BARS).define('s', Items.IRON_INGOT)
                        .define('w', FactoryItems.STEEL_PLATE).define('a', FactoryItems.AXLE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);


                this.shaped(RecipeCategory.REDSTONE, FactoryItems.CRAFTER, 1)
                        .pattern("iai")
                        .pattern("wsw")
                        .pattern("www")
                        .define('i', FactoryItems.STEEL_GEAR).define('s', Items.CRAFTING_TABLE)
                        .define('w', FactoryItems.STEEL_PLATE).define('a', FactoryItems.AXLE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);


                this.shaped(RecipeCategory.REDSTONE, FactoryItems.TURNTABLE, 1)
                        .pattern("-")
                        .pattern("i")
                        .define('-', ItemTags.WOODEN_SLABS)
                        .define('i', FactoryItems.AXLE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shapeless(RecipeCategory.MISC, FactoryItems.WORKBENCH, 1)
                        .requires(Items.CRAFTING_TABLE)
                        .requires(FactoryItems.WOODEN_PLATE)
                        .unlockedBy("get_plate", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.WOODEN_PLATE))
                        .save(output);

                this.shapeless(RecipeCategory.MISC, FactoryItems.BLUEPRINT_WORKBENCH, 1)
                        .requires(Items.DYE.blue())
                        .requires(Items.PAPER)
                        .requires(FactoryItems.WORKBENCH)
                        .unlockedBy("get_plate", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.WOODEN_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.MISC, FactoryItems.MOLDMAKING_TABLE, 1)
                        .pattern(" i ")
                        .pattern("pPp")
                        .define('p', FactoryItems.WOODEN_PLATE)
                        .define('P', ItemTags.PLANKS)
                        .define('i', Items.COPPER_INGOT)
                        .unlockedBy("get_plate", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.WOODEN_PLATE))
                        .save(output);

                this.spoutAndCasting("moldmaking_table", Items.CRAFTING_TABLE, FactoryFluids.COPPER.ofIngot(), FactoryItems.MOLDMAKING_TABLE, SoundEvents.FIRE_EXTINGUISH, 40, 40);


                this.shaped(RecipeCategory.REDSTONE, FactoryItems.PIPE, 3)
                        .pattern("ppp")
                        .pattern("i i")
                        .pattern("ppp")
                        .define('p', FactoryItems.COPPER_PLATE)
                        .define('i', Items.COPPER_INGOT)
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COPPER_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.FILTERED_PIPE, 1)
                        .pattern(" w ")
                        .pattern("pgp")
                        .pattern(" w ")
                        .define('p', FactoryItems.PIPE)
                        .define('w', FactoryItems.STEEL_PLATE)
                        .define('g', FactoryItems.TREATED_DRIED_KELP)
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.PIPE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.REDSTONE_VALVE_PIPE, 1)
                        .pattern("rsr")
                        .pattern("pwp")
                        .pattern("rsr")
                        .define('p', FactoryItems.PIPE)
                        .define('w', FactoryItems.STEEL_PLATE)
                        .define('s', Items.SMOOTH_STONE_SLAB)
                        .define('r', Items.REDSTONE)
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.PIPE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.SMART_VALVE_PIPE, 1)
                        .pattern(" c ")
                        .pattern("sps")
                        .pattern(" r ")
                        .define('p', FactoryItems.REDSTONE_VALVE_PIPE)
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('c', FactoryItems.CABLE)
                        .define('r', FactoryItems.REDSTONE_CHIP)
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.PIPE))
                        .save(output);



                this.shaped(RecipeCategory.REDSTONE, FactoryItems.DRAIN, 1)
                        .pattern("pip")
                        .pattern("p p")
                        .pattern("ppp")
                        .define('p', FactoryItems.COPPER_PLATE)
                        .define('i', Items.IRON_INGOT)
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COPPER_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.MECHANICAL_DRAIN, 1)
                        .pattern("s")
                        .pattern("a")
                        .pattern("d")
                        .define('d', FactoryItems.DRAIN)
                        .define('s', FactoryItems.STEEL_MACHINE_GEARBOX)
                        .define('a', FactoryItems.AXLE)
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.DRAIN))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.MECHANICAL_SPOUT, 1)
                        .pattern(" s ")
                        .pattern("cac")
                        .pattern("pdp")
                        .define('d', Items.SMOOTH_STONE)
                        .define('p', ItemTags.PLANKS)
                        .define('s', FactoryItems.STEEL_MACHINE_GEARBOX)
                        .define('a', FactoryItems.PIPE)
                        .define('c', FactoryItems.COPPER_PLATE)
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COPPER_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.PORTABLE_FLUID_TANK, 1)
                        .pattern("p")
                        .pattern("t")
                        .pattern("p")
                        .define('p', FactoryItems.COPPER_PLATE)
                        .define('t', FactoryItems.FLUID_TANK)
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COPPER_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.CANISTER, 1)
                        .pattern("p")
                        .pattern("t")
                        .pattern("p")
                        .define('p', FactoryItems.STEEL_PLATE)
                        .define('t', Items.BUCKET)
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.FLUID_TANK, 1)
                        .pattern("pgp")
                        .pattern("gcg")
                        .pattern("pgp")
                        .define('p', FactoryItems.COPPER_PLATE)
                        .define('g', Items.TINTED_GLASS)
                        .define('c', Items.COPPER_BLOCK.weathering().unaffected())
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COPPER_INGOT))
                        .save(output);


                this.shaped(RecipeCategory.REDSTONE, FactoryItems.PUMP, 1)
                        .pattern(" w ")
                        .pattern("pgp")
                        .pattern(" w ")
                        .define('p', FactoryItems.PIPE)
                        .define('w', FactoryItems.WOODEN_PLATE)
                        .define('g', FactoryItems.STEEL_GEAR)
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.PIPE))
                        .save(output);


                this.shaped(RecipeCategory.REDSTONE, FactoryItems.NOZZLE, 1)
                        .pattern(" c ")
                        .pattern("psc")
                        .pattern(" c ")
                        .define('p', FactoryItems.PIPE)
                        .define('c', FactoryItems.COPPER_PLATE)
                        .define('s', FactoryItems.STEEL_PLATE) // replace with something else?
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.PIPE))
                        .save(output);


                this.shaped(RecipeCategory.TOOLS, FactoryItems.PRESSURE_FLUID_GUN, 1)
                        .pattern("ipn")
                        .pattern("sw ")
                        .define('p', FactoryItems.PIPE)
                        .define('n', FactoryItems.NOZZLE)
                        .define('i', Items.NETHERITE_INGOT)
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('w', FactoryItems.WOODEN_PLATE)
                        .unlockedBy("get_copper", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.PIPE))
                        .save(output);

                this.shaped(RecipeCategory.TOOLS, FactoryItems.PORTABLE_DRILL, 1)
                        .pattern("it ")
                        .pattern("tfc")
                        .pattern(" cs")
                        .define('i', FactoryItems.STEEL_INGOT)
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('c', FactoryItems.COPPER_PLATE)
                        .define('t', FactoryItems.TREATED_DRIED_KELP)
                        .define('f', FactoryItems.DIESEL_ENGINE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);


                this.of(output, new RecipeHolder<>(recipeKey("crafting/drill_attachment_equip"), new DrillAttachmentEquipCraftingRecipe()));

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.FUNNEL, 1)
                        .pattern("wp ")
                        .pattern(" o ")
                        .pattern("wp ")
                        .define('p', FactoryItems.WOODEN_PLATE).define('o', ItemTags.WOOL)
                        .define('w', FactoryItems.STEEL_PLATE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.SLOT_AWARE_FUNNEL, 1)
                        .pattern("gcg")
                        .pattern("sfs")
                        .pattern("gsg")
                        .define('c', FactoryItems.REDSTONE_CHIP)
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('f', FactoryItems.FUNNEL)
                        .define('g', Items.GOLD_INGOT)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.SPLITTER, 1)
                        .pattern("sss")
                        .pattern("fxf")
                        .pattern("sss")
                        .define('f', FactoryItems.FUNNEL).define('s', FactoryItems.STEEL_PLATE)
                        .define('x', FactoryItems.REDSTONE_CHIP)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.FUNNEL))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.ITEM_PACKER, 1)
                        .pattern("wsw")
                        .pattern("shs")
                        .pattern("wsw")
                        .define('w', FactoryItems.WOODEN_PLATE).define('s', FactoryItems.STEEL_PLATE)
                        .define('h', Items.HOPPER)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.WOODEN_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.MISC, FactoryItems.CONTAINER, 1)
                        .pattern("www")
                        .pattern("wsw")
                        .pattern("www")
                        .define('w', FactoryItems.WOODEN_PLATE).define('s', FactoryItems.STEEL_INGOT)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.MISC, FactoryItems.ITEM_OUTPUT_BUFFER, 1)
                        .pattern("sws")
                        .pattern("w w")
                        .pattern("sws")
                        .define('w', FactoryItems.WOODEN_PLATE).define('s', FactoryItems.STEEL_PLATE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);


                this.shaped(RecipeCategory.MISC, FactoryItems.DEEP_STORAGE_CONTAINER, 1)
                        .pattern("www")
                        .pattern("wsw")
                        .pattern("www")
                        .define('w', FactoryItems.STEEL_PLATE)
                        .define('s', FactoryItems.STEEL_BLOCK)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.ITEM_FILTER)
                        .pattern(" p ")
                        .pattern("imi")
                        .pattern(" p ")
                        .define('p', FactoryItems.WOODEN_PLATE)
                        .define('m', FactoryItems.STRING_MESH)
                        .define('i', Items.IRON_INGOT)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.WOODEN_PLATE))
                        .save(output);


                this.shaped(RecipeCategory.MISC, FactoryItems.STRING_MESH)
                        .pattern(" s ")
                        .pattern("sss")
                        .pattern(" s ")
                        .define('s', Items.STRING)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(Items.STRING))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.ITEM_COUNTER)
                        .pattern("pqp")
                        .pattern("scs")
                        .pattern("scs")
                        .define('s', FactoryItems.STEEL_PLATE).define('c', Items.COPPER_INGOT).define('p', FactoryItems.WOODEN_PLATE)
                        .define('q', Items.QUARTZ)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.REDSTONE_INPUT)
                        .pattern("r-r")
                        .pattern("srs")
                        .pattern("scs")
                        .define('s', FactoryItems.STEEL_PLATE).define('c', Items.COPPER_INGOT)
                        .define('-', Items.SMOOTH_STONE_SLAB).define('r', Items.REDSTONE)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.REDSTONE_OUTPUT)
                        .pattern("r-r")
                        .pattern("sbs")
                        .pattern("scs")
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('c', Items.COPPER_INGOT)
                        .define('-', Items.SMOOTH_STONE_SLAB)
                        .define('r', Items.REDSTONE)
                        .define('b', Items.REDSTONE_BLOCK)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.SPEAKER)
                        .pattern("c-c")
                        .pattern("sbs")
                        .pattern("scs")
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('c', Items.COPPER_INGOT)
                        .define('-', Items.NOTE_BLOCK)
                        .define('b', FactoryItems.REDSTONE_CHIP)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.RECORD_PLAYER)
                        .pattern("c-c")
                        .pattern("sbs")
                        .pattern("scs")
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('c', Items.COPPER_INGOT)
                        .define('-', Items.JUKEBOX)
                        .define('b', FactoryItems.REDSTONE_CHIP)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);


                this.shaped(RecipeCategory.REDSTONE, FactoryItems.ARITHMETIC_OPERATOR, 1)
                        .pattern("csc")
                        .pattern("s-s")
                        .pattern("cwc")
                        .define('c', Items.COPPER_INGOT)
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('-', FactoryItems.INTEGRATED_CIRCUIT)
                        .define('w', FactoryItems.CABLE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.DATA_COMPARATOR, 1)
                        .pattern("csc")
                        .pattern("s-s")
                        .pattern("cwc")
                        .define('c', Items.QUARTZ)
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('-', FactoryItems.REDSTONE_CHIP)
                        .define('w', FactoryItems.CABLE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.DATA_EXTRACTOR, 1)
                        .pattern("csc")
                        .pattern("s-s")
                        .pattern("cwc")
                        .define('c', Items.LAPIS_LAZULI)
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('-', FactoryItems.REDSTONE_CHIP)
                        .define('w', FactoryItems.CABLE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.PROGRAMMABLE_DATA_EXTRACTOR, 1)
                        .pattern("c c")
                        .pattern("s-w")
                        .pattern("c c")
                        .define('c', Items.COPPER_INGOT)
                        .define('s', FactoryItems.INTEGRATED_CIRCUIT)
                        .define('-', FactoryItems.DATA_EXTRACTOR)
                        .define('w', FactoryItems.CABLE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.DATA_MEMORY, 1)
                        .pattern("cpc")
                        .pattern("s-s")
                        .pattern("cwc")
                        .define('c', Items.GOLD_INGOT).define('s', FactoryItems.STEEL_PLATE)
                        .define('p', FactoryItems.COPPER_PLATE)
                        .define('-', FactoryItems.REDSTONE_CHIP)
                        .define('w', FactoryItems.CABLE)

                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shapeless(RecipeCategory.REDSTONE, FactoryItems.DATA_MEMORY, 1)
                        .requires(FactoryItems.DATA_MEMORY)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.DATA_MEMORY))
                        .save(output, "polyfactory:data_memory_clear");

                this.shapeless(RecipeCategory.REDSTONE, FactoryItems.WIRELESS_REDSTONE_RECEIVER)
                        .requires(FactoryItems.REDSTONE_OUTPUT)
                        .requires(FactoryItems.ENDER_INFUSED_AMETHYST_SHARD)
                        .requires(Items.LIGHTNING_ROD.weathering().unaffected())
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shapeless(RecipeCategory.REDSTONE, FactoryItems.WIRELESS_REDSTONE_TRANSMITTER)
                        .requires(FactoryItems.REDSTONE_INPUT)
                        .requires(FactoryItems.ENDER_INFUSED_AMETHYST_SHARD)
                        .requires(Items.LIGHTNING_ROD.weathering().unaffected())
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shapeless(RecipeCategory.REDSTONE, FactoryItems.PORTABLE_REDSTONE_TRANSMITTER)
                        .requires(FactoryItems.STEEL_PLATE)
                        .requires(FactoryItems.INTEGRATED_CIRCUIT)
                        .requires(FactoryItems.ENDER_INFUSED_AMETHYST_SHARD)
                        .requires(Items.COPPER_INGOT)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.CONVEYOR, 1)
                        .pattern("xxx")
                        .pattern("scs")
                        .pattern("xxx")
                        .define('s', Items.SMOOTH_STONE_SLAB).define('c', Items.COPPER_INGOT).define('x', FactoryItems.TREATED_DRIED_KELP)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shapeless(RecipeCategory.REDSTONE, FactoryItems.STICKY_CONVEYOR)
                        .requires(FactoryItems.CONVEYOR).requires(Items.SLIME_BALL)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.CONVEYOR))
                        .save(output);

                this.shapeless(RecipeCategory.REDSTONE, FactoryItems.INVERTED_REDSTONE_LAMP)
                        .requires(Items.REDSTONE_LAMP).requires(Items.REDSTONE_TORCH)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(Items.REDSTONE_LAMP))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.AXLE, 8)
                        .pattern("www")
                        .pattern("sss")
                        .pattern("www")
                        .define('w', ConventionalItemTags.STRIPPED_LOGS).define('s', FactoryItems.STEEL_INGOT)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.CHAIN_DRIVE, 1)
                        .pattern("waw")
                        .pattern("csc")
                        .pattern("waw")
                        .define('w', FactoryItems.WOODEN_PLATE)
                        .define('a', FactoryItems.AXLE)
                        .define('c', Items.IRON_CHAIN)
                        .define('s', FactoryItems.STEEL_GEAR)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.CHAIN_LIFT, 1)
                        .pattern("csc")
                        .pattern("c c")
                        .pattern("ppp")
                        .define('c', Items.IRON_CHAIN)
                        .define('s', FactoryItems.STEEL_INGOT)
                        .define('p', FactoryItems.STEEL_PLATE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.NIXIE_TUBE, 1)
                        .pattern(" g ")
                        .pattern("gsg")
                        .pattern("cpc")
                        .define('p', FactoryItems.WOODEN_PLATE)
                        .define('c', Items.COPPER_INGOT)
                        .define('s', FactoryItems.STEEL_INGOT)
                        .define('g', Items.GLASS_PANE)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.NIXIE_TUBE_CONTROLLER)
                        .pattern("csc")
                        .pattern("sbs")
                        .pattern("scs")
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('c', Items.COPPER_INGOT)
                        .define('b', FactoryItems.INTEGRATED_CIRCUIT)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.CONFIGURATOR)
                        .pattern("sws")
                        .pattern("crc")
                        .pattern("scs")
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('c', Items.COPPER_INGOT)
                        .define('w', FactoryItems.WRENCH)
                        .define('r', FactoryItems.REDSTONE_CHIP)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.GAUGE)
                        .pattern(" s ")
                        .pattern("sps")
                        .pattern(" s ")
                        .define('s', FactoryItems.STEEL_INGOT)
                        .define('p', Items.PAPER)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.HOLOGRAM_PROJECTOR, 1)
                        .pattern("pdp")
                        .pattern("ese")
                        .pattern("pcp")
                        .define('d', Items.DIAMOND)
                        .define('e', FactoryItems.ENDER_INFUSED_AMETHYST_SHARD)
                        .define('p', FactoryItems.STEEL_PLATE)
                        .define('c', Items.COPPER_INGOT)
                        .define('s', FactoryItems.INTEGRATED_CIRCUIT)
                        .unlockedBy("get_steel", InventoryChangeTrigger.TriggerInstance.hasItems(Items.ENDER_PEARL))
                        .save(output);


                this.shaped(RecipeCategory.REDSTONE, FactoryItems.ITEM_READER)
                        .pattern("plp")
                        .pattern("sbs")
                        .pattern("scs")
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('c', Items.COPPER_INGOT)
                        .define('l', Items.LECTERN)
                        .define('p', FactoryItems.WOODEN_PLATE)
                        .define('b', FactoryItems.REDSTONE_CHIP)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.BLOCK_OBSERVER)
                        .pattern("sos")
                        .pattern("sbs")
                        .pattern("scs")
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('c', Items.COPPER_INGOT)
                        .define('o', Items.OBSERVER)
                        .define('b', FactoryItems.REDSTONE_CHIP)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.TEXT_INPUT)
                        .pattern("s-s")
                        .pattern("pbt")
                        .pattern("scs")
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('c', FactoryItems.CABLE)
                        .define('p', Items.IRON_INGOT)
                        .define('-', Items.LIGHT_WEIGHTED_PRESSURE_PLATE)
                        .define('b', FactoryItems.REDSTONE_CHIP)
                        .define('t', FactoryItems.TREATED_DRIED_KELP)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.DIGITAL_CLOCK)
                        .pattern("c-c")
                        .pattern("sbs")
                        .pattern("scs")
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('c', FactoryItems.CABLE)
                        .define('-', Items.CLOCK)
                        .define('b', FactoryItems.REDSTONE_CHIP)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.PLANTER)
                        .pattern("sgs")
                        .pattern("pbp")
                        .pattern("sgs")
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('b', FactoryItems.REDSTONE_CHIP)
                        .define('p', ItemTags.PLANKS)
                        .define('g', FactoryItems.STEEL_GEAR)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_PLATE))
                        .save(output);


        /*this.createShaped(RecipeCategory.REDSTONE, FactoryItems.ELECTRIC_GENERATOR)
                .pattern("scs")
                .pattern("aia")
                .pattern("scs")
                .input('s', FactoryItems.STEEL_PLATE)
                .input('a', FactoryItems.AXLE)
                .input('i', FactoryItems.STEEL_INGOT)
                .input('c', Items.COPPER_BLOCK)
                .criterion("get_item", InventoryChangedCriterion.Conditions.items(FactoryItems.STEEL_PLATE))
                .offerTo(output);

        this.createShaped(RecipeCategory.REDSTONE, FactoryItems.ELECTRIC_MOTOR)
                .pattern("scs")
                .pattern("cia")
                .pattern("scs")
                .input('s', FactoryItems.STEEL_PLATE)
                .input('a', FactoryItems.AXLE)
                .input('i', FactoryItems.STEEL_INGOT)
                .input('c', Items.COPPER_BLOCK)
                .criterion("get_item", InventoryChangedCriterion.Conditions.items(FactoryItems.STEEL_PLATE))
                .offerTo(output);
        */
                this.shaped(RecipeCategory.REDSTONE, FactoryItems.GEARBOX, 1)
                        .pattern("sgs")
                        .pattern("gwg")
                        .pattern("sgs")
                        .define('w', FactoryItems.AXLE)
                        .define('s', ItemTags.PLANKS)
                        .define('g', FactoryItems.STEEL_GEAR)
                        .unlockedBy("get_axle", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.AXLE))
                        .save(output);


                this.shaped(RecipeCategory.REDSTONE, FactoryItems.CLUTCH, 1)
                        .pattern("sps")
                        .pattern("gwg")
                        .pattern("sps")
                        .define('w', FactoryItems.AXLE)
                        .define('s', ItemTags.PLANKS)
                        .define('g', FactoryItems.STEEL_GEAR)
                        .define('p', Items.SMOOTH_STONE_SLAB)
                        .unlockedBy("get_axle", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.AXLE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.GEARSHIFT, 1)
                        .pattern("sps")
                        .pattern("wgw")
                        .pattern("sps")
                        .define('w', FactoryItems.AXLE)
                        .define('s', ItemTags.PLANKS)
                        .define('g', FactoryItems.STEEL_GEAR)
                        .define('p', FactoryItems.COPPER_PLATE)
                        .unlockedBy("get_axle", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.AXLE))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.SMELTERY_CORE, 1)
                        .pattern(" d ")
                        .pattern("dpd")
                        .pattern(" d ")
                        .define('d', Items.DEEPSLATE_BRICKS)
                        .define('p', FactoryItems.STEEL_PLATE)
                        .unlockedBy("get_axle", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.PRIMITIVE_SMELTERY, 1)
                        .pattern("ibi")
                        .pattern("sfs")
                        .pattern("ibi")
                        .define('i', Items.IRON_INGOT)
                        .define('s', Items.SMOOTH_STONE_SLAB)
                        .define('f', Items.BLAST_FURNACE)
                        .define('b', Items.BRICKS)
                        .unlockedBy("get_axle", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.CASTING_TABLE, 1)
                        .pattern("i i")
                        .pattern("iii")
                        .pattern("s s")
                        .define('i', Items.IRON_INGOT)
                        .define('s', Items.SMOOTH_STONE_SLAB)
                        .unlockedBy("get_axle", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.SMELTERY_FAUCET, 1)
                        .pattern("csc")
                        .pattern("cic")
                        .define('c', Items.COPPER_INGOT)
                        .define('i', Items.IRON_INGOT)
                        .define('s', Items.STONE)
                        .unlockedBy("get_axle", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.HAND_CRANK)
                        .pattern("ip")
                        .pattern("l ")
                        .define('l', ConventionalItemTags.STRIPPED_LOGS).define('p', ItemTags.PLANKS).define('i', Items.IRON_INGOT)
                        .unlockedBy("get_axle", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.REDSTONE_CHIP)
                        .pattern("grg")
                        .pattern("rcr")
                        .pattern("grg")
                        .define('g', Items.GOLD_NUGGET)
                        .define('c', FactoryItems.COPPER_PLATE)
                        .define('r', Items.REDSTONE)
                        .unlockedBy("get_axle", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.INTEGRATED_CIRCUIT)
                        .pattern("qtq")
                        .pattern("cpr")
                        .pattern("ggg")
                        .define('g', Items.GOLD_NUGGET)
                        .define('q', Items.QUARTZ)
                        .define('c', FactoryItems.COPPER_PLATE)
                        .define('r', FactoryItems.REDSTONE_CHIP)
                        .define('t', FactoryItems.TREATED_DRIED_KELP)
                        .define('p', FactoryItems.WOODEN_PLATE)
                        .unlockedBy("get_axle", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.WRENCH)
                        .pattern(" i ")
                        .pattern(" ti")
                        .pattern("i  ")
                        .define('i', FactoryItems.STEEL_INGOT)
                        .define('t', FactoryItems.TREATED_DRIED_KELP)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.MULTIMETER)
                        .pattern(" c ")
                        .pattern("src")
                        .pattern(" s ")
                        .define('s', FactoryItems.STEEL_PLATE)
                        .define('r', FactoryItems.REDSTONE_CHIP)
                        .define('c', FactoryItems.CABLE)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .save(output);

                this.shapeless(RecipeCategory.MISC, FactoryItems.GUIDE_BOOK)
                        .requires(Items.IRON_NUGGET)
                        .requires(Items.BOOK)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(Items.IRON_INGOT))
                        .save(output);

                this.shaped(RecipeCategory.MISC, FactoryItems.TINY_POTATO_SPRING)
                        .pattern(" p ")
                        .pattern(" s ")
                        .pattern(" w ")
                        .define('p', Items.POTATO)
                        .define('s', FactoryItems.STEEL_INGOT)
                        .define('w', FactoryItems.WOODEN_PLATE)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DRAGON_EGG))
                        .save(output);

                of(output,
                        ColoringCraftingRecipe.of(itemWrap, "cable_color", FactoryItems.CABLE),
                        ColoringCraftingRecipe.of(itemWrap, "lamp_color", FactoryItems.LAMP),
                        ColoringCraftingRecipe.of(itemWrap, "inverted_color", FactoryItems.INVERTED_LAMP),
                        ColoringCraftingRecipe.of(itemWrap, "caged_lamp_color", FactoryItems.CAGED_LAMP),
                        ColoringCraftingRecipe.of(itemWrap, "inverted_caged_color", FactoryItems.INVERTED_CAGED_LAMP),
                        ColoringCraftingRecipe.of(itemWrap, "fixture_lamp_color", FactoryItems.FIXTURE_LAMP),
                        ColoringCraftingRecipe.of(itemWrap, "inverted_fixture_color", FactoryItems.INVERTED_FIXTURE_LAMP),
                        ColoringCraftingRecipe.of(itemWrap, "portable_redstone_transmitter_color", FactoryItems.PORTABLE_REDSTONE_TRANSMITTER, 1)
                );
                of(output,
                        ColoringMixingRecipe.of("cable_color", FactoryItems.CABLE, 2, 6, 10),
                        ColoringMixingRecipe.of("lamp_color", FactoryItems.LAMP, 2, 6, 10),
                        ColoringMixingRecipe.of("inverted_lamp_color", FactoryItems.INVERTED_LAMP, 2, 6, 10),
                        ColoringMixingRecipe.of("caged_lamp_color", FactoryItems.CAGED_LAMP, 2, 6, 10),
                        ColoringMixingRecipe.of("inverted_caged_lamp_color", FactoryItems.INVERTED_CAGED_LAMP, 2, 6, 10),
                        ColoringMixingRecipe.of("fixture_lamp_color", FactoryItems.FIXTURE_LAMP, 2, 6, 10),
                        ColoringMixingRecipe.of("inverted_fixture_lamp_color", FactoryItems.INVERTED_FIXTURE_LAMP, 2, 6, 10),
                        ColoringMixingRecipe.of("portable_redstone_transmitter_color", FactoryItems.PORTABLE_REDSTONE_TRANSMITTER, 1, 2, 6, 10)
                );

                of(output,
                        SimpleGrindingRecipe.of("coal_dust", Ingredient.of(Items.COAL), 0.5f, 5, 12, FactoryItems.COAL_DUST),
                        SimpleGrindingRecipe.of("coal_dust_charcoal", Ingredient.of(Items.CHARCOAL), 0.75, 5, 23, OutputStack.of(FactoryItems.COAL_DUST, 0.8f)),
                        SimpleGrindingRecipe.of("netherrack_dust", Ingredient.of(Items.NETHERRACK), 1, 6, 25,
                                OutputStack.of(FactoryItems.NETHERRACK_DUST, 1, 2), OutputStack.of(FactoryItems.NETHERRACK_DUST, 0.25f, 5)),
                        SimpleGrindingRecipe.of("sulfur_dust", Ingredient.of(Items.SULFUR), 1.15, 6, 25,
                                OutputStack.of(FactoryItems.SULFUR_DUST, 1, 2), OutputStack.of(FactoryItems.SULFUR_DUST, 0.25f, 5)),
                        SimpleGrindingRecipe.of("sulfur_dust_small", Ingredient.of(Items.SULFUR_SPIKE), 1.15 / 4, 6, 20,
                                OutputStack.of(FactoryItems.SULFUR_DUST, 1, 1)),
                        SimpleGrindingRecipe.of("ender_dust", Ingredient.of(Items.ENDER_PEARL), 4, 16, 30,
                                OutputStack.of(FactoryItems.ENDER_DUST, 1, 2), OutputStack.of(FactoryItems.ENDER_DUST, 0.20f, 2)),
                        SimpleGrindingRecipe.of("planks_saw_dust", tag(ItemTags.PLANKS), 0.75, 5, 8,
                                OutputStack.of(FactoryItems.SAW_DUST, 0.6f, 3), OutputStack.of(Items.STICK, 0.4f, 3)),
                        SimpleGrindingRecipe.of("stripped_logs_saw_dust", "logs_saw_dust", tag(ConventionalItemTags.STRIPPED_LOGS), 0.75, 5, 8,
                                OutputStack.of(FactoryItems.SAW_DUST, 0.8f, 6), OutputStack.of(Items.STICK, 0.4f, 8)),
                        SimpleGrindingRecipe.of("stripped_wood_saw_dust", "logs_saw_dust", tag(ConventionalItemTags.STRIPPED_WOODS), 0.75, 5, 8,
                                OutputStack.of(FactoryItems.SAW_DUST, 0.8f, 6), OutputStack.of(Items.STICK, 0.4f, 8)),
                        SimpleGrindingRecipe.of("stone_to_cobblestone", Ingredient.of(Items.STONE), 1, 5, 19, Items.COBBLESTONE),
                        SimpleGrindingRecipe.of("cobblestone_to_gravel", Ingredient.of(Items.COBBLESTONE), 2, 6, 18, Items.GRAVEL),
                        SimpleGrindingRecipe.of("diorite_to_gravel", Ingredient.of(Items.DIORITE), 2, 6, 24, OutputStack.of(Items.GRAVEL), OutputStack.of(Items.QUARTZ, 0.05f, 1)),
                        SimpleGrindingRecipe.of("andesite_to_gravel", Ingredient.of(Items.ANDESITE), 2, 6, 24, OutputStack.of(Items.GRAVEL), OutputStack.of(Items.QUARTZ, 0.05f, 1)),
                        SimpleGrindingRecipe.of("granite_to_gravel", Ingredient.of(Items.GRANITE), 2, 6, 24, OutputStack.of(Items.GRAVEL), OutputStack.of(Items.QUARTZ, 0.1f, 1)),
                        SimpleGrindingRecipe.of("tuff_to_gravel", Ingredient.of(Items.TUFF), 2, 6, 24, OutputStack.of(Items.GRAVEL), OutputStack.of(FactoryItems.RAW_IRON_NUGGET, 0.33f, 1)),

                        SimpleGrindingRecipe.of("gravel_to_sand", Ingredient.of(Items.GRAVEL), 2, 3, 27, Items.SAND),

                        SimpleGrindingRecipe.of("sandstone_to_sand", Ingredient.of(Items.SANDSTONE, Items.SMOOTH_SANDSTONE, Items.CHISELED_SANDSTONE), 1, 3, 16,
                                OutputStack.of(Items.SAND, 1, 2), OutputStack.of(Items.SAND, 0.5f)),
                        SimpleGrindingRecipe.of("red_sandstone_to_red_sand", Ingredient.of(Items.RED_SANDSTONE, Items.SMOOTH_RED_SANDSTONE, Items.CHISELED_RED_SANDSTONE), 1, 3, 16,
                                OutputStack.of(Items.RED_SAND, 1, 2), OutputStack.of(Items.RED_SAND, 0.5f)),


                        SimpleGrindingRecipe.of("iron_ingot_to_nuggets", Ingredient.of(Items.IRON_INGOT), 1, 5, 15, new ItemStackTemplate(Items.IRON_NUGGET, 9)),
                        SimpleGrindingRecipe.of("gold_ingot_to_nuggets", Ingredient.of(Items.GOLD_INGOT), 0.9, 5, 15, new ItemStackTemplate(Items.GOLD_NUGGET, 9)),
                        SimpleGrindingRecipe.of("nether_wart", Ingredient.of(Items.NETHER_WART_BLOCK), 0.9, 5, 15,
                                OutputStack.of(Items.NETHER_WART), OutputStack.of(Items.NETHER_WART, 0.4f, 5)
                        ),

                        SimpleGrindingRecipe.of("iron_ore_to_raw", tag(ItemTags.IRON_ORES), 5, 10, 42,
                                OutputStack.of(Items.RAW_IRON, 1f, 1), OutputStack.of(Items.RAW_IRON, 0.6f, 5)
                        ),
                        SimpleGrindingRecipe.of("gold_ore_to_raw", tag(ItemTags.GOLD_ORES), 5, 10, 42,
                                OutputStack.of(Items.RAW_GOLD, 1f, 1), OutputStack.of(Items.RAW_GOLD, 0.6f, 5)
                        ),
                        SimpleGrindingRecipe.of("copper_ore_to_raw", tag(ItemTags.COPPER_ORES), 5, 10, 42,
                                OutputStack.of(Items.RAW_COPPER, 1f, 2), OutputStack.of(Items.RAW_COPPER, 0.6f, 20)
                        ),
                        SimpleGrindingRecipe.of("bone_to_bone_meal", Ingredient.of(Items.BONE), 0.5, 5, 15, OutputStack.of(Items.BONE_MEAL, 1, 3), OutputStack.of(Items.BONE_MEAL, 0.5f, 2)),
                        SimpleGrindingRecipe.of("blaze_rod_to_powder", Ingredient.of(Items.BLAZE_ROD), 1, 5, 15, OutputStack.of(Items.BLAZE_POWDER, 1, 2), OutputStack.of(Items.BLAZE_POWDER, 0.5f, 2)),
                        SimpleGrindingRecipe.of("breeze_rod_to_charge", Ingredient.of(Items.BREEZE_ROD), 1, 5, 15, OutputStack.of(Items.WIND_CHARGE, 1, 4), OutputStack.of(Items.WIND_CHARGE, 0.5f, 2)),
                        SimpleGrindingRecipe.of("glowstone_to_powder", Ingredient.of(Items.GLOWSTONE), 0.5, 5, 15, new ItemStackTemplate(Items.GLOWSTONE_DUST, 4)),
                        SimpleGrindingRecipe.of("sugar", Ingredient.of(Items.SUGAR_CANE), 0.5, 10, OutputStack.of(Items.SUGAR, 1f, 1), OutputStack.of(Items.SUGAR, 0.4f, 1)),

                        // Crushed raw metals

                        SimpleGrindingRecipe.of("crushed_raw_iron", Ingredient.of(Items.RAW_IRON), 6.5, 10, 42,
                                OutputStack.of(FactoryItems.CRUSHED_RAW_IRON, 1f, 1), OutputStack.of(FactoryItems.CRUSHED_RAW_IRON, 0.4f, 1)
                        ),
                        SimpleGrindingRecipe.of("crushed_raw_gold", Ingredient.of(Items.RAW_GOLD), 5, 10, 42,
                                OutputStack.of(FactoryItems.CRUSHED_RAW_GOLD, 1f, 1), OutputStack.of(FactoryItems.CRUSHED_RAW_GOLD, 0.4f, 1)
                        ),
                        SimpleGrindingRecipe.of("crushed_raw_copper", Ingredient.of(Items.RAW_COPPER), 5, 10, 42,
                                OutputStack.of(FactoryItems.CRUSHED_RAW_COPPER, 1f, 1), OutputStack.of(FactoryItems.CRUSHED_RAW_COPPER, 0.4f, 1)
                        ),

                        // Flower to Dye
                        SimpleGrindingRecipe.of("dandelion_to_dye", "dye", Ingredient.of(Items.DANDELION), 0.5, 12, new ItemStackTemplate(Items.DYE.yellow(), 3)),
                        SimpleGrindingRecipe.of("torch_flower_to_dye", "dye", Ingredient.of(Items.TORCHFLOWER), 0.5, 12, new ItemStackTemplate(Items.DYE.orange(), 3)),
                        SimpleGrindingRecipe.of("orchid_to_dye", "dye", Ingredient.of(Items.BLUE_ORCHID), 0.5, 12, new ItemStackTemplate(Items.DYE.lightBlue(), 3)),
                        SimpleGrindingRecipe.of("allium_to_dye", "dye", Ingredient.of(Items.ALLIUM), 0.5, 12, new ItemStackTemplate(Items.DYE.magenta(), 3)),
                        SimpleGrindingRecipe.of("azure_bluet_to_dye", "dye", Ingredient.of(Items.AZURE_BLUET), 0.5, 12, new ItemStackTemplate(Items.DYE.lightGray(), 3)),
                        SimpleGrindingRecipe.of("daisy_to_dye", "dye", Ingredient.of(Items.OXEYE_DAISY), 0.5, 12, new ItemStackTemplate(Items.DYE.lightGray(), 3)),
                        SimpleGrindingRecipe.of("red_tulip_to_dye", "dye", Ingredient.of(Items.RED_TULIP), 0.5, 12, new ItemStackTemplate(Items.DYE.red(), 3)),
                        SimpleGrindingRecipe.of("orange_tulip_to_dye", "dye", Ingredient.of(Items.ORANGE_TULIP), 0.5, 12, new ItemStackTemplate(Items.DYE.orange(), 3)),
                        SimpleGrindingRecipe.of("white_tulip_to_dye", "dye", Ingredient.of(Items.WHITE_TULIP), 0.5, 12, new ItemStackTemplate(Items.DYE.lightGray(), 3)),
                        SimpleGrindingRecipe.of("pink_tulip_to_dye", "dye", Ingredient.of(Items.PINK_TULIP), 0.5, 12, new ItemStackTemplate(Items.DYE.pink(), 3)),
                        SimpleGrindingRecipe.of("cornflower_to_dye", "dye", Ingredient.of(Items.CORNFLOWER), 0.5, 12, new ItemStackTemplate(Items.DYE.blue(), 3)),
                        SimpleGrindingRecipe.of("lily_to_dye", "dye", Ingredient.of(Items.LILY_OF_THE_VALLEY), 0.5, 12, new ItemStackTemplate(Items.DYE.white(), 3)),
                        SimpleGrindingRecipe.of("wither_rose_to_dye", "dye", Ingredient.of(Items.WITHER_ROSE), 0.5, 12, new ItemStackTemplate(Items.DYE.black(), 3)),
                        SimpleGrindingRecipe.of("sunflower_to_dye", "dye", Ingredient.of(Items.SUNFLOWER), 0.5, 12, new ItemStackTemplate(Items.DYE.yellow(), 6)),
                        SimpleGrindingRecipe.of("lilac_to_dye", "dye", Ingredient.of(Items.LILAC), 0.5, 12, new ItemStackTemplate(Items.DYE.magenta(), 6)),
                        SimpleGrindingRecipe.of("peony_to_dye", "dye", Ingredient.of(Items.PEONY), 0.5, 12, new ItemStackTemplate(Items.DYE.pink(), 6)),
                        SimpleGrindingRecipe.of("rose_to_dye", "dye", Ingredient.of(Items.ROSE_BUSH), 0.5, 12, new ItemStackTemplate(Items.DYE.red(), 6)),
                        SimpleGrindingRecipe.of("pitcher_to_dye", "dye", Ingredient.of(Items.PITCHER_PLANT), 0.5, 12, new ItemStackTemplate(Items.DYE.cyan(), 6)),
                        SimpleGrindingRecipe.of("cactus_to_dye", "dye", Ingredient.of(Items.CACTUS), 0.5, 12, new ItemStackTemplate(Items.DYE.green(), 3)),
                        SimpleGrindingRecipe.of("closed_eyeblossom_to_dye", "dye", Ingredient.of(Items.CLOSED_EYEBLOSSOM), 0.5, 12, new ItemStackTemplate(Items.DYE.gray(), 3)),
                        SimpleGrindingRecipe.of("open_eyeblossom_to_dye", "dye", Ingredient.of(Items.OPEN_EYEBLOSSOM), 0.5, 12, new ItemStackTemplate(Items.DYE.orange(), 3)),
                        SimpleGrindingRecipe.of("cactus_flower_to_dye", "dye", Ingredient.of(Items.CACTUS_FLOWER), 0.5, 12, new ItemStackTemplate(Items.DYE.pink(), 3)),
                        SimpleGrindingRecipe.of("wildflowers_to_dye", "dye", Ingredient.of(Items.WILDFLOWERS), 0.5, 12, new ItemStackTemplate(Items.DYE.yellow(), 3)),
                        SimpleGrindingRecipe.of("leaf_litter_to_dye", "dye", Ingredient.of(Items.LEAF_LITTER), 0.5, 12, OutputStack.of(Items.DYE.brown(), 0.3f))
                );

                for (var wood : WoodUtil.VANILLA) {
                    var path = WoodUtil.asPath(wood);
                    if (!WoodUtil.hasLog(wood)) {
                        continue;
                    }

                    var log = BuiltInRegistries.ITEM.getValue(WoodUtil.getLogId(wood));
                    var strippedLog = BuiltInRegistries.ITEM.getValue(WoodUtil.getStrippedLogId(wood));

                    if (log != strippedLog && strippedLog != Items.AIR && log != Items.AIR) {
                        of(output, SimpleGrindingRecipe.of("wood_stripping/" + path, "wood_stripping", Ingredient.of(log), 0.5, 4, 10,
                                OutputStack.of(strippedLog),
                                OutputStack.of(FactoryItems.SAW_DUST, 0.3f, 2)));
                    }
                }

                of(output,
                        SimpleTrommelRecipe.of("gravel", Ingredient.of(Items.GRAVEL), 0.75, 20,
                                OutputStack.of(Items.FLINT, 0.6f, 2),
                                OutputStack.of(FactoryItems.RAW_IRON_NUGGET, 0.08f,2),
                                OutputStack.of(FactoryItems.RAW_COPPER_NUGGET, 0.1f, 2),
                                OutputStack.of(FactoryItems.RAW_GOLD_NUGGET, 0.02f)
                        ),
                        SimpleTrommelRecipe.of("sand", Ingredient.of(Items.SAND), 0.5, 5, 16,
                                OutputStack.of(Items.FLINT, 0.1f, 1),
                                OutputStack.of(FactoryItems.RAW_IRON_NUGGET, 0.02f, 1),
                                OutputStack.of(FactoryItems.RAW_COPPER_NUGGET, 0.04f),
                                OutputStack.of(FactoryItems.RAW_GOLD_NUGGET, 0.05f, 2)
                        ),
                        SimpleTrommelRecipe.of("red_sand", Ingredient.of(Items.RED_SAND), 0.5, 5, 16,
                                OutputStack.of(Items.FLINT, 0.1f, 1),
                                OutputStack.of(FactoryItems.RAW_IRON_NUGGET, 0.05f, 1),
                                OutputStack.of(FactoryItems.RAW_GOLD_NUGGET, 0.12f, 2)
                        ),
                        SimpleTrommelRecipe.of("short_grass", Ingredient.of(Items.SHORT_GRASS), 0.25, 2, 16,
                                OutputStack.of(Items.WHEAT_SEEDS, 0.5f, 2)
                        ),
                        SimpleTrommelRecipe.of("wheat", Ingredient.of(Items.WHEAT), 0.25, 2, 16,
                                OutputStack.of(Items.WHEAT_SEEDS, 0.8f, 3)
                        ),
                        SimpleTrommelRecipe.of("azalea_leaves", Ingredient.of(Items.AZALEA_LEAVES, Items.FLOWERING_AZALEA_LEAVES),
                                0.4, 2, 16,
                                OutputStack.of(Items.AZALEA, 0.05f),
                                OutputStack.of(Items.FLOWERING_AZALEA, 0.05f),
                                OutputStack.of(Items.STICK, 0.25f, 3),
                                OutputStack.of(Items.LEAF_LITTER, 0.6f, 1)
                        ),
                        SimpleTrommelRecipe.of("poplar_leaves", Ingredient.of(Items.YELLOW_POPLAR_LEAVES, Items.ORANGE_POPLAR_LEAVES, Items.RED_POPLAR_LEAVES),
                                0.4, 2, 16,
                                OutputStack.of(Items.POPLAR_SAPLING, 0.1f),
                                OutputStack.of(Items.STICK, 0.25f, 3),
                                OutputStack.of(Items.LEAF_LITTER, 0.6f, 1)
                        ),
                        SimpleTrommelRecipe.of("dirt", Ingredient.of(Items.DIRT, Items.DIRT_PATH, Items.FARMLAND),
                                1, 2, 16,
                                OutputStack.of(Items.WHEAT_SEEDS, 0.2f, 1),
                                OutputStack.of(Items.FLINT, 0.3f, 1),
                                OutputStack.of(Items.CLAY_BALL, 0.2f, 1)
                        ),
                        SimpleTrommelRecipe.of("coarse_dirt", Ingredient.of(Items.COARSE_DIRT),
                                1, 2, 16,
                                OutputStack.of(Items.WHEAT_SEEDS, 0.1f, 1),
                                OutputStack.of(Items.FLINT, 0.6f, 1),
                                OutputStack.of(Items.CLAY_BALL, 0.2f, 1)
                        ),
                        SimpleTrommelRecipe.of("rooted_dirt", Ingredient.of(Items.ROOTED_DIRT),
                                1, 2, 16,
                                OutputStack.of(Items.HANGING_ROOTS, 1f, 1),
                                OutputStack.of(Items.FLINT, 0.3f, 1),
                                OutputStack.of(Items.WHEAT_SEEDS, 0.2f, 1),
                                OutputStack.of(Items.CLAY_BALL, 0.2f, 1)
                        ),
                        SimpleTrommelRecipe.of("grass_block", Ingredient.of(Items.GRASS_BLOCK, Items.PODZOL),
                                1, 2, 16,
                                OutputStack.of(Items.WHEAT_SEEDS, 0.4f, 2),
                                OutputStack.of(Items.FLINT, 0.3f, 1),
                                OutputStack.of(Items.CLAY_BALL, 0.2f, 1)
                        ),
                        SimpleTrommelRecipe.of("mycelium", Ingredient.of(Items.MYCELIUM),
                                1, 2, 16,
                                OutputStack.of(Items.RED_MUSHROOM, 0.6f, 1),
                                OutputStack.of(Items.BROWN_MUSHROOM, 0.6f, 1),
                                OutputStack.of(Items.FLINT, 0.3f, 1),
                                OutputStack.of(Items.CLAY_BALL, 0.2f, 1)
                        ),
                        SimpleTrommelRecipe.of("mud", Ingredient.of(Items.MUD),
                                1, 2, 16,
                                OutputStack.of(Items.CLAY_BALL, 0.6f, 4),
                                OutputStack.of(Items.FLINT, 0.1f, 1),
                                OutputStack.of(Items.WHEAT_SEEDS, 0.1f, 1)
                        ),
                        SimpleTrommelRecipe.of("soul_sand", Ingredient.of(Items.SOUL_SAND, Items.SOUL_SOIL),
                                1, 2, 16,
                                OutputStack.of(Items.NETHER_WART, 0.06f, 1),
                                OutputStack.of(Items.FLINT, 0.1f, 1),
                                OutputStack.of(Items.BONE, 0.40f, 1),
                                OutputStack.of(FactoryItems.RAW_GOLD_NUGGET, 0.2f)
                        )
                );


                for (var wood : WoodTypeValues.VALUES) {
                    var leaves = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(wood.name() + "_leaves"));
                    if (leaves == Items.AIR) {
                        continue;
                    }

                    var sapling = wood == WoodType.MANGROVE ? Items.MANGROVE_PROPAGULE : BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(wood.name() + "_sapling"));

                    var list = new ArrayList<OutputStack>();
                    list.add(OutputStack.of(sapling, 0.1f, 1));
                    list.add(OutputStack.of(Items.STICK, 0.6f, 3));
                    list.add(OutputStack.of(Items.LEAF_LITTER, 0.25f, 1));

                    if (wood == WoodType.OAK || wood == WoodType.DARK_OAK) {
                        list.add(OutputStack.of(Items.APPLE, 0.02f, 1));
                    }

                    of(output, SimpleTrommelRecipe.of(wood.name() + "_leaves",
                            Ingredient.of(leaves), 0.4, 2, 16, list.toArray(OutputStack[]::new)));
                }

                of(output,
                        SimpleSawmillRecipe.of("cheese_wedge", Ingredient.of(FactoryItems.CHEESE_WHEEL), 0.3, 5, 8, new ItemStackTemplate(FactoryItems.CHEESE_WEDGE, 7))
                );

                oreSmelting(List.of(FactoryItems.CRUSHED_RAW_IRON), RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_INGOT, 0.5F, 180, "iron_ingot");
                oreSmelting(List.of(FactoryItems.CRUSHED_RAW_COPPER), RecipeCategory.MISC, CookingBookCategory.MISC, Items.COPPER_INGOT, 0.5F, 180, "copper_ingot");
                oreSmelting(List.of(FactoryItems.CRUSHED_RAW_GOLD), RecipeCategory.MISC, CookingBookCategory.MISC, Items.GOLD_INGOT, 0.7F, 180, "gold_ingot");
                oreBlasting(List.of(FactoryItems.CRUSHED_RAW_IRON), RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_INGOT, 0.5F, 100, "iron_ingot");
                oreBlasting(List.of(FactoryItems.CRUSHED_RAW_COPPER), RecipeCategory.MISC, CookingBookCategory.MISC, Items.COPPER_INGOT, 0.5F, 100, "copper_ingot");
                oreBlasting(List.of(FactoryItems.CRUSHED_RAW_GOLD), RecipeCategory.MISC, CookingBookCategory.MISC, Items.GOLD_INGOT, 0.7F, 100, "gold_ingot");

                oreSmelting(List.of(FactoryItems.RAW_IRON_NUGGET), RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_NUGGET, 0.5F / 9, 180 / 8, "iron_ingot");
                oreSmelting(List.of(FactoryItems.RAW_COPPER_NUGGET), RecipeCategory.MISC, CookingBookCategory.MISC, Items.COPPER_NUGGET, 0.5F / 9, 180 / 8, "copper_ingot");
                oreSmelting(List.of(FactoryItems.RAW_GOLD_NUGGET), RecipeCategory.MISC, CookingBookCategory.MISC, Items.GOLD_NUGGET, 0.7F / 9, 180 / 8, "gold_ingot");
                oreBlasting(List.of(FactoryItems.RAW_IRON_NUGGET), RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_NUGGET, 0.5F / 9, 100 / 8, "iron_ingot");
                oreBlasting(List.of(FactoryItems.RAW_COPPER_NUGGET), RecipeCategory.MISC, CookingBookCategory.MISC, Items.COPPER_NUGGET, 0.5F / 9, 100 / 8, "copper_ingot");
                oreBlasting(List.of(FactoryItems.RAW_GOLD_NUGGET), RecipeCategory.MISC, CookingBookCategory.MISC, Items.GOLD_NUGGET, 0.7F / 9, 100 / 8, "gold_ingot");

                nineBlockStorageRecipesWithCustomPacking(RecipeCategory.MISC, FactoryItems.RAW_COPPER_NUGGET, RecipeCategory.MISC, FactoryItems.CRUSHED_RAW_COPPER, "crushed_copper_from_nugget", null);
                nineBlockStorageRecipesWithCustomPacking(RecipeCategory.MISC, FactoryItems.RAW_IRON_NUGGET, RecipeCategory.MISC, FactoryItems.CRUSHED_RAW_IRON, "crushed_iron_from_nugget", null);
                nineBlockStorageRecipesWithCustomPacking(RecipeCategory.MISC, FactoryItems.RAW_GOLD_NUGGET, RecipeCategory.MISC, FactoryItems.CRUSHED_RAW_GOLD, "crushed_gold_from_nugget", null);

                nineBlockStorageRecipesWithCustomPacking(RecipeCategory.MISC, FactoryItems.STEEL_NUGGET, RecipeCategory.MISC, FactoryItems.STEEL_INGOT, "steel_ingot_from_nugget", null);

                for (var entry : HoneycombItem.WAXABLES.get().entrySet()) {
                    //noinspection deprecation
                    var name = getShortString(entry.getKey().builtInRegistryHolder()) + "_to_" + getShortString(entry.getValue().builtInRegistryHolder());
                    for (int i = 1; i <= 4; i++) {
                        of(output,
                                GenericPressRecipe.of(name + "_" + i, "press/copper_waxing",
                                        CountedIngredient.ofItems(i, entry.getKey()), CountedIngredient.ofItems(1, Items.HONEYCOMB), 2f, new OutputStack(new ItemStackTemplate(entry.getValue().asItem(), i), 1, 1)));
                    }
                }

                of(output,
                        GenericPressRecipe.of("purpur_block", Ingredient.of(Items.POPPED_CHORUS_FRUIT), 4, 5f, new ItemStackTemplate(Items.PURPUR_BLOCK, 1)),
                        GenericPressRecipe.of("sponge", Ingredient.of(Items.WET_SPONGE), 1, 5f, new ItemStackTemplate(Items.SPONGE, 1), FactoryFluids.WATER.ofBucket()),
                        GenericPressRecipe.of("sand", Ingredient.of(Items.SAND), 4, 5f, new ItemStackTemplate(Items.SANDSTONE, 1)),
                        GenericPressRecipe.of("honeycomb", Ingredient.of(Items.HONEYCOMB), 4, 4f, new ItemStackTemplate(Items.HONEYCOMB_BLOCK, 1)),
                        GenericPressRecipe.of("snow_block", Ingredient.of(Items.SNOWBALL), 4, 3f, new ItemStackTemplate(Items.SNOW_BLOCK, 1)),
                        GenericPressRecipe.of("red_sand", Ingredient.of(Items.RED_SAND), 4, 5f, new ItemStackTemplate(Items.RED_SANDSTONE, 1)),
                        GenericPressRecipe.of("dripstone", Ingredient.of(Items.POINTED_DRIPSTONE), 4, 5f, new ItemStackTemplate(Items.DRIPSTONE_BLOCK, 1)),
                        GenericPressRecipe.of("dried_kelp_block", Ingredient.of(Items.DRIED_KELP), 9, 5f, new ItemStackTemplate(Items.DRIED_KELP_BLOCK, 1)),
                        GenericPressRecipe.of("slime_block", Ingredient.of(Items.SLIME_BALL), 9, 5f, new ItemStackTemplate(Items.SLIME_BLOCK, 1)),
                        GenericPressRecipe.of("bamboo_block", Ingredient.of(Items.BAMBOO), 9, 5f, new ItemStackTemplate(Items.BAMBOO_BLOCK, 1)),
                        GenericPressRecipe.of("hay_block", Ingredient.of(Items.WHEAT), 9, 5f, new ItemStackTemplate(Items.HAY_BLOCK, 1)),
                        GenericPressRecipe.of("packed_ice", Ingredient.of(Items.ICE), 8, 8f, new ItemStackTemplate(Items.PACKED_ICE, 1)),
                        GenericPressRecipe.of("blue_ice", Ingredient.of(Items.PACKED_ICE), 8, 8f, new ItemStackTemplate(Items.BLUE_ICE, 1)),
                        GenericPressRecipe.of("experience_bottle", CountedIngredient.ofItems(1, Items.GLASS_BOTTLE),
                                CountedIngredient.ofItems(8, Items.SCULK), 10f, OutputStack.of(Items.EXPERIENCE_BOTTLE)),
                        GenericPressRecipe.of("book", CountedIngredient.ofItems(1, Items.LEATHER),
                                CountedIngredient.ofItems(3, Items.PAPER), 6f, OutputStack.of(Items.BOOK)),
                        GenericPressRecipe.of("paper", Ingredient.of(Items.SUGAR_CANE), 3, 5f, new ItemStackTemplate(Items.PAPER, 4)),
                        GenericPressRecipe.of("iron_ingot", Ingredient.of(Items.IRON_NUGGET), 9, 10f, Items.IRON_INGOT),
                        GenericPressRecipe.of("gold_ingot", Ingredient.of(Items.GOLD_NUGGET), 9, 8f, Items.GOLD_INGOT),
                        GenericPressRecipe.of("steel_plate", Ingredient.of(FactoryItems.STEEL_INGOT), 1, 8.5f, new ItemStackTemplate(FactoryItems.STEEL_PLATE, 1)),
                        GenericPressRecipe.of("copper_plate", Ingredient.of(Items.COPPER_INGOT), 2, 8.5f, new ItemStackTemplate(FactoryItems.COPPER_PLATE, 1)),
                        GenericPressRecipe.of("wooden_plate", Ingredient.of(FactoryItems.SAW_DUST), 2, 5f, new ItemStackTemplate(FactoryItems.WOODEN_PLATE, 1)),
                        GenericPressRecipe.of("golden_carrot", CountedIngredient.ofItems(1, Items.CARROT), CountedIngredient.ofItems(8, Items.GOLD_NUGGET),
                                5, OutputStack.of(Items.GOLDEN_CARROT)),
                        GenericPressRecipe.of("glistening_melon_slice", CountedIngredient.ofItems(1, Items.MELON_SLICE), CountedIngredient.ofItems(8, Items.GOLD_NUGGET),
                                5, OutputStack.of(Items.GLISTERING_MELON_SLICE)),
                        GenericPressRecipe.of("golden_apple", CountedIngredient.ofItems(1, Items.APPLE), CountedIngredient.ofItems(8, Items.GOLD_INGOT),
                                5, OutputStack.of(Items.GOLDEN_APPLE)),
                        GenericPressRecipe.of("spray_can", CountedIngredient.ofItems(1, Items.BUCKET), CountedIngredient.ofItems(1, Items.COPPER_INGOT),
                                5f, OutputStack.of(FactoryItems.SPRAY_CAN)),
                        new RecipeHolder<>(recipeKey("press/spray_can_fill"), new FillSprayCanPressRecipe(12)),
                        GenericPressRecipe.of("bundle", CountedIngredient.ofItems(1, Items.LEATHER), CountedIngredient.ofItems(1, Items.STRING),
                                3, OutputStack.of(Items.BUNDLE)),
                        GenericPressRecipe.of("mace", CountedIngredient.ofItems(1, Items.HEAVY_CORE),
                                CountedIngredient.ofItems(1, Items.BREEZE_ROD),
                                6, OutputStack.of(Items.MACE)),

                        GenericPressRecipe.of("sunflower_to_plant_oil", "plant_oil", CountedIngredient.ofItems(1, Items.SUNFLOWER),
                                CountedIngredient.EMPTY,
                                8, List.of(), List.of(FactoryFluids.PLANT_OIL.of(FluidConstants.NUGGET * 80 / 100))),

                        GenericPressRecipe.of("seeds_to_plant_oil", "plant_oil", CountedIngredient.ofItems(1, Items.WHEAT_SEEDS),
                                CountedIngredient.EMPTY,
                                6, List.of(), List.of(FactoryFluids.PLANT_OIL.of(FluidConstants.NUGGET * 120 / 100))),

                        GenericPressRecipe.of("torchflower_seeds_to_plant_oil", "plant_oil", CountedIngredient.ofItems(1, Items.TORCHFLOWER_SEEDS),
                                CountedIngredient.EMPTY,
                                6, List.of(), List.of(FactoryFluids.PLANT_OIL.of(FluidConstants.NUGGET * 130 / 100))),

                        GenericPressRecipe.of("beetroot_seeds_to_plant_oil", "plant_oil", CountedIngredient.ofItems(1, Items.BEETROOT_SEEDS),
                                CountedIngredient.EMPTY,
                                6, List.of(), List.of(FactoryFluids.PLANT_OIL.of(FluidConstants.NUGGET * 70 / 100))),

                        GenericPressRecipe.of("pumpkin_seeds_to_plant_oil", "plant_oil", CountedIngredient.ofItems(1, Items.PUMPKIN_SEEDS),
                                CountedIngredient.EMPTY,
                                6, List.of(), List.of(FactoryFluids.PLANT_OIL.of(FluidConstants.NUGGET * 80 / 100))),

                        GenericPressRecipe.of("melon_seeds_to_plant_oil", "plant_oil", CountedIngredient.ofItems(1, Items.MELON_SEEDS),
                                CountedIngredient.EMPTY,
                                6, List.of(), List.of(FactoryFluids.PLANT_OIL.of(FluidConstants.NUGGET * 60 / 100)))
                );

                for (var i = 0; i < 5; i++) {
                    of(output, GenericPressRecipe.of("throwable_glass_bottle_" + i, "throwable_glass_bottle", CountedIngredient.ofItems(5 - i, Items.GLASS_BOTTLE),
                            CountedIngredient.ofItems(1, Items.GUNPOWDER), 7 - i, new OutputStack(new ItemStackTemplate(FactoryItems.THROWABLE_GLASS_BOTTLE, 5 - i), 1, 1)));
                    of(output, GenericPressRecipe.of("lingering_throwable_glass_bottle_" + i, "lingering_throwable_glass_bottle", CountedIngredient.ofItems(5 - i, FactoryItems.THROWABLE_GLASS_BOTTLE),
                            CountedIngredient.ofItemsRemainder(1, Items.DRAGON_BREATH, Items.GLASS_BOTTLE), 7 - i, new OutputStack(new ItemStackTemplate(FactoryItems.LINGERING_THROWABLE_GLASS_BOTTLE, 5 - i), 1, 1)));
                }

                {
                    var info = new Recipe.CommonInfo(true);
                    var lampInvertion = new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.REDSTONE, "lamp_invertion");
                    var none = new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.REDSTONE, "");
                    of(output,
                            new RecipeHolder<>(recipeKey("crafting/spray_can_fill"), new FillSprayCanCraftingRecipe(CraftingBookCategory.MISC)),
                            new RecipeHolder<>(recipeKey("crafting/inverted_colored_lamp"),
                                    new ShapelessComponentCopyRecipe(info, lampInvertion,
                                            new ItemStackTemplate(FactoryItems.INVERTED_LAMP),
                                            Ingredient.of(FactoryItems.LAMP),
                                            List.of(Ingredient.of(Items.REDSTONE_TORCH)),
                                            List.of(FactoryDataComponents.COLOR))),
                            new RecipeHolder<>(recipeKey("crafting/inverted_caged_lamp"),
                                    new ShapelessComponentCopyRecipe(info, lampInvertion,
                                            new ItemStackTemplate(FactoryItems.INVERTED_CAGED_LAMP),
                                            Ingredient.of(FactoryItems.CAGED_LAMP),
                                            List.of(Ingredient.of(Items.REDSTONE_TORCH)),
                                            List.of(FactoryDataComponents.COLOR))),
                            new RecipeHolder<>(recipeKey("crafting/caged_lamp"),
                                    new ShapelessComponentCopyRecipe(info, none,
                                            new ItemStackTemplate(FactoryItems.CAGED_LAMP),
                                            Ingredient.of(FactoryItems.LAMP),
                                            List.of(Ingredient.of(FactoryItems.METAL_GRID)),
                                            List.of(FactoryDataComponents.COLOR))),
                            new RecipeHolder<>(recipeKey("crafting/inverted_fixture_lamp"),
                                    new ShapelessComponentCopyRecipe(info, lampInvertion,
                                            new ItemStackTemplate(FactoryItems.INVERTED_FIXTURE_LAMP),
                                            Ingredient.of(FactoryItems.FIXTURE_LAMP),
                                            List.of(Ingredient.of(Items.REDSTONE_TORCH)),
                                            List.of(FactoryDataComponents.COLOR))),
                            new RecipeHolder<>(recipeKey("crafting/fixture_lamp"),
                                    new ShapelessComponentCopyRecipe(info, none,
                                            new ItemStackTemplate(FactoryItems.FIXTURE_LAMP, 3),
                                            Ingredient.of(FactoryItems.LAMP),
                                            List.of(Ingredient.of(FactoryItems.WOODEN_PLATE)),
                                            List.of(FactoryDataComponents.COLOR)))
                    );
                }

                {
                    var x = ShapedRecipeBuilderAccessor.createShapedRecipeBuilder(itemWrap, RecipeCategory.REDSTONE, ColoredItem.template(FactoryItems.LAMP, 1, -2))
                            .pattern("dps")
                            .pattern("rgr")
                            .pattern("sps")
                            .define('r', Items.REDSTONE).define('g', Items.GLOWSTONE)
                            .define('s', FactoryItems.SAW_DUST)
                            .define('p', Items.GLASS).define('d', ConventionalItemTags.DYES)
                            .group("polyfactory:colored_lamp")
                            .unlockedBy("get", InventoryChangeTrigger.TriggerInstance.hasItems(Items.GLOWSTONE));

                    x.save(output, recipeKey("colored_lamp/glass/regular_a"));
                }
                {
                    var x = ShapedRecipeBuilderAccessor.createShapedRecipeBuilder(itemWrap, RecipeCategory.REDSTONE, ColoredItem.template(FactoryItems.LAMP, 1, DyeColor.WHITE))
                            .pattern("sps")
                            .pattern("rgr")
                            .pattern("dps")
                            .define('r', Items.REDSTONE).define('g', Items.GLOWSTONE)
                            .define('s', FactoryItems.SAW_DUST)
                            .define('p', Items.GLASS).define('d', ConventionalItemTags.DYES)
                            .group("polyfactory:colored_lamp")
                            .unlockedBy("get", InventoryChangeTrigger.TriggerInstance.hasItems(Items.GLOWSTONE));
                    x.save(output, recipeKey("colored_lamp/glass/regular_b"));
                }
                this.dyedItem(FactoryItems.WINDMILL_SAIL, "");

                for (var dye : dyes) {
                    var dyeColor = DyeColor.byName(dye.builtInRegistryHolder().key().identifier().getPath().replace("_dye", ""), null);
                    if (dyeColor == null) {
                        throw new NullPointerException("dyeColor can't be null!");
                    }

                    {
                        var x = ShapedRecipeBuilderAccessor.createShapedRecipeBuilder(itemWrap, RecipeCategory.REDSTONE, ColoredItem.template(FactoryItems.LAMP, 1, dyeColor))
                                .pattern("sps")
                                .pattern("rgr")
                                .pattern("sps")
                                .define('r', Items.REDSTONE).define('g', Items.GLOWSTONE)
                                .define('s', FactoryItems.SAW_DUST)
                                .define('p', BuiltInRegistries.ITEM.getValue(Identifier.parse(dyeColor.getSerializedName() + "_stained_glass")))
                                .group("polyfactory:colored_lamp")
                                .unlockedBy("get", InventoryChangeTrigger.TriggerInstance.hasItems(Items.GLOWSTONE));

                        x.save(output, recipeKey("colored_lamp/glass/" + dyeColor));
                    }

                    {
                        var comp = DataComponentPatch.builder();

                        if (dye != Items.DYE.white()) {
                            comp.set(DataComponents.DYED_COLOR, new DyedItemColor(DyeColorExtra.getColor(dyeColor)));
                        }

                        ShapedRecipeBuilderAccessor.createShapedRecipeBuilder(itemWrap, RecipeCategory.REDSTONE, new ItemStackTemplate(FactoryItems.WINDMILL_SAIL, comp.build()))
                                .pattern(" sw")
                                .pattern(" ws")
                                .pattern("wsc")
                                .define('w', FactoryItems.WOODEN_PLATE).define('s', Items.STICK)
                                .define('c', BuiltInRegistries.ITEM.getValue(Identifier.parse(dyeColor.getSerializedName() + "_wool")))
                                .group("polyfactory:windmill_sail")
                                .unlockedBy("get_axle", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.WOODEN_PLATE))
                                .save(output, recipeKey("windmill_sail/wool/" + dyeColor));
                    }


                    {
                        var bundle = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(dyeColor.getSerializedName() + "_bundle"));
                        var shulker = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(dyeColor.getSerializedName() + "_shulker_box"));
                        of(output, TransformMixingRecipe.of(dyeColor.getSerializedName() + "_bundle", "bundle_coloring",
                                        this.tag(ItemTags.BUNDLES), List.of(Ingredient.of(dye)), 2, 2, 5, new ItemStackTemplate(bundle)),
                                TransformMixingRecipe.of(dyeColor.getSerializedName() + "_shulker", "shulker_coloring",
                                        this.tag(ItemTags.SHULKER_BOXES), List.of(Ingredient.of(dye)), 2, 2, 5, new ItemStackTemplate(shulker)
                                ));
                    }

                    {
                        var nameSolid = dyeColor.getSerializedName() + "_concrete";
                        var namePowder = nameSolid + "_powder";

                        var powder = BuiltInRegistries.ITEM.getValue(Identifier.parse(namePowder));
                        var solid = BuiltInRegistries.ITEM.getValue(Identifier.parse(nameSolid));
                        of(output, SimpleGrindingRecipe.of(nameSolid + "_to_powder", "concrete_to_powder",
                                Ingredient.of(solid), 3, 5, powder
                        ));

                        of(output, GenericMixingRecipe.ofCounted(namePowder, "concrete_powder",
                                List.of(CountedIngredient.ofTag(4, itemWrap.getOrThrow(ItemTags.SMELTS_TO_GLASS)), CountedIngredient.ofItems(4, Items.GRAVEL), CountedIngredient.ofItems(1, dye)),
                                4, 1, 13, new ItemStackTemplate(powder, 8)));

                        of(output, GenericMixingRecipe.ofCounted(nameSolid + "_direct", "concrete_direct",
                                List.of(CountedIngredient.ofTag(4, itemWrap.getOrThrow(ItemTags.SMELTS_TO_GLASS)),
                                        CountedIngredient.ofItems(4, Items.GRAVEL),
                                        CountedIngredient.ofTag(0, lookupTag(ConventionalItemTags.WATER_BUCKETS)),
                                        CountedIngredient.ofItems(1, dye)),
                                5, 1, 15, new ItemStackTemplate(solid, 8)));

                        of(output, GenericMixingRecipe.ofCounted(nameSolid + "_from_powder", "concrete_water",
                                List.of(CountedIngredient.ofItems(1, powder), CountedIngredient.ofTag(0, lookupTag(ConventionalItemTags.WATER_BUCKETS))),
                                1, 1, 4, new ItemStackTemplate(solid, 1)));


                        of(output, GenericMixingRecipe.ofCounted(nameSolid + "_direct_new", "concrete_direct",
                                List.of(CountedIngredient.ofTag(4, itemWrap.getOrThrow(ItemTags.SMELTS_TO_GLASS)),
                                        CountedIngredient.ofItems(4, Items.GRAVEL),
                                        CountedIngredient.ofItems(1, dye)),
                                List.of(new FluidInputStack(FactoryFluids.WATER.defaultInstance(), FluidConstants.BOTTLE, FluidConstants.BOTTLE / 10)),
                                5, 1, 15, 0f, new ItemStackTemplate(solid, 8)));

                        of(output, GenericMixingRecipe.ofCounted(nameSolid + "_from_powder_new", "concrete_water",
                                List.of(CountedIngredient.ofItems(1, powder)),
                                List.of(new FluidInputStack(FactoryFluids.WATER.defaultInstance(), FluidConstants.BOTTLE, FluidConstants.BOTTLE / 10)),
                                1, 1, 4, 0f, new ItemStackTemplate(solid, 1)));
                    }
                }

                of(output,
                        new RecipeHolder<>(recipeKey("mixing/firework_star"), new FireworkStarMixingRecipe(4, 4, 17))
                );

                of(output,
                        new RecipeHolder<>(recipeKey("mixing/artificial_dye"), new ArtificialDyeMixingRecipe(3, 4, 15))
                );
                this.shapeless(RecipeCategory.COMBAT, FactoryItems.DYNAMITE)
                        .requires(Items.PAPER, 1).requires(FactoryItems.SAW_DUST, 1).requires(Items.GUNPOWDER, 2).requires(ItemTags.SAND)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(Items.GUNPOWDER))
                        .save(output);

                this.shapeless(RecipeCategory.COMBAT, FactoryItems.STICKY_DYNAMITE)
                        .requires(FactoryItems.DYNAMITE, 1).requires(Items.SLIME_BALL, 1)
                        .unlockedBy("get_item", InventoryChangeTrigger.TriggerInstance.hasItems(Items.GUNPOWDER))
                        .save(output);

                of(output,
                        GenericMixingRecipe.ofCounted("treated_dried_kelp", List.of(CountedIngredient.ofItems(16, Items.DRIED_KELP), CountedIngredient.ofItems(1, Items.DYE.black())), 2, 1, 6f, 0.2f, new ItemStackTemplate(FactoryItems.TREATED_DRIED_KELP, 16)),
                        GenericMixingRecipe.ofCounted("fermented_spider_eye", List.of(CountedIngredient.ofItems(1, Items.SPIDER_EYE),
                                        CountedIngredient.ofItems(1, Items.SUGAR),
                                        CountedIngredient.ofItems(1, Items.BROWN_MUSHROOM)), 3, 4, 8f,
                                new ItemStackTemplate(Items.FERMENTED_SPIDER_EYE, 1)),

                        GenericMixingRecipe.ofCounted("fire_charge", List.of(CountedIngredient.ofItems(1, Items.GUNPOWDER),
                                        CountedIngredient.ofTag(1, itemWrap.getOrThrow(ItemTags.COALS)),
                                        CountedIngredient.ofItems(1, Items.BLAZE_POWDER)), 3, 4, 8f,
                                new ItemStackTemplate(Items.FIRE_CHARGE, 1)),
                        GenericMixingRecipe.ofCounted("magma_cream", List.of(CountedIngredient.ofItems(1, Items.SLIME_BALL),
                                        CountedIngredient.ofItems(1, Items.BLAZE_POWDER)), 3, 4, 8f,
                                new ItemStackTemplate(Items.MAGMA_CREAM, 1)),
                        GenericMixingRecipe.of("coarse_dirt",
                                List.of(Ingredient.of(Items.DIRT), Ingredient.of(Items.GRAVEL)), 2, 4, 10, new ItemStackTemplate(Items.COARSE_DIRT, 2)),
                        GenericMixingRecipe.of("packed_mud",
                                List.of(Ingredient.of(Items.WHEAT), Ingredient.of(Items.MUD)), 2, 4, 10, new ItemStackTemplate(Items.PACKED_MUD)),
                        GenericMixingRecipe.ofCounted("cake", "cake",
                                List.of(CountedIngredient.ofItems(2, Items.WHEAT), CountedIngredient.ofItems(2, Items.SUGAR),
                                        CountedIngredient.ofItems(1, Items.EGG),
                                        CountedIngredient.ofItemsRemainder(2, Items.MILK_BUCKET, Items.BUCKET)),
                                3, 4, 10, new ItemStackTemplate(Items.CAKE)),
                        GenericMixingRecipe.ofCounted("cake_fluid", "cake",
                                List.of(CountedIngredient.ofItems(2, Items.WHEAT), CountedIngredient.ofItems(2, Items.SUGAR),
                                        CountedIngredient.ofItems(1, Items.EGG)), List.of(FluidInputStack.from(FactoryFluids.MILK.of((long) (FluidConstants.BUCKET * 1.8f)))),
                                3, 4, 10, new ItemStackTemplate(Items.CAKE)),
                        GenericMixingRecipe.ofCounted("pumpkin_pie",
                                List.of(CountedIngredient.ofItems(1, Items.PUMPKIN), CountedIngredient.ofItems(1, Items.SUGAR),
                                        CountedIngredient.ofItems(1, Items.EGG)),
                                3, 4, 10, new ItemStackTemplate(Items.PUMPKIN_PIE, 2)),
                        GenericMixingRecipe.ofCounted("mushroom_stew",
                                List.of(CountedIngredient.ofItems(1, Items.RED_MUSHROOM), CountedIngredient.ofItems(1, Items.BROWN_MUSHROOM),
                                        CountedIngredient.ofItems(2, Items.BOWL)),
                                2, 4, 10, OutputStack.of(Items.MUSHROOM_STEW, 1, 2)),
                        GenericMixingRecipe.ofCounted("beetroot_soup",
                                List.of(CountedIngredient.ofItems(3, Items.BEETROOT),
                                        CountedIngredient.ofItems(1, Items.BOWL)),
                                2, 4, 10, new ItemStackTemplate(Items.BEETROOT_SOUP, 1)),
                        GenericMixingRecipe.ofCounted("rabbit_stew",
                                List.of(CountedIngredient.ofItems(1, Items.COOKED_RABBIT),
                                        CountedIngredient.ofItems(2, Items.BAKED_POTATO),
                                        CountedIngredient.ofItems(2, Items.CARROT),
                                        CountedIngredient.ofItems(2, Items.BROWN_MUSHROOM),
                                        CountedIngredient.ofItems(3, Items.BOWL)),
                                2, 4, 10, OutputStack.of(Items.RABBIT_STEW, 1, 3)),
                        GenericMixingRecipe.ofCounted("cookie",
                                List.of(CountedIngredient.ofItems(2, Items.WHEAT), CountedIngredient.ofItems(1, Items.COCOA_BEANS)),
                                2, 4, 10, new ItemStackTemplate(Items.COOKIE, 10)),
                        GenericMixingRecipe.ofCounted("bread",
                                List.of(CountedIngredient.ofItems(2, Items.WHEAT)),
                                2, 4, 10, new ItemStackTemplate(Items.BREAD, 1)),
                        GenericMixingRecipe.ofCounted("steel_alloy_mixture",
                                List.of(CountedIngredient.ofItems(3, Items.IRON_INGOT), CountedIngredient.ofItems(2, FactoryItems.COAL_DUST),
                                        CountedIngredient.ofItems(1, Items.REDSTONE)),
                                2, 4, 15, new ItemStackTemplate(FactoryItems.STEEL_ALLOY_MIXTURE, 2)),
                        GenericMixingRecipe.ofCounted("tnt",
                                List.of(CountedIngredient.ofTag(4, itemWrap.getOrThrow(ItemTags.SMELTS_TO_GLASS)), CountedIngredient.ofItems(5, Items.GUNPOWDER)),
                                2, 4, 16, new ItemStackTemplate(Items.TNT)),
                        GenericMixingRecipe.ofCounted("redstone_to_glowstone",
                                List.of(CountedIngredient.ofItems(8, Items.REDSTONE), CountedIngredient.ofItems(1, Items.BLAZE_POWDER)),
                                8, 4, 16, new ItemStackTemplate(Items.GLOWSTONE_DUST, 12)),
                        GenericMixingRecipe.ofCounted("redstone_to_glowstone_2",
                                List.of(CountedIngredient.ofItems(8, Items.REDSTONE), CountedIngredient.ofItems(3, FactoryItems.NETHERRACK_DUST)),
                                8, 5, 16, new ItemStackTemplate(Items.GLOWSTONE_DUST, 8)),
                        GenericMixingRecipe.ofCounted("dynamite",
                                List.of(CountedIngredient.ofItems(1, Items.PAPER), CountedIngredient.ofItems(1, FactoryItems.SAW_DUST), CountedIngredient.ofTag(1, itemWrap.getOrThrow(ItemTags.SAND)), CountedIngredient.ofItems(2, Items.GUNPOWDER)),
                                2, 1, 6f, new ItemStackTemplate(FactoryItems.DYNAMITE, 1)),
                        GenericMixingRecipe.ofCounted("gunpowder", "gunpowder",
                                List.of(CountedIngredient.ofItems(5, FactoryItems.NETHERRACK_DUST),
                                        CountedIngredient.ofItems(1, FactoryItems.COAL_DUST),
                                        CountedIngredient.ofItems(1, FactoryItems.SAW_DUST)
                                ), List.of(),
                                3, 1, 20f, 0.3f, new ItemStackTemplate(Items.GUNPOWDER)),
                        GenericMixingRecipe.ofCounted("gunpowder_sulfuric", "gunpowder",
                                List.of(CountedIngredient.ofItems(2, FactoryItems.SULFUR_DUST),
                                        CountedIngredient.ofItems(1, FactoryItems.COAL_DUST),
                                        CountedIngredient.ofItems(1, FactoryItems.SAW_DUST)
                                ), List.of(),
                                1.5, 1, 15f, 0.3f, new ItemStackTemplate(Items.GUNPOWDER)),
                        GenericMixingRecipe.ofCounted("ender_infused_amethyst_shard",
                                List.of(CountedIngredient.ofItems(2, FactoryItems.ENDER_DUST),
                                        CountedIngredient.ofItems(1, Items.AMETHYST_SHARD)
                                ),
                                5, 5, 10f, 0.6f, new ItemStackTemplate(FactoryItems.ENDER_INFUSED_AMETHYST_SHARD)),
                        GenericMixingRecipe.ofCounted("honey_block_to_liquid", "",
                                List.of(CountedIngredient.ofItems(1, Items.HONEY_BLOCK)),
                                null,
                                6, 3, 10f, 0.3f, List.of(), List.of(FactoryFluids.HONEY.ofBucket())),
                        GenericMixingRecipe.ofCounted("slime_block_to_liquid", "slime_to_liquid",
                                List.of(CountedIngredient.ofItems(1, Items.SLIME_BLOCK)),
                                null,
                                8, 3, 10f, 0.3f, List.of(), List.of(FactoryFluids.SLIME.ofBucket())),
                        GenericMixingRecipe.ofCounted("slime_ball_to_liquid", "slime_to_liquid",
                                List.of(CountedIngredient.ofItems(1, Items.SLIME_BALL)),
                                null,
                                1, 3, 10f, 0.3f, List.of(), List.of(FactoryFluids.SLIME.of(FluidConstants.BLOCK / 9))),
                        GenericMixingRecipe.ofCounted("mud", "",
                                List.of(CountedIngredient.ofItems(1, Items.DIRT)),
                                List.of(FluidInputStack.from(FactoryFluids.WATER.ofBottle())),
                                1, 6, 18f, 0f, new ItemStackTemplate(Items.MUD), List.of()),
                        GenericMixingRecipe.ofCounted("snow_fluid", "",
                                List.of(),
                                List.of(FluidInputStack.from(FactoryFluids.WATER.of(800))),
                                1, 1, 3f, Float.NEGATIVE_INFINITY, -0.05f, List.of(), List.of(FactoryFluids.SNOW.of(1000))),
                        GenericMixingRecipe.ofCounted("fertilizer", "",
                                List.of(
                                        CountedIngredient.ofItems(1, Items.BONE_MEAL),
                                        CountedIngredient.ofItems(2, FactoryItems.BIOMASS)
                                ),
                                List.of(FluidInputStack.from(FactoryFluids.WATER.of(FluidConstants.NUGGET * 2))),
                                2, 1, 10f, 0, List.of(), List.of(FactoryFluids.FERTILIZER.of(FluidConstants.NUGGET * 3 / 2))),


                        RatedFluidMixingMixingRecipe.of("biodiesel", "",
                                List.of(FluidInputStack.from(FactoryFluids.PLANT_OIL.of(10)), FluidInputStack.from(FactoryFluids.ETHANOL.of(10))),
                                1d, 2f, 15f, -0.1f, 0.3,
                                400, List.of(FactoryFluids.BIODIESEL.of(18)))
                );

                // Todo
                /*for (var recipe : ((PotionBrewingAccessor) PotionBrewing.bootstrap(FeatureFlagSet.of(FeatureFlags.VANILLA))).getPotionMixes()) {
                    var from = FactoryFluids.getPotion(recipe.from());
                    var to = FactoryFluids.getPotion(recipe.to());
                    var b = new StringBuilder("mixing/brewing/");
                    b.append(getShortString(recipe.from()));
                    b.append("_with_");
                    for (var stack : recipe.ingredient().items().toList()) {
                        //noinspection deprecation
                        b.append(getShortString(stack));
                        b.append("_");
                    }
                    b.append("to_");
                    b.append(getShortString(recipe.to()));
                    output.accept(
                            recipeKey(b.toString()),
                            new BrewingMixingRecipe(getShortString(recipe.to()).replace("long_", "").replace("strong_", ""), recipe.ingredient(), from, to, FluidConstants.BOTTLE, FluidConstants.BOTTLE * 6,
                                    20, 15, 30, 0.7f, 2f), null
                    );
                }*/

                of(output,
                        SimpleFermentingRecipe.of("sugar_cane", "", Ingredient.of(Items.SUGAR_CANE), OutputStack.of(FactoryItems.BIOMASS, 0.3f), FactoryFluids.ETHANOL.ofNuggets(3), 140),
                        SimpleFermentingRecipe.of("potato", "", Ingredient.of(Items.POTATO), OutputStack.of(FactoryItems.BIOMASS, 0.45f), FactoryFluids.ETHANOL.ofNuggets(6), 130),
                        SimpleFermentingRecipe.of("poisonous_potato", "", Ingredient.of(Items.POISONOUS_POTATO), OutputStack.of(FactoryItems.BIOMASS, 0.35f), FactoryFluids.ETHANOL.ofNuggets(10), 90),
                        SimpleFermentingRecipe.of("sweet_berries", "", Ingredient.of(Items.SWEET_BERRIES), OutputStack.of(FactoryItems.BIOMASS, 0.2f), FactoryFluids.ETHANOL.ofNuggets(3), 120),
                        SimpleFermentingRecipe.of("glow_berries", "", Ingredient.of(Items.GLOW_BERRIES), OutputStack.of(FactoryItems.BIOMASS, 0.2f), FactoryFluids.ETHANOL.ofNuggets(5), 160),
                        SimpleFermentingRecipe.of("apple", "", Ingredient.of(Items.APPLE), OutputStack.of(FactoryItems.BIOMASS, 0.1f), FactoryFluids.ETHANOL.ofNuggets(1), 130),
                        SimpleFermentingRecipe.of("beetroot", "", Ingredient.of(Items.BEETROOT), OutputStack.of(FactoryItems.BIOMASS, 0.25f), FactoryFluids.ETHANOL.ofNuggets(5), 110),
                        SimpleFermentingRecipe.of("pumpkin", "", Ingredient.of(Items.PUMPKIN), List.of(OutputStack.of(FactoryItems.BIOMASS, 0.6f), OutputStack.of(Items.PUMPKIN_SEEDS, 1, 2), OutputStack.of(Items.PUMPKIN_SEEDS, 0.5f)), FactoryFluids.ETHANOL.ofNuggets(5), 120),
                        SimpleFermentingRecipe.of("melon_block", "", Ingredient.of(Items.MELON), List.of(OutputStack.of(FactoryItems.BIOMASS, 0.5f), OutputStack.of(Items.MELON_SEEDS, 1, 2), OutputStack.of(Items.MELON_SEEDS, 0.5f)), FactoryFluids.ETHANOL.ofNuggets(1), 120),
                        SimpleFermentingRecipe.of("melon_slice", "", Ingredient.of(Items.MELON_SLICE), OutputStack.of(FactoryItems.BIOMASS, 0.05f), 120),

                        SimpleFermentingRecipe.of("cheese", "", Ingredient.of(Items.MILK_BUCKET), FactoryItems.CHEESE_WHEEL, 250),
                        SimpleFermentingRecipe.of("biomass_small", "", Ingredient.of(lookupTag(FactoryItemTags.FERMENTER_TO_BIOMASS_SMALL)), OutputStack.of(FactoryItems.BIOMASS, 0.10f), 80),
                        SimpleFermentingRecipe.of("biomass_medium", "", Ingredient.of(lookupTag(FactoryItemTags.FERMENTER_TO_BIOMASS_MEDIUM)), OutputStack.of(FactoryItems.BIOMASS, 0.40f), 110)//,
                        //SimpleFermentingRecipe.of("biomass_large", "", Ingredient.of(fakeTag(FactoryItemTags.FERMENTER_TO_BIOMASS_LARGE)), OutputStack.of(FactoryItems.BIOMASS, 0.75f, 2), 140)
                        );

                this.shapeless(RecipeCategory.FOOD, FactoryItems.CHEESE_WEDGE, 7)
                        .unlockedBy("cheese", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.CHEESE_WHEEL))
                        .requires(FactoryItems.CHEESE_WHEEL)
                        .save(output, "cheese_wheel_to_wedge");

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.STEEL_GEAR, 3)
                        .unlockedBy("steel_ingot", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .pattern(" i ")
                        .pattern("i i")
                        .pattern(" i ")
                        .define('i', FactoryItems.STEEL_INGOT)
                        .save(output);

                this.shapeless(RecipeCategory.REDSTONE, FactoryItems.LARGE_STEEL_GEAR)
                        .unlockedBy("steel_ingot", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .requires(FactoryItems.STEEL_INGOT, 1)
                        .requires(FactoryItems.STEEL_GEAR)
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.TACHOMETER, 1)
                        .unlockedBy("steel_ingot", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .pattern("#c#")
                        .pattern("-=-")
                        .pattern("#c#")
                        .define('#', FactoryItems.STEEL_PLATE)
                        .define('c', Items.COPPER_INGOT)
                        .define('-', FactoryItems.AXLE)
                        .define('=', ItemTags.PLANKS)
                        .save(output);

                this.shaped(RecipeCategory.REDSTONE, FactoryItems.STRESSOMETER, 1)
                        .unlockedBy("steel_ingot", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.STEEL_INGOT))
                        .pattern("#c#")
                        .pattern("-=-")
                        .pattern("#c#")
                        .define('#', FactoryItems.STEEL_PLATE)
                        .define('c', Items.GOLD_INGOT)
                        .define('-', FactoryItems.AXLE)
                        .define('=', ItemTags.PLANKS)
                        .save(output);

                output.accept(recipeKey("crafting/prt_key_setter"), new PRTKeySetterCraftingRecipe(CraftingBookCategory.MISC), null);


                fluidBase(output, Items.LAVA_BUCKET, Items.BUCKET, FactoryFluids.LAVA.ofBucket(), SoundEvents.BUCKET_FILL_LAVA, SoundEvents.BUCKET_EMPTY_LAVA);
                fluidBase(output, Items.WATER_BUCKET, Items.BUCKET, FactoryFluids.WATER.ofBucket(), SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY);
                fluidBase(output, Items.MILK_BUCKET, Items.BUCKET, FactoryFluids.MILK.ofBucket(), SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY);
                fluidBase(output, Items.POWDER_SNOW_BUCKET, Items.BUCKET, FactoryFluids.SNOW.ofBucket(), SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundEvents.BUCKET_EMPTY_POWDER_SNOW.value());
                fluidBase(output, FactoryItems.HONEY_BUCKET, Items.BUCKET, FactoryFluids.HONEY.ofBucket(), FactorySoundEvents.ITEM_BUCKET_FILL_HONEY, FactorySoundEvents.ITEM_BUCKET_EMPTY_HONEY);
                fluidBase(output, Items.HONEY_BOTTLE, Items.GLASS_BOTTLE, FactoryFluids.HONEY.of(FluidConstants.BLOCK / 4), SoundEvents.BOTTLE_FILL, SoundEvents.BOTTLE_EMPTY);
                fluidBase(output, FactoryItems.SLIME_BUCKET, Items.BUCKET, FactoryFluids.SLIME.ofBucket(), FactorySoundEvents.ITEM_BUCKET_FILL_SLIME, FactorySoundEvents.ITEM_BUCKET_EMPTY_SLIME);
                fluidBase(output, FactoryItems.EXPERIENCE_BUCKET, Items.BUCKET, FactoryFluids.EXPERIENCE.ofBucket(), SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY);
                fluidBase(output, FactoryItems.PLANT_OIL_BUCKET, Items.BUCKET, FactoryFluids.PLANT_OIL.ofBucket(), SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY);
                fluidBase(output, FactoryItems.ETHANOL_BUCKET, Items.BUCKET, FactoryFluids.ETHANOL.ofBucket(), SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY);
                fluidBase(output, FactoryItems.BIODIESEL_BUCKET, Items.BUCKET, FactoryFluids.BIODIESEL.ofBucket(), SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY);
                fluidBase(output, FactoryItems.FERTILIZER_BUCKET, Items.BUCKET, FactoryFluids.FERTILIZER.ofBucket(), SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY);

                fluidBasePotion(output, Items.POTION, Items.GLASS_BOTTLE, FluidConstants.BOTTLE, SoundEvents.BOTTLE_FILL, SoundEvents.BOTTLE_EMPTY);
                fluidBasePotion(output, Items.SPLASH_POTION, FactoryItems.THROWABLE_GLASS_BOTTLE, FluidConstants.BOTTLE, SoundEvents.BOTTLE_FILL, SoundEvents.BOTTLE_EMPTY);
                fluidBasePotion(output, Items.LINGERING_POTION, FactoryItems.LINGERING_THROWABLE_GLASS_BOTTLE, FluidConstants.BOTTLE, SoundEvents.BOTTLE_FILL, SoundEvents.BOTTLE_EMPTY);
                fluidBasePotion(output, FactoryItems.BRITTLE_POTION, FactoryItems.BRITTLE_GLASS_BOTTLE, FluidConstants.BOTTLE, SoundEvents.BOTTLE_FILL, SoundEvents.BOTTLE_EMPTY);

                output.accept(recipeKey("drain/container_empty"), new ContainerEmptyDrainRecipe(Ingredient.of(lookupTag(FactoryItemTags.DYNAMIC_FLUID_INTERACTION))), null);
                output.accept(recipeKey("spout/container_fill"), new ContainerFillSpoutRecipe(Ingredient.of(lookupTag(FactoryItemTags.DYNAMIC_FLUID_INTERACTION))), null);

                output.accept(recipeKey("spout/experience_repair"), new RepairSpoutRecipe(), null);
                output.accept(recipeKey("spout/sticky_piston"), SimpleSpoutRecipe.toItem(Items.PISTON, FactoryFluids.SLIME.of(FluidConstants.BLOCK / 10), Items.STICKY_PISTON, SoundEvents.SLIME_BLOCK.placeSound().orElseThrow().value()), null);
                output.accept(recipeKey("spout/sticky_conveyor"), SimpleSpoutRecipe.toItem(FactoryItems.CONVEYOR, FactoryFluids.SLIME.of(FluidConstants.BLOCK / 10), FactoryItems.STICKY_CONVEYOR, SoundEvents.SLIME_BLOCK.placeSound().orElseThrow().value()), null);
                output.accept(recipeKey("spout/sticky_dynamite"), SimpleSpoutRecipe.toItem(FactoryItems.DYNAMITE, FactoryFluids.SLIME.of(FluidConstants.BLOCK / 10), FactoryItems.STICKY_DYNAMITE, SoundEvents.SLIME_BLOCK.placeSound().orElseThrow().value()), null);
                output.accept(recipeKey("spout/brittle_glass_bottle"), SimpleSpoutRecipe.toItem(Items.GLASS_BOTTLE, FactoryFluids.LAVA.of(FluidConstants.NUGGET), FactoryItems.BRITTLE_GLASS_BOTTLE, SoundEvents.GLASS.hitSound().orElseThrow().value()), null);
                output.accept(recipeKey("spout/brittle_potion"), SimpleSpoutRecipe.toItemCopy(Items.POTION, FactoryFluids.LAVA.of(FluidConstants.NUGGET), FactoryItems.BRITTLE_POTION, SoundEvents.GLASS.hitSound().orElseThrow().value()), null);
                output.accept(recipeKey("spout/slimeball"), SimpleSpoutRecipe.template(Items.BOWL,
                        FactoryFluids.SLIME.of(FluidConstants.INGOT), Items.SLIME_BALL, SoundEvents.SLIME_BLOCK.placeSound().orElseThrow().value()), null);
                output.accept(recipeKey("spout/snowball"), SimpleSpoutRecipe.template(Items.BOWL,
                        FactoryFluids.SNOW.of(FluidConstants.BLOCK / 4), Items.SNOWBALL, SoundEvents.SNOW.placeSound().orElseThrow().value()), null);


                spoutAndCasting("honeyed_apple", Items.APPLE, FactoryFluids.HONEY.of(FluidConstants.BLOCK / 4), FactoryItems.HONEYED_APPLE, SoundEvents.HONEY_BLOCK.placeSound().orElseThrow().value(), 0, 0);
                spoutAndCasting("golden_apple", Items.APPLE, FactoryFluids.GOLD.of(FluidConstants.INGOT * 7), Items.GOLDEN_APPLE, FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value(), 20, 50);
                spoutAndCasting("golden_carrot", Items.CARROT, FactoryFluids.GOLD.of(FluidConstants.NUGGET * 7), Items.GOLDEN_CARROT, FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value(), 20, 50);
                spoutAndCasting("golden_tiny_potato", FactoryItems.TINY_POTATO_SPRING, FactoryFluids.GOLD.of(FluidConstants.INGOT * 3), FactoryItems.GOLDEN_TINY_POTATO_SPRING, FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value(), 20, 50);


                output.accept(recipeKey("casting/cauldron/honey_block"),
                        SimpleCauldronCastingRecipe.toItem(FactoryFluids.HONEY.of(FluidConstants.BLOCK), Items.HONEY_BLOCK, SoundEvents.HONEY_BLOCK.placeSound().orElseThrow().value(), 0), null);
                output.accept(recipeKey("casting/cauldron/slime_block"),
                        SimpleCauldronCastingRecipe.toItem(FactoryFluids.SLIME.of(FluidConstants.BLOCK), Items.SLIME_BLOCK, SoundEvents.SLIME_BLOCK.placeSound().orElseThrow().value(), 0), null);
                output.accept(recipeKey("casting/cauldron/snow_block"),
                        SimpleCauldronCastingRecipe.toItem(FactoryFluids.SNOW.of(FluidConstants.BLOCK), Items.SNOW_BLOCK, SoundEvents.SNOW.placeSound().orElseThrow().value(), 0), null);

                destructiveItemCreatingFluidInteraction(output, "honey_lava", 1, List.of(FactoryFluids.HONEY.of(8000), FactoryFluids.LAVA.of(4000)),
                        OutputStack.of(FactoryItems.CRISPY_HONEY, 0.15f, 1), ParticleTypes.LARGE_SMOKE, FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value());

                for (var i : List.of(FactoryFluids.WATER, FactoryFluids.MILK)) {
                    for (var s : List.of(
                            new Pair<>(FactoryFluids.LAVA.of(3000), OutputStack.of(Items.FLINT, 0.15f, 1)),
                            new Pair<>(FactoryFluids.IRON.of(FluidConstants.NUGGET), OutputStack.of(Items.IRON_NUGGET, 0.9f, 1)),
                            new Pair<>(FactoryFluids.GOLD.of(FluidConstants.NUGGET), OutputStack.of(Items.GOLD_NUGGET, 0.9f, 1)),
                            new Pair<>(FactoryFluids.COPPER.of(FluidConstants.NUGGET), OutputStack.of(Items.COPPER_NUGGET, 0.9f, 1)),
                            new Pair<>(FactoryFluids.STEEL.of(FluidConstants.NUGGET), OutputStack.of(FactoryItems.STEEL_NUGGET, 0.9f, 1))
                    )) {
                        destructiveItemCreatingFluidInteraction(output, fluidInteractionName(i, s.getFirst().type()),
                                (int) (3000 / FluidConstants.NUGGET), List.of(i.of(s.getFirst().amount() * 2), s.getFirst()),
                                s.getSecond(), ParticleTypes.LARGE_SMOKE, FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value());
                    }
                }

                for (var s : List.of(
                        FactoryFluids.LAVA,
                        FactoryFluids.IRON,
                        FactoryFluids.GOLD,
                        FactoryFluids.COPPER,
                        FactoryFluids.STEEL,
                        FactoryFluids.GLASS
                )) {
                    destructiveEffectOnlyFluidInteraction(output, fluidInteractionName(FactoryFluids.BIODIESEL, s),
                            100,
                            List.of(FactoryFluids.BIODIESEL.ofMilliBucket(10), s.ofMilliBucket(1)),
                            ExplodeFluidInteractionEffect.simple(this.output, 1.5f / 100f, 2f / 100f)
                            );
                }

                output.accept(recipeKey("fluid_interaction/snow_melting"), new SimpleFluidInteractionRecipe(
                        List.of(FluidInputStack.from(FactoryFluids.SNOW.of(1000))),
                        List.of(FactoryFluids.WATER.of(800)),
                        List.of(),
                        Optional.empty(), Optional.empty(), 0, BlockHeat.TORCH, Float.POSITIVE_INFINITY, 1, List.of()
                ), null);

                smelteryOreSet(FactoryFluids.IRON, FactoryFluidConstants.IRON_INGOT_MELTING, ItemTags.IRON_ORES, Items.RAW_IRON, Items.RAW_IRON_BLOCK,
                        FactoryItems.CRUSHED_RAW_IRON, Items.IRON_INGOT, Items.IRON_NUGGET, FactoryItems.RAW_IRON_NUGGET, Items.IRON_BLOCK, null);
                of(output,
                        SimpleSmelteryRecipe.of("minecraft_iron", Items.ANVIL, FactoryFluids.IRON.of(FluidConstants.INGOT * (9 * 3 + 4) * 3 / 4), FactoryFluidConstants.IRON_INGOT_MELTING * (9 * 3 + 4) * 3 / 4),
                        SimpleSmelteryRecipe.of("minecraft_iron", Items.CHIPPED_ANVIL, FactoryFluids.IRON.of(FluidConstants.INGOT * (9 * 3 + 4) * 2 / 4), FactoryFluidConstants.IRON_INGOT_MELTING * (9 * 3 + 4) * 3 / 4),
                        SimpleSmelteryRecipe.of("minecraft_iron", Items.DAMAGED_ANVIL, FactoryFluids.IRON.of(FluidConstants.INGOT * (9 * 3 + 4) / 4), FactoryFluidConstants.IRON_INGOT_MELTING * (9 * 3 + 4) * 2 / 4),
                        SimpleSmelteryRecipe.of("minecraft_iron", Items.BUCKET, FactoryFluids.IRON.of(FluidConstants.INGOT * 2), FactoryFluidConstants.IRON_INGOT_MELTING * 2),
                        SimpleSmelteryRecipe.of("minecraft_iron", Items.CAULDRON, FactoryFluids.IRON.of(FluidConstants.INGOT * 6), FactoryFluidConstants.IRON_INGOT_MELTING * 6),
                        SimpleSmelteryRecipe.of("minecraft_iron", Items.IRON_CHAIN, FactoryFluids.IRON.of(FluidConstants.INGOT / 2), FactoryFluidConstants.IRON_INGOT_MELTING),
                        SimpleSmelteryRecipe.of("minecraft_iron", Items.HEAVY_WEIGHTED_PRESSURE_PLATE, FactoryFluids.IRON.of(FluidConstants.INGOT / 2), FactoryFluidConstants.IRON_INGOT_MELTING),
                        SimpleSmelteryRecipe.of("minecraft_iron", Items.IRON_BARS, FactoryFluids.IRON.of(FluidConstants.INGOT * 6 / 16), FactoryFluidConstants.IRON_INGOT_MELTING * 6 / 16),
                        SimpleSmelteryRecipe.of("minecraft_iron", Items.IRON_DOOR, FactoryFluids.IRON.of(FluidConstants.INGOT), FactoryFluidConstants.IRON_INGOT_MELTING),
                        SimpleSmelteryRecipe.of("minecraft_iron", Items.IRON_TRAPDOOR, FactoryFluids.IRON.of(FluidConstants.INGOT * 2), FactoryFluidConstants.IRON_INGOT_MELTING * 2),
                        SimpleSmelteryRecipe.of("minecraft_iron", Items.MINECART, FactoryFluids.IRON.of(FluidConstants.INGOT * 3), FactoryFluidConstants.IRON_INGOT_MELTING * 3)
                );

                smelteryOreSet(FactoryFluids.GOLD, FactoryFluidConstants.GOLD_INGOT_MELTING, ItemTags.GOLD_ORES, Items.RAW_GOLD, Items.RAW_GOLD_BLOCK,
                        FactoryItems.CRUSHED_RAW_GOLD, Items.GOLD_INGOT, Items.GOLD_NUGGET, FactoryItems.RAW_GOLD_NUGGET, Items.GOLD_BLOCK, null);
                smelteryOreSet(FactoryFluids.COPPER, FactoryFluidConstants.COPPER_INGOT_MELTING, ItemTags.COPPER_ORES, Items.RAW_COPPER, Items.RAW_COPPER_BLOCK,
                        FactoryItems.CRUSHED_RAW_COPPER, Items.COPPER_INGOT, Items.COPPER_NUGGET, FactoryItems.RAW_COPPER_NUGGET, Items.COPPER_BLOCK.weathering().unaffected(), FactoryItems.COPPER_PLATE);


                of(output,
                        //SimpleSmelteryRecipe.of("minecraft_copper", ConventionalItemTags.STORAGE_BLOCKS_COPPER, FactoryFluids.COPPER.of(FluidConstants.BLOCK), FactoryFluidConstants.COPPER_INGOT_COOLING * 9),
                        SimpleSmelteryRecipe.of("minecraft_copper", FactoryItems.PIPE, FactoryFluids.COPPER.of(FluidConstants.INGOT * 2), FactoryFluidConstants.COPPER_INGOT_MELTING * 2)
                );

                moldRecipes(FactoryItems.PIPE_MOLD, FactoryFluids.COPPER.of(FluidConstants.INGOT * 2), FactoryItems.PIPE);

                smelteryOreSet(FactoryFluids.STEEL, FactoryFluidConstants.STEEL_INGOT_MELTING, null, FactoryItems.STEEL_ALLOY_MIXTURE, null,
                        null, FactoryItems.STEEL_INGOT, FactoryItems.STEEL_NUGGET, null, FactoryItems.STEEL_BLOCK, FactoryItems.STEEL_PLATE);

                // Smeltery Steel recycling
                of(output,
                        SimpleSmelteryRecipe.of("polyfactory_steel", FactoryItems.STEEL_BUTTON, FactoryFluids.STEEL.of(FluidConstants.INGOT), FactoryFluidConstants.STEEL_INGOT_MELTING),
                        SimpleSmelteryRecipe.of("polyfactory_steel", FactoryItems.STEEL_MACHINE_GEARBOX, FactoryFluids.STEEL.of(FluidConstants.INGOT * 10), FactoryFluidConstants.STEEL_INGOT_MELTING * 10),
                        SimpleSmelteryRecipe.of("polyfactory_steel", FactoryItems.STEEL_GEAR, FactoryFluids.STEEL.of(FluidConstants.INGOT), FactoryFluidConstants.STEEL_INGOT_MELTING),
                        SimpleSmelteryRecipe.of("polyfactory_steel", FactoryItems.LARGE_STEEL_GEAR, FactoryFluids.STEEL.of(FluidConstants.INGOT * 2), FactoryFluidConstants.STEEL_INGOT_MELTING)
                );

                this.spoutMolds(ConventionalItemTags.INGOTS, FactoryItems.INGOT_MOLD);
                this.spoutMolds(ConventionalItemTags.NUGGETS, FactoryItems.NUGGET_MOLD);
                this.spoutMolds(FactoryItemTags.PIPES, FactoryItems.PIPE_MOLD);

                this.spoutMolds(FactoryItemTags.MOLD_SHAPE_BOTTLE, FactoryItems.BOTTLE_MOLD);
                this.spoutMolds(FactoryItemTags.MOLD_SHAPE_THROWABLE_BOTTLE, FactoryItems.THROWABLE_BOTTLE_MOLD);
                this.spoutMolds(FactoryItemTags.MOLD_SHAPE_BRITTLE_BOTTLE, FactoryItems.BRITTLE_BOTTLE_MOLD);
                this.spoutMolds(ConventionalItemTags.CHAINS, FactoryItems.CHAIN_MOLD);

                this.spoutMolds(FactoryItemTags.MOLD_SHAPE_DRILL_HEAD, FactoryItems.DRILL_HEAD_MOLD);

                moldRecipes(FactoryItems.BOTTLE_MOLD, FactoryFluids.GLASS.of(FluidConstants.BLOCK / 2), Items.GLASS_BOTTLE);
                moldRecipes(FactoryItems.THROWABLE_BOTTLE_MOLD, FactoryFluids.GLASS.of(FluidConstants.BLOCK / 2), FactoryItems.THROWABLE_GLASS_BOTTLE);
                moldRecipes(FactoryItems.BRITTLE_BOTTLE_MOLD, FactoryFluids.GLASS.of(FluidConstants.BLOCK / 2), FactoryItems.BRITTLE_GLASS_BOTTLE);
                moldRecipes(FactoryItems.CHAIN_MOLD, FactoryFluids.IRON.of(FluidConstants.NUGGET * 8), Items.IRON_CHAIN);
                moldRecipes(FactoryItems.CHAIN_MOLD, FactoryFluids.COPPER.of(FluidConstants.NUGGET * 8), Items.COPPER_CHAIN.weathering().unaffected());

                output.accept(recipeKey("casting/glass_pane"), SimpleCastingRecipe.fluid(FactoryFluids.GLASS.of(FluidConstants.BLOCK * 6 / 16), Items.GLASS_PANE, FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value(), 40), null);
                output.accept(recipeKey("casting/iron_bars"), SimpleCastingRecipe.fluid(FactoryFluids.IRON.of(FluidConstants.BLOCK * 6 / 16), Items.IRON_BARS, FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value(), 40), null);

                of(output,
                        SimpleSmelteryRecipe.of("minecraft_glass", lookupTag(ItemTags.SMELTS_TO_GLASS), FactoryFluids.GLASS.of(FluidConstants.BLOCK * 10 / 9), FactoryFluidConstants.GLASS_MELTING),
                        SimpleSmelteryRecipe.of("minecraft_glass", lookupTag(ConventionalItemTags.GLASS_BLOCKS), FactoryFluids.GLASS.of(FluidConstants.BLOCK), FactoryFluidConstants.GLASS_MELTING),
                        SimpleSmelteryRecipe.of("minecraft_glass", lookupTag(ConventionalItemTags.GLASS_PANES), FactoryFluids.GLASS.of(FluidConstants.BLOCK * 6 / 16), FactoryFluidConstants.GLASS_MELTING * 6 / 16),
                        SimpleSmelteryRecipe.of("minecraft_glass", lookupTag(FactoryItemTags.GLASS_BOTTLE_MELTABLE), FactoryFluids.GLASS.of(FluidConstants.BLOCK / 2), FactoryFluidConstants.GLASS_MELTING / 2),
                        new RecipeHolder<>(recipeKey("casting/cauldron/glass"),
                                SimpleCauldronCastingRecipe.toItem(FactoryFluids.GLASS.of(FluidConstants.BLOCK), Items.GLASS, FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value(), 60))
                );

                moldRecipes(FactoryItems.DRILL_HEAD_MOLD, FactoryFluids.COPPER.ofIngots(5), FactoryItems.COPPER_DRILL_HEAD);
                moldRecipes(FactoryItems.DRILL_HEAD_MOLD, FactoryFluids.GOLD.ofIngots(5), FactoryItems.GOLDEN_DRILL_HEAD);
                moldRecipes(FactoryItems.DRILL_HEAD_MOLD, FactoryFluids.IRON.ofIngots(5), FactoryItems.IRON_DRILL_HEAD);

                this.shaped(RecipeCategory.TOOLS, FactoryItems.DIAMOND_DRILL_HEAD)
                        .pattern("## ")
                        .pattern("#h#")
                        .pattern(" # ")
                        .define('#', Items.DIAMOND)
                        .define('h', FactoryItems.IRON_DRILL_HEAD)
                        .unlockedBy("has_drill_head", InventoryChangeTrigger.TriggerInstance.hasItems(FactoryItems.IRON_DRILL_HEAD))
                        .save(output);

                this.netheriteSmithing(FactoryItems.DIAMOND_DRILL_HEAD, RecipeCategory.TOOLS, FactoryItems.NETHERITE_DRILL_HEAD);
            }

            private HolderSet.Named<Item> lookupTag(TagKey<Item> tag) {
                return this.output.lookup(Registries.ITEM).getOrThrow(tag);
            }

            private void moldRecipes(SpoutMolds molds, FluidStack<?> fluidStack, Item item) {
                output.accept(recipeKey("spout/" + BuiltInRegistries.ITEM.getKey(item).getPath() + "_with_molds"),
                        SimpleSpoutRecipe.templateDamaged(lookupTag(molds.tag()), fluidStack,
                                item, FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value(), 60), null
                );

                output.accept(recipeKey("casting/" + BuiltInRegistries.ITEM.getKey(item).getPath() + "_with_molds"),
                        SimpleCastingRecipe.templateDamaged(lookupTag(molds.tag()), fluidStack,
                                item, FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value(), 60), null
                );
            }

            private void spoutAndCasting(String name, Item base, FluidStack<Unit> fluid, Item result, SoundEvent sound, int coolingSpout, int coolingCast) {
                output.accept(recipeKey("spout/" + name),
                        SimpleSpoutRecipe.toItem(base, fluid, result, sound, coolingSpout), null
                );

                output.accept(recipeKey("casting/" + name),
                        SimpleCastingRecipe.toItem(base, fluid, result, sound, coolingCast), null
                );
            }

            private void spoutMolds(TagKey<Item> tag, SpoutMolds<Item> mold) {
                SimpleCookingRecipeBuilder.generic(Ingredient.of(mold.clay()), RecipeCategory.TOOLS, CookingBookCategory.MISC, mold.hardened(),
                                0, 40, SmeltingRecipe::new)
                        .unlockedBy("steel_ingot", InventoryChangeTrigger.TriggerInstance.hasItems(Items.CLAY))
                        .group("polyfactory:hardened_molds")
                        .save(output);

                output.accept(recipeKey("casting/mold_" + mold.name().getPath()),
                        SimpleCastingRecipe.toItem(lookupTag(tag), FactoryFluids.STEEL.of(FluidConstants.INGOT * 4),
                                mold.mold(), FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value(), 40), null
                );

                this.shaped(RecipeCategory.TOOLS, mold.clay()).pattern(" x ").pattern("xox").pattern(" x ")
                        .define('x', Items.CLAY_BALL)
                        .define('o', tag)
                        .unlockedBy("steel_ingot", InventoryChangeTrigger.TriggerInstance.hasItems(Items.CLAY))
                        .group("polyfactory:clay_molds")
                        .save(CraftingWithLeftoverRecipe.asExporter(output, tag(ConventionalItemTags.INGOTS)));
            }

            private void spoutMolds(Item tag, SpoutMolds<Item> mold) {
                SimpleCookingRecipeBuilder.generic(Ingredient.of(mold.clay()), RecipeCategory.TOOLS, CookingBookCategory.MISC, mold.hardened(),
                                0, 40, SmeltingRecipe::new)
                        .unlockedBy("steel_ingot", InventoryChangeTrigger.TriggerInstance.hasItems(Items.CLAY))
                        .group("polyfactory:hardened_molds")
                        .save(output);

                output.accept(recipeKey("casting/mold_" + mold.name().getPath()),
                        SimpleCastingRecipe.toItem(tag, FactoryFluids.STEEL.of(FluidConstants.INGOT * 4),
                                mold.mold(), FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value(), 40), null
                );

                this.shaped(RecipeCategory.TOOLS, mold.clay()).pattern(" x ").pattern("xox").pattern(" x ")
                        .define('x', Items.CLAY_BALL)
                        .define('o', tag)
                        .unlockedBy("steel_ingot", InventoryChangeTrigger.TriggerInstance.hasItems(Items.CLAY))
                        .group("polyfactory:clay_molds")
                        .save(CraftingWithLeftoverRecipe.asExporter(output, tag(ConventionalItemTags.INGOTS)));
            }


            private void smelteryOreSet(FluidType<?> fluidType, int ingotTime, TagKey<Item> oreBlock, Item raw, Item rawBlock, Item crushed, Item ingot, Item nugget, Item rawNugget, Item block, Item plate) {
                var group = FactoryRegistries.FLUID_TYPES.getKey(fluidType).toDebugFileName();
                of(output,
                        raw != null ? SimpleSmelteryRecipe.of(group, raw, fluidType.of(FluidConstants.INGOT + FluidConstants.NUGGET * 3), ingotTime * 5 / 4) : null,
                        oreBlock != null ? SimpleSmelteryRecipe.of(group, lookupTag(oreBlock), fluidType.of(FluidConstants.INGOT * 2), ingotTime * 3 / 2) : null,
                        rawBlock != null ? SimpleSmelteryRecipe.of(group, rawBlock, fluidType.of((FluidConstants.INGOT + FluidConstants.NUGGET) * 9), (ingotTime * 3 / 2) * 9) : null,
                        crushed != null ? SimpleSmelteryRecipe.of(group, crushed, fluidType.of(FluidConstants.INGOT + FluidConstants.NUGGET * 3), (ingotTime * 5 / 4)) : null,
                        plate != null ? SimpleSmelteryRecipe.of(group, plate, fluidType.of(FluidConstants.INGOT), ingotTime) : null,
                        rawNugget != null ? SimpleSmelteryRecipe.of(group, rawNugget, fluidType.of((FluidConstants.INGOT + FluidConstants.NUGGET * 3) / 9), ingotTime * 7 / 8 / 9) : null
                );

                if (ingot != null) {
                    of(output,
                            SimpleSmelteryRecipe.of(group, ingot, fluidType.of(FluidConstants.INGOT), ingotTime)
                    );

                    moldRecipes(FactoryItems.INGOT_MOLD, fluidType.of(FluidConstants.INGOT), ingot);
                }

                if (nugget != null) {
                    of(output,
                            SimpleSmelteryRecipe.of(group, nugget, fluidType.of(FluidConstants.NUGGET), ingotTime / 9)
                    );

                    moldRecipes(FactoryItems.NUGGET_MOLD, fluidType.of(FluidConstants.NUGGET), nugget);
                }

                if (block != null) {
                    of(output,
                            SimpleSmelteryRecipe.of(group, block, fluidType.of(FluidConstants.BLOCK), ingotTime * 9),
                            new RecipeHolder<>(recipeKey("casting/cauldron/" + getSimpleRecipeName(block)),
                                    SimpleCauldronCastingRecipe.toItem(fluidType.of(FluidConstants.BLOCK), block, FactorySoundEvents.BLOCK_SPOUT_METAL_COOLED.value(), 60))
                    );
                }
            }

            private String fluidInteractionName(FluidType<?> fluidA, FluidType<?> fluidB) {
                return FactoryRegistries.FLUID_TYPES.getKey(fluidA).getPath() + "_" + FactoryRegistries.FLUID_TYPES.getKey(fluidB).getPath();
            }

            private void destructiveEffectOnlyFluidInteraction(RecipeOutput output, String name, int repeats, List<FluidStack<?>> fluids, FluidInteractionEffect... effects) {
                var base = recipeKey("fluid_interaction/" + name);
                var remove = recipeKey("fluid_interaction/" + name + "_leftover");

                output.accept(base, new SimpleFluidInteractionRecipe(
                        fluids.stream().map(FluidInputStack::from).toList(), List.of(), List.of(), Optional.empty(), Optional.empty(), 0.25f,
                        Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, repeats, List.of(effects)
                ), null);

                output.accept(remove, new RemovingFluidInteractionRecipe(
                        fluids.stream().map(FluidInputStack::from).toList(), Optional.empty(), Optional.empty(), 0.25f,
                        Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY
                ), null);
            }

            private void destructiveItemCreatingFluidInteraction(RecipeOutput output, String name, int repeats, List<FluidStack<?>> fluids, OutputStack item, ParticleOptions particleEffect,
                                                                 SoundEvent soundEvent, FluidInteractionEffect... effects) {
                var base = recipeKey("fluid_interaction/" + name);
                var remove = recipeKey("fluid_interaction/" + name + "_leftover");

                output.accept(base, new SimpleFluidInteractionRecipe(
                        fluids.stream().map(FluidInputStack::from).toList(), List.of(), List.of(item), Optional.of(particleEffect), Optional.of(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(soundEvent)), 0.25f,
                        Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, repeats, List.of(effects)
                ), null);

                output.accept(remove, new RemovingFluidInteractionRecipe(
                        fluids.stream().map(FluidInputStack::from).toList(), Optional.of(particleEffect), Optional.of(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(soundEvent)), 0.25f,
                        Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY
                ), null);
            }


            private void fluidBase(RecipeOutput output, Item withFluid, Item emptyContainer, FluidStack<?> fluid, SoundEvent fillSound, SoundEvent emptySound) {
                var base = BuiltInRegistries.ITEM.getKey(withFluid).getPath();

                output.accept(recipeKey("drain/from_" + base), SimpleDrainRecipe.fromItem(withFluid, fluid, emptyContainer, emptySound), null);
                output.accept(recipeKey("drain/to_" + base), SimpleDrainRecipe.toItem(emptyContainer, fluid, withFluid, fillSound), null);
                output.accept(recipeKey("spout/to_" + base), SimpleSpoutRecipe.toItem(emptyContainer, fluid, withFluid, fillSound), null);
            }

            @SuppressWarnings("SameParameterValue")
            private void fluidBasePotion(RecipeOutput output, Item withFluid, Item emptyContainer, long fluid, SoundEvent fillSound, SoundEvent emptySound) {
                var base = BuiltInRegistries.ITEM.getKey(withFluid).getPath();

                output.accept(recipeKey("drain/from_" + base), PotionAddDrainRecipe.of(withFluid, fluid, emptyContainer, emptySound), null);
                output.accept(recipeKey("drain/to_" + base), PotionRemoveDrainRecipe.of(emptyContainer, fluid, withFluid, fillSound), null);
                output.accept(recipeKey("spout/to_" + base), PotionSpoutRecipe.of(emptyContainer, fluid, withFluid, fillSound), null);
            }

            private String getShortString(Holder<?> entry) {
                //noinspection OptionalGetWithoutIsPresent
                var key = entry.unwrapKey().get().identifier();

                return key.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) ? key.getPath().replace("/", "_") : key.toDebugFileName();
            }


            public void of(RecipeOutput output, RecipeHolder<?>... recipes) {
                for (var recipe : recipes) {
                    if (recipe != null) {
                        output.accept(recipe.id(), recipe.value(), null);
                    }
                }
            }
        };
    }
}
