package logicole.servers.spacemanagement.business.conversion.models.tables;

import logicole.servers.spacemanagement.business.conversion.models.DxfXData;

import java.util.ArrayList;
import java.util.List;

public class DxfBlockRecord extends DxfTable {
    public String subclassMarker;
    public String blockName;
    public String hardPointerId;
    public String binaryDataInHex;
    public List<DxfXData> xData;
    public String beginXData;
    public Integer autodeskDesignCenterNumber;
    public Integer insertUnits;
    public String endXData;

    public DxfBlockRecord() {
        binaryDataInHex = "";
        xData = new ArrayList<>();
    }
}
