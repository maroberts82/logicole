package logicole.servers.spacemanagement.business.conversion.models.entities;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

import java.util.ArrayList;
import java.util.List;

public class DxfViewport extends DxfEntity {
    public String subclassMarker;
    public DxfVertex centerPoint;
    public Double widthInPaperSpaceUnits;
    public Double heightInPaperSpaceUnits;
    public Integer viewportStatusField;
    public Integer viewportId;
    public DxfVertex dcsCenterPoint;
    public DxfVertex snapBasePoint;
    public DxfVertex snapSpacing;
    public DxfVertex gridSpacing;
    public DxfVertex viewDirection;
    public DxfVertex viewTargetPoint;
    public Double perspectiveLensLength;
    public Double frontClipPlaneZValue;
    public Double backClipPlaneZValue;
    public Double viewHeightInModelSpaceUnits;
    public Double snapAngle;
    public Double viewTwistAngle;
    public Integer circleZoomPercent;
    public List<String> frozenLayerObjectHandles;
    public Integer viewportStatusFlags;
    public String viewportClippingBoundryEntityHandle;
    public String plotStyleSheetName;
    public Integer renderMode;
    public Integer ucsPerViewportFlag;
    public Integer displayUcsIconAtOriginFlag;
    public DxfVertex ucsOrigin;
    public DxfVertex ucsXAxis;
    public DxfVertex ucsYAxis;
    public String namedUcsTableRecordHandle;
    public String orthographicUcsTableRecordHandle;
    public Integer orthographicTypeOfUcs;
    public Double elevation;

    public DxfViewport() {
        frozenLayerObjectHandles = new ArrayList<>();
    }
}
