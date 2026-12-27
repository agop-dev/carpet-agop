package dev.stackcap;

/** Shared invalidation flag. Never references a world, player, section, or mob. */
public final class Batch {
    public final long generation = Run.generation;
    public final int size;
    public Object pass;
    public long key;
    public boolean dirty;
    public boolean rejected;
    public Batch(int size) { this.size = size; }
    public void invalidate() {
        if (!dirty && Run.TRACE) Run.invalidations++;
        dirty = true;
    }
}
