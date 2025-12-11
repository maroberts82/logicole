package logicole.gateway.services.spacemanagement.cobie;

import logicole.common.datamodels.asset.management.*;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.FailedItem;
import logicole.common.datamodels.product.Capacity;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.space.*;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportData;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportDetails;
import logicole.common.datamodels.space.cobie.export.SpaceCOBieExportData;
import logicole.common.datamodels.space.cobie.importdata.AssetAttributesCOBieImportData;
import logicole.common.datamodels.space.cobie.staging.COBieAttributeImport;
import logicole.common.datamodels.space.cobie.staging.COBieFileImport;
import logicole.common.datamodels.space.cobie.staging.COBieStatusCode;
import logicole.common.datamodels.space.lookupdata.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.asset.AssetService;
import logicole.gateway.services.realproperty.InstallationService;
import logicole.gateway.services.spacemanagement.COBieMicroserviceClient;
import logicole.gateway.services.spacemanagement.SpaceManagementService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.*;

@ApplicationScoped
public class COBieAttributeService {
    @Inject
    private AssetService assetService;
    @Inject
    private SpaceManagementService spaceManagementService;
    @Inject
    private InstallationService installationService;
    @Inject
    private COBieUtilityService cobieUtilityService;
    @Inject
    private COBieBackgroundRequestService cobieBackgroundRequestService;
    @Inject
    private COBieMicroserviceClient cobieMicroserviceClient;

    @Inject
    protected ILogger logger;

    public static final String FEATURE = "FEATURE";
    public static final String HAZARD = "HAZARD";
    public static final String PHONE = "PHONE";
    public static final String DATA = "DATA";
    public static final String SPEC = "SPEC";
    public static final String CAPACITY = "CAPACITY";
    public static final String SPACE = "SPACE";
    public static final String COMPONENT = "COMPONENT";
    public static final int CHUNK_SIZE = 25;
    public static final String ATTRIBUTE_IMPORTS = " attribute imports.";

    public static final String DUPLICATE_ATTRIBUTE_ERROR_MESSAGE = "The Attribute already exists on this Space.";


    public int processCOBieAttributeImports(String cobieProcessDataRequestId,
                                            List<String> cobieAttributeImportIds,
                                            List<CapacityUnit> capacityUnits,
                                            List<SpecificationUnit> specificationUnits) {
        if ((cobieAttributeImportIds == null) || (cobieAttributeImportIds.isEmpty())) {
            return 0;
        }
        List<COBieAttributeImport> cobieAttributeImports =
                cobieMicroserviceClient.getMicroserviceApi().getCOBieAttributeImportsByIdList(cobieAttributeImportIds);
        String cobieFileImportId = cobieAttributeImports.get(0).cobieFileImportId;

        List<COBieAttributeImport> failedCobieAttributeImports = new ArrayList<>();
        List<COBieAttributeImport> successCobieAttributeImports = new ArrayList<>();

        List<COBieAttributeImport> spaceAttributeImports = new ArrayList<>();
        List<COBieAttributeImport> componentAttributeImports = new ArrayList<>();

        cobieBackgroundRequestService.addCOBieImportInformationMessage(cobieFileImportId,
                "Processing " + cobieAttributeImports.size() + ATTRIBUTE_IMPORTS);
        validateImportRecords(cobieProcessDataRequestId, cobieFileImportId, cobieAttributeImports);

        if (cobieAttributeImports.isEmpty()) {
            cobieBackgroundRequestService.addCOBieImportInformationMessage(cobieFileImportId,
                    "  Stopping processing.  No valid attribute import records to process.");
            return 0;
        }

        buildSpaceAndComponentAttributeLists(cobieAttributeImports, spaceAttributeImports, componentAttributeImports);
        cobieBackgroundRequestService.addCOBieImportInformationMessage(cobieFileImportId,
                "Processing " + cobieAttributeImports.size() + " validated " + ATTRIBUTE_IMPORTS);
        COBieFileImport cobieFileImport = spaceManagementService.getCOBieFileImportById(cobieFileImportId);
        int numUpdated = 0;

        if (!componentAttributeImports.isEmpty()) {
            numUpdated += processComponentImports(cobieProcessDataRequestId, failedCobieAttributeImports,
                    successCobieAttributeImports, componentAttributeImports, cobieFileImportId, cobieFileImport,
                    numUpdated, capacityUnits, specificationUnits);
        }
        if (!spaceAttributeImports.isEmpty()) {
            numUpdated += processSpaceImports(cobieProcessDataRequestId, failedCobieAttributeImports,
                    successCobieAttributeImports, spaceAttributeImports, cobieFileImportId, cobieFileImport,
                    numUpdated);
        }

        return numUpdated;
    }

