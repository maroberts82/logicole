package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.maintenance.procedure.EProcedureType;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.asset.maintenance.procedure.Resource;
import logicole.common.datamodels.asset.maintenance.procedure.ToolsAndMaterial;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.EQaQcInspectionMethod;
import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realpropertysection.Section;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.user.EPhoneNumberType;
import logicole.common.datamodels.user.PhoneNumber;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.PriorityGroup;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.asset.AssetMaintenanceProcedureService;
import logicole.gateway.services.asset.AssetScheduleService;
import logicole.gateway.services.asset.AssetService;
import logicole.gateway.services.realproperty.FacilityService;
import logicole.gateway.services.realpropertysection.SectionService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
@Named("AssetWorkOrderOpenProcessor")
public class AssetWorkOrderOpenProcessor extends AssetWorkOrderProcessor {

    @Inject
    private AssetScheduleService assetScheduleService;
    @Inject
    private AssetService assetService;
    @Inject
    private FacilityService facilityService;
    @Inject
    private AssetMaintenanceProcedureService assetMaintenanceProcedureService;
    @Inject
    private SectionService sectionService;
    @Inject
    private DateUtil dateUtil;

    @Override
    public void process(WorkflowState state, WorkOrder workOrder, UserProfile profile, String action) {
        Schedule schedule = assetScheduleService.findScheduleById(workOrder.scheduleRef.getId());

        List<Asset> assets = new ArrayList<>();
        Asset firstAsset = null;

        if (null != schedule.assetGroupRef && !StringUtil.isEmptyOrNull(schedule.assetGroupRef.getId())) {
            assets = assetService.getAssetsByGroupId(schedule.assetGroupRef.id);
            workOrder.assetGroupRef = schedule.assetGroupRef;
            addParentManagedAssets(schedule, assets);
        } else if (!ListUtil.isEmpty(schedule.assetRefs)) {
            assets = assetService.getAssetsByAssetIds(schedule.assetRefs.stream().map(AssetRef::getId).collect(Collectors.toList()));
        }

        setScheduleRelatedFields(workOrder, schedule);
        setQualityFields(workOrder, schedule, assets);
        setDefaultWorkOrderFields(workOrder, profile);

        if (workOrder.assetRefs != null && !workOrder.assetRefs.isEmpty()) {
            setSections(workOrder);
        }

        if (assets != null && !assets.isEmpty()) {
            List<AssetRef> assetRefs = new ArrayList<>();
            assets.forEach(asset -> assetRefs.add(asset.getRef()));
            workOrder.assetRefs = assetRefs;
            firstAsset = assets.get(0);
        }

        setSubjectAndDescription(workOrder, schedule, firstAsset);

        workOrderService.saveWorkOrder(workOrder);
    }

    private void addParentManagedAssets(Schedule schedule, List<Asset> assets) {
        List<String> assetIds = assets.stream().map(PersistedEntity::getId).collect(Collectors.toList());
        List<AssetRef> childAssetRefs = assetService.getParentManagedChildAssets(assetIds, schedule.facilityRef.id);
        if (childAssetRefs != null && !childAssetRefs.isEmpty()) {
            List<String> childrenAssetIds = childAssetRefs.stream().map(ReferenceObject::getId).collect(Collectors.toList());
            List<Asset> childAssets = assetService.getAssetsByAssetIds(childrenAssetIds);
            assets.addAll(childAssets);
        }
    }

    private void setSubjectAndDescription(WorkOrder workOrder, Schedule schedule, Asset asset) {
        MaintenanceProcedure maintenanceProcedure = assetMaintenanceProcedureService.findById(schedule.maintenanceProcedureRef.getId());
        if ( maintenanceProcedure == null || maintenanceProcedure.procedureType == null ) {
        	return;
        }
        
        if ( maintenanceProcedure.procedureType.equals(EProcedureType.REGULATORY_COMPLIANCE.displayText)) {
            workOrder.subject = "Regulatory Compliance -" + maintenanceProcedure.procedureIdentifier + " - " + maintenanceProcedure.regulatoryComplianceActionRef.name;
            setWorkOrderDescription(workOrder, schedule, maintenanceProcedure);
        } else {
            String assetText = "";
            String nomenclatureText = "";
            String procedureType = maintenanceProcedure.procedureType;

            if (asset != null) {
                if (asset.assetGroupRef != null && !StringUtil.isEmptyOrNull(asset.assetGroupRef.assetGroupName)) {
                    assetText = asset.assetGroupRef.assetGroupName + " - ";
                } else {
                    assetText = asset.identifier+ " - ";
                }
                if (asset.nomenclatureRef != null && !StringUtil.isEmptyOrNull(asset.nomenclatureRef.nomenclatureText)) {
                    nomenclatureText = " - " + asset.nomenclatureRef.nomenclatureText;
                }
            }

            workOrder.subject = procedureType + " - " + assetText + workOrder.maintenanceProcedureRef.procedureIdentifier + nomenclatureText;
            setWorkOrderDescription(workOrder, schedule, maintenanceProcedure);
        }
    }

