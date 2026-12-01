package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Triangle extends Solid {

    public Triangle() {
        super(
            new VertexBuffer(
                new Point3D(-0.65, -0.55, 0),
                new Point3D(0.65, -0.55, 0),
                new Point3D(0.0, 0.65, 0)
            ),
            new IndexBuffer(0, 1, 1, 2, 2, 0)
        );
    }

}
