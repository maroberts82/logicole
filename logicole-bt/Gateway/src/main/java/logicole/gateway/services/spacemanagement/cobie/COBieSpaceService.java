package logicole.gateway.services.spacemanagement.cobie;

import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.space.cobie.staging.COBieSpaceImportSummary;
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
public class COBieSpaceService {
    @Inject
    private SpaceManagementService spaceManagementService;
    @Inject
    private COBieBackgroundRequestService cobieBackgroundRequestService;
    @Inject
    private COBieMicroserviceClient cobieMicroserviceClient;

    public static final int CHUNK_SIZE = 25;

    public int processCOBieSpaceImports(String cobieProcessDataRequestId, List<String> cobieSpaceImportIds) {
        List<COBieSpaceImportSummary> failedCobieSpaceImportSummaries = new ArrayList<>();
        List<COBieSpaceImportSummary> cobieSpaceImportSummaries = cobieMicroserviceClient.getMicroserviceApi()
                .getCOBieSpaceImportSummariesByIdList(cobieSpaceImportIds);
        validateSpaceImports(cobieSpaceImportSummaries, failedCobieSpaceImportSummaries);
        processFailures(failedCobieSpaceImportSummaries);
        return processSpaceImports(cobieProcessDataRequestId, cobieSpaceImportSummaries);
    }

