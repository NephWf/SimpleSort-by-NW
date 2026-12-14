package dev.nephwolf.simplesort.core;

/** What the sorter needs from a container menu. Slot numbers are menu slot indices. */
public interface ClickApi {
    StackInfo info(int slot);
    /** same item and same components (ItemStack.isSameItemSameComponents). */
    boolean same(int a, int b);
    boolean carriedEmpty();
    /** The carried stack as seen right now (to know whether it is a bundle). */
    StackInfo carried();
    /** ContainerInput.PICKUP, left click. NEVER call this on/with a bundle: it inserts items into the bundle. */
    void pickup(int slot);
    /** ContainerInput.SWAP with hotbar button 0-8: swaps whole stacks, no bundle insertion logic. */
    void swap(int slot, int hotbarButton);
}
