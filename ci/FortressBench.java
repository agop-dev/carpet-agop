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
    static final int PERIOD = 320, WAVES = 3;
    static final long[] times = new long[PERIOD*WAVES];
    static long start;
    static int[] counts = new int[12];
    static void place(int x,int y,int z,BlockState b) {
        w.setBlockState(new BlockPos(x,y,z),b,Block.FORCE_STATE | Block.NOTIFY_LISTENERS);
    }
    static void init(MinecraftServer server) {
        w = server.getWorld(World.NETHER);
        w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false,server);
        w.getGameRules().get(GameRules.RANDOM_TICK_SPEED).set(0,server);
        for(int i=0;i<8;i++) for(int j=0;j<3;j++) {
            w.setChunkForced(i,j,true);
            w.getChunk(i,j);
        }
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
        server.getTickManager().startSprint(30000);
    }
    static <T extends Entity> T spawn(EntityType<T> type,double x,double y,double z) {
        T e=type.create(w);
        e.setPosition(x,y,z);
        if(!w.spawnEntity(e))throw new AssertionError("spawn");
        units.add(e);
        return e;
    }
    static void setup(int wave) {
        boolean on=(group&3)==1 || (group&3)==2;
        witherSkeletonNoAI=blazeNoAI=on;
        Random r=new Random(73000L+wave+13L*Math.floorDiv(group,4));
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
                    if(!occupant.startRiding(boat,true))throw new AssertionError("initial seat");
                }
                cart.setVelocity(0,0,-sign*0.36);
                var outer=spawn(EntityType.MINECART,x+2*sign,y+1.0625,z);
                pickups.add(outer);
                outer.setVelocity(0,0,-sign*0.36);
            }
            for(int side:new int[]{-1,1}) {
                double z=4.5+r.nextInt(15)+(r.nextBoolean()?17:0);
                MobEntity m=((i+wave+(side==1?1:0))&1)==0 ?
                    spawn(EntityType.BLAZE,x+side,y,z) : spawn(EntityType.WITHER_SKELETON,x+side,y,z);
                mobs.add(m);
            }
        }
    }
    static int[] snapshot() {
        int[] a=new int[12];
        for(var m:mobs) {
            int k=m instanceof BlazeEntity?0:6;
            if(!m.isAlive())a[k+3]++;
            else if(pickups.contains(m.getVehicle()))a[k]++;
            else if(m.getVehicle() instanceof BoatEntity)a[k+1]++;
            else if(m.hasVehicle())a[k+4]++;
            else a[k+2]++;
            if(m.age<100)a[k+5]++;
        }
        return a;
    }
    static int hits100B, hits100S;
    static final int[] coverage=new int[8];
    static final Map<Entity,Integer> passes=new HashMap<>();
    static final Map<Entity,Double> lastZ=new HashMap<>();
    static final Set<Entity> already=new HashSet<>();
    static void observe(int t) {
        for (var m:mobs) {
            if(pickups.contains(m.getVehicle()))already.add(m);
        }
        int i=0;
        for(int j=0;j<units.size();j++){
            Entity car=units.get(j);
            if(!pickups.contains(car)) continue;
            MobEntity m=mobs.get(i++);
            double z=car.getZ(),old=lastZ.getOrDefault(car,z);
            if(!car.hasPassengers() && !m.hasVehicle() && (old-m.getZ())*(z-m.getZ())<=0 && Math.abs(old-z)>0.01)
                passes.merge(m,1,Integer::sum);
            lastZ.put(car,z);
        }
        // Simulate side rail dispatch every 90 ticks. Collected mobs remain on
        // their original carts for counting. Only recycle still-empty carts.
        if(t==90||t==180||t==270) {
            for (var car:pickups) if(!car.hasPassengers()) {
                double z=car.getZ()<20.5?4.5:36.5;
                car.setPosition(Math.floor(car.getX())+0.5,car.getY(),z);
                car.setVelocity(0,0,z<20.5?0.36:-0.36);
                lastZ.put(car,z);
            }
            for(var boat:boats) {
                Entity car=boat.getVehicle();
                if(car!=null)car.setVelocity(0,0,car.getZ()<(car.getZ()<20.5?11.5:29.5)?0.36:-0.36);
            }
        }
    }
    static void finish() {
        int[] a=snapshot();
        for(var m:mobs)if(!already.contains(m)){
            int k=m instanceof BlazeEntity?0:4;
            coverage[k+Math.min(3,passes.getOrDefault(m,0))]++;
        }
        passes.clear();lastZ.clear();already.clear();
        long mounted=boats.stream().filter(b->b.getVehicle() instanceof MinecartEntity && b.getPassengerList().size()==2).count();
        if(mounted!=176||a[5]+a[11]!=0)throw new AssertionError("inactive "+mounted+" "+Arrays.toString(a));
        for(int i=0;i<a.length;i++)counts[i]+=a[i];
        for(int i=units.size()-1;i>=0;i--)units.get(i).discard();
        units.clear();boats.clear();pickups.clear();mobs.clear();
    }
    public static void before(MinecraftServer s) {
        if(tick==-160){if(!SwordRoom.ready(s))return;init(s);}
        if(tick>0)observe(tick%PERIOD);
        if(tick>=0 && tick%PERIOD==100) {
            int[] early=snapshot();
            hits100B+=early[0]; hits100S+=early[6];
        }
        if(tick>=0 && tick%PERIOD==0) {
            if(tick>0){SwordRoom.finish(group,(tick/PERIOD-1)%WAVES);finish();}
            if(tick>0 && tick%times.length==0) {
                long[] sorted=times.clone();Arrays.sort(sorted);
                System.out.println("RESULT "+group+" "+blazeNoAI+" "+Arrays.stream(times).sum()/960e6+" "+sorted[479]/1e6+" "+sorted[911]/1e6+" "+Arrays.toString(counts));
                System.out.println("EARLY "+group+" "+hits100B+" "+hits100S); hits100B=hits100S=0;
                System.out.println("MISSES "+group+" "+Arrays.toString(coverage)); Arrays.fill(coverage,0);
                group++;Arrays.fill(counts,0);
            }
            if(group>=20){System.out.println("BENCH_DONE");s.stop(false);return;}
            setup(tick/PERIOD%WAVES);
        }
        start=System.nanoTime();
        if(tick>=0)SwordRoom.tick(tick%PERIOD);
    }
    public static void after() {
        if(start==0)return;
        if(tick>=0)times[tick%times.length]=System.nanoTime()-start;
        tick++;
    }
}