    public void saveCOBieSpaceImports(String cobieProcessDataRequestId,
            List<COBieSpaceImportSummary> cobieSpaceImportSummaries) {
        cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                "  Saving COBie space records.");
        saveCOBieSpaceImports(cobieSpaceImportSummaries);
    }

    public void deleteCOBieSpaceImports(String cobieProcessDataRequestId, List<String> idsToDeleteList) {
        cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                "  Deleting COBie space records.");
        deleteCOBieSpaceImports(idsToDeleteList);
    }

    public void findDuplicateCOBieSpaces(String cobieProcessDataRequestId, List<String> cobieSpaceImportIds) {
        List<COBieSpaceImportSummary> cobieSpaceImportSummaries = cobieMicroserviceClient.getMicroserviceApi()
                .getCOBieSpaceImportSummariesByIdList(cobieSpaceImportIds);
        List<Space> existingSpaces = spaceManagementService
                .getRoomsByFacilityId(cobieSpaceImportSummaries.get(0).facilityRef.id);

        for (int current = 0; current < cobieSpaceImportSummaries.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(cobieSpaceImportSummaries.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Finding duplicate space records " + current + " to " + toIndex + ".");
            List<COBieSpaceImportSummary> sublist = cobieSpaceImportSummaries.subList(current, toIndex);
            findDuplicateCOBieSpaces(sublist, existingSpaces);
        }
    }

    protected void deleteCOBieSpaceImports(List<String> idsToDeleteList) {
        cobieMicroserviceClient.getMicroserviceApi().deleteCOBieSpaceImports(idsToDeleteList);
    }

    protected void saveCOBieSpaceImports(List<COBieSpaceImportSummary> cobieSpaceImportSummaries) {
        for (COBieSpaceImportSummary cobieSpaceImportSummary : cobieSpaceImportSummaries) {
            cobieMicroserviceClient.getMicroserviceApi().saveCOBieSpaceImportSummary(cobieSpaceImportSummary);
        }
    }

    protected int processSpaceImports(String cobieProcessDataRequestId,
            List<COBieSpaceImportSummary> cobieSpaceImportSummaries) {
        int successCount = 0;
        for (int current = 0; current < cobieSpaceImportSummaries.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(cobieSpaceImportSummaries.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Processing space records " + current + " to " + toIndex + ".");
            List<COBieSpaceImportSummary> sublist = cobieSpaceImportSummaries.subList(current, toIndex);
            List<COBieSpaceImportSummary> failedCobieSpaceImportSummaries = new ArrayList<>();
            List<COBieSpaceImportSummary> successCobieSpaceImportSummaries = new ArrayList<>();
            createAndUpdateRooms(sublist, failedCobieSpaceImportSummaries, successCobieSpaceImportSummaries);
            successCount += successCobieSpaceImportSummaries.size();
            processFailures(failedCobieSpaceImportSummaries);
            processSuccesses(successCobieSpaceImportSummaries);
        }
        return successCount;
    }

    protected void createAndUpdateRooms(List<COBieSpaceImportSummary> summaryList,
            List<COBieSpaceImportSummary> failedCobieSpaceImportSummaries,
            List<COBieSpaceImportSummary> successCobieSpaceImportSummaries) {
        for (COBieSpaceImportSummary summary : summaryList) {
            try {
                Space spaceToImport = spaceManagementService.getCOBieSpace(summary);
                String facilityId = spaceToImport.facilityRef.id;
                String roomNumber = spaceToImport.identifier;
                Space space = getRoomByRoomNumber(facilityId, roomNumber);
                if (!Objects.isNull(space)) {
                    space = mergeSpaceChanges(space, spaceToImport);
                    spaceManagementService.updateRoom(space);
                } else {
                    spaceManagementService.createRoom(spaceToImport);
                }
                successCobieSpaceImportSummaries.add(summary);
            } catch (ApplicationException e) {
                summary.processErrorMessage = e.getMessage();
                failedCobieSpaceImportSummaries.add(summary);
            }
        }
    }

    protected Space getRoomByRoomNumber(String facilityId, String roomNumber) {
        Space space = null;
        try {
            space = spaceManagementService.getRoomByRoomNumber(facilityId, roomNumber);
        } catch (ApplicationException ae) {
            space = null;
        }
        return space;
    }

    protected void findDuplicateCOBieSpaces(List<COBieSpaceImportSummary> cobieSpaceImportSummaries,
            List<Space> existingSpaces) {
        for (COBieSpaceImportSummary cobieSpaceImportSummary : cobieSpaceImportSummaries) {
            boolean isDuplicate = false;
            for (Space existingSpace : existingSpaces) {
                if (existingSpace.identifier.equalsIgnoreCase(cobieSpaceImportSummary.localRoomNumber)) {
                    cobieSpaceImportSummary.processErrorMessage = "A Space with this Room Number already exists.";
                    isDuplicate = true;
                    break;
                }
            }

            if (!isDuplicate) {
                cobieSpaceImportSummary.processErrorMessage = null;
            }
        }

        saveCOBieSpaceImports(cobieSpaceImportSummaries);
    }

    protected void validateSpaceImports(List<COBieSpaceImportSummary> cobieSpaceImportSummaries,
            List<COBieSpaceImportSummary> failedCobieSpaceImportSummaries) {
        Iterator<COBieSpaceImportSummary> iterator = cobieSpaceImportSummaries.iterator();
        while (iterator.hasNext()) {
            COBieSpaceImportSummary cobieSpaceImportSummary = iterator.next();
            ArrayList<String> missingFields = new ArrayList<>();
            if (StringUtil.isEmptyOrNull(cobieSpaceImportSummary.localRoomNumber)) {
                missingFields.add("Room Number");
            }
            if (StringUtil.isEmptyOrNull(cobieSpaceImportSummary.departmentName)) {
                missingFields.add("Department Name");
            }
            if (StringUtil.isEmptyOrNull(cobieSpaceImportSummary.serviceName)) {
                missingFields.add("Service Name");
            }
            if (StringUtil.isEmptyOrNull(cobieSpaceImportSummary.roomCode)) {
                missingFields.add("Room Code");
            }
            if (!missingFields.isEmpty()) {
                cobieSpaceImportSummary.processErrorMessage = "The Space record is missing one or more required fields: "
                        + String.join(", ", missingFields);
                failedCobieSpaceImportSummaries.add(cobieSpaceImportSummary);
                iterator.remove();
            }
        }
    }

    protected void processSuccesses(List<COBieSpaceImportSummary> successCobieSpaceImportSummaries) {
        // Delete successes
        List<String> successCobieSpaceImportIds = new ArrayList<>();
        for (COBieSpaceImportSummary successCobieSpaceImportSummary : successCobieSpaceImportSummaries) {
            successCobieSpaceImportSummary.statusCode = COBieStatusCode.SUCCESSFULLY_PROCESSED;
            successCobieSpaceImportIds.add(successCobieSpaceImportSummary.getId());
        }
        deleteCOBieSpaceImports(successCobieSpaceImportIds);
    }

    protected void processFailures(List<COBieSpaceImportSummary> failedCobieSpaceImportSummaries) {
        // Update the Error Message for failures
        if (!failedCobieSpaceImportSummaries.isEmpty()) {
            applyStatusCodeToList(failedCobieSpaceImportSummaries, COBieStatusCode.FAILED_TO_PROCESS);
            String cobieFileImportId = failedCobieSpaceImportSummaries.get(0).cobieFileImportId;
            cobieBackgroundRequestService.addCOBieImportInformationMessage(cobieFileImportId,
                    "  Unable to process " + failedCobieSpaceImportSummaries.size() + " space imports.");
            saveCOBieSpaceImports(failedCobieSpaceImportSummaries);
        }
    }

    protected void applyStatusCodeToList(List<COBieSpaceImportSummary> list, String statusCode) {
        list.forEach(record -> record.statusCode = statusCode);
    }

    protected Space mergeSpaceChanges(Space space, Space spaceToImport) {
        // getCobieSpace has already resumed all updated references and set properties
        // in spaceToImport
        space.floorRef = spaceToImport.floorRef;
        space.localName = spaceToImport.localName;
        space.currentCode = spaceToImport.currentCode;
        space.designCode = spaceToImport.designCode;
        space.currentSpaceTypeRef = spaceToImport.currentSpaceTypeRef;
        space.designSpaceTypeRef = spaceToImport.designSpaceTypeRef;
        space.signageName = spaceToImport.signageName;
        space.measurement = spaceToImport.measurement;
        space.occupants = spaceToImport.occupants;
        return space;
    }
}
