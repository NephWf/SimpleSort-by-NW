package dev.nephwolf.simplesort.core;

import java.util.List;

public final class SortEngine {
    private SortEngine() {}

    /**
     * Sorts the given slots. Invariant: no PICKUP click ever involves a bundle (neither a bundle slot nor a
     * bundle on the cursor), because vanilla would insert the other stack into the bundle. Bundles are moved
     * with three SWAP clicks through a hotbar slot, which is a plain exchange.
     *
     * @param hotbarButton hotbar index 0-8 used as the SWAP temp, hotbarSlot its menu slot index
     * @return false when it had to stop early (nothing is lost; the cursor is left empty)
     */
    public static boolean sort(ClickApi m, List<Integer> region, int hotbarButton, int hotbarSlot) {
        if (!m.carriedEmpty()) return false;

        // 1) merge partial stacks (never bundles)
        for (int i = 0; i < region.size(); i++) {
            int dst = region.get(i);
            for (int j = i + 1; j < region.size(); j++) {
                StackInfo d = m.info(dst);
                if (d.empty() || d.bundle() || d.count() >= d.maxStack()) break;
                int src = region.get(j);
                StackInfo s = m.info(src);
                if (s.empty() || s.bundle() || !m.same(dst, src)) continue;
                pickupExchange(m, src, dst);
            }
        }

        // 2) selection sort
        for (int i = 0; i < region.size(); i++) {
            int best = i;
            for (int j = i + 1; j < region.size(); j++)
                if (Order.CATEGORY_THEN_NAME.compare(m.info(region.get(j)), m.info(region.get(best))) < 0) best = j;
            if (best != i && Order.CATEGORY_THEN_NAME.compare(m.info(region.get(best)), m.info(region.get(i))) < 0) {
                if (!exchange(m, region.get(best), region.get(i), hotbarButton, hotbarSlot)) { cleanup(m, region); return false; }
            }
        }
        cleanup(m, region);
        return m.carriedEmpty();
    }

    static boolean exchange(ClickApi m, int a, int b, int hb, int hs) {
        StackInfo ia = m.info(a), ib = m.info(b);
        if (ia.bundle() || ib.bundle()) return swapExchange(m, a, b, hb, hs);
        pickupExchange(m, a, b);
        return true;
    }

    /** pick up src, click dst (place / merge / swap), put whatever is left on the cursor back into src. Only for non-bundles. */
    static void pickupExchange(ClickApi m, int src, int dst) {
        if (m.info(src).empty() || m.info(src).bundle() || m.info(dst).bundle()) return;
        m.pickup(src);
        m.pickup(dst);
        if (!m.carriedEmpty()) m.pickup(src); // src is empty now (we emptied it), so this simply places the rest
    }

    /** a <-> b through hotbar slot h using SWAP only. Verifies every step; undoes/aborts if the server-side rules refuse. */
    static boolean swapExchange(ClickApi m, int a, int b, int hb, int hs) {
        if (hs < 0 || a == hs || b == hs) return false;
        StackInfo A = m.info(a), B = m.info(b), H = m.info(hs);
        m.swap(a, hb); // a<->h
        if (!eq(m.info(a), H) || !eq(m.info(hs), A)) { // refused (e.g. slot does not accept hotbar item): nothing changed
            if (!eq(m.info(a), A)) m.swap(a, hb);
            return false;
        }
        m.swap(b, hb); // b<->h
        if (!eq(m.info(b), A) || !eq(m.info(hs), B)) { m.swap(a, hb); return false; } // undo step 1
        m.swap(a, hb); // a<->h : a gets B, h gets H back
        return eq(m.info(a), B) && eq(m.info(hs), H) && eq(m.info(b), A);
    }

    private static boolean eq(StackInfo x, StackInfo y) { return x.equals(y); }

    /** Put anything left on the cursor into an empty slot. Never clicks a non-empty slot, so nothing can end up in a bundle. */
    static void cleanup(ClickApi m, List<Integer> region) {
        if (m.carriedEmpty()) return;
        if (m.carried().bundle()) {
            for (int s : region) if (m.info(s).empty()) { m.pickup(s); return; }
            return;
        }
        for (int s : region) if (m.info(s).empty()) { m.pickup(s); return; }
    }
}
