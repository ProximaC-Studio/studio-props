package studio.proximac.studioprops;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Vector3f;

public final class MeshCheck {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        PoseStack stack=new PoseStack();
        stack.scale(2,2,2);
        Mesh mesh=new Mesh(stack,new Vector3f(0,0,-4),new Vector3f(0,0,1));
        mesh.box(-.5f,-.5f,-.5f,1,1,1,0);
        check(Math.abs(mesh.nearest-3)<.001f,"Scaled box hit distance");
        PoseStack rotated=new PoseStack();
        rotated.mulPose(Axis.YP.rotationDegrees(90));
        Mesh miss=new Mesh(rotated,new Vector3f(3,0,-4),new Vector3f(0,0,1));
        miss.box(-.5f,-.5f,-.5f,1,1,1,0);
        check(Float.isInfinite(miss.nearest),"Ray misses rotated box");
        for (Prop.Kind kind:Prop.Kind.values()) {
            Prop p=new Prop(); p.kind=kind;
            PoseStack model=new PoseStack();
            Mesh ray=new Mesh(model,new Vector3f(0,1,-5),new Vector3f(0,0,1));
            Models.draw(p,model,ray);
            check(model.isEmpty(),"Balanced transforms for "+kind);
        }
        System.out.println("Mesh checks passed");
    }
}
