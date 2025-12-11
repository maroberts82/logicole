package logicole.common.datamodels.space.cobie.staging;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportData;
import logicole.common.datamodels.space.cobie.export.FacilityCOBieExportData;
import logicole.common.datamodels.space.cobie.export.FloorCOBieExportData;
import logicole.common.datamodels.space.cobie.export.SpaceCOBieExportData;
import logicole.common.datamodels.space.cobie.export.ZoneCOBieExportData;
import logicole.common.datamodels.space.lookupdata.SpaceCode;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieFileExportData extends PersistedEntity {
    public String cobieFileExportId;
    public FacilityCOBieExportData facilityData;
    public List<SpaceCOBieExportData> spaceDataList;
    public List<SpaceCode> spaceCodeList;
    public List<FloorCOBieExportData> floorDataList;
    public AssetCOBieExportData assetData;
    public List<ZoneCOBieExportData> zoneDataList;
    public String exportedByEmail;
    public Date exportDate;
    public List<BusinessContact> facilityBusinessContactList;
    public List<String> departmentNameList;
    public List<String> serviceNameList;
}
