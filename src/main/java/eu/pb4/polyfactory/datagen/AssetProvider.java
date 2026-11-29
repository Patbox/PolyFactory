package eu.pb4.polyfactory.datagen;

import com.google.common.hash.HashCode;
import com.mojang.math.Transformation;
import eu.pb4.mapcanvas.api.core.CanvasColor;
import eu.pb4.mapcanvas.api.core.DrawableCanvas;
import eu.pb4.mapcanvas.api.font.DefaultFonts;
import eu.pb4.mapcanvas.api.utils.CanvasUtils;
import eu.pb4.polyfactory.block.data.output.GaugeBlock;
import eu.pb4.polyfactory.item.FactoryDebugItems;
import eu.pb4.polyfactory.item.FactoryItemIds;
import eu.pb4.polyfactory.item.FactoryItems;
import eu.pb4.polyfactory.item.debug.BaseDebugItem;
import eu.pb4.polyfactory.item.tool.SpoutMolds;
import eu.pb4.polyfactory.item.util.FluidModelItem;
import eu.pb4.polyfactory.models.ConveyorModels;
import eu.pb4.polyfactory.models.FactoryModels;
import eu.pb4.polyfactory.ui.GuiModels;
import eu.pb4.polyfactory.ui.UiResourceCreator;
import eu.pb4.polyfactory.util.ResourceUtils;
import eu.pb4.polymer.resourcepack.api.AssetPaths;
import eu.pb4.polymer.resourcepack.extras.api.format.item.ItemAsset;
import eu.pb4.polymer.resourcepack.extras.api.format.item.model.*;
import eu.pb4.polymer.resourcepack.extras.api.format.item.property.bool.CustomModelDataFlagProperty;
import eu.pb4.polymer.resourcepack.extras.api.format.item.property.bool.UsingItemProperty;
import eu.pb4.polymer.resourcepack.extras.api.format.item.property.numeric.CustomModelDataFloatProperty;
import eu.pb4.polymer.resourcepack.extras.api.format.item.property.select.DisplayContextProperty;
import eu.pb4.polymer.resourcepack.extras.api.format.item.tint.ConstantTintSource;
import eu.pb4.polymer.resourcepack.extras.api.format.item.tint.CustomModelDataTintSource;
import eu.pb4.polymer.resourcepack.extras.api.format.item.tint.PotionTintSource;
import eu.pb4.polymer.resourcepack.extras.api.format.model.ModelAsset;
import eu.pb4.polymer.resourcepack.extras.api.format.model.ModelTransformation;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Function;

import static eu.pb4.polyfactory.ModInit.id;

class AssetProvider implements DataProvider {
    private final PackOutput output;

    public AssetProvider(FabricPackOutput output) {
        this.output = output;
    }

    public static void runWriters(BiConsumer<String, byte[]> assetWriter) {
        ConveyorModels.generateModels(assetWriter);
        UiResourceCreator.generateAssets(assetWriter);
        FactoryModels.COLORED_CABLE.generateModels(assetWriter);
        FactoryModels.COLORED_WALL_CABLE.generateModels(assetWriter);
        FactoryModels.PIPE.generateModels(assetWriter);
        FactoryModels.PIPE_COLORED.generateModels(assetWriter);
        FactoryModels.BLOCK_FLUID_TANK.generateModels(assetWriter);
        var map = new HashMap<Identifier, ItemAsset>();
        createItems(map::put);
        createOtherItemic(map::put, assetWriter);
        map.forEach((id, asset) -> assetWriter.accept(AssetPaths.itemAsset(id), asset.toJson().getBytes(StandardCharsets.UTF_8)));
        createNumberButtons(assetWriter);
        createGaugeStyles(assetWriter);

        var moldTexture = new MoldTextures();

        for (var mold : FactoryItemIds.MOLDS) {
            createMold(assetWriter, mold, moldTexture);
        }
    }

