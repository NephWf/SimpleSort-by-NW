package dev.nephwolf.simplesort.core;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

/** Category order, then name (alphabetical), then item id, components, bigger stacks first. Empty slots last. */
public final class Order {
    private Order() {}

    private static final Collator COLLATOR = Collator.getInstance(Locale.ROOT);
    static { COLLATOR.setStrength(Collator.SECONDARY); }

    public static final Comparator<StackInfo> CATEGORY_THEN_NAME = (a, b) -> {
        if (a.empty() != b.empty()) return a.empty() ? 1 : -1;
        if (a.empty()) return 0;
        int c = Integer.compare(a.category().ordinal(), b.category().ordinal());
        if (c != 0) return c;
        c = COLLATOR.compare(a.name(), b.name());
        if (c != 0) return c;
        c = a.itemId().compareTo(b.itemId());
        if (c != 0) return c;
        c = Integer.compare(a.componentsHash(), b.componentsHash());
        if (c != 0) return c;
        return Integer.compare(b.count(), a.count());
    };
}
