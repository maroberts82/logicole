package logicole.gateway.services.spacemanagement.cobie;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.asset.management.ECalendarType;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportData;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportDetails;
import logicole.common.datamodels.space.cobie.importdata.AssetEquipmentCOBieImportData;
import logicole.common.datamodels.space.cobie.staging.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.asset.AssetService;
import logicole.gateway.services.asset.BusinessContactService;
import logicole.gateway.services.realproperty.InstallationService;
import logicole.gateway.services.spacemanagement.COBieMicroserviceClient;
import logicole.gateway.services.spacemanagement.SpaceManagementService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class COBieEquipmentService {
    @Inject
    private SpaceManagementService spaceManagementService;
    @Inject
    private InstallationService installationService;
    @Inject
    private AssetService assetService;
    @Inject
    private AssetClassificationService assetClassificationService;
    @Inject
    protected ILogger logger;
    @Inject
    private COBieUtilityService coBieUtilityService;
    @Inject
    private COBieBackgroundRequestService cobieBackgroundRequestService;
    @Inject
    private COBieMicroserviceClient cobieMicroserviceClient;
    @Inject
    private BusinessContactService businessContactService;
    
    public static final int CHUNK_SIZE = 25;
    public static final String DUPLICATE_EQUIPMENT_ERROR_MESSAGE = "A piece of Equipment with this Identifier already exists.";

    public int processCOBieEquipmentImports(String cobieProcessDataRequestId,
                                            List<COBieEquipmentImportIds> cobieEquipmentImportIds) {
        List<COBieEquipmentImport> failedCobieEquipmentImports = new ArrayList<>();
        List<COBieEquipmentImport> cobieEquipmentImports =
                cobieMicroserviceClient.getMicroserviceApi().getCOBieEquipmentImportsByIdList(cobieEquipmentImportIds);
        validateEquipmentImports(cobieEquipmentImports, failedCobieEquipmentImports);
        processFailures(failedCobieEquipmentImports);
        return processEquipmentImports(cobieProcessDataRequestId, cobieEquipmentImports);
    }

    public void findDuplicateCOBieEquipment(String cobieProcessDataRequestId,
            List<COBieEquipmentImportIds> cobieEquipmentImportIds) {
        List<COBieEquipmentImport> cobieEquipmentImports = cobieMicroserviceClient.getMicroserviceApi()
                .getCOBieEquipmentImportsByIdList(cobieEquipmentImportIds);

        String cobieFileImportId = cobieEquipmentImports.get(0).componentImport.cobieFileImportId;
        COBieFileImport cobieFileImport = spaceManagementService.getCOBieFileImportById(cobieFileImportId);
        AssetCOBieExportData assetCobieExportData = assetService.getCOBieExportData(cobieFileImport.facilityRef.id);

        for (int current = 0; current < cobieEquipmentImports.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(cobieEquipmentImports.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Finding duplicate equipment records " + current + " to " + toIndex + ".");
            List<COBieEquipmentImport> sublist = cobieEquipmentImports.subList(current, toIndex);
            findDuplicateCOBieEquipment(sublist, assetCobieExportData);
        }
    }

    public void deleteCOBieEquipmentImports(String cobieProcessDataRequestId,
            List<COBieEquipmentImportIds> cobieEquipmentImportIds) {
        cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                "  Deleting COBie equipment records.");
        deleteCOBieEquipmentImports(cobieEquipmentImportIds);
    }

    public void deleteCOBieEquipmentImports(List<COBieEquipmentImportIds> cobieEquipmentImportIds) {
        cobieMicroserviceClient.getMicroserviceApi().deleteCOBieEquipmentImports(cobieEquipmentImportIds);
    }

    protected void saveCOBieEquipmentImports(List<COBieEquipmentImport> cobieEquipmentImports, boolean needsValidated) {
        for (COBieEquipmentImport cobieEquipmentImport : cobieEquipmentImports) {
            cobieMicroserviceClient.getMicroserviceApi().saveCOBieEquipmentImport(cobieEquipmentImport, needsValidated);
        }
    }

    protected int processEquipmentImports(String cobieProcessDataRequestId,
            List<COBieEquipmentImport> cobieEquipmentImports) {
        int successCount = 0;
        String cobieFileImportId = cobieEquipmentImports.get(0).componentImport.cobieFileImportId;
        COBieFileImport cobieFileImport = spaceManagementService.getCOBieFileImportById(cobieFileImportId);
        // get facility ref and space refs before calling asset microservice
        AssetEquipmentCOBieImportData assetEquipmentCOBieImportData = buildEquipmentData(cobieEquipmentImports,
                cobieFileImport);
        for (int current = 0; current < cobieEquipmentImports.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(cobieEquipmentImports.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Processing equipment records " + current + " to " + toIndex + ".");
            List<COBieEquipmentImport> sublist = cobieEquipmentImports.subList(current, toIndex);
            List<COBieEquipmentImport> failedCobieEquipmentImports = new ArrayList<>();
            List<COBieEquipmentImport> successCobieEquipmentImports = new ArrayList<>();
            createAndUpdateAssetEquipment(assetEquipmentCOBieImportData, sublist, failedCobieEquipmentImports,
                    successCobieEquipmentImports);
            successCount += successCobieEquipmentImports.size();
            processFailures(failedCobieEquipmentImports);
            processSuccesses(successCobieEquipmentImports);
        }
        return successCount;
    }

    protected AssetEquipmentCOBieImportData buildEquipmentData(List<COBieEquipmentImport> cobieEquipmentImports,
                                                               COBieFileImport cobieFileImport) {
        AssetEquipmentCOBieImportData assetEquipmentCOBieImportData = new AssetEquipmentCOBieImportData();
        assetEquipmentCOBieImportData.facilityRef = cobieFileImport.facilityRef;
        assetEquipmentCOBieImportData.siteRef = cobieFileImport.siteRef;
        Installation installation = installationService
                .getInstallationForSite(assetEquipmentCOBieImportData.siteRef.id);
        assetEquipmentCOBieImportData.installationRef = installation.getRef();

        List<String> roomNumberList = getRoomNumberList(cobieEquipmentImports);
        assetEquipmentCOBieImportData.spaceRefList = spaceManagementService
                .getSpaceRefListByRoomNumberList(assetEquipmentCOBieImportData.facilityRef.id, roomNumberList);
        assetEquipmentCOBieImportData.businessContactRefList = assetService.getAllRPEBusinessContacts();
        return assetEquipmentCOBieImportData;
    }

    protected void findDuplicateCOBieEquipment(List<COBieEquipmentImport> cobieEquipmentImports, AssetCOBieExportData assetCobieExportData) {
        List<String> duplicateComponentIdList = new ArrayList<>();
        List<String> notDuplicateComponentIdList = new ArrayList<>();
        List<String> duplicateTypeIdList = new ArrayList<>();
        List<String> notDuplicateTypeIdList = new ArrayList<>();

        for (COBieEquipmentImport cobieEquipmentImport : cobieEquipmentImports) {
            boolean isDuplicate = false;
            for (AssetCOBieExportDetails existingEquipment : assetCobieExportData.assetList) {
                if (existingEquipment.assetIdentifier.equalsIgnoreCase(cobieEquipmentImport.componentImport.rpieIndexNumber)) {
                    duplicateComponentIdList.add(cobieEquipmentImport.componentImport.getId());
                    duplicateTypeIdList.add(cobieEquipmentImport.typeImport.getId());
                    isDuplicate = true;
                    break;
                }
            }

            if (!isDuplicate) {
                notDuplicateComponentIdList.add(cobieEquipmentImport.componentImport.getId());
                notDuplicateTypeIdList.add(cobieEquipmentImport.typeImport.getId());
            }
        }

        cobieMicroserviceClient.getMicroserviceApi().updateCOBieComponentErrorMessageByIdList(createQueuedMessageIdList(duplicateComponentIdList, DUPLICATE_EQUIPMENT_ERROR_MESSAGE));
        cobieMicroserviceClient.getMicroserviceApi().updateCOBieComponentErrorMessageByIdList(createQueuedMessageIdList(notDuplicateComponentIdList, null));
        cobieMicroserviceClient.getMicroserviceApi().updateCOBieComponentErrorMessageByIdList(createQueuedMessageIdList(duplicateTypeIdList, DUPLICATE_EQUIPMENT_ERROR_MESSAGE));
        cobieMicroserviceClient.getMicroserviceApi().updateCOBieComponentErrorMessageByIdList(createQueuedMessageIdList(notDuplicateTypeIdList, null));
    }

    protected void processFailures(List<COBieEquipmentImport> failedCobieEquipmentImports) {
        if (!failedCobieEquipmentImports.isEmpty()) {
            applyStatusCodeToList(failedCobieEquipmentImports, COBieStatusCode.FAILED_TO_PROCESS);
            String cobieFileImportId = failedCobieEquipmentImports.get(0).componentImport.cobieFileImportId;
            cobieBackgroundRequestService.addCOBieImportInformationMessage(cobieFileImportId,
                    "  Unable to process " + failedCobieEquipmentImports.size() + " equipment imports.");
            saveCOBieEquipmentImports(failedCobieEquipmentImports, false);
        }
    }

    protected void processSuccesses(List<COBieEquipmentImport> successCobieEquipmentImports) {
        deleteCOBieEquipmentImports(buildIdList(successCobieEquipmentImports));
    }

    private List<COBieEquipmentImportIds> buildIdList(List<COBieEquipmentImport> cobieEquipmentImports) {
        List<COBieEquipmentImportIds> idList = new ArrayList<>();
        for (COBieEquipmentImport cobieEquipmentImport : cobieEquipmentImports) {
            COBieEquipmentImportIds cobieEquipmentImportIds = new COBieEquipmentImportIds();
            cobieEquipmentImportIds.cobieComponentImportId = cobieEquipmentImport.componentImport.getId();
            cobieEquipmentImportIds.cobieTypeImportId = cobieEquipmentImport.typeImport.getId();
            idList.add(cobieEquipmentImportIds);
        }
        return idList;
    }

    protected void validateEquipmentImports(List<COBieEquipmentImport> cobieEquipmentImports,
                                            List<COBieEquipmentImport> failedCobieEquipmentImports) {
        Iterator<COBieEquipmentImport> iterator = cobieEquipmentImports.iterator();
        while (iterator.hasNext()) {
            COBieEquipmentImport cobieEquipmentImport = iterator.next();
            if (!importObjectIsValid(cobieEquipmentImport)) {
                failedCobieEquipmentImports.add(cobieEquipmentImport);
                iterator.remove();
            }
        }
    }

    protected boolean importObjectIsValid(COBieEquipmentImport cobieEquipmentImport) {
        boolean isValid = true;
        List<String> missingFields = new ArrayList<>();
        if (StringUtil.isBlankOrNull(cobieEquipmentImport.componentImport.rpieIndexNumber)) {
            missingFields.add("Identifier");
        }
        if (StringUtil.isBlankOrNull(cobieEquipmentImport.componentImport.facilitySystemCode)) {
            missingFields.add("Facility System");
        } 
        if (StringUtil.isBlankOrNull(cobieEquipmentImport.componentImport.facilitySubsystemCode)) {
            missingFields.add("Facility Subsystem");
        } 
        if (StringUtil.isBlankOrNull(cobieEquipmentImport.componentImport.assemblyCategoryCode)) {
            missingFields.add("Assembly Category");
        } 
        if (StringUtil.isBlankOrNull(cobieEquipmentImport.componentImport.nomenclatureCode)) {
            missingFields.add("Nomenclature");
        }
        if (!missingFields.isEmpty()) {
            cobieEquipmentImport.componentImport.processErrorMessage = "The Equipment record is missing one or more required fields: " +
                String.join(", ", missingFields);
            isValid = false;
        }
        return isValid;
    }

    protected List<String> getRoomNumberList(List<COBieEquipmentImport> cobieEquipmentImports) {
        List<String> roomNumberList = new ArrayList<>();
        for (COBieEquipmentImport cobieEquipmentImport : cobieEquipmentImports) {
            String roomNumber = cobieEquipmentImport.componentImport.localRoomNumber;
            if (!StringUtil.isBlankOrNull(roomNumber)) {
                if (roomNumberList.stream().noneMatch(str -> str.equalsIgnoreCase(roomNumber))) {
                    roomNumberList.add(cobieEquipmentImport.componentImport.localRoomNumber);
                }
            }
        }
        return roomNumberList;
    }

    protected List<String> getManufacturerNameList(List<COBieEquipmentImport> cobieEquipmentImports) {
        List<String> manufacturerNameList = new ArrayList<>();
        for (COBieEquipmentImport cobieEquipmentImport : cobieEquipmentImports) {
            String manufacturerName = cobieEquipmentImport.typeImport.manufacturerName;
            if (!StringUtil.isBlankOrNull(manufacturerName)) {
                if (manufacturerNameList.stream().noneMatch(str -> str.equalsIgnoreCase(manufacturerName))) {
                    manufacturerNameList.add(cobieEquipmentImport.typeImport.manufacturerName);
                }
            }
        }
        return manufacturerNameList;
    }

    protected void createAndUpdateAssetEquipment(AssetEquipmentCOBieImportData assetCOBieImportData,
            List<COBieEquipmentImport> cobieEquipmentImports, List<COBieEquipmentImport> failedCobieEquipmentImports,
            List<COBieEquipmentImport> successCobieEquipmentImports) {
        for (COBieEquipmentImport cobieEquipmentImport : cobieEquipmentImports) {
            try {
                Asset assetToImport = convertCOBieEquipmentImportToAsset(assetCOBieImportData, cobieEquipmentImport);
                String facilityId = assetCOBieImportData.facilityRef.id;
                String assetIdentifier = assetToImport.identifier;
                Asset asset = assetService.getAssetByIdentifier(facilityId, assetIdentifier);
                if (!Objects.isNull(asset)) {
                    asset = mergeAssetChanges(asset, assetToImport);
                    asset.acquisitionInformation = assetService.updateWarrantyEndDates(asset.acquisitionInformation);
                    assetService.saveAsset(asset);
                } else {
                    assetToImport.acquisitionInformation = 
                        assetService.updateWarrantyEndDates(assetToImport.acquisitionInformation);
                    assetService.saveAsset(assetToImport);
                }
                successCobieEquipmentImports.add(cobieEquipmentImport);
            } catch (ApplicationException e) {
                cobieEquipmentImport.componentImport.processErrorMessage = e.getMessage();
                cobieEquipmentImport.typeImport.processErrorMessage = e.getMessage();
                failedCobieEquipmentImports.add(cobieEquipmentImport);
            }
        }
    }

    protected Asset convertCOBieEquipmentImportToAsset(AssetEquipmentCOBieImportData assetCOBieImportData,
                                                       COBieEquipmentImport cobieEquipmentImport) {

        FacilityRef facilityRef = assetCOBieImportData.facilityRef;
        SiteRef siteRef = assetCOBieImportData.siteRef;
        InstallationRef installationRef = assetCOBieImportData.installationRef;

        List<SpaceRef> spaceRefList = assetCOBieImportData.spaceRefList;
        List<BusinessContactRef> businessContactRefList = assetCOBieImportData.businessContactRefList;
        COBieTypeImport typeImport = cobieEquipmentImport.typeImport;
        COBieComponentImport componentImport = cobieEquipmentImport.componentImport;

        Asset asset = coBieUtilityService.createAsset(facilityRef, siteRef, installationRef);
        asset.isActive = true;
        asset.identifier = componentImport.rpieIndexNumber;
        asset.assetType = EAssetType.RPE;

        asset.realPropertyAsset.catalogNumber = componentImport.catalogNumber;
        asset.realPropertyAsset.isLinkedToSMS = false;
        asset.realPropertyAsset.modelNumber = typeImport.modelNumber;
        asset.realPropertyAsset.serialNumber = componentImport.manufacturerSerialNumber;
        asset.realPropertyAsset.manufacturerBusinessContactRef = findBusinessContact(businessContactRefList, typeImport.manufacturerName);

        if (Objects.nonNull(typeImport.partsWarrantyVendorName)) {
            BusinessContactRef vendorRef = findBusinessContact(businessContactRefList,
                    typeImport.partsWarrantyVendorName);
            if (Objects.nonNull(vendorRef)) {
                asset.acquisitionInformation.vendorContactId = vendorRef.id;
            } else {
                throw new ApplicationException("Cannot find vendor '" + typeImport.partsWarrantyVendorName + "'.");
            }
        }
        if (Objects.nonNull(typeImport.partsWarrantyDuration)) {
            asset.acquisitionInformation.warranty.warrantyPartsDuration = typeImport.partsWarrantyDuration.intValue();
        }

        if (Objects.nonNull(typeImport.laborWarrantyDuration)) {
            asset.acquisitionInformation.warranty.warrantyPartsCalendarType = convertToECalendarType(
                    typeImport.warrantyDurationUnit);
        }
        if (Objects.nonNull(typeImport.laborWarrantyDuration)) {
            asset.acquisitionInformation.warranty.warrantyLaborDuration = typeImport.laborWarrantyDuration.intValue();
        }

        if (Objects.nonNull(typeImport.warrantyDurationUnit)) {
            asset.acquisitionInformation.warranty.warrantyLaborCalendarType = convertToECalendarType(
                    typeImport.warrantyDurationUnit);
        }
        asset.acquisitionInformation.warranty.warrantyBeginDate = componentImport.warrantyStartDate;
        if (Objects.nonNull(typeImport.rpieReplacementCost)) {
            asset.acquisitionInformation.replacementCost = new MonetaryValue(typeImport.rpieReplacementCost);
        }
        asset.acquisitionInformation.purchaseOrderNumber = componentImport.purchaseOrderNumber;
        if (Objects.nonNull(componentImport.acquisitionCost)) {
            asset.acquisitionInformation.acquisitionCost = new MonetaryValue(componentImport.acquisitionCost);
        }

        if (Objects.nonNull(typeImport.rpieLifeExpectancy)) {
            int durationVal = getLifeExpectancyInYears(typeImport);
            asset.conditionInformation.lifeExpectancyInYears = durationVal;
        }
        
        asset.conditionInformation.installDate = componentImport.installationDate;
        asset.identification.barcode = componentImport.barCodeNumber;

        SpaceRef spaceRef = findSpaceRefForRoomNumber(spaceRefList, cobieEquipmentImport.componentImport.localRoomNumber);
        if (Objects.nonNull(spaceRef)) {
            asset.locationInformation.spaceRef = spaceRef;
        } else {
            asset.locationInformation.spaceRef = new SpaceRef();
            asset.locationInformation.otherLocation = "COBie Import";
        }

        assignNomenclature(asset, cobieEquipmentImport.componentImport);

        return asset;
    }

    private int getLifeExpectancyInYears(COBieTypeImport typeImport) {
        ECalendarType durationUnit = convertToECalendarType(typeImport.durationUnitCode);
        int durationVal = typeImport.rpieLifeExpectancy.intValue();
        switch (durationUnit) {
            case DAYS:
                durationVal = durationVal / 365;
                break;
            case MONTHS:
                durationVal = durationVal / 12;
                break;
            case YEARS:
            default:
                break;
        }
        return durationVal;
    }

    protected BusinessContactRef findBusinessContact(List<BusinessContactRef> businessContactRefList, String manufacturerName) {
        BusinessContactRef result = null;
        if (!StringUtil.isBlankOrNull(manufacturerName)) {
            for (BusinessContactRef ref : businessContactRefList) {
                if ((!StringUtil.isBlankOrNull(ref.name))
                        && (manufacturerName.equalsIgnoreCase(ref.name))) {
                    result = ref;
                    break;
                }
            }
        }
        return result;
    }

    protected SpaceRef findSpaceRefForRoomNumber(List<SpaceRef> spaceRefList, String localRoomNumber) {
        SpaceRef result = null;
        if (!StringUtil.isBlankOrNull(localRoomNumber)) {
            for (SpaceRef ref : spaceRefList) {
                if ((!StringUtil.isBlankOrNull(ref.identifier)) && (localRoomNumber.equalsIgnoreCase(ref.identifier))) {
                    result = ref;
                    break;
                }
            }
        }
        return result;
    }

    protected ECalendarType convertToECalendarType(String calendarTypeStr) {
        ECalendarType calendarType = null;
        if (!StringUtil.isBlankOrNull(calendarTypeStr)) {
            for (ECalendarType calType : ECalendarType.values()) {
                if (calendarTypeStr.equalsIgnoreCase(calType.displayText)) {
                    calendarType = calType;
                    break;
                }
            }
        }
        if (Objects.isNull(calendarType)) {
            throw new ApplicationException("Unknown calendar type '" + calendarTypeStr + "'.");
        }
        return calendarType;
    }

    protected void assignNomenclature(Asset asset, COBieComponentImport componentImport) {
        String facilitySystemCode = componentImport.facilitySystemCode;
        String facilitySubsystemCode = componentImport.facilitySubsystemCode;
        String assemblyCategoryCode = componentImport.assemblyCategoryCode;
        String nomenclatureCode = componentImport.nomenclatureCode;

        List<Nomenclature> nomenclatures = assetClassificationService.getNomenclaturesByCode(nomenclatureCode);
        for (Nomenclature n : nomenclatures) {
            if ((n.facilitySystemRef.code.equalsIgnoreCase(facilitySystemCode))
                    && (n.facilitySubsystemRef.code.equalsIgnoreCase(facilitySubsystemCode))
                    && (n.assemblyCategoryRef.code.equalsIgnoreCase(assemblyCategoryCode))
                    && (n.nomenclatureCode.equalsIgnoreCase(nomenclatureCode))) {
                asset.facilitySystemRef = n.facilitySystemRef;
                asset.facilitySubsystemRef = n.facilitySubsystemRef;
                asset.assemblyCategoryRef = n.assemblyCategoryRef;
                asset.nomenclatureRef = n.getRef();
                break;
            }
        }
    }

    protected void applyStatusCodeToList(List<COBieEquipmentImport> list, String statusCode) {
        list.forEach(record -> {
            record.componentImport.statusCode = statusCode;
            record.typeImport.statusCode = statusCode;
        });
    }

    private Asset mergeAssetChanges(Asset asset, Asset assetToImport) {
        asset.realPropertyAsset = assetToImport.realPropertyAsset;
        if (Objects.nonNull(assetToImport.acquisitionInformation.vendorContactId)) {
            asset.acquisitionInformation.vendorContactId = assetToImport.acquisitionInformation.vendorContactId;
        }
        if (Objects.nonNull(assetToImport.acquisitionInformation.warranty.warrantyPartsDuration)) {
            asset.acquisitionInformation.warranty.warrantyPartsDuration = assetToImport.acquisitionInformation.warranty.warrantyPartsDuration;
        }
        asset.acquisitionInformation.warranty.warrantyPartsCalendarType = assetToImport.acquisitionInformation.warranty.warrantyPartsCalendarType;
        if (Objects.nonNull(assetToImport.acquisitionInformation.warranty.warrantyLaborDuration)) {
            asset.acquisitionInformation.warranty.warrantyLaborDuration = assetToImport.acquisitionInformation.warranty.warrantyLaborDuration;
        }
        asset.acquisitionInformation.warranty.warrantyLaborCalendarType = assetToImport.acquisitionInformation.warranty.warrantyLaborCalendarType;
        asset.acquisitionInformation.warranty.warrantyBeginDate = assetToImport.acquisitionInformation.warranty.warrantyBeginDate;
        if (Objects.nonNull(assetToImport.acquisitionInformation.replacementCost)) {
            asset.acquisitionInformation.replacementCost = assetToImport.acquisitionInformation.replacementCost;
        }
        asset.acquisitionInformation.purchaseOrderNumber = assetToImport.acquisitionInformation.purchaseOrderNumber;
        if (Objects.nonNull(assetToImport.acquisitionInformation.acquisitionCost)) {
            asset.acquisitionInformation.acquisitionCost = assetToImport.acquisitionInformation.acquisitionCost;
        }

        if (Objects.nonNull(assetToImport.conditionInformation.lifeExpectancyInYears)) {
            asset.conditionInformation.lifeExpectancyInYears = assetToImport.conditionInformation.lifeExpectancyInYears;
        }
        asset.conditionInformation.installDate = assetToImport.conditionInformation.installDate;

        asset.identification.serialNumber = assetToImport.identification.serialNumber;
        asset.identification.barcode = assetToImport.identification.barcode;

        if (Objects.nonNull(assetToImport.spaceRefList)) {
            asset.spaceRefList = assetToImport.spaceRefList;
            asset.locationInformation.spaceRef = assetToImport.locationInformation.spaceRef;
        } else {
            asset.locationInformation.otherLocation = assetToImport.locationInformation.otherLocation;
            asset.locationInformation.spaceRef = new SpaceRef();
        }
        asset.facilitySystemRef = assetToImport.facilitySystemRef;
        asset.facilitySubsystemRef = assetToImport.facilitySubsystemRef;
        asset.assemblyCategoryRef = assetToImport.assemblyCategoryRef;
        asset.nomenclatureRef = assetToImport.nomenclatureRef;

        if (Objects.isNull(asset.parentAssetRef)) {
            asset.parentAssetRef = new AssetRef();
        }
        return asset;
    }

    private COBieErrorMessageIdList createQueuedMessageIdList(List<String> idList, String message) {
        COBieErrorMessageIdList cobieErrorMessageIdList = new COBieErrorMessageIdList();
        cobieErrorMessageIdList.processErrorMessage = message;
        cobieErrorMessageIdList.idList = idList;
        return cobieErrorMessageIdList;
    }
}
