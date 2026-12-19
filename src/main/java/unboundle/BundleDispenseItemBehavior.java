package unboundle;

//? if >= 26.4 {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
*///?} else {
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
//?}
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import org.jetbrains.annotations.NotNull;

import java.util.List;

//? if >= 26.4 {
/*public class BundleDispenseItemBehavior implements DispenseBehavior {
	public static final BundleDispenseItemBehavior INSTANCE = new BundleDispenseItemBehavior();
	public static final MapCodec<BundleDispenseItemBehavior> MAP_CODEC;

	@NotNull
	public DispenseResult execute(BlockSource blockSource, ItemStack itemStack) {
		BundleContents contents = itemStack.get(DataComponents.BUNDLE_CONTENTS);
		if (contents == null || contents.isEmpty()) {
			DropItemDispenseBehavior.spawnItem(blockSource, itemStack);
			return DispenseResult.success(ItemStack.EMPTY);
		}

		// Extract the first item in the bundle
		BundleContents.Mutable mutable = new BundleContents.Mutable(contents);
		ItemStack extracted = contents.items().getFirst().create().copy();
		mutable.toggleSelectedItem(0);
		mutable.removeOne();

		// Extract the DispenseBehavior data component from the item, and use recursion to let it handle dispensing.
		// Nested bundles have their contents dispensed.
		Holder<List<DispenseBehavior>> holder = extracted.get(DataComponents.DISPENSE_BEHAVIOR);
		List<DispenseBehavior> behaviors = holder != null ? holder.value() : List.of();
		ItemStack remainder = DispenseBehavior.dispense(behaviors, blockSource, extracted);

		// The dispensing result (usually stack - 1) is inserted back into the bundle
		if (!remainder.isEmpty()) mutable.tryInsert(remainder);
		itemStack.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());

		return DispenseResult.success(itemStack);
	}

	public MapCodec<BundleDispenseItemBehavior> codec() {
		return MAP_CODEC;
	}

	static {
		MAP_CODEC = MapCodec.unit(INSTANCE);
	}
}
*///?} else {
public class BundleDispenseItemBehavior extends DefaultDispenseItemBehavior {
	@NotNull
	public ItemStack execute(BlockSource blockSource, ItemStack itemStack) {
		BundleContents contents = itemStack.get(DataComponents.BUNDLE_CONTENTS);
		if (contents == null || contents.isEmpty()) return super.execute(blockSource, itemStack);

		// Extract the first item in the bundle
		BundleContents.Mutable mutable = new BundleContents.Mutable(contents);
		//? if >= 26.1 {
		/*ItemStack extracted = contents.items().getFirst().create().copy();
		*///?} else {
		ItemStack extracted = contents.getItemUnsafe(0).copy();
		 //?}
		mutable.toggleSelectedItem(0);
		mutable.removeOne();

		// Use recursion to let that item handle dispensing.
		// Nested bundles have their contents dispensed.
		// Empty bundles or non-bundle items will hit super.execute() and fall through to DefaultDispenseItemBehavior, which is just dropping the item.
		ItemStack remainder = execute(blockSource, extracted);

		// The dispensing result (usually stack - 1) is inserted back into the bundle
		if (!remainder.isEmpty()) mutable.tryInsert(remainder);
		itemStack.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());

		return itemStack;
	}
}
//?}