    private static void createGaugeStyles(BiConsumer<String, byte[]> assetWriter) {
        for (var style : GaugeBlock.Style.values()) {
            if (style == GaugeBlock.Style.DEFAULT) continue;

            assetWriter.accept("assets/polyfactory/models/block/gauge_" + style.getSerializedName() + ".json", ModelAsset.builder()
                    .parent(id("block/gauge"))
                    .texture("front_inner", id("block/gauge/front_inner_" + style.getSerializedName()))
                    .build().toBytes()
            );
        }
    }

    private static class MoldTextures {
        BufferedImage steelBase = ResourceUtils.getTexture(id("item/mold/template/template"));
        BufferedImage steelBorder = ResourceUtils.getTexture(id("item/mold/template/template_border"));
        BufferedImage clayBase = ResourceUtils.getTexture(id("item/mold/template/template_clay"));
        BufferedImage clayBorder = ResourceUtils.getTexture(id("item/mold/template/template_clay_border"));
        BufferedImage hardenedBase = ResourceUtils.getTexture(id("item/mold/template/template_hardened"));
        BufferedImage hardenedBorder = ResourceUtils.getTexture(id("item/mold/template/template_hardened_border"));
    }

    private static void createMold(BiConsumer<String, byte[]> assetWriter, SpoutMolds<ResourceKey<Item>> mold, MoldTextures moldTexture) {
        var stencil = ResourceUtils.getTexture(mold.name().withPrefix("item/mold/source/"));


        {
            var id = mold.mold().identifier();
            assetWriter.accept(AssetPaths.itemModel(id),
                    ModelAsset.builder().parent(Identifier.parse("item/generated"))
                            .texture("layer0", id.withPrefix("item/"))
                            .build().toBytes()
            );
            createStencilTexture(id.withPrefix("item/"), moldTexture.steelBase, moldTexture.steelBorder, stencil, assetWriter);
        }

        {
            var id = mold.clay().identifier();
            assetWriter.accept(AssetPaths.itemModel(id),
                    ModelAsset.builder().parent(Identifier.parse("item/generated"))
                            .texture("layer0", id.withPrefix("item/"))
                            .build().toBytes()
            );
            createStencilTexture(id.withPrefix("item/"), moldTexture.clayBase, moldTexture.clayBorder, stencil, assetWriter);

        }


        {
            var id = mold.hardened().identifier();
            assetWriter.accept(AssetPaths.itemModel(id),
                    ModelAsset.builder().parent(Identifier.parse("item/generated"))
                            .texture("layer0", id.withPrefix("item/"))
                            .build().toBytes()
            );
            createStencilTexture(id.withPrefix("item/"), moldTexture.hardenedBase, moldTexture.hardenedBorder, stencil, assetWriter);
        }
    }

