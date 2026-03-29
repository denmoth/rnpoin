package com.denmoth.rnpoin.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class RegionCharterItem extends Item {
    public RegionCharterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        
        if (level.isClientSide()) {
            openCharterScreen();
        }

        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
    }

    private void openCharterScreen() {
        net.minecraft.client.Minecraft.getInstance().setScreen(new com.denmoth.rnpoin.client.RegionRenameScreen());
    }
}