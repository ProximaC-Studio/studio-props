package studio.proximac.studioprops;

import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import java.util.ArrayList;
import java.util.List;

final class LightEffects {
    private static Vec3 circle(Vec3 center,Vec3 u,Vec3 v,double radius,double angle) {
        return center.add(u.scale(radius*Math.cos(angle))).add(v.scale(radius*Math.sin(angle)));
    }
    private record Vertex(Vec3 pos,int alpha) {
        Vertex lerp(Vertex b,double t) {
            return new Vertex(pos.add(b.pos.subtract(pos).scale(t)),(int)Math.round(alpha+(b.alpha-alpha)*t));
        }
    }
    static void draw(Mesh mesh,Vec3 camera) {
        for (var beam:RigLighting.beams) {
            Vec3 dir=beam.end().subtract(beam.start());
            double length=dir.length();
            if (length<.05) continue;
            dir=dir.normalize();
            Vec3 u=dir.cross(Math.abs(dir.y)<.9?new Vec3(0,1,0):new Vec3(1,0,0)).normalize();
            Vec3 v=dir.cross(u).normalize();
            Vec3 start=beam.start().subtract(camera), end=beam.end().subtract(camera);
            double radius=Math.min(1.5,.07+length*.12);
            for (int i=0;i<12;i++) {
                double a=2*Math.PI*i/12,b=2*Math.PI*(i+1)/12;
                mesh.effectQuad(circle(start,u,v,.045,a),circle(start,u,v,.045,b),
                    circle(end,u,v,radius,b),circle(end,u,v,radius,a),
                    beam.color(),48,48,13,13);
            }
            if (beam.hit()==null) continue;
            Direction face=beam.hit().getDirection();
            Vec3 normal=new Vec3(face.getStepX(),face.getStepY(),face.getStepZ());
            Vec3 su=normal.cross(Math.abs(normal.y)<.9?new Vec3(0,1,0):new Vec3(1,0,0)).normalize();
            Vec3 sv=normal.cross(su).normalize();
            Vec3 center=beam.hit().getLocation().add(normal.scale(.006));
            double r=Math.min(1.25,Math.max(.18,radius));
            for (int ring=0;ring<3;ring++) for (int i=0;i<16;i++) {
                double a=2*Math.PI*i/16,b=2*Math.PI*(i+1)/16;
                double r0=r*ring/3,r1=r*(ring+1)/3;
                int inner=new int[]{115,90,45}[ring], outer=new int[]{90,45,0}[ring];
                List<Vertex> quad=List.of(new Vertex(circle(center,su,sv,r0,a),inner),
                    new Vertex(circle(center,su,sv,r0,b),inner),new Vertex(circle(center,su,sv,r1,b),outer),
                    new Vertex(circle(center,su,sv,r1,a),outer));
                for (BlockPos block:beam.patches()) {
                    if (Math.abs(block.getX()+.5-center.x)>r+1 || Math.abs(block.getY()+.5-center.y)>r+1
                        || Math.abs(block.getZ()+.5-center.z)>r+1) continue;
                    List<Vertex> poly=quad;
                    if (face.getStepX()==0) poly=clipRange(poly,0,block.getX());
                    if (face.getStepY()==0) poly=clipRange(poly,1,block.getY());
                    if (face.getStepZ()==0) poly=clipRange(poly,2,block.getZ());
                    for (int k=1;k+1<poly.size();k++) {
                        Vertex x=poly.get(0), y=poly.get(k), z=poly.get(k+1);
                        mesh.effectQuad(x.pos.subtract(camera),y.pos.subtract(camera),z.pos.subtract(camera),z.pos.subtract(camera),
                            beam.color(),x.alpha,y.alpha,z.alpha,z.alpha);
                    }
                }
            }
        }
    }
    private static double coordinate(Vec3 p,int axis) { return axis==0?p.x:axis==1?p.y:p.z; }
    private static List<Vertex> clipRange(List<Vertex> poly,int axis,double min) {
        return clip(clip(poly,axis,min+.002,true),axis,min+.998,false);
    }
    private static List<Vertex> clip(List<Vertex> poly,int axis,double bound,boolean lower) {
        var out=new ArrayList<Vertex>();
        if (poly.isEmpty()) return out;
        Vertex a=poly.get(poly.size()-1);
        double da=coordinate(a.pos,axis)-bound;
        for (Vertex b:poly) {
            double db=coordinate(b.pos,axis)-bound;
            boolean ina=lower?da>=0:da<=0, inb=lower?db>=0:db<=0;
            if (ina!=inb) out.add(a.lerp(b,da/(da-db)));
            if (inb) out.add(b);
            a=b; da=db;
        }
        return out;
    }
}
