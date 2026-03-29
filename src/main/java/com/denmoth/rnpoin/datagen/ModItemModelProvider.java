package com.denmoth.rnpoin.datagen;

import com.denmoth.rnpoin.RNPOIN;
import com.denmoth.rnpoin.registry.ItemRegistry;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, RNPOIN.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        simpleItem(ItemRegistry.REGION_CHARTER);
    }

    private ItemModelBuilder simpleItem(RegistryObject<Item> item) {
        return withExistingParent(item.getId().getPath(),
                new net.minecraft.resources.ResourceLocation("item/generated")).texture("layer0",
                new net.minecraft.resources.ResourceLocation(RNPOIN.MOD_ID, "item/" + item.getId().getPath()));
    }
}