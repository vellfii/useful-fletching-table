package velli.usefulfletchingtable;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UsefulFletchingTable implements ModInitializer {
	public static final String MOD_ID = "useful-fletching-table";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		LOGGER.info("Hello Fabric world!");
		ModBlocks.init();
		ModRecipePropertySet.init();
		ModItemTags.init();
		ModItems.init();
		RecipeSynchronization.synchronizeRecipeSerializer(TippingRecipe.TIPPING_RECIPE_SERIALIZER);
	}
}