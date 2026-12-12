package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Mat4RotZ;
import transforms.Mat4Transl;
import transforms.Point3D;

public class Cone extends Solid {
    private static final Point3D TOP = new Point3D(0.0, 0.0, 0.5);
    private static final int BASIS_SEGMENTS = 12;

    public Cone() {
        super(
            new VertexBuffer(createVertices()),
                
            new IndexBuffer(createIndices())
        );

        model = new Mat4RotZ(Math.toRadians(45.0)).mul(new Mat4Transl(0.0, 0.85, 0.0));
    }

    private static Point3D[] createVertices() {
        Point3D[] vertices = new Point3D[BASIS_SEGMENTS + 1];
        vertices[0] = TOP;

        for (int i = 0; i < BASIS_SEGMENTS; i++) {
            double angle = 2 * Math.PI * i / BASIS_SEGMENTS;
            double x = 0.5 * Math.cos(angle);
            double y = 0.5 * Math.sin(angle);
            vertices[i + 1] = new Point3D(x, y, -0.5);
        }

        return vertices;
    }

    private static int[] createIndices() {
        int[] indices = new int[BASIS_SEGMENTS * 4];
        int offset = 0;

        for (int i = 0; i < BASIS_SEGMENTS; i++) {
            int current = i + 1;
            int next = (i + 1) % BASIS_SEGMENTS + 1;

            indices[offset++] = current;
            indices[offset++] = next;
            indices[offset++] = 0;
            indices[offset++] = current;
        }

        return indices;
    }
}
