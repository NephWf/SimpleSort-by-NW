package dev.nephwolf.simplesort.core;

/** Minecraft-free snapshot of one slot's stack, enough for ordering and safety decisions. */
public record StackInfo(boolean empty, String itemId, String name, Category category, int count, int maxStack, boolean bundle, int componentsHash) {
    public static final StackInfo EMPTY = new StackInfo(true, "", "", Category.MISC, 0, 0, false, 0);
}
