package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieZoneImport extends COBieImportBase {
    public String zoneName;
    public String zoneCategory;
    public String spaceNames;
    public String zoneDescription;
}

// Name	CreatedBy	CreatedOn	Category	SpaceNames	ExtSystem	ExtObject	ExtIdentifier	Description