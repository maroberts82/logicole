package logicole.servers.spacemanagement;

import logicole.apis.space.ICOBieMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.space.cobie.COBieExportRequest;
import logicole.common.datamodels.space.cobie.COBieExportStatus;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.space.cobie.COBieImportRequest;
import logicole.common.datamodels.space.cobie.COBieImportStatus;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportData;
import logicole.common.datamodels.space.cobie.export.FacilityCOBieExportData;
import logicole.common.datamodels.space.cobie.export.FloorCOBieExportData;
import logicole.common.datamodels.space.cobie.export.SpaceCOBieExportData;
import logicole.common.datamodels.space.cobie.export.ZoneCOBieExportData;
import logicole.common.datamodels.space.cobie.COBieProcessDataRequest;
import logicole.common.datamodels.space.cobie.staging.*;
import logicole.common.servers.servers.Microservice;
import logicole.servers.spacemanagement.business.COBieExportDataManager;
import logicole.servers.spacemanagement.business.COBieExportManager;
import logicole.servers.spacemanagement.business.COBieImportManager;
import logicole.servers.spacemanagement.business.COBieProcessDataManager;
import logicole.servers.spacemanagement.business.COBieStagingManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import java.util.Date;
import java.util.List;

@ApplicationScoped
public class COBieMicroservice extends Microservice implements ICOBieMicroserviceApi {

    @Inject
    private COBieImportManager cobieImportManager;
    @Inject
    private COBieExportManager cobieExportManager;
    @Inject
    private COBieExportDataManager cobieExportDataManager;
    @Inject
    private COBieProcessDataManager cobieProcessDataManager;
    @Inject
    private COBieStagingManager cobieStagingManager;

    public COBieMicroservice() {
        super("Space Management COBie");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = cobieImportManager;
    }

    @Override
    public COBieImportStatus addCOBieImportRequest(COBieImportRequest cobieImportRequest) {
        return cobieImportManager.addCOBieImportRequest(cobieImportRequest);
    }

    @Override
    public Integer getMaxCOBieImportAttachmentSize() {
        return cobieImportManager.getMaxCOBieImportAttachmentSize();
    }

    @Override
    public COBieExportStatus addCOBieExportRequest(COBieExportRequest cobieExportRequest) {
        return cobieExportManager.addCOBieExportRequest(cobieExportRequest);
    }

    @Override
    public COBieFileImport getCOBieFileImportById(String id) {
        return cobieImportManager.getCOBieFileImportById(id);
    }

    @Override
    public COBieFileExport getCOBieFileExportById(String id) {
        return cobieExportManager.getCOBieFileExportById(id);
    }

    @Override
    public SearchResult<COBieFileImport> getCOBieFileImportSearchResults(SearchInput searchInput) {
        return cobieStagingManager.aggregateSearchCOBieFileImport(searchInput);
    }

    @Override
    public SearchResult<COBieFileExport> getCOBieFileExportSearchResults(SearchInput searchInput) {
        return cobieStagingManager.aggregateSearchCOBieFileExport(searchInput);
    }

    @Override
    public Boolean deleteCOBieImportFile(String id) {
        return cobieStagingManager.deleteCOBieImportFile(id);
    }

    @Override
    public Boolean deleteCOBieExportFile(String id) {
        return cobieStagingManager.deleteCOBieExportFile(id);
    }

