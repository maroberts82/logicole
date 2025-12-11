package logicole.servers.spacemanagement.dao.cobie;

import java.util.Date;
import java.util.List;

import javax.enterprise.context.Dependent;

import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportData;
import logicole.common.datamodels.space.cobie.export.FacilityCOBieExportData;
import logicole.common.datamodels.space.cobie.export.FloorCOBieExportData;
import logicole.common.datamodels.space.cobie.export.SpaceCOBieExportData;
import logicole.common.datamodels.space.cobie.export.ZoneCOBieExportData;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.space.lookupdata.SpaceCode;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

@Dependent
public class COBieFileExportDataDao extends BaseSpaceDao<COBieFileExportData> {
    private static final String COLLECTION_NAME = "COBieFileExportData";

    public COBieFileExportDataDao() {
        super(COBieFileExportData.class, COLLECTION_NAME, true);
    }
    
    public COBieFileExportData createNewFileExportDataRecord(String cobieFileExportId,
            String exportedByEmail, Date exportDate) {
        COBieFileExportData cobieFileExportData = new COBieFileExportData();
        cobieFileExportData.cobieFileExportId = cobieFileExportId;
        cobieFileExportData.exportedByEmail = exportedByEmail;
        cobieFileExportData.exportDate = exportDate;
        return this.save(cobieFileExportData);
    }

    public COBieFileExportData setFacilityData(String cobieFileExportDataId, 
            FacilityCOBieExportData facilityData) {
        return findAndUpdateField(cobieFileExportDataId, "facilityData", facilityData);
    }

    public COBieFileExportData setSpaceDataList(String cobieFileExportDataId, 
            List<SpaceCOBieExportData> spaceDataList) {
        return findAndUpdateField(cobieFileExportDataId, "spaceDataList", spaceDataList);
    }

    public COBieFileExportData setFloorDataList(String cobieFileExportDataId, 
                List<FloorCOBieExportData> floorDataList) {
        return findAndUpdateField(cobieFileExportDataId, "floorDataList", floorDataList);
    }

    public COBieFileExportData setAssetData(String cobieFileExportDataId, 
                AssetCOBieExportData assetData) {
        return findAndUpdateField(cobieFileExportDataId, "assetData", assetData);
    }

    public COBieFileExportData setZoneDataList(String cobieFileExportDataId, 
                List<ZoneCOBieExportData> zoneDataList) {
        return findAndUpdateField(cobieFileExportDataId, "zoneDataList", zoneDataList);
    }

    public COBieFileExportData setFacilityBusinessContactList(String cobieFileExportDataId, 
                List<BusinessContact> facilityBusinessContactList) {
        return findAndUpdateField(cobieFileExportDataId, "facilityBusinessContactList", facilityBusinessContactList);
    }

    public COBieFileExportData setDepartmentNameList(String cobieFileExportDataId, 
                List<String> departmentNameList) {
        return findAndUpdateField(cobieFileExportDataId, "departmentNameList", departmentNameList);
    }

    public COBieFileExportData setServiceNameList(String cobieFileExportDataId, 
            List<String> serviceNameList) {
        return findAndUpdateField(cobieFileExportDataId, "serviceNameList", serviceNameList);
    }

	public void deleteByFileExportId(String cobieFileExportId) {
        Query<COBieFileExportData> query = getQuery();
        query.field("cobieFileExportId").equal(cobieFileExportId);
        forceDeleteMany(query.getFilter());
	}

    public COBieFileExportData setSpaceCodeList(String cobieFileExportDataId, List<SpaceCode> spaceCodeList) {
        return findAndUpdateField(cobieFileExportDataId, "spaceCodeList", spaceCodeList);
    }

}
