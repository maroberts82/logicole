package logicole.servers.workorder.business;

import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.SearchCriterion;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.workorder.ClassificationType;
import logicole.common.datamodels.workorder.ClassificationTypeRef;
import logicole.common.datamodels.workorder.PriorityGroup;
import logicole.common.datamodels.workorder.PriorityGroupRef;
import logicole.common.datamodels.workorder.WorkOrderType;
import logicole.common.datamodels.workorder.WorkOrderTypeRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.workorder.dao.ClassificationTypeDao;
import logicole.servers.workorder.dao.ConfigurationDao;
import logicole.servers.workorder.dao.PriorityGroupDao;
import logicole.servers.workorder.dao.WorkOrderTypeDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class BaseWorkOrderManager extends BaseManager {
    @Inject
    protected ConfigurationDao workOrderConfigurationDao;
    @Inject
    protected SearchHelper searchHelper;
    @Inject
    protected PriorityGroupDao priorityGroupDao;
    @Inject
    protected ClassificationTypeDao classificationTypeDao;
    @Inject
    protected WorkOrderTypeDao workOrderTypeDao;

    protected EMaintenanceDomain domain;

    static final String PRIORITY_GROUP_ROUTINE_NAME = "Routine";

    public String getConfigValue(String name) {
        Configuration config = workOrderConfigurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public SearchCriterion createSearchCriteriaForDomain(EMaintenanceDomain workOrderDomain) {
        SearchCriterion filterForMedicalEquipment = new SearchCriterion();
        filterForMedicalEquipment.propName = "workOrderDomain";
        filterForMedicalEquipment.propValues = new String[]{workOrderDomain.toString()};
        return filterForMedicalEquipment;
    }

    public void includeDomainInSearchCriteria(SearchInput searchInput, EMaintenanceDomain workOrderDomain) {
        if (searchInput.searchCriteria == null) {
            searchInput.searchCriteria = new ArrayList<>();
        }

        searchInput.searchCriteria.add(createSearchCriteriaForDomain(workOrderDomain));
    }

    public PriorityGroupRef getActivePriorityGroupRef(String name) {
        Optional<PriorityGroup> priorityGroupOptional = getActivePriorityGroups().stream().filter(type -> type.name.equals(name)).findFirst();
        if (priorityGroupOptional.isEmpty()) {
            throw new ApplicationException(String.format("'%s' Priority Group not found", name));
        }
        return priorityGroupOptional.get().getRef();
    }

    public WorkOrderTypeRef getActiveWorkOrderTypeRef(String name) {
        Optional<WorkOrderType> workOrderTypeOptional = getActiveWorkOrderTypes().stream().filter(type -> type.name.equals(name)).findFirst();
        if (workOrderTypeOptional.isEmpty()) {
            throw new ApplicationException(String.format("'%s' Work Order Type not found", name));
        }
        return workOrderTypeOptional.get().getRef();
    }

    public ClassificationTypeRef getActiveClassificationTypeRef(String name) {
        Optional<ClassificationType> classificationTypeOptional = getActiveClassificationTypes().stream().filter(type -> type.name.equals(name)).findFirst();
        if (classificationTypeOptional.isEmpty()) {
            throw new ApplicationException(String.format("'%s' Classification Type not found", name));
        }
        return classificationTypeOptional.get().getRef();
    }

    public List<PriorityGroup> getActivePriorityGroups() {
        return priorityGroupDao.getActivePriorityGroups(domain);
    }

    public PriorityGroup getPriorityGroupById(String id) {
        return priorityGroupDao.findById(id);
    }

    public PriorityGroup getPriorityGroupByName(String name) {
        return priorityGroupDao.findByNameIgnoreCase(name, domain);
    }

    public List<PriorityGroup> getHigherPriorityGroups(Integer priority) {
        return priorityGroupDao.getHigherPriorityGroups(priority, domain);
    }

    public List<PriorityGroup> getLowerPriorityGroups(Integer priority) {
        return priorityGroupDao.getLowerPriorityGroups(priority, domain);
    }

    public PriorityGroup addPriorityGroup(PriorityGroup priorityGroup) {
        priorityGroup.isActive = true;
        priorityGroup.workOrderDomain = domain;
        return priorityGroupDao.insert(priorityGroup);
    }

    public PriorityGroup updatePriorityGroup(PriorityGroup priorityGroup) {
        return priorityGroupDao.update(priorityGroup);
    }

    public void deletePriorityGroup(PriorityGroup priorityGroup) {
        priorityGroupDao.delete(priorityGroup);
    }

    public ClassificationType addClassificationType(ClassificationType classificationType) {
        classificationType.isActive = true;
        classificationType.workOrderDomain = domain;
        return classificationTypeDao.insert(classificationType);
    }

    public ClassificationType updateClassificationType(ClassificationType classificationType) {
        classificationType.isActive = true;
        return classificationTypeDao.update(classificationType);
    }

    public void deleteClassificationType(ClassificationType classificationType) {
        classificationTypeDao.delete(classificationType);
    }

    public List<ClassificationType> getActiveClassificationTypes() {
        return classificationTypeDao.getActiveClassificationTypes(domain);
    }

    public ClassificationType getClassificationTypeById(String id) {
        return classificationTypeDao.findById(id);
    }

    public ClassificationType getClassificationTypeByName(String name) {
        return classificationTypeDao.findByNameIgnoreCase(name, domain);
    }

    public List<WorkOrderType> getActiveWorkOrderTypes() {
        return workOrderTypeDao.getActiveWorkOrderTypes(domain);
    }

    public WorkOrderType updateWorkOrderType(WorkOrderType workOrderType) {
        workOrderType.isActive = true;
        return workOrderTypeDao.update(workOrderType);
    }

    public WorkOrderType createWorkOrderType(WorkOrderType workOrderType) {
        workOrderType.isActive = true;
        workOrderType.workOrderDomain = domain;
        return workOrderTypeDao.insert(workOrderType);
    }

    public boolean deleteWorkOrderType(String id) {
        workOrderTypeDao.deleteById(id);
        return true;
    }

    public WorkOrderType getWorkOrderTypeByName(String name) {
        return workOrderTypeDao.findByNameIgnoreCase(name, domain);
    }

    public WorkOrderType getWorkOrderTypeById(String id) {
        return workOrderTypeDao.findById(id);
    }
}