package logicole.gateway.services.equipment;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.gateway.services.dmlss.EquipmentRecordPullServerRequest;
import logicole.common.datamodels.ehr.equipment.EhrEquipmentSynchronizationSearchResult;
import logicole.common.datamodels.equipment.record.*;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.rest.ExternalRestApi;

import java.io.IOException;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.*;

@Api(tags = {"EquipmentRecord"})
@ApplicationScoped
@Path("/equipment")
public class EquipmentRecordRestApi extends ExternalRestApi<EquipmentRecordService> {

    @POST
    @Path("/getDmlssEquipmentRecordESResults")
    public String getDmlssEquipmentRecordESResults(SearchInputEquipmentRecord searchInputEquipmentRecord) throws IOException, ApplicationException {
        return service.getDmlssEquipmentRecordESResults(searchInputEquipmentRecord);
    }

    @GET
    @Path("/getDmlssEquipmentRecord")
    public EquipmentRecord getDmlssEquipmentRecord(@QueryParam("dodaac") String dodaac, @QueryParam("meId") int meId) {
        return service.getDmlssEquipmentRecord(dodaac, meId);
    }

    @GET
    @Path("/getDmlssEquipRecordDashboardStats")
    public EquipRecordDashboardInfo getDmlssEquipRecordDashboardStats() {
        return service.getDmlssEquipRecordDashboardStats();
    }

    @GET
    @Path("/getDmlssEquipmentByEntProdId")
    public List<EquipmentRecord> getDmlssEquipmentByEntProdId(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier) {
        return service.getDmlssEquipmentByEntProdId(enterpriseProductIdentifier);
    }

    @GET
    @Path("/getById")
    public EquipmentRecord findById(@QueryParam("id") String id) {
        return service.findById(id);
    }

    @POST
    @Path("/addRecords")
    public List<EquipmentRecord> addRecords(List<EquipmentRecord> recordsToAdd) {
        return service.addRecords(recordsToAdd);
    }

    @POST
    @Path("/updateRecord")
    public EquipmentRecord updateRecord(EquipmentRecord recordToUpdate) {
        return service.updateRecord(recordToUpdate);
    }

    @GET
    @Path("/searchDmlssEquipmentRecords")
    public EhrEquipmentSynchronizationSearchResult searchDmlssEquipmentRecords(@QueryParam("siteOrgId") String siteOrgId,
                                                                               @QueryParam("customerOrgId") String customerOrgId,
                                                                               @QueryParam("enterpriseProductIdentifierFilter") String enterpriseProductIdentifierFilter,
                                                                               @QueryParam("descriptionFilter") String descriptionFilter,
                                                                               @QueryParam("manufacturerFilter") String manufacturerFilter,
                                                                               @QueryParam("modelNumberFilter") String modelNumberFilter) {
        return service.searchDmlssEquipmentRecords(siteOrgId, customerOrgId, enterpriseProductIdentifierFilter, descriptionFilter
                , manufacturerFilter, modelNumberFilter);

    }

    @POST
    @Path("/processEquipmentRecordMessage")
    public EquipmentRecord processEquipmentRecordMessage(EquipmentRecord equipmentRecord) {
        service.processEquipmentRecordMessage(equipmentRecord);
        return equipmentRecord;
    }

    @POST
    @Path("/equipmentTest")
    public EquipmentRecord equipmentTest(EquipmentRecord equipmentRecord) {
        return equipmentRecord;
    }

    @POST
    @Path("/deserializeEquipmentRecord")
    public EquipmentRecord deserializeEquipmentRecord(EquipmentRecord equipmentRecordMessage) throws IOException {
        return service.deserializeEquipmentRecord(equipmentRecordMessage);
    }

    @POST
    @Path("/loadDmlssEquipmentRecordData")
    @ApiOperation(value="load all the Updated Equipment Record table records from DMLSS ")
    public List<EquipmentRecord> loadDmlssEquipmentRecordData(EquipmentRecordPullServerRequest equipmentRecordPullServerRequest) {
        return service.loadDmlssEquipmentRecordData(equipmentRecordPullServerRequest);
    }

}
