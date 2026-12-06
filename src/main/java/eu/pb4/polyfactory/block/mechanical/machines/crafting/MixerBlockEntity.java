package eu.pb4.polyfactory.block.mechanical.machines.crafting;

import eu.pb4.factorytools.api.advancement.TriggerCriterion;
import eu.pb4.factorytools.api.virtualentity.BlockModel;
import eu.pb4.polyfactory.advancement.FactoryTriggers;
import eu.pb4.polyfactory.block.BlockHeat;
import eu.pb4.polyfactory.block.FactoryBlockEntities;
import eu.pb4.polyfactory.block.fluids.FluidInputOutput;
import eu.pb4.polyfactory.block.mechanical.RotationUser;
import eu.pb4.polyfactory.block.mechanical.conveyor.SimpleMovingItemContainerBlockEntity;
import eu.pb4.polyfactory.block.mechanical.machines.TallItemMachineBlockEntity;
import eu.pb4.polyfactory.block.other.ItemOutputBufferBlock;
import eu.pb4.polyfactory.block.other.OutputContainerOwner;
import eu.pb4.polyfactory.fluid.*;
import eu.pb4.polyfactory.item.FactoryDataComponents;
import eu.pb4.polyfactory.item.FactoryItemTags;
import eu.pb4.polyfactory.item.component.FluidComponent;
import eu.pb4.polyfactory.polydex.PolydexCompat;
import eu.pb4.polyfactory.recipe.FactoryRecipeTypes;
import eu.pb4.polyfactory.recipe.input.FluidContainerInput;
import eu.pb4.polyfactory.recipe.input.MixingInput;
import eu.pb4.polyfactory.recipe.mixing.MixingRecipe;
import eu.pb4.polyfactory.ui.fluid.FluidTextures;
import eu.pb4.polyfactory.ui.GuiTextures;
import eu.pb4.polyfactory.ui.UiResourceCreator;
import eu.pb4.polyfactory.util.FactoryUtil;
import eu.pb4.polyfactory.util.inventory.ContainerList;
import eu.pb4.polyfactory.util.inventory.SubContainer;
import eu.pb4.polyfactory.util.movingitem.SimpleMovingItemContainer;
import eu.pb4.polymer.virtualentity.api.attachment.BlockBoundAttachment;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStackTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class MixerBlockEntity extends TallItemMachineBlockEntity implements FluidInputOutput.ContainerBased, OutputContainerOwner, SimpleMovingItemContainerBlockEntity {

    public static final int OUTPUT_FIRST = 6;
    public static final int INPUT_FIRST = 0;
    public static final int SIZE = 9;
    public static final long FLUID_CAPACITY = FluidType.BLOCK_AMOUNT * 2;
    private static final int[] OUTPUT_SLOTS = {6, 7, 8};
    private static final int[] INPUT_SLOTS = {0, 1, 2, 3, 4, 5};
    protected double process = 0;
    protected float temperature = 0;
    @Nullable
    protected RecipeHolder<MixingRecipe> currentRecipe = null;
    private boolean active;
    private final SimpleMovingItemContainer[] containers = SimpleMovingItemContainer.createArray(9, this::addMoving, this::removeMoving);
    private final List<ItemStack> stacks = new ContainerList(this, INPUT_FIRST, OUTPUT_FIRST);
    private final Container outputContainer = new SubContainer(this, OUTPUT_FIRST);
    private final FluidContainerImpl fluidContainer = new FluidContainerImpl(FLUID_CAPACITY, this::setChanged);
    private MixerBlock.Model model;
    private boolean inventoryChanged = false;
    private double speedScale;

    public MixerBlockEntity(BlockPos pos, BlockState state) {
        super(FactoryBlockEntities.MIXER, pos, state);
    }

    public void updatePosition(int id) {
        var c = containers[id];

        if (!c.isContainerEmpty()) {
            Vec3 base;
            if (id >= OUTPUT_FIRST) {
                id = id - OUTPUT_FIRST;
                base = Vec3.atCenterOf(this.worldPosition).add(((id >> 1) - 0.5f) * 0.12f, -id * 0.005, ((id % 2) - 0.5) * 0.2);
            } else {
                base = Vec3.atCenterOf(this.worldPosition).add(((id >> 1) - 0.5f) * 0.15f, -0.15 - id * 0.005, ((id % 2) - 0.5) * 0.2);
            }

            c.getContainer().setPos(base);
            c.getContainer().scale(0.5f);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput view) {
        this.writeInventoryView(view);
        view.putDouble("Progress", this.process);
        this.fluidContainer.writeData(view, "fluid");
        super.saveAdditional(view);
    }

    @Override
    public void loadAdditional(ValueInput view) {
        this.readInventoryView(view);
        this.process = view.getDoubleOr("Progress", 0);
        this.fluidContainer.readData(view, "fluid");
        this.inventoryChanged = true;
        super.loadAdditional(view);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        var f = components.get(FactoryDataComponents.FLUID);
        if (f != null) {
            this.fluidContainer.clear();
            f.extractTo(this.fluidContainer);
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder componentMapBuilder) {
        super.collectImplicitComponents(componentMapBuilder);
        componentMapBuilder.set(FactoryDataComponents.FLUID, FluidComponent.copyFrom(this.fluidContainer));
    }

    @Override
    public void removeComponentsFromTag(ValueOutput view) {
        super.removeComponentsFromTag(view);
        view.discard("fluid");
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        var facing = this.getBlockState().getValue(MixerBlock.INPUT_FACING);
        return facing.getOpposite() == side || side == Direction.DOWN ? OUTPUT_SLOTS : INPUT_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
        return slot < OUTPUT_FIRST;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return slot >= OUTPUT_FIRST;
    }

    public void createGui(ServerPlayer player) {
        new Gui(player);
    }

    public static <T extends BlockEntity> void ticker(Level world, BlockPos pos, BlockState state, T t) {
        var self = (MixerBlockEntity) t;

        if (self.model == null) {
            self.model = (MixerBlock.Model) BlockBoundAttachment.get(world, pos).holder();
            for (int i = 0; i < self.containers.length; i++) {
                self.updatePosition(i);
                self.containers[i].maybeAdd(self.model);
            }
        }
        self.state = null;
        self.temperature = BlockHeat.getReceived(world, pos) + self.fluidContainer.fluidTemperature();

        FluidContainerUtil.tick(self.fluidContainer, (ServerLevel) world, pos, self.temperature, self::addToOutputOrDrop);
        self.model.setFluid(self.fluidContainer.topFluid(), self.fluidContainer.getFilledPercentage());

        if (self.isInputEmpty() && self.fluidContainer.isEmpty()) {
            self.process = 0;
            self.speedScale = 0;
            self.active = false;
            self.model.setActive(false);
            self.model.tick();
            return;
        }

        if (self.currentRecipe == null && !self.inventoryChanged) {
            self.process = 0;
            self.speedScale = 0;
            self.active = false;
            self.model.setActive(false);
            self.model.tick();
            self.state = INCORRECT_ITEMS_TEXT;
            return;
        }

        var input = new MixingInput(self.stacks, FluidContainerInput.of(self.fluidContainer), world);

        if (self.inventoryChanged && (self.currentRecipe == null || !self.currentRecipe.value().matches(input, world))) {
            self.process = 0;
            self.speedScale = 0;
            self.currentRecipe = ((ServerLevel) world).recipeAccess().getRecipeFor(FactoryRecipeTypes.MIXER, input, world).orElse(null);

            if (self.currentRecipe == null) {
                self.active = false;
                self.model.setActive(false);
                self.model.tick();
                self.inventoryChanged = false;
                self.state = INCORRECT_ITEMS_TEXT;
                return;
            }
        }
        self.inventoryChanged = false;


        if (self.temperature < self.currentRecipe.value().minimumTemperature(input) || self.temperature > self.currentRecipe.value().maxTemperature(input)) {
            self.active = false;
            self.state = self.temperature < self.currentRecipe.value().minimumTemperature(input) ? TOO_COLD_TEXT : TOO_HOT_TEXT;
            self.model.setActive(false);
            self.model.tick();
            return;
        }

        self.active = true;
        self.model.setActive(true);
        var rot = RotationUser.getRotation((ServerLevel) world, pos.above());
        var fullSpeed = rot.speed();
        self.model.rotate((float) fullSpeed);
        self.model.tick();

        if (self.process >= self.currentRecipe.value().time(input)) {
            var outFluid = self.currentRecipe.value().fluidOutput(input);

            var emptyFluids = self.fluidContainer.empty();
            for (var x : self.currentRecipe.value().fluidInput(input)) {
                emptyFluids += x.used();
            }


            for (var f : outFluid) {
                emptyFluids -= f.amount();
            }
            if (emptyFluids < 0) {
                self.state = OUTPUT_FULL_TEXT;
                return;
            }

            var outputContainer = self.getOutputContainer();

            {
                var items = new ArrayList<ItemStack>();
                for (var x : self.currentRecipe.value().remainders(input)) {
                    items.add(x.copy());
                }
                for (var x : self.currentRecipe.value().assembleStacks(input, world.getRandom(), false)) {
                    items.add(x.copy());
                }

                var inv = new net.minecraft.world.SimpleContainer(outputContainer.getContainerSize());
                for (int i = 0; i < outputContainer.getContainerSize(); i++) {
                    inv.setItem(i, outputContainer.getItem(i).copy());
                }

                for (var item : items) {
                    FactoryUtil.tryInsertingInv(inv, item, null);

                    if (!item.isEmpty()) {
                        self.state = OUTPUT_FULL_TEXT;
                        return;
                    }
                }
            }

            self.currentRecipe.value().applyRecipeUse(self, world);
            self.process = 0;

            if (FactoryUtil.getClosestPlayer(world, pos, 32) instanceof ServerPlayer player) {
                CriteriaTriggers.RECIPE_CRAFTED.trigger(player, self.currentRecipe.id(), self.asCraftingRecipeInput().items());
                TriggerCriterion.trigger(player, FactoryTriggers.MIXER_CRAFTS);
            }

            for (var output : self.currentRecipe.value().assembleStacks(input, world.getRandom(), true)) {
                FactoryUtil.tryInsertingRegular(outputContainer, output);
            }
            for (var x : self.currentRecipe.value().remainders(input)) {
                FactoryUtil.tryInsertingRegular(outputContainer, x);
            }

            for (var f : outFluid) {
                self.fluidContainer.insert(f, false);
            }
            self.setChanged();
        } else {
            var d = Math.max(self.currentRecipe.value().optimalSpeed(input) - self.currentRecipe.value().minimumSpeed(input), 1);
            var speed = Math.min(Math.max(Math.abs(fullSpeed) - self.currentRecipe.value().minimumSpeed(input), 0), d) / d / 20;
            self.speedScale = speed;
            if (speed > 0) {
                self.process += speed;
                setChanged(world, pos, self.getBlockState());

                var stack = self.getItem(world.getRandom().nextIntBetweenInclusive(0, OUTPUT_FIRST));
                if (!stack.isEmpty()) {
                    var te = ItemStackTemplate.fromNonEmptyStack(stack);

                    ((ServerLevel) world).sendParticles(new ItemParticleOption(ParticleTypes.ITEM, te),
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0,
                            (Math.random() - 0.5) * 0.2, 0.8, (Math.random() - 0.5) * 0.2, 2);
                    ((ServerLevel) world).sendParticles(new ItemParticleOption(ParticleTypes.ITEM, te),
                            pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 0,
                            (Math.random() - 0.5) * 0.2, 0, (Math.random() - 0.5) * 0.2, 2);
                }

                return;
            } else if (world.getGameTime() % 8 == 0) {
                ((ServerLevel) world).sendParticles(ParticleTypes.SMOKE,
                        pos.getX() + 0.5, pos.getY() + 1.75, pos.getZ() + 0.5, 3,
                        0.25, 0.2, 0.25, 0.01, 0.03, 0.01);
            }

            self.state = rot.getStateTextOrElse(rot.hasNoActiveProviders() ? TOO_SLOW_TEXT : TOO_SLOW_DISCONNECTED_TEXT);
        }
    }

    @Override
    public Container getOwnOutputContainer() {
        return this.outputContainer;
    }

    @Override
    public Container getOutputContainer() {
        return ItemOutputBufferBlock.getOutputContainer(this.outputContainer, this.level, this.getBlockPos(), this.getBlockState().getValue(MixerBlock.INPUT_FACING).getOpposite());
    }

    @Override
    public boolean isOutputConnectedTo(Direction dir) {
        return this.getBlockState().getValue(MixerBlock.INPUT_FACING).getOpposite() == dir;
    }

    @Override
    public InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        var x = FluidContainerUtil.interactWithInWorld(this.fluidContainer, player, itemStack, hand, FluidInteractionMode.ANY, FluidInteractionMode.INSERT);
        if (x == null) {
            return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
        }

        return x;
    }

    @Override
    public InteractionResult onPlayerAttack(BlockState state, Level world, BlockPos pos, Player player) {
        var itemStack = player.getMainHandItem();
        if (itemStack.is(FactoryItemTags.FLUID_CONTAINER_INTERACTABLE_ON_ATTACK)) {
            var x = FluidContainerUtil.interactWithInWorld(this.fluidContainer, player, itemStack, InteractionHand.MAIN_HAND, FluidInteractionMode.ANY, FluidInteractionMode.EXTRACT);
            if (x != null) {
                return x;
            }
        }

        return super.onPlayerAttack(state, world, pos, player);
    }

    private void addToOutputOrDrop(ItemStack stack) {
        FactoryUtil.insertBetween(this, OUTPUT_FIRST, this.getContainerSize(), stack);
        if (!stack.isEmpty()) {
            assert this.level != null;
            Containers.dropItemStack(this.level, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5, stack);
        }
    }

    private boolean isInputEmpty() {
        for (int i = 0; i < OUTPUT_FIRST; i++) {
            if (!this.getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public double getStress() {
        if (this.active) {
            var input = new MixingInput(this.stacks, FluidContainerInput.of(fluidContainer), level);
            return this.currentRecipe != null ? getActiveStress(
                    this.currentRecipe.value().minimumSpeed(input),
                    this.currentRecipe.value().optimalSpeed(input),
                    this.speedScale) : 1;
        }
        return 0;
    }

    public static double getActiveStress(double minimalSpeed, double optimalSpeed, double speedScale) {
        return Math.clamp(optimalSpeed * speedScale,
                minimalSpeed,
                optimalSpeed
        ) * 0.6;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        this.inventoryChanged = true;
    }

    @Override
    public SimpleMovingItemContainer[] getContainers() {
        return this.containers;
    }

    @Override
    public @Nullable BlockModel getModel() {
        return this.model;
    }

    public CraftingInput asCraftingRecipeInput() {
        var l = new ArrayList<ItemStack>();
        for (int i = INPUT_FIRST; i < OUTPUT_FIRST; i++) {
            l.add(this.getItem(i));
        }

        return CraftingInput.of(2, 3, l);
    }

    public float temperature() {
        return this.temperature;
    }

    public FluidContainer getFluidContainer() {
        return this.fluidContainer;
    }

    @Override
    public FluidContainer getFluidContainer(Direction direction) {
        return this.fluidContainer;
    }

    @Override
    public @Nullable FluidContainer getMainFluidContainer() {
        return this.fluidContainer;
    }

    @Override
    public Component getFilledStateText() {
        return null;
    }

    private class Gui extends SimpleGui {
        private static final Component CURRENT_HEAT = Component.translatable("text.polyfactory.current_heat").withStyle(x -> x.withItalic(false));
        private int lastFluidUpdate = -1;
        private int delayTick = -1;

        public Gui(ServerPlayer player) {
            super(MenuType.GENERIC_9x3, player, false);
            this.updateTitleAndFluid();
            this.setSlot(9, PolydexCompat.getButton(FactoryRecipeTypes.MIXER));
            var fluidSlot = FluidContainerUtil.guiElement(fluidContainer, true);

            this.setSlot(1, fluidSlot);
            this.setSlot(1 + 9, fluidSlot);
            this.setSlot(1 + 9 * 2, fluidSlot);

            this.setSlot(2, new Slot(MixerBlockEntity.this, 0, 0, 0, Slot.Section.CONTAINER));
            this.setSlot(3, new Slot(MixerBlockEntity.this, 1, 1, 0, Slot.Section.CONTAINER));
            this.setSlot(2 + 9, new Slot(MixerBlockEntity.this, 2, 2, 0, Slot.Section.CONTAINER));
            this.setSlot(3 + 9, new Slot(MixerBlockEntity.this, 3, 3, 0, Slot.Section.CONTAINER));
            this.setSlot(2 + 18, new Slot(MixerBlockEntity.this, 4, 4, 0, Slot.Section.CONTAINER));
            this.setSlot(3 + 18, new Slot(MixerBlockEntity.this, 5, 5, 0, Slot.Section.CONTAINER));
            this.setSlot(4 + 9, GuiTextures.PROGRESS_HORIZONTAL_OFFSET_RIGHT.get(progress()));
            this.setSlot(4 + 9 + 9, GuiTextures.TEMPERATURE_OFFSET_RIGHT.getNamed(Math.clamp(MixerBlockEntity.this.temperature, -1, 1), CURRENT_HEAT));
            this.setSlot(5 + 9 + 9, GuiElementBuilder.from(GuiTextures.EMPTY.asStack()).setName(CURRENT_HEAT));
            this.setSlot(6, new FurnaceResultSlot(player, MixerBlockEntity.this, 6, 3, 0));
            this.setSlot(6 + 9, new FurnaceResultSlot(player, MixerBlockEntity.this, 7, 3, 0));
            this.setSlot(6 + 18, new FurnaceResultSlot(player, MixerBlockEntity.this, 8, 3, 0));
            this.open();
        }

        private void updateTitleAndFluid() {
            var text = GuiTextures.MIXER.apply(
                    Component.empty()
                            .append(Component.literal(GuiTextures.MIXER_FLUID_OFFSET + "").setStyle(UiResourceCreator.STYLE))
                            .append(FluidTextures.MIXER.render(MixerBlockEntity.this.fluidContainer::provideRender))
                            .append(Component.literal(GuiTextures.MIXER_FLUID_OFFSET_N + "").setStyle(UiResourceCreator.STYLE))
                            .append(MixerBlockEntity.this.getName())
            );


            if (!text.equals(this.getTitle())) {
                this.setTitle(text);
            }


            this.lastFluidUpdate = MixerBlockEntity.this.fluidContainer.updateId();
        }

        private float progress() {
            if (MixerBlockEntity.this.currentRecipe == null) {
                return 0;
            }

            var time = MixerBlockEntity.this.currentRecipe.value().time(
                    new MixingInput(stacks, FluidContainerInput.of(fluidContainer), level));

            return time < MixerBlockEntity.this.speedScale ? 1 : (float) Math.clamp(MixerBlockEntity.this.process / time, 0, 1);
        }

        @Override
        public void onTick() {
            if (player.position().distanceToSqr(Vec3.atCenterOf(MixerBlockEntity.this.worldPosition)) > (18 * 18)) {
                this.close();
            }
            if (MixerBlockEntity.this.fluidContainer.updateId() != this.lastFluidUpdate && delayTick < 0) {
                delayTick = 3;
            }
            if (this.delayTick-- == 0) {
                this.updateTitleAndFluid();
            }

            this.setSlot(4 + 9, GuiTextures.PROGRESS_HORIZONTAL_OFFSET_RIGHT.get(progress()));
            this.setSlot(4 + 9 + 9, GuiTextures.TEMPERATURE_OFFSET_RIGHT.getNamed(Math.clamp(MixerBlockEntity.this.temperature, -1, 1), CURRENT_HEAT));
            super.onTick();
        }
    }
}
