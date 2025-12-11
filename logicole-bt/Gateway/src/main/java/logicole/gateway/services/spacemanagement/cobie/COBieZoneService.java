package logicole.gateway.services.spacemanagement.cobie;

import logicole.common.datamodels.space.Zone;
import logicole.common.datamodels.space.cobie.staging.COBieStatusCode;
import logicole.common.datamodels.space.cobie.staging.COBieZoneImportSummary;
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
public class COBieZoneService {
    @Inject
    private SpaceManagementService spaceManagementService;
    @Inject
    private COBieBackgroundRequestService cobieBackgroundRequestService;
    @Inject
    private COBieMicroserviceClient cobieMicroserviceClient;

    public static final int CHUNK_SIZE = 25;

    public int processCOBieZoneImports(String cobieProcessDataRequestId,
                                       List<String> cobieZoneImportIds) {
        List<COBieZoneImportSummary> failedCobieZoneImportSummaries = new ArrayList<>();
        List<COBieZoneImportSummary> cobieZoneImportSummaries =
                cobieMicroserviceClient.getMicroserviceApi().getCOBieZoneImportSummariesByIdList(cobieZoneImportIds);
        validateZoneImports(cobieZoneImportSummaries, failedCobieZoneImportSummaries);
        processFailures(failedCobieZoneImportSummaries);
        return processZoneImports(cobieProcessDataRequestId, cobieZoneImportSummaries);
    }

