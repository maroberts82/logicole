package logicole.gateway.services.spacemanagement.cobie;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.space.cobie.staging.COBieContactImportSummary;
import logicole.common.datamodels.space.cobie.staging.COBieFileImport;
import logicole.common.datamodels.space.cobie.staging.COBieStatusCode;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.asset.BusinessContactService;
import logicole.gateway.services.realproperty.FacilityService;
import logicole.gateway.services.spacemanagement.COBieMicroserviceClient;
import logicole.gateway.services.spacemanagement.SpaceManagementService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@ApplicationScoped
public class COBieContactService {
    @Inject
    private BusinessContactService businessContactService;
    @Inject
    private COBieBackgroundRequestService cobieBackgroundRequestService;
    @Inject
    private COBieMicroserviceClient cobieMicroserviceClient;
    @Inject
    private SpaceManagementService spaceManagementService;
    @Inject
    private FacilityService facilityService;

    public static final int CHUNK_SIZE = 25;

    public int processCOBieContactImports(String cobieProcessDataRequestId,
                                          List<String> cobieContactImportIds) {
        List<COBieContactImportSummary> failedCobieContactImportSummaries = new ArrayList<>();
        List<COBieContactImportSummary> cobieContactImportSummaries =
                cobieMicroserviceClient.getMicroserviceApi().getCOBieContactImportSummariesByIdList(cobieContactImportIds);

        validateContactImports(cobieContactImportSummaries, failedCobieContactImportSummaries);
        processFailures(failedCobieContactImportSummaries);
        return processContactImports(cobieProcessDataRequestId, cobieContactImportSummaries);
    }

    public void saveCOBieContactImports(String cobieProcessDataRequestId,
            List<COBieContactImportSummary> cobieContactImportSummaries) {
        cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                "  Saving COBie contact records.");
        saveCOBieContactImports(cobieContactImportSummaries);
    }

    public void deleteCOBieContactImports(String cobieProcessDataRequestId, List<String> idsToDeleteList) {
        cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                "  Deleting COBie contact records.");
        deleteCOBieContactImports(idsToDeleteList);
    }

    protected void saveCOBieContactImports(List<COBieContactImportSummary> cobieContactImportSummaries) {
        for (COBieContactImportSummary cobieContactImportSummary : cobieContactImportSummaries) {
            cobieMicroserviceClient.getMicroserviceApi().saveCOBieContactImportSummary(cobieContactImportSummary);
        }
    }

    protected void deleteCOBieContactImports(List<String> idsToDeleteList) {
        cobieMicroserviceClient.getMicroserviceApi().deleteCOBieContactImports(idsToDeleteList);
    }

    protected int processContactImports(String cobieProcessDataRequestId,
            List<COBieContactImportSummary> cobieContactImportSummaries) {
        int successCount = 0;
        String cobieFileImportId = cobieContactImportSummaries.get(0).cobieFileImportId;
        COBieFileImport cobieFileImport = spaceManagementService.getCOBieFileImportById(cobieFileImportId);

        for (COBieContactImportSummary cobieContactImportSummary : cobieContactImportSummaries) {
            cobieContactImportSummary.managedByNodeRef = cobieFileImport.managedByNodeRef;
        }

        for (int current = 0; current < cobieContactImportSummaries.size(); current += CHUNK_SIZE) {
            int toIndex = Math.min(cobieContactImportSummaries.size(), current + CHUNK_SIZE);
            cobieBackgroundRequestService.addCOBieProcessDataRequestInformationMessage(cobieProcessDataRequestId,
                    "  Processing contact records " + current + " to " + toIndex + ".");
            List<COBieContactImportSummary> sublist = cobieContactImportSummaries.subList(current, toIndex);
            List<COBieContactImportSummary> failedCobieContactImportSummaries = new ArrayList<>();
            List<COBieContactImportSummary> successCobieContactImportSummaries = new ArrayList<>();
            createContacts(sublist, failedCobieContactImportSummaries, successCobieContactImportSummaries);
            successCount += successCobieContactImportSummaries.size();
            processFailures(failedCobieContactImportSummaries);
            processSuccesses(successCobieContactImportSummaries);
        }
        return successCount;
    }

    protected void createContacts(List<COBieContactImportSummary> summaryList,
                                  List<COBieContactImportSummary> failedCobieContactImportSummaries,
                                  List<COBieContactImportSummary> successCobieContactImportSummaries) {
        for (COBieContactImportSummary summary : summaryList) {
            try {
                businessContactService.createCOBieContact(summary);
                successCobieContactImportSummaries.add(summary);
            } catch (ApplicationException e) {
                summary.processErrorMessage = e.getMessage();
                failedCobieContactImportSummaries.add(summary);
            }
        }
    }

    protected void processSuccesses(List<COBieContactImportSummary> cobieContactImportSummaries) {
        // Delete successes
        List<String> successCobieContactImportIds = new ArrayList<>();
        for (COBieContactImportSummary cobieContactImportSummary : cobieContactImportSummaries) {
            cobieContactImportSummary.statusCode = COBieStatusCode.SUCCESSFULLY_PROCESSED;
            successCobieContactImportIds.add(cobieContactImportSummary.getId());
        }
        deleteCOBieContactImports(successCobieContactImportIds);
    }

    protected void processFailures(List<COBieContactImportSummary> failedCobieContactImportSummaries) {
        // Update the Error Message for failures
        if (!failedCobieContactImportSummaries.isEmpty()) {
            applyStatusCodeToList(failedCobieContactImportSummaries, COBieStatusCode.FAILED_TO_PROCESS);
            String cobieFileImportId = failedCobieContactImportSummaries.get(0).cobieFileImportId;
            cobieBackgroundRequestService.addCOBieImportInformationMessage(cobieFileImportId,
                    "  Unable to process " + failedCobieContactImportSummaries.size() + 
                    " contact imports.");
            saveCOBieContactImports(failedCobieContactImportSummaries);
        }
    }

    protected void validateContactImports(List<COBieContactImportSummary> cobieContactImportSummaries,
                                          List<COBieContactImportSummary> failedCobieContactImportSummaries) {
        Iterator<COBieContactImportSummary> iterator = cobieContactImportSummaries.iterator();
        while (iterator.hasNext()) {
            COBieContactImportSummary cobieContactImportSummary = iterator.next();
            List<String> missingFields = new ArrayList<>();
            if (StringUtil.isEmptyOrNull(cobieContactImportSummary.pocFirstName)) {
                missingFields.add("First Name");
            }
            if (StringUtil.isEmptyOrNull(cobieContactImportSummary.pocLastName)) {
                missingFields.add("Last Name");
            }
            if (StringUtil.isEmptyOrNull(cobieContactImportSummary.organizationTypeName)) {
                missingFields.add("Business Type");
            }
            if (!missingFields.isEmpty()) {
                cobieContactImportSummary.processErrorMessage = "The Contact is missing one or more required fields: " +
                        String.join(", ", missingFields);
                failedCobieContactImportSummaries.add(cobieContactImportSummary);
                iterator.remove();
            }
        }
    }

    protected void applyStatusCodeToList(List<COBieContactImportSummary> list, String statusCode) {
        list.forEach(record -> record.statusCode = statusCode);
    }
}
