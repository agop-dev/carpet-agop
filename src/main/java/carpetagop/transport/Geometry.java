package carpetagop.transport;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;
public final class Geometry {
    public final VoxelShape[] shapes=new VoxelShape[64];
    public final int[] xs=new int[64],ys=new int[64],zs=new int[64];
    public int n,version,x0,y0,z0,x1,y1,z1;
    boolean ready,unusable;
    public static Geometry get(World w,ShapeContext c,int a,int b,int d,int e,int f,int h){
        if(e-a>1||f-b>1||h-d>1||a>e||b>f||d>h)return null;
        Flow flow=Flow.LOCAL.get();
        if(flow.world!=w||flow.busy)return null;
        int i=((a*73856093 ^ b*19349663 ^ d*83492791)*8+(e-a)+2*(f-b)+4*(h-d))&511;
        Geometry g=flow.buckets[i];
        if(g==null)flow.buckets[i]=g=new Geometry();
        if(g.version!=flow.gen||g.x0!=a||g.y0!=b||g.z0!=d||g.x1!=e||g.y1!=f||g.z1!=h){
            g.x0=a;g.y0=b;g.z0=d;g.x1=e;g.y1=f;g.z1=h;g.version=flow.gen;
            g.ready=false;g.unusable=false;return null;
        }
        if(g.unusable)return null;
        if(!g.ready){
            flow.busy=true;
            try{g.ready=g.prepare(w,c)&&g.version==flow.gen;g.unusable=!g.ready;}
            finally{flow.busy=false;}
            if(!g.ready)return null;
        }
        return g;
    }
    boolean prepare(World w,ShapeContext c){
        n=0;
        if(!w.isRegionLoaded(x0-1,y0-1,z0-1,x1+1,y1+1,z1+1))return false;
        var p=new BlockPos.Mutable();
        for(int cz=(z0-1)>>4;cz<=((z1+1)>>4);cz++)
        for(int cx=(x0-1)>>4;cx<=((x1+1)>>4);cx++)
        for(int y=y0-1;y<=y1+1;y++)
        for(int z=Math.max(z0-1,cz*16);z<=Math.min(z1+1,cz*16+15);z++)
        for(int x=Math.max(x0-1,cx*16);x<=Math.min(x1+1,cx*16+15);x++){
            int sides=(x<x0||x>x1?1:0)+(y<y0||y>y1?1:0)+(z<z0||z>z1?1:0);
            if(sides==3)continue;
            p.set(x,y,z);
            var s=w.getBlockState(p);
            if(sides==1&&!s.exceedsCube()||sides==2&&s.getBlock()!=Blocks.MOVING_PISTON)continue;
            if(s.getBlock().hasDynamicBounds())return false;
            var shape=s.getCollisionShape(w,p,c);
            if(shape==null||shape==VoxelShapes.empty())continue;
            shapes[n]=shape;xs[n]=x;ys[n]=y;zs[n++]=z;
        }
        return true;
    }
}
