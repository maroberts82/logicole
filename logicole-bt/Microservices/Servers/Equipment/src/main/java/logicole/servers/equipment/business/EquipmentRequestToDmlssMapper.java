package logicole.servers.equipment.business;


import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.request.SuggestedSource;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.equipment.datamodel.dmlss.*;

import java.util.ArrayList;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

;

@ApplicationScoped
public class EquipmentRequestToDmlssMapper {

    @Inject
    private ObjectMapper objectMapper;

    public DmlssEquipmentRequest mapNer(EquipmentRequest equipmentRequest) {
        DmlssEquipmentRequest dmlssNer = new DmlssEquipmentRequest();

        // Root NER Object
        dmlssNer.itemIdProvided = equipmentRequest.itemIdProvided;
        dmlssNer.updatedBy = equipmentRequest.updatedBy;
        dmlssNer.id = equipmentRequest.getId();

        if (null != equipmentRequest.updatedDate) {
            dmlssNer.updatedDate = equipmentRequest.updatedDate;
        }
        if (null != equipmentRequest.totalOtherCost) {
            dmlssNer.totalOtherCost = equipmentRequest.totalOtherCost;
        }
        if (null != equipmentRequest.totalRequisitionCost) {
            dmlssNer.totalRequisitionCost = equipmentRequest.totalRequisitionCost;
        }

        // Catalog Item
        if (null != equipmentRequest.catalogItem) {
            dmlssNer.catalogItem = new DmlssCatalogItem();
            dmlssNer.catalogItem.id = equipmentRequest.catalogItem.getId();
            dmlssNer.catalogItem.ciiCd = equipmentRequest.catalogItem.ciiCd;
            dmlssNer.catalogItem.cogCd = equipmentRequest.catalogItem.cogCd;
            dmlssNer.catalogItem.commType = equipmentRequest.catalogItem.commType;
            dmlssNer.catalogItem.commodityClsNm = equipmentRequest.catalogItem.commodityClsNm;
            dmlssNer.catalogItem.createUserId = equipmentRequest.catalogItem.createUserId;
            dmlssNer.catalogItem.demilCd = equipmentRequest.catalogItem.demilCd;
            dmlssNer.catalogItem.deviceCd = equipmentRequest.catalogItem.deviceCd;
            dmlssNer.catalogItem.deviceText = equipmentRequest.catalogItem.deviceText;
            dmlssNer.catalogItem.eiAccntblCd = equipmentRequest.catalogItem.eiAccntblCd;
            dmlssNer.catalogItem.eiEqpmtSrc = equipmentRequest.catalogItem.eiEqpmtSrc;
            dmlssNer.catalogItem.eiHertzRate = equipmentRequest.catalogItem.eiHertzRate;
            dmlssNer.catalogItem.eiLineItemNum = equipmentRequest.catalogItem.eiLineItemNum;
            dmlssNer.catalogItem.eiMaintReqrCd = equipmentRequest.catalogItem.eiMaintReqrCd;
            dmlssNer.catalogItem.eiTmdeInd = equipmentRequest.catalogItem.eiTmdeInd;
            dmlssNer.catalogItem.eiVoltageRate = equipmentRequest.catalogItem.eiVoltageRate;
            dmlssNer.catalogItem.endItemCd = equipmentRequest.catalogItem.endItemCd;
            dmlssNer.catalogItem.eqpmtCategoryCd = equipmentRequest.catalogItem.eqpmtCategoryCd;
            dmlssNer.catalogItem.eqpmtModelNum = equipmentRequest.catalogItem.eqpmtModelNum;
            dmlssNer.catalogItem.itemId = equipmentRequest.catalogItem.itemId;
            dmlssNer.catalogItem.lastUpdateDt = equipmentRequest.catalogItem.lastUpdateDt;
            dmlssNer.catalogItem.lastUpdateUserId = equipmentRequest.catalogItem.lastUpdateUserId;
            dmlssNer.catalogItem.longItemDesc = equipmentRequest.catalogItem.longItemDesc;
            dmlssNer.catalogItem.manufCatNum = equipmentRequest.catalogItem.manufCatNum;
            dmlssNer.catalogItem.manufacturerNm = equipmentRequest.catalogItem.manufacturerNm;
            dmlssNer.catalogItem.ndc = equipmentRequest.catalogItem.ndc;
            dmlssNer.catalogItem.nsn = equipmentRequest.catalogItem.nsn;
            dmlssNer.catalogItem.shortItemDesc = equipmentRequest.catalogItem.shortItemDesc;
            dmlssNer.catalogItem.standardized = equipmentRequest.catalogItem.standardized;
            dmlssNer.catalogItem.systemTypeCd = equipmentRequest.catalogItem.systemTypeCd;

            if (null != equipmentRequest.catalogItem.createDt) {
                dmlssNer.catalogItem.createDt = equipmentRequest.catalogItem.createDt;
            }
            if (null != equipmentRequest.catalogItem.itemSerial) {
                dmlssNer.catalogItem.itemSerial = equipmentRequest.catalogItem.itemSerial;
            }
            if (null != equipmentRequest.catalogItem.productSeqId) {
                dmlssNer.catalogItem.productSeqId = equipmentRequest.catalogItem.productSeqId.toString();  // Delta
            }
        }

        // Request Info
        // None found: dmlssNer.requestInformation.id
        if (null != equipmentRequest.requestInformation) {
            dmlssNer.requestInformation = new DmlssRequestInformation();
            dmlssNer.requestInformation.criticalCode = equipmentRequest.requestInformation.criticalCode;
            dmlssNer.requestInformation.description = equipmentRequest.requestInformation.description;
            dmlssNer.requestInformation.missionImpact = equipmentRequest.requestInformation.missionImpact;
            dmlssNer.requestInformation.missionImpactDoc = equipmentRequest.requestInformation.missionImpactDoc;
            dmlssNer.requestInformation.requestedDeliveryDateReason = equipmentRequest.requestInformation.requestedDeliveryDateReason;
            dmlssNer.requestInformation.requestedItemId = equipmentRequest.requestInformation.requestedItemId;
            dmlssNer.requestInformation.requestNumber = equipmentRequest.requestInformation.requestNumber;
            dmlssNer.requestInformation.requestTitle = equipmentRequest.requestInformation.requestTitle;

            if (null != equipmentRequest.requestInformation.quantityRequested) {
                dmlssNer.requestInformation.quantityRequested = equipmentRequest.requestInformation.quantityRequested;
            }
            if (null != equipmentRequest.requestInformation.totalCompAccSupplies) {
                dmlssNer.requestInformation.totalCompAccSupplies = equipmentRequest.requestInformation.totalCompAccSupplies;
            }
            if (null != equipmentRequest.requestInformation.totalIncludedTrainingCost) {
                dmlssNer.requestInformation.totalIncludedTrainingCost = equipmentRequest.requestInformation.totalIncludedTrainingCost;
            }
            if (null != equipmentRequest.requestInformation.totalTDYCost) {
                dmlssNer.requestInformation.totalTDYCost = equipmentRequest.requestInformation.totalTDYCost;
            }
            if (null != equipmentRequest.requestInformation.requestedDeliveryDate) {
                dmlssNer.requestInformation.requestedDeliveryDate = equipmentRequest.requestInformation.requestedDeliveryDate;
            }
            if (null != equipmentRequest.requestInformation.extraItems && !equipmentRequest.requestInformation.extraItems.isEmpty()) {
                dmlssNer.requestInformation.extraItems = objectMapper.getList(DmlssExtraItem[].class, equipmentRequest.requestInformation.extraItems);
            }
            if (null != equipmentRequest.requestInformation.catalogItem) {
                dmlssNer.requestInformation.catalogItem = objectMapper.getObject(DmlssCatalogItem.class, equipmentRequest.requestInformation.catalogItem);
            }
            if (null != equipmentRequest.requestInformation.customer) {
                dmlssNer.requestInformation.customer = objectMapper.getObject(DmlssCustomer.class, equipmentRequest.requestInformation.customer);
            }
            if (null != equipmentRequest.requestInformation.equipment) {
                dmlssNer.requestInformation.equipment = objectMapper.getObject(DmlssRequestedEquipment.class, equipmentRequest.requestInformation.equipment);
            }
            if (null != equipmentRequest.requestInformation.equipmentRequirements && !equipmentRequest.requestInformation.equipmentRequirements.isEmpty()) {
                dmlssNer.requestInformation.equipmentRequirements = objectMapper.getList(DmlssEquipmentRequirement[].class, equipmentRequest.requestInformation.equipmentRequirements);
            }
            if (null != equipmentRequest.requestInformation.replacedItems && !equipmentRequest.requestInformation.replacedItems.isEmpty()) {
                dmlssNer.requestInformation.replacedItems = objectMapper.getList(DmlssReplacementItem[].class, equipmentRequest.requestInformation.replacedItems);
            }
            if (null != equipmentRequest.requestInformation.requestor) {
                dmlssNer.requestInformation.requestor = objectMapper.getObject(DmlssPerson.class, equipmentRequest.requestInformation.requestor);
            }
            if (null != equipmentRequest.requestInformation.requestReason) {
                dmlssNer.requestInformation.requestReason = objectMapper.getObject(DmlssEquipmentRequestReason.class, equipmentRequest.requestInformation.requestReason);
            }
            if (null != equipmentRequest.requestInformation.requestType) {
                dmlssNer.requestInformation.requestType = objectMapper.getObject(DmlssEquipmentRequestType.class, equipmentRequest.requestInformation.requestType);
            }
            if (null != equipmentRequest.requestInformation.submitter) {
                dmlssNer.requestInformation.submitter = objectMapper.getObject(DmlssSubmitter.class, equipmentRequest.requestInformation.submitter);
            }

            // Suggested sources.....
            if (null != equipmentRequest.requestInformation.suggestedSources && !equipmentRequest.requestInformation.suggestedSources.isEmpty()) {
                dmlssNer.requestInformation.suggestedSources = new ArrayList<>();
                for (SuggestedSource suggestedSource : equipmentRequest.requestInformation.suggestedSources) {
                    DmlssSuggestedSource dmlssSuggestedSource = new DmlssSuggestedSource();
                    dmlssSuggestedSource.creditCard = suggestedSource.creditCard;
                    dmlssSuggestedSource.primarySource = suggestedSource.primarySource;
                    dmlssSuggestedSource.soleSource = suggestedSource.soleSource;
                    dmlssSuggestedSource.contract = suggestedSource.contract;
                    dmlssSuggestedSource.pocEmail = suggestedSource.pocEmail;
                    dmlssSuggestedSource.pocFirstName = suggestedSource.pocFirstName;
                    dmlssSuggestedSource.pocLastName = suggestedSource.pocLastName;
                    dmlssSuggestedSource.pocPhone1 = suggestedSource.pocPhone1;
                    dmlssSuggestedSource.pocPhone2 = suggestedSource.pocPhone2;
                    dmlssSuggestedSource.pocTitle = suggestedSource.pocTitle;
                    dmlssSuggestedSource.sourceName = suggestedSource.sourceName;
                    dmlssSuggestedSource.supplierCatalogNumber = suggestedSource.supplierCatalogNumber;
                    dmlssSuggestedSource.supplierCatalogReference = suggestedSource.supplierCatalogReference;
                    dmlssSuggestedSource.supplierAddress1 = suggestedSource.supplierAddress1;
                    dmlssSuggestedSource.supplierAddress2 = suggestedSource.supplierAddress2;
                    dmlssSuggestedSource.supplierCity = suggestedSource.supplierCity;
                    dmlssSuggestedSource.supplierState = suggestedSource.supplierState;
                    dmlssSuggestedSource.supplierZip = suggestedSource.supplierZip;
                    dmlssSuggestedSource.supplierCountry = suggestedSource.supplierCountry;
                    dmlssSuggestedSource.url = suggestedSource.url;

                    if (null != suggestedSource.estimatedTransportationCost) {
                        dmlssSuggestedSource.estimatedTransportationCost = suggestedSource.estimatedTransportationCost.getFloatVal();  // Delta
                    }
                    if (null != suggestedSource.contractExpDate) {
                        dmlssSuggestedSource.contractExpDate = suggestedSource.contractExpDate;
                    }
                    if (null != suggestedSource.supplierCatalogDate) {
                        dmlssSuggestedSource.supplierCatalogDate = suggestedSource.supplierCatalogDate;
                    }
                    dmlssNer.requestInformation.suggestedSources.add(dmlssSuggestedSource);
                }
            }

            if (null != equipmentRequest.requestInformation.training && !equipmentRequest.requestInformation.training.isEmpty()) {
                dmlssNer.requestInformation.training = objectMapper.getList(DmlssTrainingItem[].class, equipmentRequest.requestInformation.training);
            }

            if (null != equipmentRequest.requestInformation.submitter) {

                dmlssNer.requestInformation.organization = new DmlssOrganization();
                if (!StringUtil.isEmptyOrNull(equipmentRequest.requestInformation.submitter.nodeRef.nodeIdentifier)) {
                    dmlssNer.requestInformation.organization.organizationID = equipmentRequest.requestInformation.submitter.nodeRef.nodeIdentifier;  // Delta
                }

                if (!StringUtil.isEmptyOrNull(equipmentRequest.requestInformation.submitter.nodeRef.name)) {
                    dmlssNer.requestInformation.organization.organizationOrgName = equipmentRequest.requestInformation.submitter.nodeRef.name;
                }

                // TODO: dmlssNer.requestInformation.organization.organizationSerial; dropped in 1.9...
            }
        }

        // Facility Information
        if (null != equipmentRequest.facilityInformation) {
            dmlssNer.facilityInformation = objectMapper.getObject(DmlssFacilityInformation.class, equipmentRequest.facilityInformation);
        }

        // Maintenance Information
        if (null != equipmentRequest.maintenanceInformation) {
            dmlssNer.maintenanceInformation = objectMapper.getObject(DmlssMaintenanceInformation.class, equipmentRequest.maintenanceInformation);
        }

        // Safety Information
        if (null != equipmentRequest.safetyInformation) {
            dmlssNer.safetyInformation = objectMapper.getObject(DmlssSafetyInformation.class, equipmentRequest.safetyInformation);
        }

        // Technology Information
        if (null != equipmentRequest.technologyInformation) {
            dmlssNer.technologyInformation = objectMapper.getObject(DmlssTechnologyInformation.class, equipmentRequest.technologyInformation);
        }

        // Notes?

        return dmlssNer;
    }

}

