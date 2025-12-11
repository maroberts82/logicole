package logicole.servers.workorder;

import logicole.apis.workorder.IMedicalEquipmentWorkOrderMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Configuration;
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
import logicole.common.servers.servers.Microservice;
import logicole.servers.workorder.business.MedicalEquipmentWorkOrderManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class MedicalEquipmentWorkOrderMicroservice extends Microservice implements IMedicalEquipmentWorkOrderMicroserviceApi {
    @Inject
    private MedicalEquipmentWorkOrderManager medicalEquipmentWorkOrderManager;

    public MedicalEquipmentWorkOrderMicroservice() {
        super("Medical Work Order");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        this.manager = medicalEquipmentWorkOrderManager;
    }

    @Override
    public WorkOrder findById(String id) {
        return medicalEquipmentWorkOrderManager.findById(id);
    }

    @Override
    public SearchResult<WorkOrder> getWorkOrderSearchResults(SearchInput searchInput) {
        return medicalEquipmentWorkOrderManager.getWorkOrderSearchResults(searchInput);
    }

    @Override
    public ESearchEngine getSearchEngine() {
        return medicalEquipmentWorkOrderManager.getSearchEngine();
    }

    @Override
    public List<Configuration> getAllConfigurations() {
        return null; // TODO
    }

    @Override
    public Configuration addUpdateConfiguration(Configuration configuration) {
        return null; // TODO
    }

    @Override
    public Configuration getConfiguration(String id) {
        return null; // TODO
    }

    @Override
    public Configuration getConfigurationByName(String name) {
        return null; // TODO
    }

    @Override
    public WorkOrder createWorkOrderFromMedicalEquipmentGain(Asset medicalEquipment) {
        return medicalEquipmentWorkOrderManager.createWorkOrderFromMedicalEquipmentGain(medicalEquipment);
    }

    @Override
    public MedicalEquipmentWorkOrderDashboardInfo getWorkOrderDashboardStats() {
        return medicalEquipmentWorkOrderManager.getWorkOrderDashboardStats();
    }

    @Override
    public WorkOrder addNote(String id, Note note) {
        return medicalEquipmentWorkOrderManager.addNote(id, note);
    }

    @Override
    public WorkOrder saveNote(String id, Note note) {
        return medicalEquipmentWorkOrderManager.saveNote(id, note);
    }

    @Override
    public WorkOrder removeNote(String id, Note note) {
        return medicalEquipmentWorkOrderManager.removeNote(id, note);
    }

    @Override
    public Attachment saveAttachment(String id, Attachment attachmentToSave) {
        return medicalEquipmentWorkOrderManager.saveAttachment(id, attachmentToSave);
    }

    @Override
    public List<Attachment> removeAttachment(String id, String fileId) {
        return medicalEquipmentWorkOrderManager.removeAttachment(id, fileId);
    }

    @Override
    public List<WorkOrderType> getWorkOrderTypes() {
        return medicalEquipmentWorkOrderManager.getActiveWorkOrderTypes();
    }

    @Override
    public List<WorkOrderType> getUnscheduledWorkOrderTypes() {
        return medicalEquipmentWorkOrderManager.getUnscheduledWorkOrderTypes();
    }

    @Override
    public List<WorkOrderType> getScheduledWorkOrderTypes() {
        return medicalEquipmentWorkOrderManager.getScheduledWorkOrderTypes();
    }

    @Override
    public List<PriorityGroup> getPriorityGroups() {
        return medicalEquipmentWorkOrderManager.getActivePriorityGroups();
    }

    @Override
    public WorkOrder saveGeneralInformation(WorkOrder workOrder) {
        return medicalEquipmentWorkOrderManager.saveGeneralInformation(workOrder);
    }

    @Override
    public WorkOrderSavePersonnelWrapper savePersonnel(WorkOrder workOrder) {
        return medicalEquipmentWorkOrderManager.savePersonnel(workOrder);
    }

    @Override
    public boolean isWorkOrderCurrentlyAssigned(final WorkOrder workOrder) {
        return medicalEquipmentWorkOrderManager.isWorkOrderCurrentlyAssigned(workOrder);
    }

    @Override
    public boolean isWorkOrderOnHold(final WorkOrder workOrder) {
        return medicalEquipmentWorkOrderManager.isWorkOrderOnHold(workOrder);
    }

    @Override
    public WorkOrder saveServiceInformation(WorkOrder workOrder) {
        return medicalEquipmentWorkOrderManager.saveServiceInformation(workOrder);
    }

    @Override
    public WorkOrder createWorkOrder(WorkOrder workOrder) {
        return medicalEquipmentWorkOrderManager.createWorkOrder(workOrder);
    }

    @Override
    public List<WorkOrder> getOpenWorkOrders(String customerId, String ecn) {
        return medicalEquipmentWorkOrderManager.getOpenWorkOrders(customerId, ecn);
    }

}
