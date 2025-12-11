package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.space.lookupdata.EMeasurementUnit;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RoomDiscrepancy {
    public String roomNumber;
    public String localName;

    public String discrepancyType;

    public Double floorPlanArea;
    public Double floorPlanPerimeter;
    public EMeasurementUnit floorPlanAreaUnit;
    public EMeasurementUnit floorPlanPerimeterUnit;

    public Double databaseArea;
    public Double databasePerimeter;
    public EMeasurementUnit databaseAreaUnit;
    public EMeasurementUnit databasePerimeterUnit;

    public Double areaDifference;
    public Double perimeterDifference;
}