    private static void createStencilTexture(Identifier identifier, BufferedImage base, BufferedImage border, BufferedImage stencil, BiConsumer<String, byte[]> assetWriter) {
        if (base.getWidth() != border.getWidth() || border.getWidth() != stencil.getWidth() || base.getHeight() != border.getHeight() || border.getHeight() != stencil.getHeight()) {
            throw new IllegalArgumentException("Mismatched image width and height for stencil texture " + identifier);
        }

        var image = new BufferedImage(base.getWidth(), base.getHeight(), BufferedImage.TYPE_INT_ARGB);

        for (var x = 0; x < base.getWidth(); x++) {
            for (var y = 0; y < base.getHeight(); y++) {
                var s = stencil.getRGB(x, y);
                if (ARGB.alpha(s) == 0) {
                    image.setRGB(x, y, base.getRGB(x, y));
                } else if (s == 0xFF000000) {
                    image.setRGB(x, y, border.getRGB(x, y));
                }
            }
        }
        var stream = new ByteArrayOutputStream();

        try {
            ImageIO.write(image, "png", stream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        assetWriter.accept(AssetPaths.texture(identifier.withSuffix(".png")), stream.toByteArray());
    }

    private static void createItems(BiConsumer<Identifier, ItemAsset> consumer) {
        var fromItem = new BiConsumer<Item, Function<Identifier, ItemAsset>>() {
            @Override
            public void accept(Item item, Function<Identifier, ItemAsset> function) {
                var id = BuiltInRegistries.ITEM.getKey(item);
                consumer.accept(id, function.apply(id));
            }
        };
        for (var item : BuiltInRegistries.ITEM) {
            var id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals("polyfactory") || item instanceof BaseDebugItem || item instanceof FluidModelItem) {
                continue;
            }
            consumer.accept(id, new ItemAsset(new BasicItemModel(id.withPrefix(item instanceof BlockItem ? "block/" : "item/")), ItemAsset.Properties.DEFAULT));
        }
        fromItem.accept(FactoryItems.WINDMILL_SAIL, id -> new ItemAsset(new BasicItemModel(id.withPrefix("item/"),
                List.of(new ConstantTintSource(-1), new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT));

        fromItem.accept(FactoryItems.CABLE, id -> new ItemAsset(new BasicItemModel(id.withPrefix("item/"),
                List.of(new ConstantTintSource(-1), new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT));

        fromItem.accept(FactoryItems.ARTIFICIAL_DYE, id -> new ItemAsset(new BasicItemModel(id.withPrefix("item/"),
                List.of(new CustomModelDataTintSource(0, -1))), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.BRITTLE_POTION, id -> new ItemAsset(new BasicItemModel(id.withPrefix("item/"),
                List.of(new PotionTintSource())), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.PORTABLE_REDSTONE_TRANSMITTER, id -> new ItemAsset(new BasicItemModel(id.withPrefix("item/"),
                List.of(new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT));

        fromItem.accept(FactoryItems.SPRAY_CAN, id -> new ItemAsset(new ConditionItemModel(new CustomModelDataFlagProperty(0),
                new BasicItemModel(id.withPrefix("item/"), List.of(new CustomModelDataTintSource(0, -1))),
                new BasicItemModel(id.withPrefix("item/").withSuffix("_empty"), List.of())),
                ItemAsset.Properties.DEFAULT));

        fromItem.accept(FactoryItems.LAMP, id -> new ItemAsset(new BasicItemModel(id("block/colored_lamp_off"),
                List.of(new ConstantTintSource(-1), new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.INVERTED_LAMP, id -> new ItemAsset(new BasicItemModel(id("block/colored_lamp_on"),
                List.of(new ConstantTintSource(-1), new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.CAGED_LAMP, id -> new ItemAsset(new BasicItemModel(id("block/caged_lamp_off"),
                List.of(new ConstantTintSource(-1), new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.INVERTED_CAGED_LAMP, id -> new ItemAsset(new BasicItemModel(id("block/caged_lamp_on"),
                List.of(new ConstantTintSource(-1), new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.FIXTURE_LAMP, id -> new ItemAsset(new BasicItemModel(id("block/fixture_lamp_off"),
                List.of(new ConstantTintSource(-1), new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.INVERTED_FIXTURE_LAMP, id -> new ItemAsset(new BasicItemModel(id("block/fixture_lamp_on"),
                List.of(new ConstantTintSource(-1), new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT));

        fromItem.accept(FactoryItems.FAN, id -> new ItemAsset(new BasicItemModel(id.withPrefix("block/").withSuffix("_base")), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.FUNNEL, id -> new ItemAsset(new BasicItemModel(id.withPrefix("block/").withSuffix("_out")), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.SLOT_AWARE_FUNNEL, id -> new ItemAsset(new BasicItemModel(id.withPrefix("block/").withSuffix("_out")), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.FLUID_TANK, id -> new ItemAsset(new BasicItemModel(id.withPrefix("block/").withSuffix("/single_single_single")), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.INVERTED_REDSTONE_LAMP, id -> new ItemAsset(new BasicItemModel(Identifier.withDefaultNamespace("block/redstone_lamp_on")), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.ELECTRIC_MOTOR, id -> new ItemAsset(new BasicItemModel(id("block/motor")), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.DATA_MEMORY, id -> new ItemAsset(new BasicItemModel(id.withPrefix("item/")), ItemAsset.Properties.DEFAULT));
        fromItem.accept(FactoryItems.EJECTOR, id -> new ItemAsset(new BasicItemModel(id.withPrefix("item/")), ItemAsset.Properties.DEFAULT));

        fromItem.accept(FactoryItems.PRESSURE_FLUID_GUN, id -> new ItemAsset(new ConditionItemModel(
                new UsingItemProperty(),
                new BasicItemModel(id.withPrefix("item/").withSuffix("_active")),
                new BasicItemModel(id.withPrefix("item/"))
        ), new ItemAsset.Properties(false)));

        for (var item : List.of(FactoryItems.TINY_POTATO_SPRING, FactoryItems.GOLDEN_TINY_POTATO_SPRING, FactoryItems.PIPE, FactoryItems.MECHANICAL_DRAIN, FactoryItems.PORTABLE_FLUID_TANK,
                FactoryItems.LARGE_STEEL_GEAR,
                FactoryItems.PUMP, FactoryItems.STEEL_BUTTON, FactoryDebugItems.ROTATION_DEBUG, FactoryItems.CHEESE_WHEEL)) {
            fromItem.accept(item, id -> new ItemAsset(new BasicItemModel(id.withPrefix("item/")), ItemAsset.Properties.DEFAULT));
        }

        var axleModel = id("block/axle_no_custom");
        var shortAxleModel = id("block/axle_short");

        fromItem.accept(FactoryItems.GRINDER, id -> new ItemAsset(new CompositeItemModel(List.of(
                new BasicItemModel(id.withPrefix("block/")),
                new BasicItemModel(id("block/grindstone_wheel"), Optional.of(new Transformation(
                        new Matrix4f().translate(0, 0.625f, 0))), List.of())
        )), ItemAsset.Properties.DEFAULT));

        fromItem.accept(FactoryItems.SAWMILL, id -> new ItemAsset(new CompositeItemModel(List.of(
                new BasicItemModel(id.withPrefix("block/")),
                new BasicItemModel(id.withPrefix("block/").withSuffix("_saw"), Optional.of(new Transformation(
                        new Matrix4f().translate(0, 7 / 16f, 0))), List.of())
        )), ItemAsset.Properties.DEFAULT));


        var rotationAlongsideX = Optional.of(new Transformation(new Matrix4f().translate(0.5f, 0.5f, 0.5f).rotateX(Mth.HALF_PI).translate(-0.5f, -0.5f, -0.5f)));
        var rotationAlongsideZ = Optional.of(new Transformation(new Matrix4f().translate(0.5f, 0.5f, 0.5f).rotateZ(Mth.HALF_PI).translate(-0.5f, -0.5f, -0.5f)));
        for (var item : List.of(FactoryItems.CLUTCH, FactoryItems.GEARSHIFT, FactoryItems.STRESSOMETER, FactoryItems.TACHOMETER)) {
            fromItem.accept(item, id -> new ItemAsset(new CompositeItemModel(List.of(
                    new BasicItemModel(id.withPrefix("block/")),
                    new BasicItemModel(axleModel, rotationAlongsideX, List.of())
            )), ItemAsset.Properties.DEFAULT));
        }

        fromItem.accept(FactoryItems.TROMMEL, id -> new ItemAsset(new CompositeItemModel(List.of(
                new BasicItemModel(id.withPrefix("block/")),
                new BasicItemModel(id.withPrefix("block/").withSuffix("_inner"))
        )), ItemAsset.Properties.DEFAULT));

        for (var item : List.of(FactoryItems.DIESEL_ENGINE, FactoryItems.CREATIVE_MOTOR)) {
            fromItem.accept(item, id -> new ItemAsset(new CompositeItemModel(List.of(
                    new BasicItemModel(id.withPrefix("block/")),
                    new BasicItemModel(shortAxleModel, rotationAlongsideX, List.of())
            )), ItemAsset.Properties.DEFAULT));
        }

        fromItem.accept(FactoryItems.GEARBOX, id -> new ItemAsset(new CompositeItemModel(List.of(
                new BasicItemModel(id.withPrefix("block/")),
                new BasicItemModel(axleModel, rotationAlongsideX, List.of()),
                new BasicItemModel(axleModel, rotationAlongsideZ, List.of()),
                new BasicItemModel(axleModel, Optional.empty(), List.of())
        )), ItemAsset.Properties.DEFAULT));

        fromItem.accept(FactoryItems.STEEL_GEAR, id -> new ItemAsset(SelectItemModel.builder(new DisplayContextProperty())
                .withCase(List.of(
                        ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                        ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                        ItemDisplayContext.THIRD_PERSON_LEFT_HAND,
                        ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                ), new BasicItemModel(id.withPrefix("item/").withSuffix("_world")))
                .fallback(new BasicItemModel(id.withPrefix("item/")))
                .build(), ItemAsset.Properties.DEFAULT));

        consumer.accept(id("debug_item"), new ItemAsset(
                new BasicItemModel(id("item/debug_item"), List.of(new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT)
        );

        consumer.accept(id("-/block/windmill_sail"), new ItemAsset(
                new BasicItemModel(id("block/windmill_sail"), List.of(new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT));
        consumer.accept(id("-/block/windmill_sail_flip"), new ItemAsset(
                new BasicItemModel(id("block/windmill_sail_flip"), List.of(new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT));

        consumer.accept(id("-/block/redstone_input_overlay"), new ItemAsset(
                new BasicItemModel(id("block/redstone_input_overlay"), List.of(new CustomModelDataTintSource(0, 0xFF0000))), ItemAsset.Properties.DEFAULT));
        consumer.accept(id("-/block/redstone_output_overlay"), new ItemAsset(
                new BasicItemModel(id("block/redstone_output_overlay"), List.of(new CustomModelDataTintSource(0, 0xFF0000))), ItemAsset.Properties.DEFAULT));

        consumer.accept(id("placeholder"), new ItemAsset(new BasicItemModel(id("item/placeholder")), ItemAsset.Properties.DEFAULT));
    }

    private static void createOtherItemic(BiConsumer<Identifier, ItemAsset> consumer, BiConsumer<String, byte[]> writer) {

        // LEFT_SHIFTED_3_BARS
        {
            var list = new ArrayList<ItemModel>();

            {
                var offsets = new int[]{-18 * 3, -18 * 2, -18, 0};

                for (int i = 0; i < 4; i++) {
                    list.add(new ConditionItemModel(new CustomModelDataFlagProperty(i),
                            i == 3 ? new BasicItemModel(id("sgui/elements/empty"))
                                    : GuiModels.createUpperGenericBar(new Matrix4f().translate(offsets[i] / 16f, 0, 0), new CustomModelDataFloatProperty(i), new CustomModelDataTintSource(i, -1)),
                            new EmptyItemModel()
                    ));
                }
            }

            consumer.accept(id("-/sgui/left_shifted_3_bars"), new ItemAsset(new CompositeItemModel(list), new ItemAsset.Properties(false, true)));
        }

        var baseDeepStorageUnitId = id("sgui/elements/gen/deep_storage_unit/");

        // DEEP_STORAGE_UNIT_SELECTED
        {
            var listSelected = new ArrayList<ItemModel>();
            for (int i = 0; i < 8; i++) {
                var selectedId = baseDeepStorageUnitId.withSuffix("button_selected_" + (i + 1));
                var buttonId = baseDeepStorageUnitId.withSuffix("button_" + (i + 1));

                {
                    var model = ModelAsset.builder();
                    model.parent(Identifier.withDefaultNamespace("item/generated"));
                    model.texture("layer0", id("sgui/elements/button/mini/base_selected"));
                    //noinspection IntegerDivisionInFloatingPointContext
                    model.transformation(ItemDisplayContext.GUI, new ModelTransformation(
                            Vec3.ZERO, new Vec3(18 * (i % 2), -18 * (1 + i / 2), 0), new Vec3(1, 1, 1)
                    ));
                    writer.accept(AssetPaths.model(selectedId) + ".json", model.build().toBytes());
                }
                {
                    var model = ModelAsset.builder();
                    model.parent(Identifier.withDefaultNamespace("item/generated"));
                    model.texture("layer0", id("sgui/elements/button/mini/base"));
                    //noinspection IntegerDivisionInFloatingPointContext
                    model.transformation(ItemDisplayContext.GUI, new ModelTransformation(
                            Vec3.ZERO, new Vec3(18 * (i % 2), -18 * (1 + i / 2), 0), new Vec3(1, 1, 1)
                    ));
                    writer.accept(AssetPaths.model(buttonId) + ".json", model.build().toBytes());
                }

                listSelected.add(new ConditionItemModel(new CustomModelDataFlagProperty(i), new BasicItemModel(selectedId), new BasicItemModel(buttonId)));
            }

            consumer.accept(id("-/sgui/deep_storage_unit_selected"),
                    new ItemAsset(new CompositeItemModel(listSelected), new ItemAsset.Properties(false, true)));
        }

        consumer.accept(id("-/block/decorative_small_gear_double"), new ItemAsset(new CompositeItemModel(List.of(
                new BasicItemModel(id("block/decorative_small_gear"), Optional.of(new Transformation(new Matrix4f().translation(0, 0, 0.4f))), List.of()),
                new BasicItemModel(id("block/decorative_small_gear"), Optional.of(new Transformation(new Matrix4f().translation(0, 0, -0.4f))), List.of())
        ))));
    }

    private static void createNumberButtons(BiConsumer<String, byte[]> assetWriter) {
        var empty = ResourceUtils.getTexture(id("sgui/elements/numbered_buttons/empty"));
        for (int i = 0; i < 100; i++) {
            var out = new BufferedImage(empty.getWidth(), empty.getHeight(), empty.getType());
            for (int x = 0; x < out.getWidth(); x++) {
                for (int y = 0; y < out.getHeight(); y++) {
                    out.setRGB(x, y, empty.getRGB(x, y));
                }
            }
            var proxy = new DrawableCanvas() {
                @Override
                public byte getRaw(int x, int y) {
                    if (x < 0 || y < 0 || x >= this.getWidth() || y >= this.getHeight()) {
                        return 0;
                    }
                    return CanvasUtils.findClosestRawColorARGB(out.getRGB(x, y));
                }

                @Override
                public void setRaw(int x, int y, byte b) {
                    if (x < 0 || y < 0 || x >= this.getWidth() || y >= this.getHeight()) {
                        return;
                    }
                    var color = CanvasColor.getFromRaw(b);
                    int rgb = 0;
                    if (color == CanvasColor.WHITE_HIGH) {
                        rgb = 0xFFFFFFFF;
                    } else if (color == CanvasColor.WHITE_LOW) {
                        rgb = 0xFF222222;
                    }

                    out.setRGB(x, y, rgb);
                }

                @Override
                public int getHeight() {
                    return out.getHeight();
                }

                @Override
                public int getWidth() {
                    return out.getWidth();
                }
            };


            var text = String.valueOf(i);
            var width = DefaultFonts.VANILLA.getTextWidth(text, 8);
            //DefaultFonts.VANILLA.drawText(proxy, text, proxy.getWidth() / 2 - width / 2, 5, 8, CanvasColor.WHITE_LOW);
            DefaultFonts.VANILLA.drawText(proxy, text, proxy.getWidth() / 2 - width / 2 - 1, 4, 8, CanvasColor.WHITE_HIGH);

            var buf = new ByteArrayOutputStream();

            try {
                ImageIO.write(out, "png", buf);
            } catch (IOException e) {

            }

            assetWriter.accept("assets/polyfactory/textures/sgui/elements/numbered_buttons/num_" + i + ".png", buf.toByteArray());
        }
    }

    @Override
    public CompletableFuture<?> run(CachedOutput writer) {
        BiConsumer<String, byte[]> assetWriter = (path, data) -> {
            try {
                writer.writeIfNeeded(this.output.getOutputFolder().resolve(path), data, HashCode.fromBytes(data));
            } catch (IOException e) {
                e.printStackTrace();
            }
        };
        return CompletableFuture.runAsync(() -> {
            runWriters(assetWriter);
        }, Util.backgroundExecutor());
    }

    @Override
    public String getName() {
        return "polyfactory:assets";
    }
}
