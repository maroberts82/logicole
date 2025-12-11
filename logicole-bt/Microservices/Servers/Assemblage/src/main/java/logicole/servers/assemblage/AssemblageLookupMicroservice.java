package logicole.servers.assemblage;

import logicole.apis.assemblage.IAssemblageLookupMicroserviceApi;
import logicole.common.datamodels.assemblage.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.assemblage.business.AssemblageLookupManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class AssemblageLookupMicroservice extends Microservice implements IAssemblageLookupMicroserviceApi {

    @Inject
    private AssemblageLookupManager assemblageLookupManager;

    public AssemblageLookupMicroservice() {
        super("Assemblage Lookup");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = assemblageLookupManager;
    }

    @Override
    public List<CommingledCode> getCommingledCodes(OrganizationRef currentNodRef) {
        return assemblageLookupManager.getCommingledCodes(currentNodRef);
    }

    @Override
    public List<CommingledCode> createCommingledCode(CommingledCode commingledCode) {
        assemblageLookupManager.createCommingledCode(commingledCode);
        return assemblageLookupManager.getCommingledCodes(commingledCode.managedByNodeRef);
    }

    @Override
    public List<CommingledCode> updateCommingledCode(CommingledCode commingledCode) {
        assemblageLookupManager.updateCommingledCode(commingledCode);
        return assemblageLookupManager.getCommingledCodes(commingledCode.managedByNodeRef);
    }

    @Override
    public List<CommingledCode> deleteCommingledCode(CommingledCode commingledCode) {
        assemblageLookupManager.deleteCommingledCode(commingledCode);
        return assemblageLookupManager.getCommingledCodes(commingledCode.managedByNodeRef);
    }

    @Override
    public List<CriticalCode> getCriticalCodes(OrganizationRef currentNodRef) {
        return assemblageLookupManager.getCriticalCodes(currentNodRef);
    }

    @Override
    public List<CriticalCode> createCriticalCode(CriticalCode criticalCode) {
        assemblageLookupManager.createCriticalCode(criticalCode);
        return assemblageLookupManager.getCriticalCodes(criticalCode.managedByNodeRef);
    }

    @Override
    public List<CriticalCode> updateCriticalCode(CriticalCode criticalCode) {
        assemblageLookupManager.updateCriticalCode(criticalCode);
        return assemblageLookupManager.getCriticalCodes(criticalCode.managedByNodeRef);
    }

    @Override
    public List<CriticalCode> deleteCriticalCode(CriticalCode criticalCode) {
        assemblageLookupManager.deleteCriticalCode(criticalCode);
        return assemblageLookupManager.getCriticalCodes(criticalCode.managedByNodeRef);
    }

    @Override
    public List<DeferredCode> getDeferredCodes(OrganizationRef currentNodRef) {
        return assemblageLookupManager.getDeferredCodes(currentNodRef);
    }

    @Override
    public List<DeferredCode> createDeferredCode(DeferredCode deferredCode) {
        assemblageLookupManager.createDeferredCode(deferredCode);
        return assemblageLookupManager.getDeferredCodes(deferredCode.managedByNodeRef);
    }

    @Override
    public List<DeferredCode> updateDeferredCode(DeferredCode deferredCode) {
        assemblageLookupManager.updateDeferredCode(deferredCode);
        return assemblageLookupManager.getDeferredCodes(deferredCode.managedByNodeRef);
    }

    @Override
    public List<DeferredCode> deleteDeferredCode(DeferredCode deferredCode) {
        assemblageLookupManager.deleteDeferredCode(deferredCode);
        return assemblageLookupManager.getDeferredCodes(deferredCode.managedByNodeRef);
    }

    @Override
    public List<OperationalStatus> getOperationalStatuses() {
        return assemblageLookupManager.getOperationalStatuses();
    }

    @Override
    public List<EquipmentReportingCode> getEquipmentReportingCodes() {
        return assemblageLookupManager.getEquipmentReportingCodes();
    }

    @Override
    public List<Scope> getScopes() {
        return assemblageLookupManager.getScopes();
    }

    @Override
    public List<Managed> getManaged() {
        return assemblageLookupManager.getManaged();
    }

    @Override
    public List<Customer> getCustomers() {
        return assemblageLookupManager.getCustomers();
    }

    @Override
    public List<ExpenseCenter> getExpenseCenters() {
        return assemblageLookupManager.getExpenseCenters();
    }

    @Override
    public List<EquipmentReportingCode> getEquipmentReportingCodesAll(OrganizationRef currentNodRef) {
        return assemblageLookupManager.getEquipmentReportingCodesAll(currentNodRef);
}

    @Override
    public EquipmentReportingCode getEquipmentReportingCodeByCode(String equipmentReportingCode) {
        return assemblageLookupManager.getEquipmentReportingCodeByCode(equipmentReportingCode);
    }

    @Override
    public List<EquipmentReportingCode> createEquipmentReportingCode(EquipmentReportingCode equipmentReportingCode) {
        assemblageLookupManager.createEquipmentReportingCode(equipmentReportingCode);
        return assemblageLookupManager.getEquipmentReportingCodesAll(equipmentReportingCode.managedByNodeRef);
    }

    @Override
    public List<EquipmentReportingCode> updateEquipmentReportingCode(EquipmentReportingCode equipmentReportingCode) {
        assemblageLookupManager.updateEquipmentReportingCode(equipmentReportingCode);
        return assemblageLookupManager.getEquipmentReportingCodesAll(equipmentReportingCode.managedByNodeRef);
    }

    @Override
    public List<EquipmentReportingCode> deleteEquipmentReportingCode(EquipmentReportingCode equipmentReportingCode) {
        assemblageLookupManager.deleteEquipmentReportingCode(equipmentReportingCode);
        return assemblageLookupManager.getEquipmentReportingCodesAll(equipmentReportingCode.managedByNodeRef);
    }

    @Override
    public AssociatedOrganization getAssociatedOrganizationByCode(String associatedOrganizationCode) {
        return assemblageLookupManager.getAssociatedOrganizationByCode(associatedOrganizationCode);
    }

    @Override
    public List<AssociatedOrganizationRef> getAssociatedOrganizationRefs() {
        return assemblageLookupManager.getAssociatedOrganizations().stream().map(AssociatedOrganization::getRef).collect(Collectors.toList());
    }

    @Override
    public List<Priority> getPriorityOptions() {
        return assemblageLookupManager.getPriorityOptions();
    }

    @Override
    public List<Shipper> getShipperOptions() {
        return assemblageLookupManager.getShipperOptions();
    }

    @Override
    public List<Status> getStatusOptions() {
        return assemblageLookupManager.getStatusOptions();
    }

    @Override
    public List<Capability> getCapabilityOptions() {
        return assemblageLookupManager.getCapabilityOptions();
    }

    @Override
    public List<RoleOfCare> getRoleOfCareOptions() {
        return assemblageLookupManager.getRoleOfCareOptions();
    }

    @Override
        public List<AssemblageType> getAssemblageTypeOptions() {
        return assemblageLookupManager.getAssemblageTypeOptions();
    }

    @Override
    public List<PackType> getPackTypeOptions() {
        return assemblageLookupManager.getPackTypeOptions();
    }
}
