package logicole.servers.spacemanagement.business.conversion.models.objects;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

public class DxfLayout extends DxfObject {
    public String startOfPersistentReactorsGroup;
    public String softPointerId;
    public String endOfPersistentReactorsGroup;
    public DxfPlotSettings plotSettings;
    public String layoutName;
    public Integer controlFlag;
    public Integer tabOrder;
    public DxfVertex minimumLimits;
    public DxfVertex maximumLimits;
    public DxfVertex insertionBasePoint;
    public DxfVertex minimumExtents;
    public DxfVertex maximumExtents;
    public Double elevation;
    public DxfVertex ucsOrigin;
    public DxfVertex ucsXAxis;
    public DxfVertex ucsYAxis;
    public Integer orthographicType;
    public String paperSpaceBlockTableRecordHandle;
    public String lastActiveViewportHandle;
    public String namedUcsTableRecordHandle;
    public String baseUcsTableRecordHandle;
}
