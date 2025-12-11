package logicole.servers.spacemanagement.business;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportData;
import logicole.common.datamodels.space.cobie.export.FacilityCOBieExportData;
import logicole.common.datamodels.space.cobie.export.FloorCOBieExportData;
import logicole.common.datamodels.space.cobie.export.SpaceCOBieExportData;
import logicole.common.datamodels.space.cobie.export.ZoneCOBieExportData;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.space.lookupdata.SpaceCode;
import logicole.common.datamodels.space.lookupdata.SpaceType;
import logicole.common.servers.business.BaseManager;
import logicole.servers.spacemanagement.dao.cobie.COBieFileExportDataDao;
import logicole.servers.spacemanagement.dao.lookupdata.SpaceTypeDao;

@ApplicationScoped
public class COBieExportDataManager extends BaseManager {
    @Inject
    private COBieFileExportDataDao cobieFileExportDataDao;
    @Inject
    private SpaceTypeDao spaceTypeDao;
    
    public COBieFileExportData createNewFileExportDataRecord(String cobieFileExportId, String exportedByEmail, Date exportDate) {
        return cobieFileExportDataDao.createNewFileExportDataRecord(cobieFileExportId, exportedByEmail, exportDate);
    }

    public COBieFileExportData setFacilityData(String cobieFileExportDataId, FacilityCOBieExportData facilityData) {
        return cobieFileExportDataDao.setFacilityData(cobieFileExportDataId, facilityData);
    }

    public COBieFileExportData setSpaceDataList(String cobieFileExportDataId,
            List<SpaceCOBieExportData> spaceDataList) {
        return cobieFileExportDataDao.setSpaceDataList(cobieFileExportDataId, spaceDataList);
    }

    public COBieFileExportData setFloorDataList(String cobieFileExportDataId,
            List<FloorCOBieExportData> floorDataList) {
        return cobieFileExportDataDao.setFloorDataList(cobieFileExportDataId, floorDataList);
    }

    public COBieFileExportData setAssetData(String cobieFileExportDataId,
            AssetCOBieExportData assetData) {
        return cobieFileExportDataDao.setAssetData(cobieFileExportDataId, assetData);
    }

    public COBieFileExportData setZoneDataList(String cobieFileExportDataId, List<ZoneCOBieExportData> zoneDataList) {
        return cobieFileExportDataDao.setZoneDataList(cobieFileExportDataId, zoneDataList);
    }

    public COBieFileExportData setFacilityBusinessContactList(String cobieFileExportDataId,
            List<BusinessContact> facilityBusinessContactList) {
        return cobieFileExportDataDao.setFacilityBusinessContactList(cobieFileExportDataId,
                facilityBusinessContactList);
    }

    public COBieFileExportData setDepartmentNameList(String cobieFileExportDataId, List<String> departmentNameList) {
        return cobieFileExportDataDao.setDepartmentNameList(cobieFileExportDataId, departmentNameList);
    }

    public COBieFileExportData setServiceNameList(String cobieFileExportDataId, List<String> serviceNameList) {
        return cobieFileExportDataDao.setServiceNameList(cobieFileExportDataId, serviceNameList);
    }

	public void deleteCOBieFileExportDataRecordById(String cobieFileExportDataId) {
		cobieFileExportDataDao.deleteById(cobieFileExportDataId);
	}

	public COBieFileExportData getCOBieFileExportDataById(String cobieFileExportDataId) {
		return cobieFileExportDataDao.findById(cobieFileExportDataId);
	}

    public COBieFileExportData setSpaceCodeData(String cobieFileExportDataId) {
        List<SpaceType> spaceTypeList = spaceTypeDao.findAll();
        List<SpaceCode> spaceCodeList = buildSpaceCodeList(spaceTypeList);
        return cobieFileExportDataDao.setSpaceCodeList(cobieFileExportDataId, spaceCodeList);
    }

    private List<SpaceCode> buildSpaceCodeList(List<SpaceType> spaceTypeList) {
        List<SpaceCode> spaceCodeList = new ArrayList<>();
        List<String> codes = new ArrayList<>();
        for (SpaceType spaceType : spaceTypeList) {
            for (SpaceCode spaceCode : spaceType.subtypes) {
                if (!codes.contains(spaceCode.code)) {
                    codes.add(spaceCode.code);
                    spaceCodeList.add(spaceCode);
                }
            }
        }
        return spaceCodeList;
    }
}
