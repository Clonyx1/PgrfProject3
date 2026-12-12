package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Mat4RotZ;
import transforms.Mat4Transl;
import transforms.Point3D;

public class Sphere extends Solid {

    private static final int LATITUDE_SEGMENTS = 8;
    private static final int LONGITUDE_SEGMENTS = 12;
    private static final double RADIUS = 0.5;

    public Sphere() {
        super(
            new VertexBuffer(createVertices()),
            new IndexBuffer(createIndices())
        );

        model = new Mat4RotZ(Math.toRadians(45.0)).mul(new Mat4Transl(0.85, 0.0, 0.0));
    }

    private static Point3D[] createVertices() {
        int ringCount = LATITUDE_SEGMENTS - 1;
        Point3D[] vertices = new Point3D[2 + ringCount * LONGITUDE_SEGMENTS];
        vertices[0] = new Point3D(0, -RADIUS, 0);

        for (int latitude = 1; latitude < LATITUDE_SEGMENTS; latitude++) {
            double phi = -Math.PI / 2 + Math.PI * latitude / LATITUDE_SEGMENTS;
            double ringRadius = RADIUS * Math.cos(phi);
            double y = RADIUS * Math.sin(phi);
            for (int longitude = 0; longitude < LONGITUDE_SEGMENTS; longitude++) {
                double theta = 2 * Math.PI * longitude / LONGITUDE_SEGMENTS;
                int index = 1 + (latitude - 1) * LONGITUDE_SEGMENTS + longitude;
                vertices[index] = new Point3D(
                    ringRadius * Math.cos(theta), y, ringRadius * Math.sin(theta)
                );
            }
        }

        vertices[vertices.length - 1] = new Point3D(0, RADIUS, 0);
        return vertices;
    }

    private static int[] createIndices() {
        int ringCount = LATITUDE_SEGMENTS - 1;
        int edgeCount = ringCount * LONGITUDE_SEGMENTS
            + (ringCount - 1) * LONGITUDE_SEGMENTS
            + 2 * LONGITUDE_SEGMENTS;
        int[] indices = new int[edgeCount * 2];
        int offset = 0;
        int top = 1 + ringCount * LONGITUDE_SEGMENTS;

        for (int ring = 0; ring < ringCount; ring++) {
            int ringStart = 1 + ring * LONGITUDE_SEGMENTS;
            for (int longitude = 0; longitude < LONGITUDE_SEGMENTS; longitude++) {
                int current = ringStart + longitude;
                int next = ringStart + (longitude + 1) % LONGITUDE_SEGMENTS;
                indices[offset++] = current;
                indices[offset++] = next;

                if (ring + 1 < ringCount) {
                    indices[offset++] = current;
                    indices[offset++] = current + LONGITUDE_SEGMENTS;
                }
            }
        }

        for (int longitude = 0; longitude < LONGITUDE_SEGMENTS; longitude++) {
            indices[offset++] = 0;
            indices[offset++] = 1 + longitude;
            indices[offset++] = top;
            indices[offset++] = 1 + (ringCount - 1) * LONGITUDE_SEGMENTS + longitude;
        }

        return indices;
    }
}
