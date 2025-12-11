package logicole.servers.spacemanagement.business.conversion.models.geometry;

public class ConvArcPath {
    private String pathId;
    private double startX;
    private double startY;
    private double radiusX;
    private double radiusY;
    private double endX;
    private double endY;
    private double xAxisRotation;
    private double largeArcFlag;
    private double sweepFlag;

    public String getPathId() {
        return pathId;
    }

    public void setPathId(String pathId) {
        this.pathId = pathId;
    }

    public double getStartX() {
        return startX;
    }

    public void setStartX(double startX) {
        this.startX = startX;
    }

    public double getStartY() {
        return startY;
    }

    public void setStartY(double startY) {
        this.startY = startY;
    }

    public double getRadiusX() {
        return radiusX;
    }

    public void setRadiusX(double radiusX) {
        this.radiusX = radiusX;
    }

    public double getRadiusY() {
        return radiusY;
    }

    public void setRadiusY(double radiusY) {
        this.radiusY = radiusY;
    }

    public double getEndX() {
        return endX;
    }

    public void setEndX(double endX) {
        this.endX = endX;
    }

    public double getEndY() {
        return endY;
    }

    public void setEndY(double endY) {
        this.endY = endY;
    }

    public double getxAxisRotation() {
        return xAxisRotation;
    }

    public void setxAxisRotation(double xAxisRotation) {
        this.xAxisRotation = xAxisRotation;
    }

    public double getLargeArcFlag() {
        return largeArcFlag;
    }

    public void setLargeArcFlag(double largeArcFlag) {
        this.largeArcFlag = largeArcFlag;
    }

    public double getSweepFlag() {
        return sweepFlag;
    }

    public void setSweepFlag(double sweepFlag) {
        this.sweepFlag = sweepFlag;
    }
}
