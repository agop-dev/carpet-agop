package carpetagop;

import carpet.patches.EntityPlayerMPFake;
import carpet.CarpetSettings;
import net.minecraft.block.*;
import net.minecraft.entity.*;
import net.minecraft.entity.mob.*;
import net.minecraft.item.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import java.util.*;
import static carpetagop.FortressBench.*;

public final class SwordRoom {
    public static void item(ServerWorld world,Entity e) {
        if(world==ow && e instanceof ItemEntity item && ROOM.contains(e.getPos())) items+=item.getStack().getCount();
    }
    public static void experience(ServerWorld world,Vec3d pos,int amount) {
        if(world==ow && ROOM.contains(pos)) xp+=amount;
    }
    static final String NAME="AgopBlade";
    static Box ROOM;
    static int X,Z;
    static final Set<UUID> sent=new HashSet<>(), seen=new HashSet<>(), dead=new HashSet<>();
    static ServerWorld ow,nether;
    static EntityPlayerMPFake player;
    static int swings,hits,sweeps,secondary,kills,items,xp,readyWait;
    static boolean started;

    static void gate(ServerWorld world,int x,int z) {
        for(int dx=-1;dx<=2;dx++)for(int y=79;y<=83;y++){
            boolean frame=dx==-1||dx==2||y==79||y==83;
            world.setBlockState(new BlockPos(x+dx,world==nether?y+oy+89:y,z),
                (frame?Blocks.OBSIDIAN:Blocks.NETHER_PORTAL).getDefaultState(),18);
            for(int side:new int[]{-1,1})
                world.setBlockState(new BlockPos(x+dx,world==nether?y+oy+89:y,z+side),Blocks.GLASS.getDefaultState(),18);
        }
    }
    static boolean ready(MinecraftServer s) {
        if(!started) {
            started=true;
            ow=s.getOverworld();nether=s.getWorld(World.NETHER);
            X=8*(ox+57)-256; Z=8*(oz+20)-256;
            ROOM=new Box(251,76,251,264,88,269).offset(X,0,Z);
            for(int x=((X+256)>>4)-1;x<=((X+256)>>4)+1;x++)
                for(int z=((Z+256)>>4)-1;z<=((Z+256)>>4)+1;z++) {
                    ow.setChunkForced(x,z,true); ow.getChunk(x,z);
                }
            gate(nether,ox+57,oz+20);
            gate(ow,X+256,Z+256);
            for(int x=254;x<260;x++)for(int z=258;z<267;z++)
                ow.setBlockState(new BlockPos(X+x,79,Z+z),Blocks.STONE.getDefaultState(),18);
            for(int x=256;x<=257;x++)ow.setBlockState(new BlockPos(X+x,80,Z+257),
                Blocks.OAK_TRAPDOOR.getDefaultState(),18);
            for(int x=255;x<=258;x++)for(int z=260;z<=262;z++)for(int y=80;y<=83;y++){
                if(z==261 && (x==256||x==257) && y<83)continue;
                var state=z==262 && y==80 && (x==256||x==257)?Blocks.OAK_TRAPDOOR.getDefaultState():Blocks.GLASS.getDefaultState();
                ow.setBlockState(new BlockPos(X+x,y,Z+z),state,18);
            }
            ow.setTimeOfDay(18000);
            ow.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false,s);
            ow.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false,s);
            CarpetSettings.allowSpawningOfflinePlayers=true;
            nether.setBlockState(new BlockPos(ox+57,oy+251,oz+20),Blocks.GLASS.getDefaultState(),18);
            if(!EntityPlayerMPFake.createFake("AgopIdle",s,new Vec3d(ox+57.5,oy+252,oz+20.5),0,90,World.NETHER,GameMode.SURVIVAL,false))throw new AssertionError("idle spawn");
            if(!EntityPlayerMPFake.createFake(NAME,s,new Vec3d(X+257,80,Z+264),180,27,World.OVERWORLD,GameMode.SURVIVAL,false))
                throw new AssertionError("cannot create player");
        }
        if(s.getPlayerManager().getPlayer("AgopIdle")==null) {
            if(++readyWait>1200)throw new AssertionError("idle spawn timeout");
            return false;
        }
        if(player!=null)return true;
        player=(EntityPlayerMPFake)s.getPlayerManager().getPlayer(NAME);
        if(player==null){
            if(++readyWait>1200)throw new AssertionError("fake player timeout");
            return false;
        }
        player.setStackInHand(Hand.MAIN_HAND,new ItemStack(Items.NETHERITE_SWORD));
        for(String e:new String[]{"sharpness 5","sweeping_edge 3","looting 3"})
            s.getCommandManager().executeWithPrefix(s.getCommandSource(),"enchant "+NAME+" minecraft:"+e);
        if(player.getMainHandStack().getEnchantments().getSize()!=3)throw new AssertionError("sword");
        System.out.println("SWORD_READY "+player.getMainHandStack().getEnchantments());
        return true;
    }
    static void tick(int t) {
        if(!player.isAlive()||!player.getMainHandStack().isOf(Items.NETHERITE_SWORD))
            throw new AssertionError("lost player or sword");
        if(t==0)player.getMainHandStack().setDamage(0);
        var mobs=ow.getEntitiesByClass(MobEntity.class,ROOM,m->sent.contains(m.getUuid()));
        for(var m:mobs) {
            // Simulate the short transfer from the linked gate to the killing chamber.
            if(seen.add(m.getUuid())) {
                m.refreshPositionAndAngles(X+257,80,Z+261.5,0,0);
                m.setVelocity(Vec3d.ZERO);
            }
            if(!m.isAlive())dead.add(m.getUuid());
        }
        if(t%14!=0)return;
        MobEntity target=null;
        for(var m:mobs)if(m.isAlive() && player.squaredDistanceTo(m)<9) {target=m;break;}
        if(target==null)return;
        double hp=target.getHealth();
        float[] health=new float[mobs.size()];
        for(int i=0;i<health.length;i++)health[i]=mobs.get(i).getHealth();
        player.attack(target);
        player.swingHand(Hand.MAIN_HAND);
        swings++;
        if(target.getHealth()<hp)hits++;
        int extra=0;
        for(int i=0;i<health.length;i++) {
            var m=mobs.get(i);
            if(m!=target && m.getHealth()<health[i])extra++;
            if(health[i]>0&&!m.isAlive())kills++;
        }
        if(extra>0)sweeps++;
        secondary+=extra;
    }
    static void finish(int group,int wave){
        var loot=ow.getEntitiesByClass(ItemEntity.class,ROOM,e->true);
        var orbs=ow.getEntitiesByClass(ExperienceOrbEntity.class,ROOM,e->true);
        int n=loot.stream().mapToInt(e->e.getStack().getCount()).sum();
        System.out.println("ROOM "+group+" "+wave+" "+sent.size()+" "+seen.size()+" "+dead.size()+" "+swings+" "+hits+" "+sweeps+" "+secondary+" "+kills+" "+items+" "+xp+" "+n+" "+orbs.size());
        for(UUID id:sent){var e=nether.getEntity(id);if(e!=null)e.discard();}
        for(var e:ow.getOtherEntities(player,ROOM))if(sent.contains(e.getUuid())||e instanceof ItemEntity||e instanceof ExperienceOrbEntity)e.discard();
        sent.clear();seen.clear();dead.clear();
        swings=hits=sweeps=secondary=kills=items=xp=0;
    }
}
