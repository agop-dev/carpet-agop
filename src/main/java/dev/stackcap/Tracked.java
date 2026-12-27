package dev.stackcap;

/** Only the two supported entity classes carry this reference. */
public interface Tracked {
    Batch stackcap$token();
    void stackcap$watch(Batch batch);
    void stackcap$invalidate();
}
