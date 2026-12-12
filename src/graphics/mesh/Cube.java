package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Mat4RotZ;
import transforms.Mat4Transl;
import transforms.Point3D;

public class Cube extends Solid {
    double minX = Double.MAX_VALUE;
    double maxX = Double.MIN_VALUE;
    double minY = Double.MAX_VALUE;
    double maxY = Double.MIN_VALUE;
    double minZ = Double.MAX_VALUE;
    double maxZ = Double.MIN_VALUE;

    public Cube() {
        super(
                new VertexBuffer(
                        new Point3D(-0.35, -0.35, -0.35),
                        new Point3D(0.35, -0.35, -0.35),
                        new Point3D(0.35, 0.35, -0.35),
                        new Point3D(-0.35, 0.35, -0.35),
                        new Point3D(-0.35, -0.35, 0.35),
                        new Point3D(0.35, -0.35, 0.35),
                        new Point3D(0.35, 0.35, 0.35),
                        new Point3D(-0.35, 0.35, 0.35)),
                new IndexBuffer(
                        0, 1, 1, 2, 2, 3, 3, 0,
                        4, 5, 5, 6, 6, 7, 7, 4,
                        0, 4, 1, 5, 2, 6, 3, 7));
        model = new Mat4RotZ(Math.toRadians(45))
                .mul(new Mat4Transl(0, -0.85, 0));
    }
}