    private void setDefaultWorkOrderFields(WorkOrder workOrder, UserProfile profile) {
        List<PriorityGroup> priorityGroups = workOrderService.getActivePriorityGroups();
        Optional<PriorityGroup> priorityGroupOptional = priorityGroups.stream().filter(type -> type.name.equals("Routine")).findFirst();
        if (priorityGroupOptional.isEmpty()) {
            throw new ApplicationException("'Routine' Priority Group not found");
        }
        workOrder.priorityGroupRef = priorityGroupOptional.get().getRef();
        populateWorkOrderRequesterNameAndPhoneNumber(workOrder, profile);
        workOrder.priorityNumber = 9999;

        int fiscalYear = DateUtil.getCurrentFiscalYear();
        workOrder.fundingFiscalYear = String.valueOf(fiscalYear);

        Date date = dateUtil.getCurrentUTCDate();
        if (workOrder.requestDate == null) {
            workOrder.requestDate = date;
        }
    }

    private void setScheduleRelatedFields(WorkOrder workOrder, Schedule schedule) {
        workOrder.facilityRef = schedule.facilityRef;
        workOrder.spaceRefs = schedule.spaceRefs;
        workOrder.otherLocation = schedule.otherLocation;
        Facility facility = facilityService.getFacilityById(workOrder.facilityRef.getId());
        workOrder.siteRef = facility.siteRef;
        workOrder.maintenanceProcedureRef = schedule.maintenanceProcedureRef;
        workOrder.scheduleType = schedule.maintenanceProcedureRef.procedureType;
        workOrder.scheduleBusinessContact = schedule.scheduleBusinessContact;
    }

    private void setQualityFields(WorkOrder workOrder, Schedule schedule, List<Asset> assets) {
        if (schedule.isQualityControlRequired) {
            workOrder.isQualityControlRequired = true;
        } else if (assets != null && !assets.isEmpty()) {
            workOrder.isQualityControlRequired = assets.stream()
                    .filter(asset -> asset.additionalInformation != null)
                    .anyMatch(asset -> EQaQcInspectionMethod.AUTOMATIC.equals(asset.additionalInformation.qcInspectionMethod));
        }

        if (schedule.isQualityAssuranceRequired) {
            workOrder.isQualityAssuranceRequired = true;
        } else if (assets != null && !assets.isEmpty()) {
            workOrder.isQualityAssuranceRequired = assets.stream()
                    .filter(asset -> asset.additionalInformation != null)
                    .anyMatch(asset -> EQaQcInspectionMethod.AUTOMATIC.equals(asset.additionalInformation.qaInspectionMethod));
        }
    }

    private void setSections(WorkOrder workOrder) {
        List<String> assetIds = workOrder.assetRefs.stream().map(assetRef -> assetRef.id).collect(Collectors.toList());
        List<Section> sections = sectionService.getSectionsByAssetIds(assetIds);
        workOrder.sectionRefs = sections.stream().map(Section::getRef).collect(Collectors.toList());
    }

