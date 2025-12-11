package logicole.gateway.services.spacemanagement.cobie;

import logicole.common.datamodels.space.Floor;
import logicole.common.datamodels.space.cobie.staging.COBieFloorImportSummary;
import logicole.common.datamodels.space.cobie.staging.COBieStatusCode;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.spacemanagement.COBieMicroserviceClient;
import logicole.gateway.services.spacemanagement.SpaceManagementService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class COBieFloorService {
    @Inject
    private SpaceManagementService spaceManagementService;
    @Inject
    private COBieBackgroundRequestService cobieBackgroundRequestService;
    @Inject
    private COBieMicroserviceClient cobieMicroserviceClient;

    public static final int CHUNK_SIZE = 25;

    public int processCOBieFloorImports(String cobieProcessDataRequestId, List<String> cobieFloorImportIds) {
        List<COBieFloorImportSummary> failedCobieFloorImportSummaries = new ArrayList<>();
        List<COBieFloorImportSummary> cobieFloorImportSummaries = cobieMicroserviceClient.getMicroserviceApi()
                .getCOBieFloorImportSummariesByIdList(cobieFloorImportIds);
        validateFloorImports(cobieFloorImportSummaries, failedCobieFloorImportSummaries);
        processFailures(failedCobieFloorImportSummaries);
        return processFloorImports(cobieProcessDataRequestId, cobieFloorImportSummaries);
    }

    public void saveCOBieFloorImports(String cobieProcessDataRequestId,
            List<COBieFloorImportSummary> cobieFloorImportSummaries) {
        cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                "  Saving COBie floor records.");
        saveCOBieFloorImports(cobieFloorImportSummaries);
    }

    public void deleteCOBieFloorImports(String cobieProcessDataRequestId, List<String> idsToDeleteList) {
        cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                "  Deleting COBie floor records.");
        deleteCOBieFloorImports(idsToDeleteList);
    }

    public void findDuplicateCOBieFloors(String cobieProcessDataRequestId, List<String> cobieFloorImportIds) {
        List<COBieFloorImportSummary> cobieFloorImportSummaries = cobieMicroserviceClient.getMicroserviceApi()
                .getCOBieFloorImportSummariesByIdList(cobieFloorImportIds);
        List<Floor> existingFloors = spaceManagementService
                .getFloorsByFacilityId(cobieFloorImportSummaries.get(0).facilityRef.id);

        for (int current = 0; current < cobieFloorImportSummaries.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(cobieFloorImportSummaries.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Finding duplicate floor records " + current + " to " + toIndex + ".");
            List<COBieFloorImportSummary> sublist = cobieFloorImportSummaries.subList(current, toIndex);
            findDuplicateCOBieFloors(sublist, existingFloors);
        }
    }

    protected void deleteCOBieFloorImports(List<String> idsToDeleteList) {
        cobieMicroserviceClient.getMicroserviceApi().deleteCOBieFloorImports(idsToDeleteList);
    }

    protected void saveCOBieFloorImports(List<COBieFloorImportSummary> cobieFloorImportSummaries) {
        for (COBieFloorImportSummary cobieFloorImportSummary : cobieFloorImportSummaries) {
            cobieMicroserviceClient.getMicroserviceApi().saveCOBieFloorImportSummary(cobieFloorImportSummary);
        }
    }

    protected int processFloorImports(String cobieProcessDataRequestId,
            List<COBieFloorImportSummary> cobieFloorImportSummaries) {
        int successCount = 0;
        for (int current = 0; current < cobieFloorImportSummaries.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(cobieFloorImportSummaries.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Processing floor records " + current + " to " + toIndex + ".");
            List<COBieFloorImportSummary> sublist = cobieFloorImportSummaries.subList(current, toIndex);
            List<COBieFloorImportSummary> failedCobieFloorImportSummaries = new ArrayList<>();
            List<COBieFloorImportSummary> successCobieFloorImportSummaries = new ArrayList<>();
            createAndUpdateFloors(sublist, failedCobieFloorImportSummaries, successCobieFloorImportSummaries);
            successCount += successCobieFloorImportSummaries.size();
            processFailures(failedCobieFloorImportSummaries);
            processSuccesses(successCobieFloorImportSummaries);
        }
        return successCount;
    }

    protected void createAndUpdateFloors(List<COBieFloorImportSummary> summaryList,
            List<COBieFloorImportSummary> failedCobieFloorImportSummaries,
            List<COBieFloorImportSummary> successCobieFloorImportSummaries) {
        for (COBieFloorImportSummary summary : summaryList) {
            try {
                Floor floorToImport = spaceManagementService.getCOBieFloor(summary);
                String facilityId = floorToImport.facilityRef.id;
                String floorNumber = floorToImport.identifier;
                Floor floor = spaceManagementService.getFloorByFloorNumber(facilityId, floorNumber);
                if (!Objects.isNull(floor)) {
                    floor = mergeFloorChanges(floor, floorToImport);
                    spaceManagementService.updateFloor(floor);
                } else {
                    spaceManagementService.addFloorToFacility(facilityId, floorToImport);
                }
                successCobieFloorImportSummaries.add(summary);
            } catch (ApplicationException e) {
                summary.processErrorMessage = e.getMessage();
                failedCobieFloorImportSummaries.add(summary);
            }
        }
    }
    
    protected void findDuplicateCOBieFloors(List<COBieFloorImportSummary> cobieFloorImportSummaries,
        List<Floor> existingFloors) {
        for (COBieFloorImportSummary cobieFloorImportSummary : cobieFloorImportSummaries) {
            boolean isDuplicate = false;
            for (Floor existingFloor : existingFloors) {
                if (existingFloor.identifier.equalsIgnoreCase(cobieFloorImportSummary.cobieFloorName)) {
                    cobieFloorImportSummary.processErrorMessage = "A Floor with this Floor Number already exists.";
                    isDuplicate = true;
                    break;
                }
            }

            if (!isDuplicate) {
                cobieFloorImportSummary.processErrorMessage = null;
            }

        }
        saveCOBieFloorImports(cobieFloorImportSummaries);
    }

    protected void validateFloorImports(List<COBieFloorImportSummary> cobieFloorImportSummaries,
            List<COBieFloorImportSummary> failedCobieFloorImportSummaries) {

        Iterator<COBieFloorImportSummary> iterator = cobieFloorImportSummaries.iterator();
        while (iterator.hasNext()) {
            COBieFloorImportSummary cobieFloorImportSummary = iterator.next();
            if (StringUtil.isEmptyOrNull(cobieFloorImportSummary.cobieFloorName)) {
                cobieFloorImportSummary.processErrorMessage = "The Floor does not have a Floor Number.";
                failedCobieFloorImportSummaries.add(cobieFloorImportSummary);
                iterator.remove();
            }
        }
    }

    protected void processSuccesses(List<COBieFloorImportSummary> successCobieFloorImportSummaries) {
        // Delete successes
        List<String> successCobieFloorImportIds = new ArrayList<>();
        for (COBieFloorImportSummary cobieFloorImportSummary : successCobieFloorImportSummaries) {
            cobieFloorImportSummary.statusCode = COBieStatusCode.SUCCESSFULLY_PROCESSED;
            successCobieFloorImportIds.add(cobieFloorImportSummary.getId());
        }
        deleteCOBieFloorImports(successCobieFloorImportIds);
    }

    protected void processFailures(List<COBieFloorImportSummary> failedCobieFloorImportSummaries) {
        // Update the Error Message for failures
        if (!failedCobieFloorImportSummaries.isEmpty()) {
            applyStatusCodeToList(failedCobieFloorImportSummaries, COBieStatusCode.FAILED_TO_PROCESS);
            String cobieFileImportId = failedCobieFloorImportSummaries.get(0).cobieFileImportId;
            cobieBackgroundRequestService.addCOBieImportInformationMessage(cobieFileImportId,
                    "  Unable to process " + failedCobieFloorImportSummaries.size() + " floor imports.");
            saveCOBieFloorImports(failedCobieFloorImportSummaries);
        }
    }

    protected void applyStatusCodeToList(List<COBieFloorImportSummary> list, String statusCode) {
        list.forEach(record -> record.statusCode = statusCode);
    }

    protected Floor mergeFloorChanges(Floor floor, Floor floorToImport) {
        // COBie Import can update description, elevation, and height
        floor.description = floorToImport.description;
        floor.elevation = floorToImport.elevation;
        floor.height = floorToImport.height;
        return floor;
    }
}
