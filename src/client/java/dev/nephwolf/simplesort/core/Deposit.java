package dev.nephwolf.simplesort.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Deposit {
    private Deposit() {}

    public record PlayerSlot(int menuSlot, StackInfo stack, boolean selectedHotbar) {}

    /**
     * Player slots whose item type already exists in the container. Skips the selected (held) hotbar slot and
     * bundles (they are never touched). Armor / offhand / crafting slots are simply never offered by the caller.
     */
    public static List<Integer> plan(List<StackInfo> containerStacks, List<PlayerSlot> player) {
        Set<String> present = new HashSet<>();
        for (StackInfo s : containerStacks) if (!s.empty() && !s.bundle()) present.add(s.itemId());
        List<Integer> out = new ArrayList<>();
        for (PlayerSlot p : player) {
            StackInfo s = p.stack();
            if (s.empty() || s.bundle() || p.selectedHotbar()) continue;
            if (present.contains(s.itemId())) out.add(p.menuSlot());
        }
        return out;
    }
}
