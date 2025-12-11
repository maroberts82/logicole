package logicole.apis.space;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.space.cobie.COBieExportRequest;
import logicole.common.datamodels.space.cobie.COBieExportStatus;
import logicole.common.datamodels.space.cobie.COBieImportRequest;
import logicole.common.datamodels.space.cobie.COBieImportStatus;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportData;
import logicole.common.datamodels.space.cobie.export.FacilityCOBieExportData;
import logicole.common.datamodels.space.cobie.export.FloorCOBieExportData;
import logicole.common.datamodels.space.cobie.export.SpaceCOBieExportData;
import logicole.common.datamodels.space.cobie.export.ZoneCOBieExportData;
import logicole.common.datamodels.space.cobie.COBieProcessDataRequest;
import logicole.common.datamodels.space.cobie.staging.*;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@Path("/cobie")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICOBieMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/addCOBieImportRequest")
    COBieImportStatus addCOBieImportRequest(COBieImportRequest cobieImportRequest);

    @GET
    @Path("/getMaxCOBieImportAttachmentSize")
    Integer getMaxCOBieImportAttachmentSize();

    @POST
    @Path("/addCOBieExportRequest")
    COBieExportStatus addCOBieExportRequest(COBieExportRequest cobieExportRequest) throws IOException;

    @GET
    @Path("/getCOBieFileImportById")
    COBieFileImport getCOBieFileImportById(@QueryParam("id") String id);

    @GET
    @Path("/getCOBieFileExportById")
    COBieFileExport getCOBieFileExportById(@QueryParam("id") String id);

    @POST
    @Path("/getCOBieFileImportSearchResults")
    SearchResult<COBieFileImport> getCOBieFileImportSearchResults(SearchInput searchInput);

    @POST
    @Path("/getCOBieFileExportSearchResults")
    SearchResult<COBieFileExport> getCOBieFileExportSearchResults(SearchInput searchInput);

    @GET
    @Path("/deleteCOBieImportFile")
    Boolean deleteCOBieImportFile(@QueryParam("id") String id);

    @GET
    @Path("/deleteCOBieExportFile")
    Boolean deleteCOBieExportFile(@QueryParam("id") String id);

    // Contact
    @GET
    @Path("/getCOBieContactImportsByFileImportId")
    List<COBieContactImport> getCOBieContactImportsByFileImportId(@QueryParam("fileImportId") String fileImportId);

    @GET
    @Path("/getCOBieContactImportSummariesByFileImportId")
    List<COBieContactImportSummary> getCOBieContactImportSummariesByFileImportId(@QueryParam("fileImportId") String fileImportId);

    @POST
    @Path("/getCOBieContactImportSummariesByIdList")
    List<COBieContactImportSummary> getCOBieContactImportSummariesByIdList(List<String> idList);

    @POST
    @Path("/saveCOBieContactImportSummary")
    void saveCOBieContactImportSummary(COBieContactImportSummary cobieContactImportSummary);

    @POST
    @Path("/deleteCOBieContactImports")
    void deleteCOBieContactImports(List<String> cobieContactImportIds);

    @POST
    @Path("/updateCOBieContactErrorMessageByIdList")
    void updateCOBieContactErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList);

    // Facility
    @GET
    @Path("/getCOBieFacilityImportsByFileImportId")
    List<COBieFacilityImport> getCOBieFacilityImportsByFileImportId(@QueryParam("fileImportId") String fileImportId);

    // Floor
    @GET
    @Path("/getCOBieFloorImportsByFileImportId")
    List<COBieFloorImport> getCOBieFloorImportsByFileImportId(@QueryParam("fileImportId") String fileImportId);

    @GET
    @Path("/getCOBieFloorImportSummariesByFileImportId")
    List<COBieFloorImportSummary> getCOBieFloorImportSummariesByFileImportId(@QueryParam("fileImportId") String fileImportId);

    @POST
    @Path("/getCOBieFloorImportSummariesByIdList")
    List<COBieFloorImportSummary> getCOBieFloorImportSummariesByIdList(List<String> idList);

    @POST
    @Path("/saveCOBieFloorImportSummary")
    void saveCOBieFloorImportSummary(COBieFloorImportSummary cobieFloorImportSummary);

    @POST
    @Path("/deleteCOBieFloorImports")
    void deleteCOBieFloorImports(List<String> cobieFloorImportIds);

    @POST
    @Path("/updateCOBieFloorErrorMessageByIdList")
    void updateCOBieFloorErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList);

    // Space
    @GET
    @Path("/getCOBieSpaceImportsByFileImportId")
    List<COBieSpaceImport> getCOBieSpaceImportsByFileImportId(@QueryParam("fileImportId") String fileImportId);

    @GET
    @Path("/getCOBieSpaceImportSummariesByFileImportId")
    List<COBieSpaceImportSummary> getCOBieSpaceImportSummariesByFileImportId(@QueryParam("fileImportId") String fileImportId);

    @POST
    @Path("/getCOBieSpaceImportSummariesByIdList")
    List<COBieSpaceImportSummary> getCOBieSpaceImportSummariesByIdList(List<String> idList);

    @POST
    @Path("/saveCOBieSpaceImportSummary")
    void saveCOBieSpaceImportSummary(COBieSpaceImportSummary cobieSpaceImportSummary);

    @POST
    @Path("/deleteCOBieSpaceImports")
    void deleteCOBieSpaceImports(List<String> cobieSpaceImportIds);

    @POST
    @Path("/updateCOBieSpaceErrorMessageByIdList")
    void updateCOBieSpaceErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList);

    // Zone
    @GET
    @Path("/getCOBieZoneImportsByFileImportId")
    List<COBieZoneImport> getCOBieZoneImportsByFileImportId(@QueryParam("fileImportId") String fileImportId);

    @GET
    @Path("/getCOBieZoneImportSummariesByFileImportId")
    List<COBieZoneImportSummary> getCOBieZoneImportSummariesByFileImportId(@QueryParam("fileImportId") String fileImportId);

    @POST
    @Path("/getCOBieZoneImportSummariesByIdList")
    List<COBieZoneImportSummary> getCOBieZoneImportSummariesByIdList(List<String> idList);

    @POST
    @Path("/saveCOBieZoneImportSummary")
    void saveCOBieZoneImportSummary(COBieZoneImportSummary cobieZoneImportSummary);

    @POST
    @Path("/deleteCOBieZoneImports")
    void deleteCOBieZoneImports(List<String> cobieZoneImportIds);

    @POST
    @Path("/updateCOBieZoneErrorMessageByIdList")
    void updateCOBieZoneErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList);

    // Type
    @GET
    @Path("/getCOBieTypeImportsByFileImportId")
    List<COBieTypeImport> getCOBieTypeImportsByFileImportId(@QueryParam("fileImportId") String fileImportId);

    @POST
    @Path("/updateCOBieTypeErrorMessageByIdList")
    void updateCOBieTypeErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList);

    // Component
    @GET
    @Path("/getCOBieComponentImportsByFileImportId")
    List<COBieComponentImport> getCOBieComponentImportsByFileImportId(@QueryParam("fileImportId") String fileImportId);

    @POST
    @Path("/updateCOBieComponentErrorMessageByIdList")
    void updateCOBieComponentErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList);

    // Equipment (Component + Type)
    @GET
    @Path("/getCOBieEquipmentImportsByFileImportId")
    List<COBieEquipmentImport> getCOBieEquipmentImportsByFileImportId(@QueryParam("fileImportId") String fileImportId);

    @POST
    @Path("/getCOBieEquipmentImportsByIdList")
    List<COBieEquipmentImport> getCOBieEquipmentImportsByIdList(List<COBieEquipmentImportIds> idList);

    @POST
    @Path("/saveCOBieEquipmentImport")
    void saveCOBieEquipmentImport(COBieEquipmentImport cobieEquipmentImport, @QueryParam("needsValidated") boolean needsValidated);

    @POST
    @Path("/deleteCOBieEquipmentImports")
    void deleteCOBieEquipmentImports(List<COBieEquipmentImportIds> cobieEquipmentImportIds);

    // Attribute
    @GET
    @Path("/getCOBieAttributeImportsByFileImportId")
    List<COBieAttributeImport> getCOBieAttributeImportsByFileImportId(@QueryParam("fileImportId") String fileImportId);

    @POST
    @Path("/getCOBieAttributeImportsByIdList")
    List<COBieAttributeImport> getCOBieAttributeImportsByIdList(List<String> idList);

    @GET
    @Path("getCOBieSearchEngine")
    ESearchEngine getCOBieSearchEngine();

    @POST
    @Path("/saveCOBieAttributeImport")
    void saveCOBieAttributeImport(COBieAttributeImport cobieAttributeImport);

    @POST
    @Path("/deleteCOBieAttributeImports")
    void deleteCOBieAttributeImports(List<String> cobieAttributeImportIds);

    @POST
    @Path("/updateCOBieAttributeErrorMessageByIdList")
    void updateCOBieAttributeErrorMessageByIdList(COBieErrorMessageIdList cobieErrorMessageIdList);

    @GET
    @Path("/createNewFileExportDataRecord")
    COBieFileExportData createNewFileExportDataRecord(@QueryParam("cobieFileExportId") String cobieFileExportId,
            @QueryParam("exportedByEmail") String exportedByEmail, @QueryParam("exportDate") Date exportDate);

    @GET
    @Path("/getCOBieFileExportDataById")
    COBieFileExportData getCOBieFileExportDataById(@QueryParam("cobieFileExportDataId") String cobieFileExportDataId);

    @POST
    @Path("/setFacilityData")
    COBieFileExportData setFacilityData(@QueryParam("cobieFileExportDataId") String cobieFileExportDataId,
            FacilityCOBieExportData facilityData);

    @POST
    @Path("/setSpaceDataList")
    COBieFileExportData setSpaceDataList(@QueryParam("cobieFileExportDataId") String cobieFileExportDataId,
            List<SpaceCOBieExportData> spaceDataList);

    @POST
    @Path("/setFloorDataList")
    COBieFileExportData setFloorDataList(@QueryParam("cobieFileExportDataId") String cobieFileExportDataId,
            List<FloorCOBieExportData> floorDataList);

    @POST
    @Path("/setAssetData")
    COBieFileExportData setAssetData(@QueryParam("cobieFileExportDataId") String cobieFileExportDataId,
            AssetCOBieExportData assetDataList);

    @POST
    @Path("/setZoneDataList")
    COBieFileExportData setZoneDataList(@QueryParam("cobieFileExportDataId") String cobieFileExportDataId,
            List<ZoneCOBieExportData> zoneDataList);

    @POST
    @Path("/setFacilityBusinessContactList")
    COBieFileExportData setFacilityBusinessContactList(
            @QueryParam("cobieFileExportDataId") String cobieFileExportDataId,
            List<BusinessContact> facilityBusinessContactList);

    @POST
    @Path("/setDepartmentNameList")
    COBieFileExportData setDepartmentNameList(@QueryParam("cobieFileExportDataId") String cobieFileExportDataId,
            List<String> departmentNameList);

    @POST
    @Path("/setServiceNameList")
    COBieFileExportData setServiceNameList(@QueryParam("cobieFileExportDataId") String cobieFileExportDataId,
            List<String> serviceNameList);

    @GET
    @Path("/deleteCOBieFileExportDataRecordById")
    void deleteCOBieFileExportDataRecordById(@QueryParam("cobieFileExportDataId") String cobieFileExportDataId);

    @POST
    @Path("/addCOBieProcessDataRequest")
	COBieProcessDataRequest addCOBieProcessDataRequest(COBieProcessDataRequest cobieProcessDataRequest);

    @GET
    @Path("/setSpaceCodeData")
    COBieFileExportData setSpaceCodeData(@QueryParam("cobieFileExportDataId") String cobieFileExportDataId);
}
