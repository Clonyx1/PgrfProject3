package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Mat4Transl;
import transforms.Point3D;

public class Curve extends Solid {
    private static final int SEGMENTS = 16;

    public Curve(Cubic cubic) {
        super(
                new VertexBuffer(createVertices(cubic)),
                new IndexBuffer(createIndices()));
        
        model = new Mat4Transl(-2.0, 0.0, 0.0);
    }

    public Curve(Mat4 basic, Point3D[] controlPoints) {
        this(new Cubic(basic, controlPoints));
    }

    public static Point3D[] createVertices(Cubic cubic) {
        Point3D[] vertices = new Point3D[SEGMENTS + 1];

        for (int i = 0; i <= SEGMENTS; i++) {
            double t = (double) i / SEGMENTS;
            vertices[i] = cubic.compute(t);
        }

        return vertices;
    }

    public static int[] createIndices() {
        int[] indices = new int[SEGMENTS * 2];

        for (int i = 0; i < SEGMENTS; i++) {
            indices[i * 2] = i;
            indices[i * 2 + 1] = i + 1;
        }

        return indices;
    }

    public static Curve coons() {
        return new Curve(
                Cubic.COONS,
                new Point3D[] {
                        new Point3D(-4, 0, 0.5),
                        new Point3D(-4, 0, -1),
                        new Point3D(-4, 1, -1),
                        new Point3D(-4, 1, 0.5)
                });
    }

    public static Curve ferguson() {
        return new Curve(
                Cubic.FERGUSON,
                new Point3D[] {
                        new Point3D(-4, 0, 0.5),
                        new Point3D(-4, 0, -1),
                        new Point3D(-4, 1, -1),
                        new Point3D(-4, 1, 0.5)
                });
    }

    public static Curve bezier() {
        return new Curve(
                Cubic.BEZIER,
                new Point3D[] {
                        new Point3D(-4, 0, 0.5),
                        new Point3D(-4, 0, -1),
                        new Point3D(-4, 1, -1),
                        new Point3D(-4, 1, 0.5)
                });
    }
}
