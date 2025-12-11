package logicole.servers.spacemanagement.business.conversion.converters.text;

import java.awt.geom.Point2D;

public class TextAttributes {
    private double x;
    private double y;
    private double fontSize;
    private double angle;
    private String promptStr;
    private boolean haveValidText;
    private Point2D.Double firstAlignmentPoint;
    private Point2D.Double secondAlignmentPoint;
    private String id;
    private int horizontalJustification;
    private int verticalJustification;

    // Refer to
    // https://documentation.help/AutoCAD-DXF/WS1a9193826455f5ff18cb41610ec0a2e719-79d1.htm
    // for more info on group code 72 (horizontal alignment) and 73 (vertical alignment)
    public static final int HORIZ_ALIGN_LEFT = 0;
    public static final int HORIZ_ALIGN_CENTER = 1;
    public static final int HORIZ_ALIGN_RIGHT = 2;
    public static final int HORIZ_ALIGN_ALIGNED = 3;
    public static final int HORIZ_ALIGN_MIDDLE = 4;
    public static final int HORIZ_ALIGN_FIT = 5;

    public static final int VERT_ALIGN_BASELINE = 0;
    public static final int VERT_ALIGN_BOTTOM = 1;
    public static final int VERT_ALIGN_MIDDLE = 2;
    public static final int VERT_ALIGN_TOP = 3;

    public TextAttributes() {
        x = 0;
        y = 0;
        fontSize = 12;
        angle = 0;
        promptStr = null;
        haveValidText = false;
        firstAlignmentPoint = null;
        secondAlignmentPoint = null;
        id = null;
        horizontalJustification = 0;
        verticalJustification = 0;
        firstAlignmentPoint = new Point2D.Double();
        secondAlignmentPoint = new Point2D.Double();
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getFontSize() {
        return fontSize;
    }

    public void setFontSize(double fontSize) {
        this.fontSize = fontSize;
    }

    public double getAngle() {
        return angle;
    }

    public void setAngle(double angle) {
        this.angle = angle;
    }

    public String getPromptStr() {
        return promptStr;
    }

    public void setPromptStr(String promptStr) {
        this.promptStr = promptStr;
    }

    public boolean getHasValidText() {
        return haveValidText;
    }

    public void setHasValidText(boolean haveValidText) {
        this.haveValidText = haveValidText;
    }

    public Point2D.Double getFirstAlignmentPoint() {
        return firstAlignmentPoint;
    }

    public void setFirstAlignmentPoint(Point2D.Double firstAlignmentPoint) {
        this.firstAlignmentPoint = firstAlignmentPoint;
    }

    public Point2D.Double getSecondAlignmentPoint() {
        return secondAlignmentPoint;
    }

    public void setSecondAlignmentPoint(Point2D.Double secondAlignmentPoint) {
        this.secondAlignmentPoint = secondAlignmentPoint;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getHorizontalJustification() {
        return horizontalJustification;
    }

    public void setHorizontalJustification(int horizontalJustification) {
        this.horizontalJustification = horizontalJustification;
    }

    public int getVerticalJustification() {
        return verticalJustification;
    }

    public void setVerticalJustification(int verticalJustification) {
        this.verticalJustification = verticalJustification;
    }
}
