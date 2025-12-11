package logicole.servers.assemblage.business;

import logicole.common.datamodels.assemblage.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;

import logicole.common.servers.business.BaseManager;
import logicole.servers.assemblage.dao.*;


import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class AssemblageLookupManager extends BaseManager{

    @Inject
    private CommingledCodeDao commingledCodeDao;
    @Inject
    private CriticalCodeDao criticalCodeDao;
    @Inject
    private DeferredCodeDao deferredCodeDao;
    @Inject
    private OperationalStatusDao operationalStatusDao;
    @Inject
    private EquipmentReportingCodeDao equipmentReportingCodeDao;
    @Inject
    private ScopeDao scopeDao;
    @Inject
    private ManagedDao managedDao;
    @Inject
    private CustomerDao customerDao;
    @Inject
    private ExpenseCenterDao expenseCenterDao;
    @Inject
    private AssociatedOrganizationDao associatedOrganizationDao;
    @Inject
    private PriorityDao priorityDao;
    @Inject
    private ShipperDao shipperDao;
    @Inject
    private StatusDao statusDao;
    @Inject
    private RoleOfCareDao roleOfCareDao;
    @Inject
    private CapabilityDao capabilityDao;
    @Inject
    private AssemblageTypeDao assemblageTypeDao;
    @Inject
    private PackTypeDao packTypeDao;

    private OrganizationRef currentNodeRef;

    public List<CommingledCode> getCommingledCodes(OrganizationRef currentNodRef) {
        currentNodeRef = currentNodRef;
        return commingledCodeDao.getAllCommingledCodesInScope(currentNodRef);
    }

    public void createCommingledCode(CommingledCode commingledCode) {
        validateCommingledCode(commingledCode);
        commingledCodeDao.insert(commingledCode, true);
    }

    public CommingledCode updateCommingledCode(CommingledCode commingledCode) {
        validateCommingledCode(commingledCode);
        return commingledCodeDao.update(commingledCode);
    }

    public void deleteCommingledCode(CommingledCode commingledCode) {
        commingledCodeDao.delete(commingledCode);
    }

    public List<CriticalCode> getCriticalCodes(OrganizationRef currentNodRef) {
        currentNodeRef = currentNodRef;
        return criticalCodeDao.getAllCriticalCodesInScope(currentNodRef);
    }

    public void createCriticalCode(CriticalCode criticalCode) {
        validateCriticalCode(criticalCode);
        criticalCodeDao.insert(criticalCode, true);
    }

    public CriticalCode updateCriticalCode(CriticalCode criticalCode) {
        validateCriticalCode(criticalCode);
        return criticalCodeDao.update(criticalCode);
    }

    public void deleteCriticalCode(CriticalCode criticalCode) {
        criticalCodeDao.delete(criticalCode);
    }

    public List<DeferredCode> getDeferredCodes(OrganizationRef currentNodRef) {
        currentNodeRef = currentNodRef;
        return deferredCodeDao.getAllDeferredCodesInScope(currentNodRef);
    }

    public void createDeferredCode(DeferredCode deferredCode) {
        validateDeferredCode(deferredCode);
        deferredCodeDao.insert(deferredCode, true);
    }

    public DeferredCode updateDeferredCode(DeferredCode deferredCode) {
        validateDeferredCode(deferredCode);
        return deferredCodeDao.update(deferredCode);
    }

    public void deleteDeferredCode(DeferredCode deferredCode) {
        deferredCodeDao.delete(deferredCode);
    }

    public void validateDeferredCode(DeferredCode deferredCode) {
        if(StringUtil.isBlankOrNull(deferredCode.code)) {
            throw new ApplicationException("Deferred Code is required.");
        }
        else {
            getDeferredCodes(currentNodeRef).forEach(c -> {
                if (StringUtil.safeEqualsIgnoreCase(c.code.toLowerCase(), deferredCode.code.toLowerCase()) &&
                StringUtil.safeEqualsIgnoreCase(c.description.toLowerCase(), deferredCode.description.toLowerCase())) {
                    throw new ApplicationException("Deferred Code already exists.");
                }
            });
        }
    }

    public void validateCriticalCode(CriticalCode criticalCode) {
        if(StringUtil.isBlankOrNull(criticalCode.code)) {
            throw new ApplicationException("Critical Code is required.");
        }
        else {
            getCriticalCodes(currentNodeRef).forEach(c -> {
                if (StringUtil.safeEqualsIgnoreCase(c.code.toLowerCase(), criticalCode.code.toLowerCase()) &&
                StringUtil.safeEqualsIgnoreCase(c.description.toLowerCase(), criticalCode.description.toLowerCase())) {
                    throw new ApplicationException("Critical Code already exists.");
                }
            });
        }
    }

    public void validateCommingledCode(CommingledCode commingledCode) {
        if(StringUtil.isBlankOrNull(commingledCode.code)) {
            throw new ApplicationException("Commingled Code is required.");
        }
        else {
            getCommingledCodes(currentNodeRef).forEach(c -> {
                if (StringUtil.safeEqualsIgnoreCase(c.code.toLowerCase(), commingledCode.code.toLowerCase()) &&
                        StringUtil.safeEqualsIgnoreCase(c.description.toLowerCase(), commingledCode.description.toLowerCase())) {
                    throw new ApplicationException("Commingled Code already exists.");
                }
            });
        }
    }

    public List<OperationalStatus> getOperationalStatuses() {
        return operationalStatusDao.getOperationalStatuses();
    }

    public List<EquipmentReportingCode> getEquipmentReportingCodes() {
        return equipmentReportingCodeDao.getEquipmentReportingCodes();
    }

    public List<Scope> getScopes() {
        return scopeDao.getScopes();
    }

    public List<Managed> getManaged() {
        return managedDao.getManaged();
    }

    public List<Customer> getCustomers() {
        return customerDao.getCustomers();
    }

    public List<ExpenseCenter> getExpenseCenters() {
        return expenseCenterDao.getExpenseCenters();
    }

    public List<EquipmentReportingCode> getEquipmentReportingCodesAll(OrganizationRef currentNodRef) {
        currentNodeRef = currentNodRef;
        return equipmentReportingCodeDao.getAllEquipmentReportingCodesInScope(currentNodRef);
    }

    public EquipmentReportingCode getEquipmentReportingCodeByCode(String equipmentReportingCode) {
        return equipmentReportingCodeDao.getEquipmentReportingCodeByCode(equipmentReportingCode);
    }

    public void createEquipmentReportingCode(EquipmentReportingCode equipmentReportingCode) {
        validateEquipmentReportingCode(equipmentReportingCode);
        equipmentReportingCodeDao.insert(equipmentReportingCode, true);
    }

    public EquipmentReportingCode updateEquipmentReportingCode(EquipmentReportingCode equipmentReportingCode) {
        validateEquipmentReportingCode(equipmentReportingCode);
        return equipmentReportingCodeDao.update(equipmentReportingCode);
    }

    public void deleteEquipmentReportingCode(EquipmentReportingCode equipmentReportingCode) {
        equipmentReportingCodeDao.delete(equipmentReportingCode);
    }

    public void validateEquipmentReportingCode(EquipmentReportingCode equipmentReportingCode) {
        if(StringUtil.isBlankOrNull(equipmentReportingCode.code)) {
            throw new ApplicationException("Equipment Readiness Code is required.");
        }
        else {
            getEquipmentReportingCodesAll(currentNodeRef).forEach(c -> {
                if (StringUtil.safeEqualsIgnoreCase(c.code.toLowerCase(), equipmentReportingCode.code.toLowerCase()) &&
                        StringUtil.safeEqualsIgnoreCase(c.text.toLowerCase(), equipmentReportingCode.text.toLowerCase())) {
                    throw new ApplicationException("Equipment Readiness Code already exists.");
                }
            });
        }
    }

    public AssociatedOrganization getAssociatedOrganizationByCode(String associatedOrganizationCode) {
        return associatedOrganizationDao.getAssociatedOrganizationByCode(associatedOrganizationCode);
    }

    public List<AssociatedOrganization> getAssociatedOrganizations() {
        return associatedOrganizationDao.getAssociatedOrganizations();
    }

    public List<Priority> getPriorityOptions() {
        return priorityDao.getPriorityOptions();
    }

    public List<Shipper> getShipperOptions() {
        return shipperDao.getShipperOptions();
    }

    public List<Status> getStatusOptions() {
        return statusDao.getStatusOptions();
    }

    public List<Capability> getCapabilityOptions() {
        return capabilityDao.getCapabilityOptions();
    }

    public List<RoleOfCare> getRoleOfCareOptions() {
        return roleOfCareDao.getRoleOfCareOptions();
    }

    public List<AssemblageType> getAssemblageTypeOptions() {
        return assemblageTypeDao.getAssemblageTypeOptions();
    }

    public List<PackType> getPackTypeOptions() {
        return packTypeDao.getPackTypeOptions();
    }
}
