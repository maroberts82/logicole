package logicole.servers.spacemanagement.business.conversion.models.tables;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

public class DxfVport extends DxfTable {
    public String subclassName;
    public String viewportName;
    public Integer standardFlagValues;
    public DxfVertex lowerLeftCorner;
    public DxfVertex upperRightCorner;
    public DxfVertex viewCenterPoint;
    public DxfVertex snapBasePoint;
    public DxfVertex snapSpacing;
    public DxfVertex gridSpacing;
    public DxfVertex viewDirection;
    public DxfVertex viewTargetPoint;
    public Double viewHeight;
    public Double viewportAspectRatio;
    public Double lensLength;
    public Double frontClippingPlane;
    public Double backClippingPlane;
    public Double snapRotationAngle;
    public Double viewTwistAngle;
    public Integer appStatusField;
    public Integer appId;
    public Integer viewMode;
    public Integer circleZoomPercent;
    public Integer fastZoomSetting;
    public Integer ucsiconSetting;
    public Integer snapEnabled;
    public Integer gridEnabled;
    public Integer snapStyle;
    public Integer snapIsoPair;
    public Integer renderMode;
    public Integer ucsvpValue;
    public DxfVertex ucsOrigin;
    public DxfVertex ucsXaxis;
    public DxfVertex ucsYaxis;
    public Integer orthographicTypeOfUcs;
    public Double elevation;
    public String handleOfNamedUcs;
    public String handleOfOrthographicUcs;
}
