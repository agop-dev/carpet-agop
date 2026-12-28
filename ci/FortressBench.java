package carpetagop;

import java.util.*;
import net.minecraft.block.*;
import net.minecraft.entity.*;
import net.minecraft.entity.mob.*;
import net.minecraft.entity.vehicle.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.*;
import static carpetagop.CarpetAgopSettings.*;

public final class FortressBench {
    static ServerWorld w;
    static final List<Entity> units = new ArrayList<>();
    static final List<MobEntity> mobs = new ArrayList<>();
    static final Set<Entity> pickups = new HashSet<>();
    static final List<Entity> boats = new ArrayList<>();
    static int tick = -160, group = -4;
    static final int PERIOD = 960, WAVES = 1;
    static final long[] times = new long[PERIOD*WAVES];
    static long start;
    static int[] counts = new int[12];
    static void place(int x,int y,int z,BlockState b) {
        w.setBlockState(new BlockPos(x+ox,y+oy,z+oz),b,Block.FORCE_STATE | Block.NOTIFY_LISTENERS);
    }
    static int ox,oy,oz;
    static void prepare(MinecraftServer s) {
        w=s.getWorld(World.NETHER);
        w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false,s);
        var fortress=w.getRegistryManager().get(net.minecraft.registry.RegistryKeys.STRUCTURE)
            .entryOf(net.minecraft.world.gen.structure.StructureKeys.FORTRESS);
        for(int i=0;i<24;i++) {
            var match=w.getChunkManager().getChunkGenerator().locateStructure(w,
                net.minecraft.registry.entry.RegistryEntryList.of(fortress),new BlockPos(1536*i,64,0),16,false);
            if(match==null)continue;
            var start=w.getChunk(match.getFirst()).getStructureStarts().get(fortress.value());
            if(start==null||!start.hasChildren())continue;
            var box=start.getBoundingBox();
            System.out.println("FORTRESS "+box);
            if(box.getBlockCountX()<110||box.getBlockCountZ()<35||box.getBlockCountY()<13)continue;
            ox=box.getMinX()+(box.getBlockCountX()-110)/2-2;
            oy=box.getMinY()+(box.getBlockCountY()-13)/2-135;
            oz=box.getMinZ()+(box.getBlockCountZ()-35)/2-3;
            area=new net.minecraft.util.math.Box(0,132,0,116,152,41).offset(ox,oy,oz);
            int cx=(ox+57)>>4, cz=(oz+20)>>4;
            // Disposable benchmark world only. Keep biome palettes and structure references intact.
            for(int x=cx-8;x<=cx+8;x++)for(int z=cz-8;z<=cz+8;z++){
                var chunk=w.getChunk(x,z);
                for(var pos:new HashSet<>(chunk.getBlockEntityPositions()))chunk.removeBlockEntity(pos);
                var sections=chunk.getSectionArray();
                for(int n=0;n<sections.length;n++) {
                    sections[n]=new net.minecraft.world.chunk.ChunkSection(
                        new net.minecraft.world.chunk.PalettedContainer<>(Block.STATE_IDS,Blocks.AIR.getDefaultState(),
                            net.minecraft.world.chunk.PalettedContainer.PaletteProvider.BLOCK_STATE),sections[n].getBiomeContainer());
                }
                for(var type:Heightmap.Type.values())chunk.setHeightmap(type,new long[37]);
                chunk.setNeedsSaving(true);
                for(var e:w.getEntitiesByClass(MobEntity.class,new net.minecraft.util.math.Box(x*16,0,z*16,x*16+16,256,z*16+16),e->true))e.discard();
            }
            System.out.println("PERIMETER 289 offset "+ox+" "+oy+" "+oz);
            return;
        }
        throw new AssertionError("no matching fortress");
    }
    static void init(MinecraftServer server) {
        w = server.getWorld(World.NETHER);
        w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false,server);
        w.getGameRules().get(GameRules.RANDOM_TICK_SPEED).set(0,server);
        var rail=Blocks.POWERED_RAIL.getDefaultState().with(PoweredRailBlock.POWERED,true);
        var glass=Blocks.GLASS.getDefaultState();
        var power=Blocks.REDSTONE_BLOCK.getDefaultState();
        for(int lane=0;lane<22;lane++) for(int h=0;h<4;h++) {
            int x=4+lane*5, y=135+4*h;
            for(int z=3;z<=37;z++) {
                for(int dx=-2;dx<=2;dx++) {
                    place(x+dx,y-1,z,dx==0?power:Blocks.NETHER_BRICKS.getDefaultState());
                    place(x+dx,y+3,z,glass);
                }
                place(x,y,z,z==3||z==37||Math.abs(z-20)<=1?glass:rail);
                place(x,y+1,z,glass);
                for(int dx:new int[]{-2,2}) {
                    place(x+dx,y,z,power);
                    place(x+dx,y+1,z,z==3||z==37?glass:rail);
                    place(x+dx,y+2,z,glass);
                }
                if(z==3||z==37||Math.abs(z-20)<=1)
                    for(int dx:new int[]{-1,1})place(x+dx,y+1,z,glass);
            }
        }
        place(57,251,20,glass);
        int checked=0;
        for(int lane=0;lane<22;lane++)for(int h=0;h<4;h++)for(int dx:new int[]{-1,1})
            for(int z=4;z<=36;z++)if(Math.abs(z-20)>1){
                var p=new BlockPos(ox+4+lane*5+dx,oy+135+4*h,oz+z);
                if(!SpawnHelper.shouldUseNetherFortressSpawns(p,w,SpawnGroup.MONSTER,w.getStructureAccessor()))
                    throw new AssertionError("outside fortress "+p);
                checked++;
            }
        System.out.println("VALIDATED "+checked+" idle "+server.getPlayerManager().getPlayer("AgopIdle").getPos());
        server.getTickManager().startSprint(30000);
    }
    static <T extends Entity> T spawn(EntityType<T> type,double x,double y,double z) {
        T e=type.create(w);
        e.setPosition(x+ox,y+oy,z+oz);
        if(!w.spawnEntity(e))throw new AssertionError("spawn");
        units.add(e);
        return e;
    }
    static void setup(int wave) {
        boolean on=(group&3)==1 || (group&3)==2;
        witherSkeletonNoAI=blazeNoAI=on;

        for(int i=0;i<88;i++) {
            double x=4.5+5*(i%22), y=135+4*(i/22);
            for(int sign:new int[]{-1,1}) {
                double z=20.5+16*sign;
                var cart=spawn(EntityType.MINECART,x,y+0.0625,z);
                var boat=spawn(EntityType.BOAT,x,y+0.25,z);
                if(!boat.startRiding(cart,true))throw new AssertionError("mount");
                boats.add(boat);
                // Reproduce occupied boats without mounting any of the measured mobs.
                for(int seat=0;seat<2;seat++){
                    MobEntity occupant = seat==0 ? spawn(EntityType.BLAZE,x,y+0.3,z)
                        : spawn(EntityType.ZOMBIFIED_PIGLIN,x,y+0.3,z);
                    occupant.setPersistent();
                    if(!occupant.startRiding(boat,true))throw new AssertionError("initial seat");
                }
                cart.setVelocity(0,0,-sign*0.36);
                var outer=spawn(EntityType.MINECART,x+2*sign,y+1.0625,z);
                pickups.add(outer);
                outer.setVelocity(0,0,-sign*0.36);
            }
        }
    }

    static final Set<UUID> residents=new HashSet<>(), natural=new HashSet<>();
    static final int[] born=new int[3], loaded=new int[3];
    static net.minecraft.util.math.Box area;
    static final Set<UUID> boarded=new HashSet<>();
    static int kind(Entity m){return m instanceof BlazeEntity?0:m instanceof WitherSkeletonEntity?1:2;}
    static int totalWaiting;
    static void route(int t) {
        var list=w.getEntitiesByClass(MobEntity.class,area,m->!residents.contains(m.getUuid()));
        int waiting=0;
        for(var m:list) {
            int k=kind(m);
            if(natural.add(m.getUuid()))born[k]++;
            if(!pickups.contains(m.getVehicle())){waiting++;continue;}
            if(boarded.add(m.getUuid()))loaded[k]++;
            // A periodic unloading station replaces the redstone timing circuit.
            if(t%20!=0)continue;
            m.stopRiding();
            m.refreshPositionAndAngles(57.5+ox+SwordRoom.sent.size()%2,169+oy,20.5+oz,0,0);
            m.setVelocity(net.minecraft.util.math.Vec3d.ZERO);
            SwordRoom.sent.add(m.getUuid());
        }
        totalWaiting+=waiting;
        if(t%90==0 && t>0) {
            for(var car:pickups)if(!car.hasPassengers()){
                double z=(car.getZ()-oz)<20.5?4.5:36.5;
                car.setPosition(Math.floor(car.getX())+.5,car.getY(),z+oz);
                car.setVelocity(0,0,z<20.5?.36:-.36);
            }
            for(var boat:boats){
                Entity car=boat.getVehicle();
                if(car!=null)car.setVelocity(0,0,(car.getZ()-oz)<((car.getZ()-oz)<20.5?11.5:29.5)?.36:-.36);
            }
        }
    }
    static void finish(){
        long mounted=boats.stream().filter(b->b.getVehicle() instanceof MinecartEntity && b.getPassengerList().size()==2).count();
        System.out.println("FLOW "+group+" "+Arrays.toString(born)+" "+Arrays.toString(loaded)+" "+mounted+" "+totalWaiting/960.0);
        SwordRoom.finish(group,0);
        for(var m:w.getEntitiesByClass(MobEntity.class,area,e->true))m.discard();
        for(int i=units.size()-1;i>=0;i--)units.get(i).discard();
        units.clear();boats.clear();pickups.clear();residents.clear();natural.clear();boarded.clear();
        Arrays.fill(born,0);Arrays.fill(loaded,0);totalWaiting=0;
    }
    public static void before(MinecraftServer s) {
        if(tick==-160){if(w==null)prepare(s);if(!SwordRoom.ready(s))return;init(s);}
        if(tick>=0 && tick%PERIOD==0) {
            if(tick>0) {
                finish();
                long[] sorted=times.clone();Arrays.sort(sorted);
                System.out.println("RESULT "+group+" "+blazeNoAI+" "+Arrays.stream(times).sum()/960e6+" "+sorted[479]/1e6+" "+sorted[911]/1e6);
                group++;
            }
            if(group>=20){System.out.println("BENCH_DONE");s.stop(false);return;}
            if(s.getPlayerManager().getPlayer("AgopIdle")==null)throw new AssertionError("idle player");
            setup(0);
            for(var e:units)residents.add(e.getUuid());
            w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(true,s);
        }
        int t=tick%PERIOD;
        if(t==820)w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false,s);
        if(tick>=0)route(t);
        start=System.nanoTime();
        if(tick>=0)SwordRoom.tick(t);
    }
    public static void after() {
        if(start==0)return;
        if(tick>=0)times[tick%times.length]=System.nanoTime()-start;
        tick++;
    }
}
