package view.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButton;
import javax.swing.JToggleButton;

import view.gui.icons.ShapesIcon;

public final class Toolbar extends JPanel {

    private static final Color DIVIDER = new Color(0x3A3E43);
    private static final Color BACKGROUND = new Color(0x25282C);

    private final Button resetButton;
    private final CheckBox cameraCheckbox;
    private final CheckBox axisCheckBox;

    private final Button shapesButton;
    private final JPopupMenu shapesPopup;
    private final JPanel shapeOptionsPanel = new JPanel();
    private final Map<String, CheckBox> shapeOptions = new LinkedHashMap<>();
    
    private final Button rotationsButton;
    private final JPopupMenu rotationsPopup;
    private final JPanel rotationOptionsPanel = new JPanel();
    private final ButtonGroup rotationButtonsGroup = new ButtonGroup();
    private final Map<Character, JRadioButton> rotationOptions = new LinkedHashMap<>();

    /*
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Constructors
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
     */

    public Toolbar() {
        super(new BorderLayout());
        setOpaque(true);
        setFocusable(true);
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER),
                BorderFactory.createEmptyBorder(10, 6, 4, 6)));

        // Left part of toolbar
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        controls.setOpaque(false);

        // Button for shapes with options panel
        shapesButton = createShapesButton();
        JPanel shapesControl = createShapesControl();
        controls.add(shapesControl);

        // Button for rotations with options panel
        rotationsButton = createRotationsButton();
        JPanel rotationsControl = createRotationsControl();
        controls.add(rotationsControl);

        // Perspective view toggle
        cameraCheckbox = createCameraCheckbox();
        controls.add(cameraCheckbox);
        // Checkbox for seeing x,y,z axis
        axisCheckBox = createAxisCheckbox();
        controls.add(axisCheckBox);
        add(controls, BorderLayout.WEST);

        // Reset button
        resetButton = new Button("Reset");

        // Right side of toolbar
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);
        actions.add(resetButton);
        add(actions, BorderLayout.EAST);

        // Pop ups to show after button is clicked
        shapesPopup = createShapesPopup();

        rotationsPopup = createRotationsPopup();
    }

    /*
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-
     * =-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-
     */

    private Button createShapesButton() {
        Button shapesButton = new Button("Tvary  ▾", false);
        shapesButton.setOutlineVisible(false);
        shapesButton.setIcon(new ShapesIcon());
        shapesButton.setIconTextGap(7);
        shapesButton.setToolTipText("Vyberte žádný, jeden nebo více tvarů");

        return shapesButton;
    }

    private JPanel createShapesControl() {
        JPanel shapesControl = new JPanel(new BorderLayout());
        shapesControl.setOpaque(false);
        shapesControl.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 6));
        shapesControl.add(shapesButton, BorderLayout.CENTER);

        return shapesControl;
    }

    private JPopupMenu createShapesPopup() {
        JPopupMenu popup = new JPopupMenu();
        popup.setOpaque(true);
        popup.setBackground(BACKGROUND);
        popup.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel contents = new JPanel(new BorderLayout(0, 8));
        contents.setBackground(BACKGROUND);
        contents.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DIVIDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JLabel title = new JLabel("Zobrazované tvary");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        contents.add(title, BorderLayout.NORTH);
        shapeOptionsPanel.setOpaque(false);
        shapeOptionsPanel.setLayout(new BoxLayout(shapeOptionsPanel, BoxLayout.Y_AXIS));
        contents.add(shapeOptionsPanel, BorderLayout.CENTER);
        popup.add(contents);
        return popup;
    }

    private Button createRotationsButton() {
        Button rotations = new Button("Osy rotace  ▾", false);
        rotations.setOutlineVisible(false);
        rotations.setToolTipText("Vyberte osu pro rotaci");

        return rotations;
    }

    private JPanel createRotationsControl() {
        JPanel rotationsControl = new JPanel(new BorderLayout());
        rotationsControl.setOpaque(false);
        rotationsControl.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 6));
        rotationsControl.add(rotationsButton, BorderLayout.CENTER);

        return rotationsControl;
    }

    private JPopupMenu createRotationsPopup() {
        JPopupMenu rotationsPopup = new JPopupMenu();
        rotationsPopup.setOpaque(true);
        rotationsPopup.setBackground(BACKGROUND);
        rotationsPopup.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel contents = new JPanel(new BorderLayout(0, 8));
        contents.setBackground(BACKGROUND);
        contents.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DIVIDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JLabel title = new JLabel("Rotační osa");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        contents.add(title, BorderLayout.NORTH);
        rotationOptionsPanel.setOpaque(false);
        rotationOptionsPanel.setLayout(new BoxLayout(rotationOptionsPanel, BoxLayout.Y_AXIS));
        contents.add(rotationOptionsPanel, BorderLayout.CENTER);
        rotationsPopup.add(contents);
        return rotationsPopup;
    }

    private CheckBox createCameraCheckbox() {
        CheckBox cameraCheckbox = new CheckBox("Perspektivní projekce");
        cameraCheckbox.setSelected(true);
        cameraCheckbox.setToolTipText("Nastavení projekce");

        return cameraCheckbox;
    }

    private CheckBox createAxisCheckbox() {
        CheckBox axisCheckBox = new CheckBox("Osy");
        axisCheckBox.setFont(axisCheckBox.getFont().deriveFont(Font.BOLD, 12f));
        axisCheckBox.setToolTipText("Zobrazit souřadnicové osy");

        return axisCheckBox;
    }

    /*
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Setters
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
     */

    public void registerShapeOption(String shapeName) {
        CheckBox option = new CheckBox(shapeName);
        shapeOptions.put(shapeName, option);
        shapeOptionsPanel.add(option);
        shapeOptionsPanel.revalidate();
    }

    public void registerRotationOption(Character axis) {
        JRadioButton option = new JRadioButton(axis.toString());
        option.setForeground(Color.WHITE);
        option.setBackground(BACKGROUND);
        rotationButtonsGroup.add(option);
        rotationOptions.put(axis, option);
        rotationOptionsPanel.add(option);
        rotationOptionsPanel.revalidate();
        rotationOptionsPanel.repaint();
}

    /*
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters
     * -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
     */

    public Button getShapesButton() {
        return shapesButton;
    }

    public Button getRotationsButton(){
        return rotationsButton;
    }

    public CheckBox getCameraCheckbox() {
        return cameraCheckbox;
    }

    public Button getResetButton() {
        return resetButton;
    }

    public CheckBox getAxisCheckBox() {
        return axisCheckBox;
    }

    public JPopupMenu getShapesPopup() {
        return shapesPopup;
    }

    public JPopupMenu getRotationsPopup(){
        return rotationsPopup;
    }

    public CheckBox getArrowCheckBox() {
        return shapeOptions.get("Šipka");
    }

    public CheckBox getCubeCheckBox() {
        return shapeOptions.get("Krychle");
    }

    public CheckBox getConeCheckBox() {
        return shapeOptions.get("Kužel");
    }

    public CheckBox getSphereCheckBox() {
        return shapeOptions.get("Koule");
    }

    public CheckBox getCoonsCheckBox() {
        return shapeOptions.get("Coonsova křivka");
    }

    public CheckBox getFergusonCheckBox() {
        return shapeOptions.get("Fergusonova křivka");
    }

    public CheckBox getBezierCheckBox() {
        return shapeOptions.get("Bézierova křivka");
    }

    public JToggleButton getXtoggleButton(){
        return rotationOptions.get('X');
    }

    public JToggleButton getYtoggleButton(){
        return rotationOptions.get('Y');
    }

    public JToggleButton getZtoggleButton(){
        return rotationOptions.get('Z');
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension preferredSize = super.getPreferredSize();
        preferredSize.height = 56;
        return preferredSize;
    }

    public Map<String, CheckBox> getShapeOptions() {
        return Collections.unmodifiableMap(shapeOptions);
    }

    public Map<Character, JRadioButton> getRotationOptions(){
        return Collections.unmodifiableMap(rotationOptions);
    }

}