    public void saveCOBieZoneImports(String cobieProcessDataRequestId,
            List<COBieZoneImportSummary> cobieZoneImportSummaries) {
        cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                "  Saving COBie zone records.");
        saveCOBieZoneImports(cobieZoneImportSummaries);
    }

    public void deleteCOBieZoneImports(String cobieProcessDataRequestId, List<String> idsToDeleteList) {
        cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                "  Deleting COBie zone records.");
        deleteCOBieZoneImports(idsToDeleteList);
    }

    public void findDuplicateCOBieZones(String cobieProcessDataRequestId, List<String> cobieZoneImportIds) {
        List<COBieZoneImportSummary> cobieZoneImportSummaries = cobieMicroserviceClient.getMicroserviceApi()
                .getCOBieZoneImportSummariesByIdList(cobieZoneImportIds);
        List<Zone> existingZones = spaceManagementService
                .getZonesByFacilityId(cobieZoneImportSummaries.get(0).facilityRef.id);

        for (int current = 0; current < cobieZoneImportSummaries.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(cobieZoneImportSummaries.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Finding duplicate zone records " + current + " to " + toIndex + ".");
            List<COBieZoneImportSummary> sublist = cobieZoneImportSummaries.subList(current, toIndex);
            findDuplicateCOBieZones(sublist, existingZones);
        }
    }

    protected void deleteCOBieZoneImports(List<String> idsToDeleteList) {
        cobieMicroserviceClient.getMicroserviceApi().deleteCOBieZoneImports(idsToDeleteList);
    }

    protected void saveCOBieZoneImports(List<COBieZoneImportSummary> cobieZoneImportSummaries) {
        for (COBieZoneImportSummary cobieZoneImportSummary : cobieZoneImportSummaries) {
            cobieMicroserviceClient.getMicroserviceApi().saveCOBieZoneImportSummary(cobieZoneImportSummary);
        }
    }

    public int processZoneImports(String cobieProcessDataRequestId,
            List<COBieZoneImportSummary> cobieZoneImportSummaries)  {
        int successCount = 0;
        for (int current = 0; current < cobieZoneImportSummaries.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(cobieZoneImportSummaries.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                        " Processing zone records " + current + " to " + toIndex + ".");
            List<COBieZoneImportSummary> sublist = cobieZoneImportSummaries.subList(current, toIndex);
            List<COBieZoneImportSummary> failedCobieZoneImportSummaries = new ArrayList<>();
            List<COBieZoneImportSummary> successCobieZoneImportSummaries = new ArrayList<>();
            createAndUpdateZones(sublist, failedCobieZoneImportSummaries, successCobieZoneImportSummaries);
            successCount += successCobieZoneImportSummaries.size();
            processFailures(failedCobieZoneImportSummaries);
            processSuccesses(successCobieZoneImportSummaries);
        }
        return successCount;
    }

    protected void createAndUpdateZones(List<COBieZoneImportSummary> summaryList,
            List<COBieZoneImportSummary> failedCobieSpaceImportSummaries,
            List<COBieZoneImportSummary> successCobieSpaceImportSummaries) {

        for (COBieZoneImportSummary summary : summaryList) {
            try {
                Zone zoneToImport = spaceManagementService.getCOBieZone(summary);
                String facilityId = zoneToImport.facilityRef.id;
                String zoneTypeId = zoneToImport.zoneTypeRef.id;
                Zone zone = spaceManagementService.getFacilityZoneByTypeId(facilityId, zoneTypeId);
                if (!Objects.isNull(zone)) {
                    spaceManagementService.updateCOBieZone(summary);
                } else {
                    spaceManagementService.createCOBieZone(summary);
                }
                successCobieSpaceImportSummaries.add(summary);
            } catch (ApplicationException e) {
                summary.processErrorMessage = e.getMessage();
                failedCobieSpaceImportSummaries.add(summary);
            }
        }
    }

    protected void processSuccesses(List<COBieZoneImportSummary> cobieZoneImportSummaries) {
        // Delete successes
        List<String> successCobieZoneImportIds = new ArrayList<>();
        for (COBieZoneImportSummary cobieZoneImportSummary : cobieZoneImportSummaries) {
            cobieZoneImportSummary.statusCode = COBieStatusCode.SUCCESSFULLY_PROCESSED;
            successCobieZoneImportIds.add(cobieZoneImportSummary.getId());
        }
        deleteCOBieZoneImports(successCobieZoneImportIds);
    }

    protected void processFailures(List<COBieZoneImportSummary> failedCobieZoneImportSummaries) {
        // Update the Error Message for failures
        if (!failedCobieZoneImportSummaries.isEmpty()) {
            applyStatusCodeToList(failedCobieZoneImportSummaries, COBieStatusCode.FAILED_TO_PROCESS);
            String cobieFileImportId = failedCobieZoneImportSummaries.get(0).cobieFileImportId;
            cobieBackgroundRequestService.addCOBieImportInformationMessage(cobieFileImportId,
                    "  Unable to process " + failedCobieZoneImportSummaries.size() + " zone imports.");
            saveCOBieZoneImports(failedCobieZoneImportSummaries);
        }
    }

    protected void findDuplicateCOBieZones(List<COBieZoneImportSummary> cobieZoneImportSummaries, List<Zone> existingZones) {
        for (COBieZoneImportSummary cobieZoneImportSummary : cobieZoneImportSummaries) {
            boolean isDuplicate = false;
            for (Zone existingSpace : existingZones) {
                if (existingSpace.name.equalsIgnoreCase(cobieZoneImportSummary.zoneName)) {
                    cobieZoneImportSummary.processErrorMessage = "A Zone with this Zone Name already exists.";
                    isDuplicate = true;
                    break;
                }
            }

            if (!isDuplicate) {
                cobieZoneImportSummary.processErrorMessage = null;
            }
        }

        saveCOBieZoneImports(cobieZoneImportSummaries);
    }

    protected void validateZoneImports(List<COBieZoneImportSummary> cobieZoneImportSummaries,
                                       List<COBieZoneImportSummary> failedCobieZoneImportSummaries) {
        Iterator<COBieZoneImportSummary> iterator = cobieZoneImportSummaries.iterator();
        while (iterator.hasNext()) {
            COBieZoneImportSummary cobieZoneImportSummary = iterator.next();
            List<String> missingFields = new ArrayList<>();
            if (StringUtil.isEmptyOrNull(cobieZoneImportSummary.zoneName)) {
                missingFields.add("Zone Name");
            }
            if (StringUtil.isEmptyOrNull(cobieZoneImportSummary.zoneCategory)) {
                missingFields.add("Zone Type");
            }
            if (!missingFields.isEmpty()) {
                cobieZoneImportSummary.processErrorMessage = "The Zone record is missing one or more required fields: " +
                    String.join(",", missingFields);
                failedCobieZoneImportSummaries.add(cobieZoneImportSummary);
                iterator.remove();
            }
        }
    }

    protected void applyStatusCodeToList(List<COBieZoneImportSummary> list, String statusCode) {
        list.forEach(record -> record.statusCode = statusCode);
    }
}
