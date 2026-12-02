package controller;

import view.Canvas;
import view.gui.Toolbar;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.SwingUtilities;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import graphics.mesh.Arrow;
import graphics.mesh.Cone;
import graphics.mesh.Cube;
import graphics.mesh.Solid;
import graphics.mesh.Sphere;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.WireframeMeshRenderer;
import transforms.Camera;
import transforms.Mat4;
import transforms.Mat4OrthoRH;
import transforms.Mat4PerspRH;
import transforms.Mat4RotZ;
import transforms.Mat4Transl;
import transforms.Point3D;

import static java.awt.event.KeyEvent.VK_C;
import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {
    private static final List<String> SHAPE_NAMES = List.of("Šipka", "Krychle", "Kužel", "Koule");
    private Arrow arrow = new Arrow();
    private Cube cube = new Cube();
    private Cone cone = new Cone();
    private Sphere sphere = new Sphere();
    private Solid selectedSolid = null;

    private final Canvas canvas;
    private final Toolbar toolbar;

    private final WireframeMeshRenderer meshRenderer;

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
        registerShapeOptions();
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

    private void restoreToolbarFocus() {
        SwingUtilities.invokeLater(toolbar::requestFocusInWindow);
    }

    private void registerShapeOptions() {
        for (String name : SHAPE_NAMES) {
            toolbar.registerShapeOption(name);

            toolbar.getShapeOptions().get(name).setSelected(true);
        }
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
        toolbar.getCameraCheckbox().addActionListener(_ -> render());

        toolbar.getAxesCheckBox().addActionListener(_ -> render());

        toolbar.getShapeOptions().values().forEach(option -> option.addActionListener(_ -> render()));
    }

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (cameraController.handleKeyPressed(e.getKeyCode())) {
                    render();
                }
            }
        });

        canvas.addMouseMotionListener(cameraController);
        canvas.addMouseListener(cameraController);

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // TODO (cvičení 10): Umožněte výběr tělesa kliknutím a aktivní těleso
                // zvýrazněte žlutou barvou.
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                // BONUS (cvičení 10): Umožněte transformaci aktivního tělesa tažením za gizmo.
            }
        };

        canvas.addMouseListener(mouse);
        canvas.addMouseMotionListener(mouse);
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

    /*
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Rendering =-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-
     */

    private void render() {
        canvas.clear();

        Camera camera = cameraController.getCamera();
        double aspect = (double) canvas.getWidth() / canvas.getHeight();
        Mat4 projection = toolbar.getCameraCheckbox().isSelected()
            ? new Mat4PerspRH(Math.toRadians(60.0), aspect, 0.1, 100.0)
            : new Mat4OrthoRH(2.0 * aspect, 2.0, 0.1, 100.0);

        // Draw the arrow only when its checkbox is selected.
        if (toolbar.getArrowCheckBox().isSelected()) {
            meshRenderer.renderTransformed(arrow, camera, projection, Color.white.getRGB());
        }

        // Draw the cube only when its option in the Shapes menu is selected.
        if (toolbar.getCubeCheckBox().isSelected()) {
            // Rotate the cube 45 degrees around Z, then move it 0.85 units along negative
            // Y.
            Mat4 cubeModel = new Mat4RotZ(Math.toRadians(45.0)).mul(new Mat4Transl(0.0, -0.85, 0.0));
            meshRenderer.renderTransformed(cube, cubeModel, camera, projection, Color.white.getRGB());
        }

        //Draw the cone only when its option in the Shapes menu is selected.
        if(toolbar.getConeCheckBox().isSelected()) {
            // Rotate the cone 45 degrees around Z, then move it 0.85 units along positive Y.
            Mat4 coneModel = new Mat4RotZ(Math.toRadians(45.0)).mul(new Mat4Transl(0.0, 0.85, 0.0));
            meshRenderer.renderTransformed(cone, coneModel, camera, projection, Color.white.getRGB());
        }

        if(toolbar.getSphereCheckBox().isSelected()) {
            Mat4 sphereModel = new Mat4RotZ(Math.toRadians(45.0)).mul(new Mat4Transl(0.85, 0.0, 0.0));
            meshRenderer.renderTransformed(sphere, sphereModel, camera, projection, Color.white.getRGB());
        }

        // TODO (cvičení 10): Aplikujte modelovací, pohledovou a projekční matici. Po
        // perspektivním dělení převeďte vrcholy do NDC.
        if (toolbar.getAxesCheckBox().isSelected()) {
            meshRenderer.renderLine(new Point3D(-1.1, 0.0, 0.0), new Point3D(1.1, 0.0, 0.0), camera, projection,
                    Color.red.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, -1.1, 0.0), new Point3D(0.0, 1.1, 0.0), camera, projection,
                    Color.green.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, 0.0, -1.1), new Point3D(0.0, 0.0, 1.1), camera, projection,
                    Color.blue.getRGB());
        }

        // TODO (cvičení 11): Vytvořte Fergusonovu, Bézierovu a Coonsovu kubiku pomocí
        // třídy Cubic a čtyř řídicích bodů.
        // TODO (cvičení 11): Vzorkujte křivky pomocí compute(t) a sousední body
        // propojte úsečkami.
        // TODO (cvičení 11): Vytvořte bikubickou plochu ze 16 řídicích bodů a
        // vykreslete její síť pomocí compute(u, v).

        // BONUS (cvičení 10): Zobrazte ve středu vybraného tělesa gizmo pro jeho
        // posouvání, otáčení a změnu měřítka.

        canvas.repaint();
    }

    private void resetScene() {
        toolbar.getShapeOptions().values().forEach(option -> option.setSelected(true));
        toolbar.getAxesCheckBox().setSelected(false);

        // TODO (cvičení 10): Obnovte výchozí kameru, projekci a transformace těles.
        selectedSolid = null;
        cameraController.reset();
        toolbar.getCameraCheckbox().setSelected(true);
        arrow = new Arrow();
        cube = new Cube();
        cone = new Cone();
        sphere = new Sphere();

        render();
    }

}
