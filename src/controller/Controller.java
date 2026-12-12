package controller;

import view.Canvas;
import view.gui.Toolbar;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.SwingUtilities;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import graphics.mesh.Arrow;
import graphics.mesh.Cone;
import graphics.mesh.Cube;
import graphics.mesh.Curve;
import graphics.mesh.Solid;
import graphics.mesh.Sphere;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.WireframeMeshRenderer;
import transforms.Camera;
import transforms.Mat4;
import transforms.Mat4OrthoRH;
import transforms.Mat4PerspRH;
import transforms.Point3D;
import transforms.Vec3D;

import static java.awt.event.KeyEvent.VK_C;
import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {
    // solids
    private static final List<String> SHAPE_NAMES = List.of("Šipka", "Krychle", "Kužel", "Koule", "Coonsova křivka",
            "Fergusonova křivka", "Bézierova křivka");
    private static final int SOLID_COLOR = Color.WHITE.getRGB();
    private static final int SELECTED_SOLID_COLOR = Color.YELLOW.getRGB();
    private List<Solid> solids = new ArrayList<>();
    private Solid selectedSolid = null;
    
    private MouseEvent lastMousePos = null;
    
    // rotation
    private static final List<Character> AXIS_NAMES = List.of('X', 'Y', 'Z');

    // view
    private final Canvas canvas;
    private final Toolbar toolbar;

    // rendering
    private final WireframeMeshRenderer meshRenderer;

    // camera
    private final CameraController cameraController;

    /*
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Constructors
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
     */

    public Controller(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;

        cameraController = new CameraController(canvas, this::render, 0.1, 100.0);

        this.meshRenderer = new WireframeMeshRenderer(new GraphicsLineRasterizer(canvas.getRaster()), canvas.getWidth(),
                canvas.getHeight());
    }

    /*
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Initialization
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
     */

    public void init() {
        registerSolids();
        registerShapeOptions();
        registerRotationOptions();
        registerToolbarActions();
        registerShapesPopupListener();
        registerInputListeners();
        registerResetShortcut();
        render();
    }

    /*
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Actions
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-
     */

    private void showShapesMenu() {
        toolbar.getShapesPopup().show(
                toolbar.getShapesButton(), 0,
                toolbar.getShapesButton().getHeight());
    }

    private void showRotationsMenu() {
        toolbar.getRotationsPopup().show(
                toolbar.getRotationsButton(), 0,
                toolbar.getRotationsButton().getHeight());
    }

    private void restoreToolbarFocus() {
        SwingUtilities.invokeLater(toolbar::requestFocusInWindow);
    }

    private void registerSolids() {
        solids.add(new Arrow());
        solids.add(new Cube());
        solids.add(new Cone());
        solids.add(new Sphere());
        solids.add(Curve.coons());
        solids.add(Curve.ferguson());
        solids.add(Curve.bezier());
    }

    private void registerShapeOptions() {
        for (String name : SHAPE_NAMES) {
            toolbar.registerShapeOption(name);

            toolbar.getShapeOptions().get(name).setSelected(true);
        }
    }

    private void registerRotationOptions(){
        for(char c : AXIS_NAMES){
            toolbar.registerRotationOption(c);
        }

        toolbar.getRotationOptions().get(AXIS_NAMES.getFirst()).setSelected(true);
    }

    private void registerResetShortcut() {
        canvas.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(getKeyStroke(VK_C, 0), "resetScene");
        canvas.getActionMap().put("resetScene", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetScene();
            }
        });
    }

    private void registerToolbarActions() {
        toolbar.getResetButton().addActionListener(_ -> resetScene());
        toolbar.getShapesButton().addActionListener(_ -> showShapesMenu());
        toolbar.getRotationsButton().addActionListener(_ -> showRotationsMenu());
        toolbar.getCameraCheckbox().addActionListener(_ -> render());
        toolbar.getAxisCheckBox().addActionListener(_ -> render());
        toolbar.getShapeOptions().values().forEach(option -> option.addActionListener(_ -> render()));
    }

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (cameraController.handleKeyPressed(e.getKeyCode())) {
                    render();
                }

                if(e.getKeyCode() == KeyEvent.VK_R){
                    rotateSelectedSolid();
                    render();
                }

                if(e.getKeyCode() == KeyEvent.VK_ADD){
                    //Will add absolute numbers
                    //means +20% original size each increment
                    scaleSelectedSolid(0.20);
                    render();
                }

                if(e.getKeyCode() == KeyEvent.VK_SUBTRACT){
                    //Will decrease selected solid size by 20% original size
                    scaleSelectedSolid(-0.20);
                    render();
                }
            }
        });

        canvas.addMouseMotionListener(cameraController);
        canvas.addMouseListener(cameraController);

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Solid closestSolid = selectClosestSolid(
                        e, cameraController.getCamera(), getProjection());

                if (closestSolid == null) {
                    return;
                }
                if (selectedSolid != closestSolid) {
                    selectedSolid = closestSolid;
                }
                else if(selectedSolid == closestSolid){
                    selectedSolid = null;
                }

                render();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (selectedSolid != null && isMouseInside(e)) {
                    lastMousePos = e;
                    cameraController.setMouseRotationEnabled(false);
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (selectedSolid == null || lastMousePos == null) {
                    return;
                }

                translateSelectedSolid(lastMousePos, e);
                lastMousePos = e;
                render();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                lastMousePos = null;
                cameraController.setMouseRotationEnabled(true);
            }
        };

        canvas.addMouseListener(mouse);
        canvas.addMouseMotionListener(mouse);
    }

    private Solid selectClosestSolid(MouseEvent mousePos, Camera camera, Mat4 projection) {
        int width = canvas.getWidth();
        int height = canvas.getHeight();

        if (width <= 1 || height <= 1) {
            return null;
        }

        Vec3D rayOrigin = getRayOrigin(mousePos, camera, width, height);
        Vec3D rayDirection = getRayDirection(mousePos, camera, width, height);

        Solid closestSolid = null;
        double closestDistance = Double.MAX_VALUE;

        for (int i = 0; i < solids.size(); i++) {
            if (!isSolidVisible(i)) {
                continue;
            }

            Solid solid = solids.get(i);
            double distanceToSolid = solid.distanceToBoundingBox(solid.getModel(), rayOrigin, rayDirection);
            if (distanceToSolid < closestDistance) {
                closestDistance = distanceToSolid;
                closestSolid = solid;
            }
        }

        return closestSolid;
    }

    private boolean isSolidVisible(int index) {
        return switch (index) {
            case 0 -> toolbar.getArrowCheckBox().isSelected();
            case 1 -> toolbar.getCubeCheckBox().isSelected();
            case 2 -> toolbar.getConeCheckBox().isSelected();
            case 3 -> toolbar.getSphereCheckBox().isSelected();
            case 4 -> toolbar.getCoonsCheckBox().isSelected();
            case 5 -> toolbar.getFergusonCheckBox().isSelected();
            case 6 -> toolbar.getBezierCheckBox().isSelected();
            default -> false;
        };
    }

    private void registerShapesPopupListener() {
        toolbar.getShapesPopup().addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                restoreToolbarFocus();
            }

            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {

            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                restoreToolbarFocus();
            }
        });
    }

    private boolean isMouseInside(MouseEvent mousePos) {
        if (selectedSolid == null) {
            return false;
        }

        Camera camera = cameraController.getCamera();
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        Vec3D rayOrigin = getRayOrigin(mousePos, camera, width, height);
        Vec3D rayDirection = getRayDirection(mousePos, camera, width, height);

        double distance = selectedSolid.distanceToBoundingBox(
                selectedSolid.getModel(), rayOrigin, rayDirection);
        return Double.isFinite(distance);
    }

    private void translateSelectedSolid(MouseEvent lastMousePos, MouseEvent currentPosition) {
        Camera camera = cameraController.getCamera();

        Mat4 model = selectedSolid.getModel();
        Vec3D planePoint = new Point3D().mul(model).dehomog()
                .orElseThrow(() -> new IllegalStateException("Selected solid center is at infinity"));
        Vec3D planeNormal = camera.getViewVector().normalized()
                .orElseThrow(() -> new IllegalStateException("Camera view vector is zero"));

        Vec3D previousPoint = intersectDragPlane(lastMousePos, camera, planePoint, planeNormal);
        Vec3D currentPoint = intersectDragPlane(currentPosition, camera, planePoint, planeNormal);
        Vec3D translation = currentPoint.sub(previousPoint);

        selectedSolid.translate(translation);
        render();
    }

    private Vec3D intersectDragPlane(MouseEvent mousePos,Camera camera, Vec3D planePoint, Vec3D planeNormal) {
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        Vec3D rayOrigin = getRayOrigin(mousePos, camera, width, height);
        Vec3D rayDirection = getRayDirection(mousePos, camera, width, height);
        double denominator = rayDirection.dot(planeNormal);

        if (Math.abs(denominator) < 1e-10) {
            return rayOrigin;
        }

        double distance = planePoint.sub(rayOrigin).dot(planeNormal) / denominator;
        return rayOrigin.add(rayDirection.mul(distance));
    }

    private void rotateSelectedSolid(){
        if(selectedSolid == null){
            return;
        }

        Vec3D rotation = new Vec3D();

        if(toolbar.getXtoggleButton().isSelected()){
            rotation = new Vec3D(Math.toRadians(5), 0, 0);
        }
        if(toolbar.getYtoggleButton().isSelected()){
            rotation = new Vec3D(0, Math.toRadians(5), 0);
        }
        if(toolbar.getZtoggleButton().isSelected()){
            rotation = new Vec3D(0, 0, Math.toRadians(5));
        }

        selectedSolid.rotate(rotation);
    }

    public void scaleSelectedSolid(double scaleAmount){
        if(selectedSolid == null){
            return;
        }

        selectedSolid.scaleAbsolute(scaleAmount);
    }

    /*
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Rendering
     * =-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-
     */

    private void render() {
        canvas.clear();

        Camera camera = cameraController.getCamera();
        Mat4 projection = getProjection();

        renderSolids(camera, projection);
        renderAxis(camera, projection);
        renderCurves(camera, projection);

        canvas.repaint();
    }

    private void renderSolids(Camera camera, Mat4 projection) {
        if (isSolidVisible(0)) {
            Solid arrow = solids.get(0);
            renderWithColor(arrow, camera, projection);
        }

        if (isSolidVisible(1)) {
            Solid cube = solids.get(1);
            renderWithColor(cube, camera, projection);
        }

        if (isSolidVisible(2)) {
            Solid cone = solids.get(2);
            renderWithColor(cone, camera, projection);
        }

        if (isSolidVisible(3)) {
            Solid sphere = solids.get(3);
            renderWithColor(sphere, camera, projection);
        }
    }

    private Mat4 getProjection() {
        double aspect = (double) canvas.getWidth() / canvas.getHeight();
        return toolbar.getCameraCheckbox().isSelected()
                ? new Mat4PerspRH(Math.toRadians(60.0), aspect, 0.1, 100.0)
                : new Mat4OrthoRH(2.0 * aspect, 2.0, 0.1, 100.0);
    }

    private int getSolidColor(Solid s) {
        int solidColor = selectedSolid == s ? SELECTED_SOLID_COLOR : SOLID_COLOR;
        return solidColor;
    }

    private void renderWithColor(Solid solid, Camera camera, Mat4 projection) {
        int solidColor = getSolidColor(solid);
        meshRenderer.renderTransformed(solid, solid.getModel(), camera, projection, solidColor);
    }

    private void renderAxis(Camera camera, Mat4 projection) {
        if (toolbar.getAxisCheckBox().isSelected()) {
            meshRenderer.renderLine(new Point3D(-1.1, 0.0, 0.0), new Point3D(1.1, 0.0, 0.0), camera, projection,
                    Color.red.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, -1.1, 0.0), new Point3D(0.0, 1.1, 0.0), camera, projection,
                    Color.green.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, 0.0, -1.1), new Point3D(0.0, 0.0, 1.1), camera, projection,
                    Color.blue.getRGB());
        }
    }

    private void renderCurves(Camera camera, Mat4 projection) {
        if (isSolidVisible(4)) {
            renderWithColor(solids.get(4), camera, projection);
        }

        if (isSolidVisible(5)) {
            renderWithColor(solids.get(5), camera, projection);
        }

        if (isSolidVisible(6)) {
            renderWithColor(solids.get(6), camera, projection);
        }
    }

    private Mat4 getInverseViewProjection(Camera camera, Mat4 projection) {
        return camera.getViewMatrix().mul(projection).inverse()
                .orElseThrow(() -> new IllegalStateException("View-projection matrix is not invertible"));
    }

    private Vec3D getRayOrigin(MouseEvent mousePos, Camera camera, int width, int height) {
        double ndcX = getNdcX(mousePos, width);
        double ndcY = getNdcY(mousePos, height);
        Mat4 inverseViewProjection = getInverseViewProjection(camera, getProjection());

        return new Point3D(ndcX, ndcY, 0.0).mul(inverseViewProjection)
                .dehomog().orElseThrow(() -> new IllegalStateException("Near-plane point is at infinity"));
    }

    private Vec3D getFarPoint(MouseEvent mousePos, Camera camera, int width, int height) {
        double ndcX = getNdcX(mousePos, width);
        double ndcY = getNdcY(mousePos, height);
        Mat4 inverseViewProjection = getInverseViewProjection(camera, getProjection());

        return new Point3D(ndcX, ndcY, 1.0).mul(inverseViewProjection)
                .dehomog().orElseThrow(() -> new IllegalStateException("Far-plane point is at infinity"));
    }

    private Vec3D getRayDirection(MouseEvent mousePos, Camera camera, int width, int height) {
        Vec3D farPoint = getFarPoint(mousePos, camera, width, height);
        Vec3D rayOrigin = getRayOrigin(mousePos, camera, width, height);

        return farPoint.sub(rayOrigin).normalized()
                .orElseThrow(() -> new IllegalStateException("Pick ray has zero length"));
    }

    private double getNdcX(MouseEvent mousePos, int width) {
        return 2.0 * mousePos.getX() / (width - 1) - 1.0;
    }

    private double getNdcY(MouseEvent mousePos, int height) {
        return 1.0 - 2.0 * mousePos.getY() / (height - 1);
    }

    private void resetScene() {
        toolbar.getShapeOptions().values().forEach(option -> option.setSelected(true));
        toolbar.getAxisCheckBox().setSelected(false);

        selectedSolid = null;
        cameraController.reset();
        toolbar.getCameraCheckbox().setSelected(true);
        solids.set(0, new Arrow());
        solids.set(1, new Cube());
        solids.set(2, new Cone());
        solids.set(3, new Sphere());
        solids.set(4, Curve.coons());
        solids.set(5, Curve.ferguson());
        solids.set(6, Curve.bezier());

        render();
    }

}
