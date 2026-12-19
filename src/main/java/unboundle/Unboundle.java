package unboundle;

import net.fabricmc.api.ModInitializer;
//? if >= 26.4 {
/*import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
 *///?}
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;

import java.util.List;

public class Unboundle implements ModInitializer {
	public static final String MOD_ID = "unboundle";

	@Override
	public void onInitialize() {
		UnboundleConfig.load();
		//? if >= 26.4 {
		/*Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, ResourceLocation.fromNamespaceAndPath("unboundle", "bundle"), BundleDispenseItemBehavior.MAP_CODEC);
		DefaultItemComponentEvents.MODIFY.register(context ->
				context.modify(item -> item instanceof BundleItem, (builder, item) ->
						builder.set(DataComponents.DISPENSE_BEHAVIOR, Holder.direct(List.of(new BundleDispenseItemBehavior())))
				)
		);
		*///?} else if >= 26.2 {
		/*DispenserBlock.registerBehavior(Items.BUNDLE, new BundleDispenseItemBehavior());
		for (DyeColor color : DyeColor.values()) {
			DispenserBlock.registerBehavior(Items.DYED_BUNDLE.pick(color), new BundleDispenseItemBehavior());
		}
		*///?} else {
		DispenserBlock.registerBehavior(Items.BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.WHITE_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.ORANGE_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.MAGENTA_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.LIGHT_BLUE_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.YELLOW_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.LIME_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.PINK_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.GRAY_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.LIGHT_GRAY_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.CYAN_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.PURPLE_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.BLUE_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.BROWN_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.GREEN_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.RED_BUNDLE, new BundleDispenseItemBehavior());
		DispenserBlock.registerBehavior(Items.BLACK_BUNDLE, new BundleDispenseItemBehavior());
		 //?}

	}
}