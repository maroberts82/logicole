package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieFloorImport extends COBieImportBase {
    public String cobieFloorName;
    public String floorCategory;
    public String floorDescription;
    public Double floorElevation;
    public Double floorHeight;
}

//    Name	CreatedBy	CreatedOn	Category	ExtSystem	ExtObject	ExtIdentifier	Description	Elevation	Height