    // Contact
    @Override
    public List<COBieContactImport> getCOBieContactImportsByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieContactImportsByFileImportId(fileImportId);
    }

    @Override
    public List<COBieContactImportSummary> getCOBieContactImportSummariesByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieContactImportSummariesByFileImportId(fileImportId);
    }

    @Override
    public List<COBieContactImportSummary> getCOBieContactImportSummariesByIdList(List<String> idList) {
        return cobieStagingManager.getCOBieContactImportSummariesByIdList(idList);
    }

    @Override
    public void saveCOBieContactImportSummary(COBieContactImportSummary cobieContactImportSummary) {
        cobieStagingManager.saveCOBieContactImportSummary(cobieContactImportSummary);
    }

    @Override
    public void deleteCOBieContactImports(List<String> cobieContactImportIds) {
        cobieStagingManager.deleteCOBieContactImports(cobieContactImportIds);
    }

    @Override
    public void updateCOBieContactErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieStagingManager.updateCOBieContactErrorMessageByIdList(cobieErrorMessageIdList);
    }

    // Facility
    @Override
    public List<COBieFacilityImport> getCOBieFacilityImportsByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieFacilityImportsByFileImportId(fileImportId);
    }

    // Floor
    @Override
    public List<COBieFloorImport> getCOBieFloorImportsByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieFloorImportsByFileImportId(fileImportId);
    }

    @Override
    public List<COBieFloorImportSummary> getCOBieFloorImportSummariesByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieFloorImportSummariesByFileImportId(fileImportId);
    }

    @Override
    public List<COBieFloorImportSummary> getCOBieFloorImportSummariesByIdList(List<String> idList) {
        return cobieStagingManager.getCOBieFloorImportSummariesByIdList(idList);
    }

    @Override
    public void saveCOBieFloorImportSummary(COBieFloorImportSummary cobieFloorImportSummary) {
        cobieStagingManager.saveCOBieFloorImportSummary(cobieFloorImportSummary);
    }

    @Override
    public void deleteCOBieFloorImports(List<String> cobieFloorImportIds) {
        cobieStagingManager.deleteCOBieFloorImports(cobieFloorImportIds);
    }

    @Override
    public void updateCOBieFloorErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieStagingManager.updateCOBieFloorErrorMessageByIdList(cobieErrorMessageIdList);
    }

    // Space
    @Override
    public List<COBieSpaceImport> getCOBieSpaceImportsByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieSpaceImportsByFileImportId(fileImportId);
    }

    @Override
    public List<COBieSpaceImportSummary> getCOBieSpaceImportSummariesByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieSpaceImportSummariesByFileImportId(fileImportId);
    }

    @Override
    public List<COBieSpaceImportSummary> getCOBieSpaceImportSummariesByIdList(List<String> idList) {
        return cobieStagingManager.getCOBieSpaceImportSummariesByIdList(idList);
    }

    @Override
    public void saveCOBieSpaceImportSummary(COBieSpaceImportSummary cobieSpaceImportSummary) {
        cobieStagingManager.saveCOBieSpaceImportSummary(cobieSpaceImportSummary);
    }

    @Override
    public void deleteCOBieSpaceImports(List<String> cobieSpaceImportIds) {
        cobieStagingManager.deleteCOBieSpaceImports(cobieSpaceImportIds);
    }

    @Override
    public void updateCOBieSpaceErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieStagingManager.updateCOBieSpaceErrorMessageByIdList(cobieErrorMessageIdList);
    }

    // Zone
    @Override
    public List<COBieZoneImport> getCOBieZoneImportsByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieZoneImportsByFileImportId(fileImportId);
    }

    @Override
    public List<COBieZoneImportSummary> getCOBieZoneImportSummariesByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieZoneImportSummariesByFileImportId(fileImportId);
    }

    @Override
    public List<COBieZoneImportSummary> getCOBieZoneImportSummariesByIdList(List<String> idList) {
        return cobieStagingManager.getCOBieZoneImportSummariesByIdList(idList);
    }

    @Override
    public void saveCOBieZoneImportSummary(COBieZoneImportSummary cobieZoneImportSummary) {
        cobieStagingManager.saveCOBieZoneImportSummary(cobieZoneImportSummary);
    }

    @Override
    public void deleteCOBieZoneImports(List<String> cobieZoneImportIds) {
        cobieStagingManager.deleteCOBieZoneImports(cobieZoneImportIds);
    }

    @Override
    public void updateCOBieZoneErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieStagingManager.updateCOBieZoneErrorMessageByIdList(cobieErrorMessageIdList);
    }

    // Type
    @Override
    public List<COBieTypeImport> getCOBieTypeImportsByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieTypeImportsByFileImportId(fileImportId);
    }

    @Override
    public void updateCOBieTypeErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieStagingManager.updateCOBieTypeErrorMessageByIdList(cobieErrorMessageIdList);
    }

    // Component
    @Override
    public List<COBieComponentImport> getCOBieComponentImportsByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieComponentImportsByFileImportId(fileImportId);
    }

    @Override
    public void updateCOBieComponentErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieStagingManager.updateCOBieComponentErrorMessageByIdList(cobieErrorMessageIdList);
    }

    // Equipment (Component + Type)
    @Override
    public List<COBieEquipmentImport> getCOBieEquipmentImportsByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieEquipmentImportsByFileImportId(fileImportId);
    }

    @Override
    public List<COBieEquipmentImport> getCOBieEquipmentImportsByIdList(List<COBieEquipmentImportIds> idList) {
        return cobieStagingManager.getCOBieEquipmentImportsByIdList(idList);
    }

    @Override
    public void saveCOBieEquipmentImport(COBieEquipmentImport cobieEquipmentImport, boolean needsValidated) {
        cobieStagingManager.saveCOBieEquipmentImport(cobieEquipmentImport, needsValidated);
    }

    @Override
    public void deleteCOBieEquipmentImports(List<COBieEquipmentImportIds> cobieEquipmentImportIds) {
        cobieStagingManager.deleteCOBieEquipmentImports(cobieEquipmentImportIds);
    }

    // Attribute
    @Override
    public List<COBieAttributeImport> getCOBieAttributeImportsByFileImportId(String fileImportId) {
        return cobieStagingManager.getCOBieAttributeImportsByFileImportId(fileImportId);
    }

    @Override
    public List<COBieAttributeImport> getCOBieAttributeImportsByIdList(List<String> idList) {
        return cobieStagingManager.getCOBieAttributeImportsByIdList(idList);
    }

    @Override
    public void saveCOBieAttributeImport(COBieAttributeImport cobieAttributeImport) {
        cobieStagingManager.saveCOBieAttributeImport(cobieAttributeImport);
    }

    @Override
    public void deleteCOBieAttributeImports(List<String> cobieAttributeImportIds) {
        cobieStagingManager.deleteCOBieAttributeImports(cobieAttributeImportIds);
    }

    @Override
    public void updateCOBieAttributeErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList) {
        cobieStagingManager.updateCOBieAttributeErrorMessageByIdList(cobieErrorMessageIdList);
    }

    @Override
    public ESearchEngine getCOBieSearchEngine() {
        return cobieStagingManager.getCOBieSearchEngine();
    }

    @Override
    public COBieFileExportData createNewFileExportDataRecord(String cobieFileExportId, String exportedByEmail,
            Date exportDate) {
        return cobieExportDataManager.createNewFileExportDataRecord(cobieFileExportId, exportedByEmail, exportDate);
    }

    @Override
    public COBieFileExportData setFacilityData(String cobieFileExportDataId, FacilityCOBieExportData facilityData) {
        return cobieExportDataManager.setFacilityData(cobieFileExportDataId, facilityData);
    }

    @Override
    public COBieFileExportData setSpaceDataList(String cobieFileExportDataId,
            List<SpaceCOBieExportData> spaceDataList) {
        return cobieExportDataManager.setSpaceDataList(cobieFileExportDataId, spaceDataList);
    }

    @Override
    public COBieFileExportData setFloorDataList(String cobieFileExportDataId,
            List<FloorCOBieExportData> floorDataList) {
        return cobieExportDataManager.setFloorDataList(cobieFileExportDataId, floorDataList);
    }

    @Override
    public COBieFileExportData setAssetData(String cobieFileExportDataId, AssetCOBieExportData assetData) {
        return cobieExportDataManager.setAssetData(cobieFileExportDataId, assetData);
    }

    @Override
    public COBieFileExportData setZoneDataList(String cobieFileExportDataId, List<ZoneCOBieExportData> zoneDataList) {
        return cobieExportDataManager.setZoneDataList(cobieFileExportDataId, zoneDataList);
    }

    @Override
    public COBieFileExportData setFacilityBusinessContactList(String cobieFileExportDataId,
            List<BusinessContact> facilityBusinessContactList) {
        return cobieExportDataManager.setFacilityBusinessContactList(cobieFileExportDataId,
                facilityBusinessContactList);
    }

    @Override
    public COBieFileExportData setDepartmentNameList(String cobieFileExportDataId, List<String> departmentNameList) {
        return cobieExportDataManager.setDepartmentNameList(cobieFileExportDataId, departmentNameList);
    }

    @Override
    public COBieFileExportData setServiceNameList(String cobieFileExportDataId, List<String> serviceNameList) {
        return cobieExportDataManager.setServiceNameList(cobieFileExportDataId, serviceNameList);
    }

    @Override
    public void deleteCOBieFileExportDataRecordById(String cobieFileExportDataId) {
        cobieExportDataManager.deleteCOBieFileExportDataRecordById(cobieFileExportDataId);
    }

    @Override
    public COBieFileExportData getCOBieFileExportDataById(String cobieFileExportDataId) {
        return cobieExportDataManager.getCOBieFileExportDataById(cobieFileExportDataId);
    }

    @Override
    public COBieProcessDataRequest addCOBieProcessDataRequest(COBieProcessDataRequest cobieProcessDataRequest) {
        return cobieProcessDataManager.addCOBieProcessDataRequest(cobieProcessDataRequest);
    }

    @Override
    public COBieFileExportData setSpaceCodeData(String cobieFileExportDataId) {
        return cobieExportDataManager.setSpaceCodeData(cobieFileExportDataId);
    }
}
