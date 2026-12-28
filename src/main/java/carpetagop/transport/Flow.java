package carpetagop.transport;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
public final class Flow {
    public final Geometry[] buckets=new Geometry[512];
    public boolean busy;
    public Entity active;
    public static final ThreadLocal<Flow> LOCAL=ThreadLocal.withInitial(Flow::new);
    public BlockView world;
    public int gen=1;
    private final int[] epochs=new int[1024];
    private final long[] keys=new long[1024];
    private final FluidState[] states=new FluidState[1024];
    private final Vec3d[] vectors=new Vec3d[1024];
    public void reset(){if(++gen==0){java.util.Arrays.fill(epochs,0);java.util.Arrays.fill(buckets,null);gen=1;}}
    public Vec3d read(FluidState state,BlockView view,BlockPos pos){
        if(view!=world)return state.getVelocity(view,pos);
        long k=pos.asLong();
        int i=(pos.getX()*733+pos.getY()*179+pos.getZ())&1023;
        int g=gen;
        if(epochs[i]==g&&keys[i]==k&&states[i]==state){return vectors[i];}

        var v=state.getVelocity(view,pos);
        keys[i]=k;states[i]=state;vectors[i]=v;epochs[i]=g;return v;
    }
}
