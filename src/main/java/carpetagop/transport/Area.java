package carpetagop.transport;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.collection.TypeFilterableList;
import net.minecraft.util.math.Box;
import java.util.*;
public final class Area {
    public static long epoch;
    public static Thread open;

    public interface Index {Area area();}
    private long stamp=-1;
    private final int[] head=new int[256],tail=new int[256];
    private int[] next=new int[32];
    private ItemEntity[] entries=new ItemEntity[32];
    private int n; private boolean fallback;
    public static int bucket(int x,int z){return (x&15)|((z&15)<<4);}
    public void invalidate(){
        stamp=-1; Arrays.fill(entries,0,n,null);n=0;
    }
    public Area prepare(TypeFilterableList<Entity> list){
        if(stamp==epoch)return this;
        Arrays.fill(head,0);fallback=false;int old=n;n=0;
        for(var item:list.getAllOfType(ItemEntity.class)){
            var b=item.getBoundingBox();
            if(!(b.maxX-b.minX<=2 && b.maxZ-b.minZ<=2) || Math.abs(b.minX)>4e7 || Math.abs(b.minZ)>4e7 || n>8192){fallback=true;break;}
            for(int x=(int)Math.floor(b.minX);x<b.maxX;x++)
                for(int z=(int)Math.floor(b.minZ);z<b.maxZ;z++){
                    if(n==entries.length){entries=Arrays.copyOf(entries,2*n);next=Arrays.copyOf(next,2*n);}
                    int k=bucket(x,z);entries[n]=item;next[n]=0;
                    if(head[k]==0)head[k]=n+1;else next[tail[k]]=n+1;
                    tail[k]=n++;
                }
        }
        if(old>n)Arrays.fill(entries,n,old,null);
        stamp=epoch;return this;
    }
    public List<ItemEntity> collect(int k,Box box,List<ItemEntity> out){
        if(fallback)return null;
        for(int j=head[k]-1;j>=0;j=next[j]-1){
            var e=entries[j];if(e.isAlive()&&e.getBoundingBox().intersects(box)){
                if(out.isEmpty())out=new ArrayList<>();
                out.add(e);
            }
        }
        return out;
    }
}
