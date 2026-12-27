package dev.stackcap;
import net.minecraft.server.world.ChunkTicketManager;
import net.minecraft.util.math.ChunkSectionPos;

import dev.stackcap.mixin.TrackerView;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.*;

/** A compact, ordered view. Never removes an entry from the server tracker map. */
public final class TrackerPlan {
    public static final boolean ENABLED=!Boolean.getBoolean("stackcap.disableTracking");
    public static long scans, examined, skipped, bailouts, passes;
    private static final class Span {
        final Batch token;
        int count=1;
        Span(Batch token){this.token=token;}
    }
    private final Object[] order;
    private final Batch[] proofs;
    private final int size;
    private boolean cancelled;
    private TrackerPlan(List<Object> items,Set<Batch> keys,int n){
        order=items.toArray();
        proofs=keys.toArray(Batch[]::new);
        size=n;
    }
    public void cancel(){cancelled=true;}
    public boolean valid(Object pass,int n){
        if(cancelled || n!=size)return false;
        for(Batch b:proofs) if(b.dirty || b.pass!=pass)return false;
        return true;
    }
    public static TrackerPlan build(Int2ObjectMap<?> map,Object pass){
        int n=map.size();
        ArrayList<Object> items=new ArrayList<>();
        Set<Batch> keys=new HashSet<>();
        Span tail=null;
        if(Run.TRACE){scans++;examined+=n;}
        for(Object raw:map.values()){
            if(!(raw instanceof TrackerView view))return null;
            var e=view.stackcap$entity();
            Batch b=e instanceof Tracked t ? t.stackcap$token() : null;
            if(b!=null && b.pass==pass && !b.dirty && !b.rejected
                    && b.key==e.getChunkPos().toLong()
                    && ChunkSectionPos.from(e).equals(view.stackcap$last())){
                if(tail!=null && tail.token==b)tail.count++;
                else{tail=new Span(b);items.add(tail);keys.add(b);}
            }else{
                items.add(raw);
                tail=null;
            }
        }
        if(keys.isEmpty() || map.size()!=n)return null;
        return new TrackerPlan(items,keys,n);
    }

    public ObjectIterator<?> cursor(ObjectIterator<?> original,Object pass,ChunkTicketManager distances){
        if(Run.TRACE)passes++;
        return new ObjectIterator<Object>(){
            int index,consumed;
            boolean vanilla;
            private boolean resume(){
                vanilla=true;
                if(Run.TRACE)bailouts++;
                original.skip(consumed);
                return original.hasNext();
            }
            public boolean hasNext(){
                if(vanilla)return original.hasNext();
                if(cancelled)return resume();
                while(index<order.length && order[index] instanceof Span span){
                    Batch b=span.token;
                    // Re-read the live range after every intervening normal entity.
                    if(b.dirty || b.pass!=pass || distances.shouldTickEntities(b.key))return resume();
                    if(Run.TRACE)skipped+=span.count;
                    consumed+=span.count;
                    index++;
                }
                return index<order.length;
            }
            public Object next(){
                if(!hasNext())throw new NoSuchElementException();
                if(vanilla)return original.next();
                consumed++;
                return order[index++];
            }
        };
    }
}
