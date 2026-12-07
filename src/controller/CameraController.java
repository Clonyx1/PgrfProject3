package controller;

import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import transforms.Mat4;
import transforms.Mat4PerspRH;
import transforms.Vec3D;
import transforms.Camera;
import view.Canvas;

public class CameraController extends MouseAdapter {

    private Camera camera;
    private Point lastPos;
    private boolean mouseRotationEnabled = true;
    private final Canvas canvas;
    private final Runnable renderCallback;
    private final Mat4 projection;

    public CameraController(Canvas canvas, Runnable renderCallback, double near, double far) {
        this.canvas = canvas;
        this.renderCallback = renderCallback;
        int width = canvas.getRaster().getWidth();
        int height = canvas.getRaster().getHeight();
        this.projection = createProjection(width, height, near, far);
        reset();
    }

    public boolean handleKeyPressed(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_W -> camera = camera.forward(0.1);
            case KeyEvent.VK_S -> camera = camera.backward(0.1);
            case KeyEvent.VK_A -> camera = camera.left(0.1);
            case KeyEvent.VK_D -> camera = camera.right(0.1);
            case KeyEvent.VK_Q -> camera = camera.addAzimuth(-0.05);
            case KeyEvent.VK_E -> camera = camera.addAzimuth(0.05);
            case KeyEvent.VK_SHIFT -> camera = camera.down(0.1);
            case KeyEvent.VK_SPACE -> camera = camera.up(0.1);
            default -> {
                return false;
            }
        }
        return true;
    }

    public void reset() {
        camera = new Camera(new Vec3D(-2.0, 0.0, 0.0), 0.0, 0.0, 1.0, true);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        lastPos = e.getPoint();
        canvas.requestFocusInWindow();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (lastPos == null || !mouseRotationEnabled) {
            return;
        }

        int deltaX = e.getX() - lastPos.x;
        int deltaY = e.getY() - lastPos.y;
        lastPos = e.getPoint();
        rotate(deltaX, deltaY);
        renderCallback.run();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        lastPos = null;
    }

    private void rotate(int deltaX, int deltaY) {
        camera = camera.addAzimuth(-deltaX * 0.01).addZenith(-deltaY * 0.01);
    }

    private static Mat4 createProjection(int width, int height, double near, double far) {
        if (!Double.isFinite(near) || !Double.isFinite(far) || near <= 0.0 || far <= near) {
            throw new IllegalArgumentException("Clipping planes must satisfy 0 < near < far");
        }
        double aspect = (double) width / height;
        return new Mat4PerspRH(Math.toRadians(60.0), 1.0 / aspect, near, far);
    }

    /*
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
     */

    public Camera getCamera() {
        return camera;
    }

    public void setMouseRotationEnabled(boolean enabled) {
        mouseRotationEnabled = enabled;
    }

    public Mat4 getProjection() {
        return projection;
    }

}