    private void setWorkOrderDescription(WorkOrder workOrder, Schedule schedule, MaintenanceProcedure maintenanceProcedure) {
        StringBuilder stringBuilder = new StringBuilder(100);
        stringBuilder.append(workOrder.maintenanceProcedureRef.procedureIdentifier);
        stringBuilder.append(System.lineSeparator());
        stringBuilder.append(workOrder.maintenanceProcedureRef.procedureType);
        stringBuilder.append(System.lineSeparator());
        stringBuilder.append(workOrder.maintenanceProcedureRef.frequencyRef.name);
        stringBuilder.append(System.lineSeparator());
        if (!StringUtil.isEmptyOrNull(maintenanceProcedure.itemRecipient)) {
            stringBuilder.append("Item Recipient - ");
            stringBuilder.append(maintenanceProcedure.itemRecipient);
            stringBuilder.append(System.lineSeparator());
        }
        if (!StringUtil.isEmptyOrNull(maintenanceProcedure.regulatoryComplianceSubject)) {
            stringBuilder.append("RC Subject - ");
            stringBuilder.append(maintenanceProcedure.regulatoryComplianceSubject);
            stringBuilder.append(System.lineSeparator());
        }
        if (!StringUtil.isEmptyOrNull(maintenanceProcedure.regulatoryComplianceActionRef.name)) {
            stringBuilder.append("RC Action - ");
            stringBuilder.append(maintenanceProcedure.regulatoryComplianceActionRef.name);
            stringBuilder.append(System.lineSeparator());
        }
        if (!StringUtil.isEmptyOrNull(maintenanceProcedure.regulatoryComplianceCodeRef.name)) {
            stringBuilder.append("RC Code - ");
            stringBuilder.append(maintenanceProcedure.regulatoryComplianceCodeRef.name);
            stringBuilder.append(System.lineSeparator());
        }

        StringJoiner taskJoiner = new StringJoiner(" ");
        //Set task
        for (String task : maintenanceProcedure.tasks) {
            taskJoiner.add(task);
        }
        if (!StringUtil.isEmptyOrNull(taskJoiner.toString())) {
            stringBuilder.append(taskJoiner.toString());
            stringBuilder.append(System.lineSeparator());
        }

        if (!StringUtil.isEmptyOrNull(maintenanceProcedure.safetyPrecautions)) {
            stringBuilder.append(maintenanceProcedure.safetyPrecautions);
            stringBuilder.append(System.lineSeparator());
        }

        //Set tools and material
        StringJoiner toolAndMaterialJoiner = new StringJoiner(" ");
        for (ToolsAndMaterial toolsAndMaterial : maintenanceProcedure.toolsAndMaterials) {
            toolAndMaterialJoiner.add(toolsAndMaterial.description);
        }
        if (!StringUtil.isEmptyOrNull(toolAndMaterialJoiner.toString())) {
            stringBuilder.append(toolAndMaterialJoiner.toString());
            stringBuilder.append(System.lineSeparator());
        }

        //Set resources
        StringJoiner resourceJoiner = new StringJoiner(" ");
        for (Resource resource : maintenanceProcedure.resources) {
            resourceJoiner.add(resource.name);
            resourceJoiner.add(resource.description);
        }
        if (!StringUtil.isEmptyOrNull(resourceJoiner.toString())) {
            stringBuilder.append(resourceJoiner.toString());
            stringBuilder.append(System.lineSeparator());
        }

        if (!StringUtil.isEmptyOrNull(schedule.rosterInfoLocation)) {
            stringBuilder.append(schedule.rosterInfoLocation);
        }

        //Set work order description
        workOrder.description = stringBuilder.toString();
    }

    private void populateWorkOrderRequesterNameAndPhoneNumber(WorkOrder workOrder, UserProfile profile) {
        workOrder.requesterName = profile.getFullName();
        workOrder.requesterContactNumber = deriveCurrentUserPhoneNumber(profile);
    }

    private String deriveCurrentUserPhoneNumber(UserProfile profile) {
        String retVal = "Not Available";
        PhoneNumber workPhone = null;
        PhoneNumber mobilePhone = null;
        if (profile.phoneNumbers != null && !profile.phoneNumbers.isEmpty()) {
            for (PhoneNumber phoneNumber : profile.phoneNumbers) {
                if (EPhoneNumberType.WORK.equals(phoneNumber.phoneNumberType)) {
                    workPhone = phoneNumber;
                } else if (EPhoneNumberType.MOBILE.equals(phoneNumber.phoneNumberType)) {
                    mobilePhone = phoneNumber;
                }
            }
        }
        if (workPhone != null) {
            retVal = workPhone.value;
        } else if (mobilePhone != null) {
            retVal = mobilePhone.value;
        }
        return retVal;
    }
}
