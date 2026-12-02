package graphics.rasterizer;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import graphics.clipper.LineClipper;
import graphics.mesh.Solid;
import graphics.viewport.Viewport;
import transforms.Camera;
import transforms.Mat4;
import transforms.Point2D;
import transforms.Point3D;

import java.awt.Color;

public final class WireframeMeshRenderer implements MeshRenderer {

    private final LineRasterizer lineRasterizer;
    private final Viewport viewport;

    public WireframeMeshRenderer(LineRasterizer lineRasterizer, int width, int height) {
        this.lineRasterizer = lineRasterizer;
        this.viewport = new Viewport(width, height);
    }

    @Override
    public void render(Iterable<? extends Solid> solids, Viewport viewport, int color) {
        for(Solid solid : solids){
            IndexBuffer indexBuffer = solid.getIndexBuffer();
            VertexBuffer vertexBuffer = solid.getVertexBuffer();

            for(int i = 0; i < indexBuffer.size(); i+=2){
                Point2D p1 = viewport.toWindow(vertexBuffer.get(indexBuffer.get(i)));
                Point2D p2 = viewport.toWindow(vertexBuffer.get(indexBuffer.get(i+1)));

                lineRasterizer.rasterize(p1, p2, color);
            }
        }
    }

    public void renderLine(Point3D p1, Point3D p2, Camera camera, Mat4 projection, int color) {
        Mat4 viewProjection = camera.getViewMatrix().mul(projection);
        Point3D p1Transformed = p1.mul(viewProjection);
        Point3D p2Transformed = p2.mul(viewProjection);

        rasterizeClippedSegment(p1Transformed, p2Transformed, color);
    }

    public void rasterizeClippedSegment(Point3D p1, Point3D p2, int color) {
        LineClipper.clip(p1, p2).ifPresent(segment -> {
            Point2D start = viewport.toWindow(segment.start());
            Point2D end = viewport.toWindow(segment.end());

            lineRasterizer.rasterize(start, end, color);
        });
    }

    @Override
    public void render(Iterable<? extends Solid> solids, Viewport viewport, Color color) {
        render(solids, viewport, color.getRGB());
    }

}
