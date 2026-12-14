package dev.nephwolf.simplesort;

import dev.nephwolf.simplesort.core.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Sorter {
    private Sorter() {}

    /** Slots with a hotbar stack are NOT moved by quick deposit only when selected; set false to also skip the whole hotbar. */
    static final boolean DEPOSIT_FROM_HOTBAR = true;

    public static StackInfo info(ItemStack s) {
        if (s.isEmpty()) return StackInfo.EMPTY;
        String path = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
        boolean bundle = s.has(DataComponents.BUNDLE_CONTENTS);
        boolean food = s.has(DataComponents.FOOD);
        return new StackInfo(false, BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getHoverName().getString(),
                Categorizer.classify(path, food, bundle), s.getCount(), s.getMaxStackSize(), bundle, s.getComponents().hashCode());
    }

    private static final class McApi implements ClickApi {
        final Minecraft mc; final AbstractContainerMenu menu;
        McApi(Minecraft mc, AbstractContainerMenu menu) { this.mc = mc; this.menu = menu; }
        public StackInfo info(int slot) { return Sorter.info(menu.slots.get(slot).getItem()); }
        public boolean same(int a, int b) { return ItemStack.isSameItemSameComponents(menu.slots.get(a).getItem(), menu.slots.get(b).getItem()); }
        public boolean carriedEmpty() { return menu.getCarried().isEmpty(); }
        public StackInfo carried() { return Sorter.info(menu.getCarried()); }
        public void pickup(int slot) { mc.gameMode.handleContainerInput(menu.containerId, slot, 0, ContainerInput.PICKUP, mc.player); }
        public void swap(int slot, int hotbarButton) { mc.gameMode.handleContainerInput(menu.containerId, slot, hotbarButton, ContainerInput.SWAP, mc.player); }
    }

    private static boolean isPlayerInv(Slot s) { return s.container instanceof Inventory; }

    public static void sort(Minecraft mc, AbstractContainerScreen<?> screen) {
        if (mc.player == null || mc.gameMode == null) return;
        AbstractContainerMenu menu = screen.getMenu();
        if (!menu.getCarried().isEmpty()) return; // don't touch anything if user holds a stack

        List<Integer> region = new ArrayList<>();
        if (screen instanceof InventoryScreen) {
            for (Slot s : menu.slots)
                if (isPlayerInv(s) && s.getContainerSlot() >= 9 && s.getContainerSlot() < 36) region.add(s.index);
        } else {
            for (Slot s : menu.slots)
                if (!isPlayerInv(s)) region.add(s.index);
        }
        region.sort(Comparator.naturalOrder());
        if (region.isEmpty()) return;

        // temp hotbar slot for SWAP-based moves (only used when a bundle is involved): prefer an empty one, avoid
        // shulker boxes (a shulker box container refuses to receive them), otherwise any hotbar slot
        int hb = -1, hs = -1, bestRank = Integer.MAX_VALUE;
        for (Slot sl : menu.slots) {
            if (!isPlayerInv(sl) || sl.getContainerSlot() >= 9) continue;
            ItemStack st = sl.getItem();
            int rank = st.isEmpty() ? 0 : (st.is(net.minecraft.tags.ItemTags.SHULKER_BOXES) ? 3 : 1);
            if (rank < bestRank) { bestRank = rank; hb = sl.getContainerSlot(); hs = sl.index; }
        }
        SortEngine.sort(new McApi(mc, menu), region, hb, hs);
    }

    /** Quick deposit: shift-click (QUICK_MOVE) every player stack whose item type already exists in the open container. */
    public static int deposit(Minecraft mc, AbstractContainerScreen<?> screen) {
        if (mc.player == null || mc.gameMode == null || screen instanceof InventoryScreen) return 0;
        AbstractContainerMenu menu = screen.getMenu();
        if (!menu.getCarried().isEmpty()) return 0;
        int selected = mc.player.getInventory().getSelectedSlot();
        List<StackInfo> container = new ArrayList<>();
        List<Deposit.PlayerSlot> player = new ArrayList<>();
        for (Slot s : menu.slots) {
            if (!isPlayerInv(s)) { container.add(info(s.getItem())); continue; }
            int cs = s.getContainerSlot();
            boolean hotbar = cs < 9;
            if (cs >= 36) continue; // armor, offhand: never
            if (hotbar && !DEPOSIT_FROM_HOTBAR) continue;
            player.add(new Deposit.PlayerSlot(s.index, info(s.getItem()), hotbar && cs == selected));
        }
        List<Integer> plan = Deposit.plan(container, player);
        for (int slot : plan) {
            // QUICK_MOVE never inserts into bundles; the source is re-checked in case an earlier move changed things
            if (menu.slots.get(slot).getItem().isEmpty() || menu.slots.get(slot).getItem().has(DataComponents.BUNDLE_CONTENTS)) continue;
            mc.gameMode.handleContainerInput(menu.containerId, slot, 0, ContainerInput.QUICK_MOVE, mc.player);
        }
        return plan.size();
    }
}
