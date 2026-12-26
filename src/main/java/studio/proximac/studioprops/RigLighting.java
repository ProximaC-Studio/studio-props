package studio.proximac.studioprops;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Quaternionf;
import java.util.ArrayList;
import java.util.List;

final class RigLighting {
    record Beam(Vec3 start,Vec3 end,int color,BlockHitResult hit,List<BlockPos> patches) {}
    static List<Beam> beams=List.of();
    static void update(Minecraft mc,List<Prop> props) {
        if (mc.level==null) { beams=List.of(); return; }
        var result=new ArrayList<Beam>();
        long time=mc.level.getGameTime();
        Vec3 camera=mc.gameRenderer.getMainCamera().position();
        for (Prop p:props) {
            if (!p.kind.isLamp()) continue;
            double phase=(time%1_000_000)*.05*Math.max(0,Math.min(4,p.speed))+(p.id==null?0:Math.floorMod(p.id.hashCode(),628)*.01);
            p.livePan=0; p.liveTilt=0;
            if (p.kind==Prop.Kind.MOVING_HEAD || p.kind==Prop.Kind.PARTY_LAMP) {
                p.livePan=(float)Math.toDegrees(phase% (Math.PI*2));
                p.liveTilt=(float)(25*Math.sin(phase*.73));
            }
            if (!p.lit || !p.beams || result.size()>=64 || camera.distanceToSqr(new Vec3(p.x,p.y,p.z))>40*40) continue;
            float rad=(float)Math.PI/180;
            Quaternionf head=new Quaternionf().rotationYXZ((p.pan+p.livePan)*rad,(p.tilt+p.liveTilt)*rad,0);
            Quaternionf world=RigGeometry.rotation(p).mul(head);
            int n=RigModels.lenses(p);
            for (int i=0;i<n && result.size()<64;i++) {
                Vec3 local=RigModels.lensDirection(i,n);
                Vec3 dir=RigGeometry.rotate(local,world).normalize();
                Vec3 pivot=RigGeometry.world(p,new Vec3(0,-.42,0));
                if (p.kind==Prop.Kind.LED_BAR) pivot=RigGeometry.world(p,new Vec3(0,-.2,0));
                Vec3 start=pivot.add(dir.scale(.28*p.scale));
                Vec3 end=start.add(dir.scale(12));
                HitResult hit=mc.level.clip(new ClipContext(start,end,Block.OUTLINE,Fluid.NONE,CollisionContext.empty()));
                BlockHitResult block=hit.getType()==HitResult.Type.BLOCK?(BlockHitResult)hit:null;
                if (block!=null) end=block.getLocation();
                int color=n>1?hue((float)(phase*.08+i/(double)n)):color(p.accent);
                float radius=(float)Math.min(1.25,Math.max(.18,.07+start.distanceTo(end)*.12));
                result.add(new Beam(start,end,color,block,block==null?List.of():patches(mc,block,radius)));
            }
        }
        beams=List.copyOf(result);
    }
    private static List<BlockPos> patches(Minecraft mc,BlockHitResult hit,float radius) {
        BlockPos base=hit.getBlockPos(); Direction face=hit.getDirection();
        var result=new ArrayList<BlockPos>(); result.add(base);
        double coordinate=face.getStepX()!=0?hit.getLocation().x:face.getStepY()!=0?hit.getLocation().y:hit.getLocation().z;
        int blockCoordinate=face.getStepX()!=0?base.getX():face.getStepY()!=0?base.getY():base.getZ();
        double boundary=blockCoordinate+(face.getStepX()+face.getStepY()+face.getStepZ()>0?1:0);
        if (Math.abs(coordinate-boundary)>.002) return result;
        int reach=(int)Math.ceil(radius);
        for (int a=-reach;a<=reach;a++) for (int b=-reach;b<=reach;b++) {
            if (a==0 && b==0) continue;
            BlockPos pos=face.getStepX()!=0?base.offset(0,a,b):face.getStepY()!=0?base.offset(a,0,b):base.offset(a,b,0);
            if (!mc.level.hasChunkAt(pos)) continue;
            if (mc.level.getBlockState(pos).isFaceSturdy(mc.level,pos,face)) result.add(pos);
        }
        return result;
    }
    static int color(int accent) {
        return new int[]{0x49a8ff,0xff354b,0x4cff72,0xffb52c,0xffffff,0x9e62ff}[Math.floorMod(accent,6)];
    }
    private static int hue(float h) {
        float x=(h-(float)Math.floor(h))*6, f=x-(int)x;
        int a=255,b=(int)(255*f),c=255-b;
        return switch((int)x%6) {
            case 0->a<<16|b<<8|0; case 1->c<<16|a<<8; case 2->a<<8|b;
            case 3->c<<8|a; case 4->b<<16|a; default->a<<16|c;
        };
    }
}
