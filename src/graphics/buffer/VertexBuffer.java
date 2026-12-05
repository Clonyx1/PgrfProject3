package graphics.buffer;

import java.util.Iterator;
import java.util.NoSuchElementException;

import transforms.Point3D;

public class VertexBuffer implements Iterable<Point3D> {

    private final Point3D[] vertices;

    public VertexBuffer(Point3D... vertices) {
        this.vertices = vertices.clone();
    }

    public int size() {
        return vertices.length;
    }

    public Point3D get(int index) {
        return vertices[index];
    }

    @Override
    public Iterator<Point3D> iterator() {
        return new Iterator<Point3D>() {
            private int currentIndex = 0;

            @Override
            public boolean hasNext() {
                return currentIndex < vertices.length;
            }

            @Override
            public Point3D next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return vertices[currentIndex++];
            }
        };
    }

}
