package dev.nephwolf.simplesort;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nephwolf.simplesort.mixin.AbstractContainerScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class SimpleSortClient implements ClientModInitializer {
    public static KeyMapping sortKey;
    static final int BTN = 12;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("simplesort", "main"));
        // R is taken in the user's profile (Iris reload, Simple Atlas), so default to Y.
        sortKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.simplesort.sort", InputConstants.KEY_Y, cat));

        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (!isSortable(screen)) return;
            AbstractContainerScreen<?> cs = (AbstractContainerScreen<?>) screen;
            AbstractWidget sortBtn = SpriteIconButton.builder(Component.translatable("simplesort.button.tooltip"), b -> Sorter.sort(mc, cs), true)
                    .sprite(Identifier.fromNamespaceAndPath("simplesort", "sort"), 10, 10)
                    .bounds(0, 0, BTN, BTN)
                    .tooltip(Tooltip.create(Component.translatable("simplesort.button.tooltip")))
                    .build();
            Screens.getWidgets(screen).add(sortBtn);
            AbstractWidget depositBtn = null;
            if (!(screen instanceof InventoryScreen)) {
                depositBtn = SpriteIconButton.builder(Component.translatable("simplesort.button.deposit"), b -> Sorter.deposit(mc, cs), true)
                        .sprite(Identifier.fromNamespaceAndPath("simplesort", "deposit"), 10, 10)
                        .bounds(0, 0, BTN, BTN)
                        .tooltip(Tooltip.create(Component.translatable("simplesort.button.deposit.tooltip")))
                        .build();
                Screens.getWidgets(screen).add(depositBtn);
            }
            final AbstractWidget dep = depositBtn;
            place(cs, sortBtn, dep);
            // keep position in sync (recipe book toggling moves the inventory)
            ScreenEvents.afterTick(screen).register(s -> place(cs, sortBtn, dep));
            ScreenKeyboardEvents.allowKeyPress(screen).register((s, key) -> {
                if (s.getFocused() instanceof EditBox) return true;
                if (sortKey.matches(key)) { Sorter.sort(mc, cs); return false; }
                return true;
            });
        });
    }

    private static void place(AbstractContainerScreen<?> cs, AbstractWidget sort, AbstractWidget deposit) {
        AbstractContainerScreenAccessor a = (AbstractContainerScreenAccessor) cs;
        int x = a.simplesort$getLeftPos() + a.simplesort$getImageWidth() - 6 - BTN;
        int y = a.simplesort$getTopPos() + 4;
        sort.setX(x); sort.setY(y);
        if (deposit != null) { deposit.setX(x - BTN - 2); deposit.setY(y); }
    }

    static boolean isSortable(Screen s) {
        return s instanceof ContainerScreen || s instanceof ShulkerBoxScreen || s instanceof InventoryScreen;
    }
}
