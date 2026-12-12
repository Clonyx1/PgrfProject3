package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Mat4RotXYZ;
import transforms.Mat4Scale;
import transforms.Mat4Transl;
import transforms.Vec3D;

public abstract class Solid {

    private final IndexBuffer indexBuffer;
    private final VertexBuffer vertexBuffer;
    protected Mat4 model = new Mat4Identity();
    private Vec3D translation = new Vec3D(0, 0, 0);
    private Vec3D rotation = new Vec3D(0, 0, 0);
    private double scale = 1.0;

    protected Solid(VertexBuffer vertexBuffer, IndexBuffer indexBuffer) {
        if (vertexBuffer == null || indexBuffer == null) {
            throw new IllegalArgumentException("Solid buffers must not be null");
        }
        if (indexBuffer.size() % 2 != 0) {
            throw new IllegalArgumentException("Line index count must be even (pairs of vertex indices)");
        }

        for (int i = 0; i < indexBuffer.size(); i++) {
            int vertexIndex = indexBuffer.get(i);
            if (vertexIndex < 0 || vertexIndex >= vertexBuffer.size()) {
                throw new IllegalArgumentException("Vertex index out of range: " + vertexIndex);
            }
        }

        this.vertexBuffer = vertexBuffer;
        this.indexBuffer = indexBuffer;
    }

    public double distanceToBoundingBox(Mat4 model, Vec3D rayOrigin, Vec3D rayDirection) {
        double[] min = { Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE };
        double[] max = { -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE };

        for (int i = 0; i < getVertexBuffer().size(); i++) {
            Vec3D vertex = getVertexBuffer().get(i).mul(model).dehomog()
                    .orElseThrow(() -> new IllegalStateException("Transformed vertex is at infinity"));
            double[] coordinates = { vertex.getX(), vertex.getY(), vertex.getZ() };
            for (int axis = 0; axis < 3; axis++) {
                min[axis] = Math.min(min[axis], coordinates[axis]);
                max[axis] = Math.max(max[axis], coordinates[axis]);
            }
        }

        double[] origin = { rayOrigin.getX(), rayOrigin.getY(), rayOrigin.getZ() };
        double[] direction = { rayDirection.getX(), rayDirection.getY(), rayDirection.getZ() };
        double near = 0.0;
        double far = Double.POSITIVE_INFINITY;

        for (int axis = 0; axis < 3; axis++) {
            if (Math.abs(direction[axis]) < 1e-12) {
                if (origin[axis] < min[axis] || origin[axis] > max[axis]) {
                    return Double.POSITIVE_INFINITY;
                }
                continue;
            }

            double first = (min[axis] - origin[axis]) / direction[axis];
            double second = (max[axis] - origin[axis]) / direction[axis];
            near = Math.max(near, Math.min(first, second));
            far = Math.min(far, Math.max(first, second));
            if (near > far) {
                return Double.POSITIVE_INFINITY;
            }
        }

        return far >= 0.0 ? near : Double.POSITIVE_INFINITY;
    }

    public void translate(Vec3D delta) {
        translation = translation.add(delta);
    }

    public void rotate(Vec3D delta) {
        rotation = rotation.add(delta);
    }

    public void scalePercent(double scaleFactor) {
        if(scaleFactor > 0){
            scale *= scaleFactor;
        }
    }

    public void scaleAbsolute(double scaleAmount) {
        if (scale + scaleAmount >= 0) {
            scale += scaleAmount;
        }
    }

    public IndexBuffer getIndexBuffer() {
        return indexBuffer;
    }

    public VertexBuffer getVertexBuffer() {
        return vertexBuffer;
    }

    public Mat4 getModel() {
        // return transformed model
        return new Mat4Scale(scale, scale, scale)
                .mul(new Mat4RotXYZ(rotation.getX(), rotation.getY(), rotation.getZ()))
                .mul(model).mul(new Mat4Transl(translation));
    }

    public void setModel(Mat4 model) {
        this.model = model;
    }

}
