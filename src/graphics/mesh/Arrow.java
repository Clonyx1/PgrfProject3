package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public class Arrow extends Solid{

    public Arrow() {
            super(
            new VertexBuffer(
                new Point3D(-0.75, 0.25, 0),
                new Point3D(0.15, 0.25, 0),
                new Point3D(0.15, 0.60, 0),
                new Point3D(0.75, 0, 0),
                new Point3D(0.15, -0.60, 0),
                new Point3D(0.15, -0.25, 0),
                new Point3D(-0.75, -0.25, 0)
            ),
            new IndexBuffer(
                0, 1, 
                1, 2,
                2, 3,
                3,4,
                4,5,
                5,6,
                6,0)
        );
    }
    
}
