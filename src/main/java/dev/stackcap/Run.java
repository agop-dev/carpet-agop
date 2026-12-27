package dev.stackcap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.SpawnDensityCapper;
import net.minecraft.world.SpawnHelper;
import net.minecraft.world.chunk.WorldChunk;

import java.util.*;
import java.util.function.Consumer;
import net.fabricmc.loader.api.FabricLoader;
import dev.stackcap.mixin.*;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

/** One scoped traversal of the Lithium 0.15.4 tracked-section iterator. */
public final class Run implements Iterator<Entity>, Consumer<WorldChunk> {
    public static final ThreadLocal<Run> ACTIVE = new ThreadLocal<>();
    public static final boolean TRACE = Boolean.getBoolean("stackcap.trace");
    private static final boolean ENABLED = !Boolean.getBoolean("stackcap.disable") &&
        FabricLoader.getInstance().getModContainer("lithium")
            .map(m -> m.getMetadata().getVersion().getFriendlyString().equals("0.15.4+mc1.21.1"))
            .orElse(false);
    private static final boolean C2ME = FabricLoader.getInstance().getModContainer("c2me")
        .map(m -> m.getMetadata().getVersion().getFriendlyString().equals("0.4.0-alpha.0.29+1.21.1"))
        .orElse(false);
    // Both hooks run on the server thread. Discard proofs from earlier activations.
    private static boolean active;
    public static long generation;
    public static boolean enabled() {
        boolean requested = ENABLED && carpetagop.CarpetAgopSettings.pseudoPeacefulOptimization;
        if (active != requested) {
            active = requested;
            generation++;
        }
        return requested;
    }
    private static boolean logged;
    public static long hits, fallback, invalidations, checked, batches, visits;
    public static boolean supported(Iterator<?> it) {
        String name=it.getClass().getName();
        if(TRACE && !logged) { logged=true; System.out.println("StackCap iterator="+name+" enabled="+ENABLED+" c2me="+C2ME); }
        return ENABLED && ((name.startsWith("net.minecraft.class_5573$Anonymous$")
            && it instanceof com.google.common.collect.AbstractIterator<?>)
            || (C2ME && name.equals("com.ishland.c2me.base.common.util.FilteringIterable$FilteringIterator")));
    }
    private final Iterator<Entity> delegate;
    private final SpawnDensityCapper local;
    private final SpawnHelper.ChunkSource query;
    private final Object2IntOpenHashMap<SpawnGroup> global;
    public final int limit;
    public boolean busy;
    private WorldChunk found;
    private MobEntity representative;
    private ChunkPos currentKey;
    private int remaining;
    private Object pass;
    private Batch token;
    private PassAccess tracking;

    public Run(Iterator<Entity> it,SpawnDensityCapper local,SpawnHelper.ChunkSource query,
               Object2IntOpenHashMap<SpawnGroup> map,int limit) {
        delegate=it; this.local=local; this.query=query; global=map; this.limit=limit;
        if (TRACE) visits++;
    }

    // Guava AbstractIterator computes the next element in hasNext(). Only this
    // scope can substitute the result of a section's iterator() call.
    public boolean hasNext() {
        Run previous = ACTIVE.get();
        ACTIVE.set(this);
        try { return delegate.hasNext(); }
        finally { ACTIVE.set(previous); }
    }
    public Entity next() {
        var e=delegate.next();
        // The outer C2ME filter uses the entity chunk as its only key.
        // If it skips this section it never returns the representative.
        if(e==representative) {
            addRemainder();
        } else if(TRACE && e instanceof Tracked) fallback++;
        representative=null;
        return e;
    }

    public Batch validate(List<?> list) {
        Object first=list.get(0);
        if(first.getClass()!=WardenEntity.class && first.getClass()!=WitherEntity.class) return null;
        MobEntity head=(MobEntity)first;
        var pos=head.getBlockPos();
        if(!(head.getWorld() instanceof ServerWorld w) || !w.getServer().isOnThread()
            || w.shouldTickEntity(pos) || head.getType().getSpawnGroup()!=SpawnGroup.MONSTER) return null;
        Batch token=new Batch(list.size());
        for(int i=0;i<token.size;i++) {
            Object o=list.get(i);
            if(TRACE) checked++;
            // A mismatched class cannot become homogeneous without membership changes.
            if(o.getClass()!=first.getClass() || !(o instanceof Tracked watched)) {
                token.rejected=true;
                return token;
            }
            watched.stackcap$watch(token);
            MobEntity mob=(MobEntity)o;
            if(mob.getWorld()!=w || mob.getType()!=head.getType()
                || !pos.equals(mob.getBlockPos()) || mob.isPersistent() || mob.cannotDespawn()) {
                // Until this witness changes, the whole list must still use vanilla.
                token.rejected=true;
                return token;
            }
        }
        return token.dirty ? null : token;
    }

    public void accept(WorldChunk chunk) { found=chunk; }

    public boolean prepare(List<?> list,Batch token) {
        var first=(MobEntity)list.get(0);
        var pos=first.getBlockPos();
        if(!(first.getWorld() instanceof ServerWorld w) || !w.getServer().isOnThread()
            || w.shouldTickEntity(pos) || !(local instanceof LocalAccess)) return false;
        found=null;
        query.query(ChunkPos.toLong(pos),this);
        var chunk=found;
        if(chunk==null || BiomeAccess.stackcap$biome(pos,chunk).getSpawnSettings()
                .getSpawnDensity(first.getType())!=null) return false;
        if(token.dirty || token.size!=list.size()) return false;
        currentKey=chunk.getPos();
        this.token=token;
        this.tracking=(PassAccess)(Object)w.getChunkManager().chunkLoadingManager;
        representative=first;
        remaining=token.size-1;
        return true;
    }

    // Vanilla still processes one real entity. Only the remainder is bulk-added.
    private void addRemainder() {
        LocalAccess caps=(LocalAccess)local;
        var key=currentKey;
        var players=caps.stackcap$near(key);
        var group=SpawnGroup.MONSTER;
        // Initialize this tick's local tables via one vanilla addition.
        local.increaseDensity(key,group);
        for(var player:players) {
            var table=((CountAccess)caps.stackcap$players().get(player)).stackcap$counts();
            table.put(group,table.getInt(group)+remaining-1);
        }
        global.addTo(group,remaining);
        if(TrackerPlan.ENABLED && !token.dirty) {
            if(pass==null)pass=new Object();
            token.pass=pass;
            token.key=key.toLong();
            tracking.stackcap$approve(pass);
        }
        if(TRACE) {hits+=remaining;batches++;}
    }
}