    public void saveCOBieAttributes(String cobieProcessDataRequestId,
                                    List<COBieAttributeImport> cobieAttributeImports) {
        cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                "  Saving COBie attribute records.");
        saveCOBieAttributes(cobieAttributeImports);
    }

    public void deleteCOBieAttributes(String cobieProcessDataRequestId,
                                      List<String> cobieAttributeImportIds) {
        cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                "  Deleting COBie attribute records.");
        deleteCOBieAttributes(cobieAttributeImportIds);
    }

    public void findDuplicateCOBieAttributes(String cobieProcessDataRequestId, List<String> cobieAttributeImportIds) {
        List<COBieAttributeImport> cobieAttributeImports =
                cobieMicroserviceClient.getMicroserviceApi().getCOBieAttributeImportsByIdList(cobieAttributeImportIds);

        List<COBieAttributeImport> spaceAttributeImports = new ArrayList<>();
        List<COBieAttributeImport> componentAttributeImports = new ArrayList<>();
        buildSpaceAndComponentAttributeLists(cobieAttributeImports, spaceAttributeImports, componentAttributeImports);

        String cobieFileImportId = cobieAttributeImports.get(0).cobieFileImportId;
        COBieFileImport cobieFileImport = spaceManagementService.getCOBieFileImportById(cobieFileImportId);
        List<SpaceCOBieExportData> existingSpaceAttributes = spaceManagementService.getSpaceCOBieExportDataByFacilityId(cobieFileImport.facilityRef.id);
        AssetCOBieExportData existingAssetData = assetService.getCOBieExportData(cobieFileImport.facilityRef.id);

        for (int current = 0; current < spaceAttributeImports.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(spaceAttributeImports.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Finding duplicate floor records " + current + " to " + toIndex + ".");
            List<COBieAttributeImport> sublist = spaceAttributeImports.subList(current, toIndex);
            findDuplicateCOBieSpaceAttributes(sublist, existingSpaceAttributes);
        }

        for (int current1 = 0; current1 < componentAttributeImports.size(); current1 += CHUNK_SIZE) {
            int toIndex = Math.min(componentAttributeImports.size(), current1 + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Finding duplicate floor records " + current1 + " to " + toIndex + ".");
            List<COBieAttributeImport> sublist = componentAttributeImports.subList(current1, toIndex);
            findDuplicateCOBieComponentAttributes(sublist, existingAssetData);
        }
    }

    protected void saveCOBieAttributes(List<COBieAttributeImport> cobieAttributeImports) {
        for (COBieAttributeImport cobieAttributeImport : cobieAttributeImports) {
            cobieMicroserviceClient.getMicroserviceApi().saveCOBieAttributeImport(cobieAttributeImport);
        }
    }

    protected void deleteCOBieAttributes(List<String> cobieAttributeImportIds) {
        cobieMicroserviceClient.getMicroserviceApi().deleteCOBieAttributeImports(cobieAttributeImportIds);
    }

    protected void findDuplicateCOBieSpaceAttributes(List<COBieAttributeImport> cobieAttributeImports, List<SpaceCOBieExportData> existingSpaceAttributes) {
        for (COBieAttributeImport cobieAttributeImport : cobieAttributeImports) {
            boolean isDuplicate = false;
            for (SpaceCOBieExportData spaceCobieExportData : existingSpaceAttributes) {
                if (spaceCobieExportData.spaceName.equalsIgnoreCase(cobieAttributeImport.cobieWorksheetRowNumber)) {
                    if (cobieAttributeImport.attributeCategoryName != null) {
                        switch (cobieAttributeImport.attributeCategoryName) {
                            case FEATURE:
                                if (spaceCobieExportData.attributes != null) {
                                    for (RoomAttribute roomAttribute : spaceCobieExportData.attributes) {
                                        if (roomAttribute.attributeTypeRef.type.equalsIgnoreCase(cobieAttributeImport.attributeDescription) &&
                                                roomAttribute.attributeTypeRef.name.equalsIgnoreCase(cobieAttributeImport.attributeValue)) {
                                            cobieAttributeImport.processErrorMessage = DUPLICATE_ATTRIBUTE_ERROR_MESSAGE;
                                            isDuplicate = true;
                                            break;
                                        }
                                    }
                                }
                                break;
                            case HAZARD:
                                if (spaceCobieExportData.hazards != null) {
                                    for (RoomHazard roomHazard : spaceCobieExportData.hazards) {
                                        if (roomHazard.hazardTypeRef.name.equalsIgnoreCase(cobieAttributeImport.attributeValue)) {
                                            cobieAttributeImport.processErrorMessage = DUPLICATE_ATTRIBUTE_ERROR_MESSAGE;
                                            isDuplicate = true;
                                            break;
                                        }
                                    }
                                }
                                break;
                            case PHONE:
                                if (spaceCobieExportData.phones != null) {
                                    for (RoomPhone roomPhone : spaceCobieExportData.phones) {
                                        if (roomPhone.phoneExtension.equalsIgnoreCase(cobieAttributeImport.attributeValue) &&
                                                roomPhone.jackId.equalsIgnoreCase((cobieAttributeImport.attributeDescription))) {
                                            cobieAttributeImport.processErrorMessage = DUPLICATE_ATTRIBUTE_ERROR_MESSAGE;
                                            isDuplicate = true;
                                            break;
                                        }
                                    }
                                }
                                break;
                            case DATA:
                                if (spaceCobieExportData.dataDrops != null) {
                                    for (RoomDataDrop dataDrop : spaceCobieExportData.dataDrops) {
                                        if (dataDrop.dataDropId.equalsIgnoreCase(cobieAttributeImport.attributeValue)) {
                                            cobieAttributeImport.processErrorMessage = DUPLICATE_ATTRIBUTE_ERROR_MESSAGE;
                                            isDuplicate = true;
                                            break;
                                        }
                                    }
                                }
                                break;
                            case SPACE:
                                if (spaceCobieExportData.designCode.equalsIgnoreCase(cobieAttributeImport.attributeValue)) {
                                    cobieAttributeImport.processErrorMessage = DUPLICATE_ATTRIBUTE_ERROR_MESSAGE;
                                    isDuplicate = true;
                                }
                                break;
                            default:
                                break;
                        }
                    }
                }
            }

            if (!isDuplicate) {
                cobieAttributeImport.processErrorMessage = null;
            }
        }

        saveCOBieAttributes(cobieAttributeImports);
    }

    protected void findDuplicateCOBieComponentAttributes(List<COBieAttributeImport> cobieAttributeImports, AssetCOBieExportData existingAssetData) {
        for (COBieAttributeImport cobieAttributeImport : cobieAttributeImports) {
            boolean isDuplicate = false;
            for (AssetCOBieExportDetails assetCobieExportDetails : existingAssetData.assetList) {
                if (assetCobieExportDetails.assetIdentifier.equalsIgnoreCase(cobieAttributeImport.cobieWorksheetRowNumber)) {
                    if (cobieAttributeImport.attributeCategoryName != null) {
                        switch (cobieAttributeImport.attributeCategoryName) {
                            case SPEC:
                                if (assetCobieExportDetails.features != null && assetCobieExportDetails.features.specifications != null) {
                                    for (Specification specification : assetCobieExportDetails.features.specifications) {
                                        if (specification.specificationValue.equalsIgnoreCase(cobieAttributeImport.attributeValue) &&
                                                specification.specificationUnit.equalsIgnoreCase(cobieAttributeImport.attributeUnitCode)) {
                                            cobieAttributeImport.processErrorMessage = DUPLICATE_ATTRIBUTE_ERROR_MESSAGE;
                                            isDuplicate = true;
                                            break;
                                        }
                                    }
                                }
                                break;
                            case CAPACITY:
                                if (assetCobieExportDetails.features != null && assetCobieExportDetails.features.capacity != null) {
                                    for (Capacity capacity : assetCobieExportDetails.features.capacity) {
                                        if (capacity.capacityValue.equalsIgnoreCase(cobieAttributeImport.attributeValue) &&
                                                capacity.capacityUnit.equalsIgnoreCase(cobieAttributeImport.attributeUnitCode)) {
                                            cobieAttributeImport.processErrorMessage = DUPLICATE_ATTRIBUTE_ERROR_MESSAGE;
                                            isDuplicate = true;
                                            break;
                                        }
                                    }
                                }
                                break;
                            case HAZARD:
                                if (assetCobieExportDetails.features != null && assetCobieExportDetails.features.hazards != null) {
                                    for (EEnvironmentalHazard hazard : assetCobieExportDetails.features.hazards) {
                                        if (hazard.displayText.equalsIgnoreCase(cobieAttributeImport.attributeValue)) {
                                            cobieAttributeImport.processErrorMessage = DUPLICATE_ATTRIBUTE_ERROR_MESSAGE;
                                            isDuplicate = true;
                                            break;
                                        }
                                    }
                                }
                                break;
                            default:
                                break;
                        }
                    }
                }
            }

            if (!isDuplicate) {
                cobieAttributeImport.processErrorMessage = null;
            }
        }

        saveCOBieAttributes(cobieAttributeImports);
    }

    protected void validateImportRecords(String cobieProcessDataRequestId, String cobieFileImportId,
                                         List<COBieAttributeImport> cobieAttributeImports) {
        for (int current = 0; current < cobieAttributeImports.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(cobieAttributeImports.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Validating attribute records " + current + " to " + toIndex + ".");
            List<COBieAttributeImport> sublist = cobieAttributeImports.subList(current, toIndex);
            List<COBieAttributeImport> failedCobieAttributeImports = new ArrayList<>();
            validateList(sublist, cobieAttributeImports, failedCobieAttributeImports);
            processFailures(failedCobieAttributeImports, cobieFileImportId);
        }
    }

    protected void validateList(List<COBieAttributeImport> list,
                                List<COBieAttributeImport> cobieAttributeImports,
                                List<COBieAttributeImport> failedCobieAttributeImports) {
        for (COBieAttributeImport cobieAttributeImport : list) {
            if (!importObjectIsValid(cobieAttributeImport)) {
                failedCobieAttributeImports.add(cobieAttributeImport);
                cobieAttributeImports.remove(cobieAttributeImport);
            }
        }
    }

    protected int processSpaceImports(String cobieProcessDataRequestId,
                                      List<COBieAttributeImport> failedCobieAttributeImports,
                                      List<COBieAttributeImport> successCobieAttributeImports, List<COBieAttributeImport> spaceAttributeImports,
                                      String cobieFileImportId, COBieFileImport cobieFileImport, int numUpdated) {
        for (int current = 0; current < spaceAttributeImports.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(spaceAttributeImports.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Processing space attribute records " + current + " to " + toIndex + ".");
            List<COBieAttributeImport> sublist = spaceAttributeImports.subList(current, toIndex);
            processSpaceAttributes(cobieFileImport, sublist, failedCobieAttributeImports, successCobieAttributeImports);
            numUpdated += processSuccesses(successCobieAttributeImports, cobieFileImportId, numUpdated);
            processFailures(failedCobieAttributeImports, cobieFileImportId);
        }
        return numUpdated;
    }

    protected int processComponentImports(String cobieProcessDataRequestId,
                                          List<COBieAttributeImport> failedCobieAttributeImports,
                                          List<COBieAttributeImport> successCobieAttributeImports,
                                          List<COBieAttributeImport> componentAttributeImports,
                                          String cobieFileImportId,
                                          COBieFileImport cobieFileImport,
                                          int numUpdated,
                                          List<CapacityUnit> capacityUnits,
                                          List<SpecificationUnit> specificationUnits) {
        for (int current = 0; current < componentAttributeImports.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(componentAttributeImports.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Processing component attribute records " + current + " to " + toIndex + ".");
            List<COBieAttributeImport> sublist = componentAttributeImports.subList(current, toIndex);
            processAssetAttributes(cobieFileImport, sublist, failedCobieAttributeImports, successCobieAttributeImports, capacityUnits, specificationUnits);
            numUpdated += processSuccesses(successCobieAttributeImports, cobieFileImportId, numUpdated);
            processFailures(failedCobieAttributeImports, cobieFileImportId);
        }
        return numUpdated;
    }

    protected void processFailures(List<COBieAttributeImport> failedCobieAttributeImports, String cobieFileImportId) {
        applyStatusCodeToList(failedCobieAttributeImports, COBieStatusCode.FAILED_TO_PROCESS);
        if (!failedCobieAttributeImports.isEmpty()) {
            saveCOBieAttributes(failedCobieAttributeImports);
            cobieBackgroundRequestService.addCOBieImportInformationMessage(cobieFileImportId,
                    "  Updated error message for " + failedCobieAttributeImports.size() + ATTRIBUTE_IMPORTS);
            failedCobieAttributeImports.clear();
        }
    }

    protected int processSuccesses(List<COBieAttributeImport> successCobieAttributeImports, String cobieFileImportId,
                                   int numUpdated) {
        applyStatusCodeToList(successCobieAttributeImports, COBieStatusCode.SUCCESSFULLY_PROCESSED);
        if (!successCobieAttributeImports.isEmpty()) {
            deleteCOBieAttributes(buildIdList(successCobieAttributeImports));
            numUpdated = successCobieAttributeImports.size();
            cobieBackgroundRequestService.addCOBieImportInformationMessage(cobieFileImportId,
                    "  Successfully processed " + numUpdated + ATTRIBUTE_IMPORTS);
            successCobieAttributeImports.clear();
        }
        return numUpdated;
    }

    protected List<String> buildIdList(List<COBieAttributeImport> cobieAttributeImports) {
        List<String> idList = new ArrayList<>();
        for (COBieAttributeImport cobieAttributeImport : cobieAttributeImports) {
            idList.add(cobieAttributeImport.getId());
        }
        return idList;
    }

    protected void buildSpaceAndComponentAttributeLists(List<COBieAttributeImport> cobieAttributeImports,
                                                        List<COBieAttributeImport> spaceAttributeImports, List<COBieAttributeImport> componentAttributeImports) {
        Iterator<COBieAttributeImport> iterator = cobieAttributeImports.iterator();
        while (iterator.hasNext()) {
            COBieAttributeImport cobieAttributeImport = iterator.next();
            switch (cobieAttributeImport.cobieWorksheetName.toUpperCase()) {
                case SPACE:
                    spaceAttributeImports.add(cobieAttributeImport);
                    break;
                case COMPONENT:
                    componentAttributeImports.add(cobieAttributeImport);
                    break;
                default:
                    break;
            }
        }
    }

    protected void processAssetAttributes(COBieFileImport cobieFileImport,
                                          List<COBieAttributeImport> componentAttributeImports,
                                          List<COBieAttributeImport> failedCobieAttributeImports,
                                          List<COBieAttributeImport> successCobieAttributeImports,
                                          List<CapacityUnit> capacityUnits,
                                          List<SpecificationUnit> specificationUnits) {
        // get facility ref and space refs before calling asset microservice
        AssetAttributesCOBieImportData assetAttributesCOBieImportData = new AssetAttributesCOBieImportData();
        assetAttributesCOBieImportData.facilityRef = cobieFileImport.facilityRef;
        assetAttributesCOBieImportData.siteRef = cobieFileImport.siteRef;
        Installation installation = installationService
                .getInstallationForSite(assetAttributesCOBieImportData.siteRef.id);
        assetAttributesCOBieImportData.installationRef = installation.getRef();
        for (COBieAttributeImport componentAttributeImport : componentAttributeImports) {
            boolean processed = updateAssetAttribute(cobieFileImport, componentAttributeImport, capacityUnits, specificationUnits);
            if (!processed) {
                failedCobieAttributeImports.add(componentAttributeImport);
            } else {
                successCobieAttributeImports.add(componentAttributeImport);
            }
        }
    }

    protected void processSpaceAttributes(COBieFileImport cobieFileImport,
                                          List<COBieAttributeImport> spaceAttributeImports,
                                          List<COBieAttributeImport> failedCobieAttributeImports,
                                          List<COBieAttributeImport> successCobieAttributeImports) {
        for (COBieAttributeImport spaceAttributeImport : spaceAttributeImports) {
            boolean processed = updateSpaceAttribute(cobieFileImport, spaceAttributeImport);
            if (!processed) {
                failedCobieAttributeImports.add(spaceAttributeImport);
            } else {
                successCobieAttributeImports.add(spaceAttributeImport);
            }
        }
    }

    protected boolean updateAssetAttribute(COBieFileImport cobieFileImport,
                                           COBieAttributeImport componentAttributeImport,
                                           List<CapacityUnit> capacityUnits,
                                           List<SpecificationUnit> specificationUnits) {
        boolean processed = false;
        String key = componentAttributeImport.cobieWorksheetRowNumber;
        try {
            Asset asset = findAssetAndApplyAttribute(cobieFileImport.facilityRef.id, key, componentAttributeImport, capacityUnits, specificationUnits);
            assetService.saveAsset(asset);
            processed = true;
        } catch (ApplicationException ae) {
            componentAttributeImport.processErrorMessage = ae.getMessage();
        } catch (Exception ex) {
            // Fortify Note: Keeping the broad catch exception to ensure all potential exception paths get captured.
            componentAttributeImport.processErrorMessage = "An error occurred processing this record.";
            componentAttributeImport.diagnostics.add(cobieUtilityService.createExceptionErrorMessage(ex));
        }
        return processed;
    }

    protected Asset findAssetAndApplyAttribute(String facilityId, String assetIdentifier,
                                               COBieAttributeImport cobieAttributeImport,
                                               List<CapacityUnit> capacityUnits,
                                               List<SpecificationUnit> specificationUnits) {
        Asset asset = assetService.getAssetByIdentifier(facilityId, assetIdentifier);
        if (asset == null) {
            throw new ApplicationException("Asset record '" + assetIdentifier + "' does not exist.");
        }
        if (asset.parentAssetRef == null) {
            asset.parentAssetRef = new AssetRef();
        }
        applyAttributesToAsset(asset, cobieAttributeImport, capacityUnits, specificationUnits);
        return asset;
    }

    protected boolean updateSpaceAttribute(COBieFileImport cobieFileImport,
                                           COBieAttributeImport spaceAttributeImport) {
        boolean processed = false;
        String key = spaceAttributeImport.cobieWorksheetRowNumber;
        spaceAttributeImport.processErrorMessage = null;
        try {
            Space space = findSpaceAndApplyAttribute(cobieFileImport.facilityRef.id, key, spaceAttributeImport);
            spaceManagementService.updateRoom(space);
            processed = true;
        } catch (ApplicationException ae) {
            spaceAttributeImport.processErrorMessage = ae.getMessage();
        } catch (Exception ex) {
            // Fortify Note: Keeping the broad catch exception to ensure all potential exception paths get captured.
            spaceAttributeImport.processErrorMessage = "An error occurred processing this record.";
            spaceAttributeImport.diagnostics.add(cobieUtilityService.createExceptionErrorMessage(ex));
        }
        return processed;
    }

    protected Space findSpaceAndApplyAttribute(String facilityId, String spaceIdentifier,
                                               COBieAttributeImport cobieAttributeImport) {
        Space space = spaceManagementService.getRoomByRoomNumber(facilityId, spaceIdentifier);
        if (space == null) {
            throw new ApplicationException("Space record '" + spaceIdentifier + "' does not exist.");
        }
        applyAttributesToSpace(space, cobieAttributeImport);
        return space;
    }

    protected boolean importObjectIsValid(COBieAttributeImport cobieAttributeImport) {
        boolean isValid = true;
        List<String> validationErrors = new ArrayList<>();
        if (StringUtil.isBlankOrNull(cobieAttributeImport.attributeName)) {
            validationErrors.add("An attribute name must be specified.");
        }
        if (StringUtil.isBlankOrNull(cobieAttributeImport.attributeValue)) {
            validationErrors.add("An attribute value must be specified.");
        }
        if (StringUtil.isBlankOrNull(cobieAttributeImport.cobieWorksheetRowNumber)) {
            validationErrors.add("A room number/equipment identifier value must be specified.");
        }
        if (StringUtil.isBlankOrNull(cobieAttributeImport.attributeCategoryName)) {
            validationErrors.add("An attribute type must be specified.");
        }

        if ((StringUtil.isBlankOrNull(cobieAttributeImport.cobieWorksheetName))
                || ((!cobieAttributeImport.cobieWorksheetName.equalsIgnoreCase(SPACE))
                && (!cobieAttributeImport.cobieWorksheetName.equalsIgnoreCase(COMPONENT)))) {
            validationErrors.add("A sheet name of either SPACE or COMPONENT must be specified.");
        } else if ((cobieAttributeImport.cobieWorksheetName.equalsIgnoreCase(SPACE))
                && (!spaceCategoryIsValid(cobieAttributeImport.attributeCategoryName))) {
            validationErrors.add("A SPACE attribute must have one of the following categories: DATA, FEATURE, HAZARD, PHONE, or SPACE.");
        } else if ((cobieAttributeImport.cobieWorksheetName.equalsIgnoreCase(COMPONENT))
                && (!componentCategoryIsValid(cobieAttributeImport.attributeCategoryName))) {
            validationErrors.add("A COMPONENT attribute must have one of the following categories: CAPACITY, HAZARD, or SPEC.");
        }
        if (!validationErrors.isEmpty()) {
            cobieAttributeImport.processErrorMessage = "The attribute record has validation errors: " +
                    String.join(" ", validationErrors);
            isValid = false;
        }
        return isValid;
    }

    private boolean componentCategoryIsValid(String attributeCategoryName) {
        boolean categoryIsValid = false;
        switch (attributeCategoryName) {
            case SPEC:
            case CAPACITY:
            case HAZARD:
                categoryIsValid = true;
                break;
            default:
                categoryIsValid = false;
                break;
        }
        return categoryIsValid;
    }

    protected boolean spaceCategoryIsValid(String attributeCategoryName) {
        boolean categoryIsValid = false;
        switch (attributeCategoryName) {
            case FEATURE:
            case HAZARD:
            case PHONE:
            case DATA:
            case SPACE:
                categoryIsValid = true;
                break;
            default:
                categoryIsValid = false;
                break;
        }
        return categoryIsValid;
    }

    protected void parseBulkUpdate(BulkUpdateResult bulkUpdateResult,
                                   List<COBieAttributeImport> failedCobieAttributeImports,
                                   List<COBieAttributeImport> successCobieAttributeImports, List<COBieAttributeImport> attributeImportList) {
        // update the error message for failures
        for (FailedItem failedItem : bulkUpdateResult.failedItems) {
            for (COBieAttributeImport cobieAttributeImport : attributeImportList) {
                if (cobieAttributeImport.cobieWorksheetRowNumber.equals(failedItem.id)) {
                    cobieAttributeImport.processErrorMessage = failedItem.errorMsg;
                    failedCobieAttributeImports.add(cobieAttributeImport);
                }
            }
        }
        // Delete successes
        for (String succeedItem : bulkUpdateResult.succeedItems) {
            for (COBieAttributeImport cobieAttributeImport : attributeImportList) {
                if (cobieAttributeImport.cobieWorksheetRowNumber.equals(succeedItem)) {
                    successCobieAttributeImports.add(cobieAttributeImport);
                }
            }
        }
    }

    protected void applyAttributesToAsset(Asset asset,
                                          COBieAttributeImport cobieAttributeImport,
                                          List<CapacityUnit> capacityUnits,
                                          List<SpecificationUnit> specificationUnits) {
        if (StringUtil.isBlankOrNull(asset.identifier)) {
            asset.identifier = cobieAttributeImport.cobieWorksheetRowNumber;
        }
        switch (cobieAttributeImport.attributeCategoryName) {
            case SPEC:
                updateAssetSpecifications(asset, cobieAttributeImport, specificationUnits);
                break;
            case CAPACITY:
                updateAssetCapacities(asset, cobieAttributeImport, capacityUnits);
                break;
            case HAZARD:
                updateAssetHazards(asset, cobieAttributeImport);
                break;
            default:
                break;
        }
    }

    protected void applyAttributesToSpace(Space space, COBieAttributeImport cobieAttributeImport) {
        if (StringUtil.isBlankOrNull(space.identifier)) {
            space.identifier = cobieAttributeImport.cobieWorksheetRowNumber;
        }
        switch (cobieAttributeImport.attributeCategoryName) {
            case FEATURE:
                updateSpaceFeatures(space, cobieAttributeImport);
                break;
            case HAZARD:
                updateSpaceHazards(space, cobieAttributeImport);
                break;
            case PHONE:
                updateSpacePhones(space, cobieAttributeImport);
                break;
            case DATA:
                updateSpaceDataDrops(space, cobieAttributeImport);
                break;
            case SPACE:
                updateSpaceDesignCode(space, cobieAttributeImport);
                break;
            default:
                break;
        }
    }

    protected EEnvironmentalHazard getEnvironmentalHazard(String str) {
        if (!StringUtil.isBlankOrNull(str)) {
            for (EEnvironmentalHazard environmentalHazard : EEnvironmentalHazard.values()) {
                if (environmentalHazard.displayText.equalsIgnoreCase(str)) {
                    return environmentalHazard;
                }
            }
        }
        return null;
    }

    protected EPhoneClass getPhoneClass(String str) {
        if (!StringUtil.isBlankOrNull(str)) {
            for (EPhoneClass phoneClass : EPhoneClass.values()) {
                if (phoneClass.displayText.equalsIgnoreCase(str)) {
                    return phoneClass;
                }
            }
        }
        return null;
    }

    protected void updateAssetHazards(Asset asset, COBieAttributeImport cobieAttributeImport) {
        EEnvironmentalHazard environmentalHazard = getEnvironmentalHazard(cobieAttributeImport.attributeValue);
        if (environmentalHazard != null) {
            if (asset.features == null) {
                asset.features = new Features();
            }
            if (asset.features.hazards == null) {
                asset.features.hazards = new HashSet<>();
            }
            asset.features.hazards.add(environmentalHazard);
        } else {
            cobieAttributeImport.processErrorMessage = "Invalid hazard value '" + cobieAttributeImport.attributeValue
                    + "' specified.";
            throw new ApplicationException(cobieAttributeImport.processErrorMessage);
        }
    }

    protected void updateAssetCapacities(Asset asset, COBieAttributeImport cobieAttributeImport, List<CapacityUnit> capacityUnits) {
        Capacity capacity = new Capacity();
        capacity.capacityValue = cobieAttributeImport.attributeValue;

        for (CapacityUnit capacityUnit : capacityUnits) {
            if (capacityUnit.capacityUnitText.equalsIgnoreCase(cobieAttributeImport.attributeUnitCode)) {
                capacity.capacityUnit = capacityUnit.capacityUnitText;
                break;
            }
        }

        if (capacity.capacityUnit == null) {
            throw new ApplicationException("The attribute has an invalid Capacity Unit.");
        }

        if (asset.features == null) {
            asset.features = new Features();
        }
        if (asset.features.capacity == null) {
            asset.features.capacity = new ArrayList<>();
        }
        asset.features.capacity.add(capacity);
    }

    protected void updateAssetSpecifications(Asset asset, COBieAttributeImport cobieAttributeImport, List<SpecificationUnit> specificationUnits) {
        Specification specification = new Specification();
        specification.specificationValue = cobieAttributeImport.attributeValue;

        for (SpecificationUnit specificationUnit : specificationUnits) {
            if (specificationUnit.specificationUnitText.equalsIgnoreCase(cobieAttributeImport.attributeUnitCode)) {
                specification.specificationUnit = specificationUnit.specificationUnitText;
                break;
            }
        }

        if (specification.specificationUnit == null) {
            throw new ApplicationException("The attribute has an invalid Specification Unit.");
        }

        if (asset.features == null) {
            asset.features = new Features();
        }
        if (asset.features.specifications == null) {
            asset.features.specifications = new ArrayList<>();
        }
        asset.features.specifications.add(specification);
    }

    protected void updateSpaceDesignCode(Space space, COBieAttributeImport cobieAttributeImport) {
        space.designCode = cobieAttributeImport.attributeValue;
        SpaceType designSpaceType = spaceManagementService.getSpaceTypeBySubtype(cobieAttributeImport.attributeValue);
        if (designSpaceType != null) {
            space.designSpaceTypeRef = (SpaceTypeRef) designSpaceType.getRef();
        } else {
            cobieAttributeImport.processErrorMessage = "Unable to find design code '"
                    + cobieAttributeImport.attributeValue + "'";
            throw new ApplicationException(cobieAttributeImport.processErrorMessage);
        }
    }

    protected void updateSpaceDataDrops(Space space, COBieAttributeImport cobieAttributeImport) {
        RoomDataDrop roomDataDrop = new RoomDataDrop();
        roomDataDrop.dataDropId = cobieAttributeImport.attributeValue;
        if (space.dataDrops == null) {
            space.dataDrops = new ArrayList<>();
        }
        space.dataDrops.add(roomDataDrop);
    }

    protected void updateSpacePhones(Space space, COBieAttributeImport cobieAttributeImport) {
        RoomPhone roomPhone = new RoomPhone();
        roomPhone.phoneExtension = cobieAttributeImport.attributeValue;
        roomPhone.phoneClass = getPhoneClass(cobieAttributeImport.attributeUnitCode);
        roomPhone.jackId = cobieAttributeImport.attributeDescription;
        if (space.phones == null) {
            space.phones = new ArrayList<>();
        }
        space.phones.add(roomPhone);
    }

    protected void updateSpaceHazards(Space space, COBieAttributeImport cobieAttributeImport) {
        RoomHazard roomHazard = new RoomHazard();
        HazardType hazardType = spaceManagementService.getRoomHazardType(cobieAttributeImport.attributeValue);
        if (hazardType != null) {
            roomHazard.hazardTypeRef = (HazardTypeRef) hazardType.getRef();
            if (space.hazards == null) {
                space.hazards = new ArrayList<>();
            }
            space.hazards.add(roomHazard);
        } else {
            cobieAttributeImport.processErrorMessage = "Invalid room hazard value specified.";
            throw new ApplicationException(cobieAttributeImport.processErrorMessage);
        }
    }

    protected void updateSpaceFeatures(Space space, COBieAttributeImport cobieAttributeImport) {
        if (space.attributes == null) {
            space.attributes = new ArrayList<>();
        } else {
            for (RoomAttribute roomAttribute : space.attributes) {
                if (roomAttribute.attributeTypeRef.type.equalsIgnoreCase(cobieAttributeImport.attributeDescription) &&
                        roomAttribute.attributeTypeRef.name.equalsIgnoreCase(cobieAttributeImport.attributeValue)) {
                    throw new ApplicationException(DUPLICATE_ATTRIBUTE_ERROR_MESSAGE);
                }
            }
        }

        RoomAttribute roomAttribute = new RoomAttribute();
        AttributeType attributeType = spaceManagementService.getRoomAttributeType(cobieAttributeImport.attributeDescription, cobieAttributeImport.attributeValue);
        if (attributeType != null) {
            roomAttribute.attributeTypeRef = (AttributeTypeRef) attributeType.getRef();
            roomAttribute.value = cobieAttributeImport.attributeUnitCode;

            space.attributes.add(roomAttribute);
        } else {
            cobieAttributeImport.processErrorMessage = "Unable to find attribute type with Group: '" +
                    cobieAttributeImport.attributeDescription + "' and Name: '" + cobieAttributeImport.attributeValue + "'";
            throw new ApplicationException(cobieAttributeImport.processErrorMessage);
        }
    }

    protected void applyStatusCodeToList(List<COBieAttributeImport> list, String statusCode) {
        list.forEach(record -> record.statusCode = statusCode);
    }
}
