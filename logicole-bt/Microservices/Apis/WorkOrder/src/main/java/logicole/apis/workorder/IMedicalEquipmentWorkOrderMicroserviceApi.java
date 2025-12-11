package logicole.apis.workorder;

import logicole.common.api.IConfigurationMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.workorder.MedicalEquipmentWorkOrderDashboardInfo;
import logicole.common.datamodels.workorder.PriorityGroup;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderSavePersonnelWrapper;
import logicole.common.datamodels.workorder.WorkOrderType;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/medicalEquipmentWorkOrder")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IMedicalEquipmentWorkOrderMicroserviceApi extends IConfigurationMicroserviceApi {

    @GET
    @Path("/findById")
    WorkOrder findById(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/getWorkOrderSearchResults")
    SearchResult<WorkOrder> getWorkOrderSearchResults(SearchInput searchInput);

    @GET
    @Path("/getSearchEngine")
    ESearchEngine getSearchEngine();

    @POST
    @Path("/createWorkOrderFromMedicalEquipmentGain")
    WorkOrder createWorkOrderFromMedicalEquipmentGain(Asset medicalEquipment);

    @GET
    @Path("/getWorkOrderDashboardStats")
    MedicalEquipmentWorkOrderDashboardInfo getWorkOrderDashboardStats();

    @POST
    @Path("/addNote")
    WorkOrder addNote(@NotNull @QueryParam("id") String id, Note note);

    @POST
    @Path("/saveNote")
    WorkOrder saveNote(@NotNull @QueryParam("id") String id, Note note);

    @POST
    @Path("/removeNote")
    WorkOrder removeNote(@NotNull @QueryParam("id") String id, Note note);

    @POST
    @Path("/saveAttachment")
    Attachment saveAttachment(@NotNull @QueryParam("id") String id, Attachment attachmentToSave);

    @GET
    @Path("/removeAttachment")
    List<Attachment> removeAttachment(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("fileId") String fileId);

    @GET
    @Path("/getWorkOrderTypes")
    List<WorkOrderType> getWorkOrderTypes();

    @GET
    @Path("/getUnscheduledWorkOrderTypes")
    List<WorkOrderType> getUnscheduledWorkOrderTypes();

    @GET
    @Path("/getScheduledWorkOrderTypes")
    List<WorkOrderType> getScheduledWorkOrderTypes();

    @GET
    @Path("/getPriorityGroups")
    List<PriorityGroup> getPriorityGroups();

    @POST
    @Path("/saveGeneralInformation")
    WorkOrder saveGeneralInformation(@NotNull WorkOrder workOrder);

    @POST
    @Path("/savePersonnel")
    WorkOrderSavePersonnelWrapper savePersonnel(@NotNull WorkOrder workOrder);

    @POST
    @Path("/saveServiceInformation")
    WorkOrder saveServiceInformation(@NotNull WorkOrder workOrder);

    @POST
    @Path("/createWorkOrder")
    WorkOrder createWorkOrder(@NotNull WorkOrder workOrder);

    @GET
    @Path("/getOpenWorkOrders")
    List<WorkOrder> getOpenWorkOrders(@QueryParam("customerId") String customerId, @QueryParam("ecn") String ecn);

    @POST
    @Path("/isWorkOrderCurrentlyAssigned")
    boolean isWorkOrderCurrentlyAssigned(final WorkOrder workOrder);

    @POST
    @Path("/isWorkOrderOnHold")
    boolean isWorkOrderOnHold(final WorkOrder workOrder);

}
