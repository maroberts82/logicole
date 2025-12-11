package logicole.servers.spacemanagement.dao;


import logicole.common.datamodels.space.staging.FloorPlanConversionHistory;
import logicole.common.datamodels.space.staging.EFloorPlanConversionStatus;
import logicole.common.datamodels.space.staging.StagingFloorPlan;
import logicole.common.general.util.DateUtil;

import javax.enterprise.context.Dependent;
import java.util.Date;

@Dependent
public class StagingFloorPlanDao extends BaseSpaceDao<StagingFloorPlan> {

    private static final String COLLECTION_NAME = "StagingFloorPlan";

    public StagingFloorPlanDao() {
        super(StagingFloorPlan.class, COLLECTION_NAME, true);
    }

    public StagingFloorPlan addConversionHistory(String stagingFloorPlanId, String outputFileName) {
        FloorPlanConversionHistory history = new FloorPlanConversionHistory();
        history.conversionDate = new Date();
        history.outputFileName = outputFileName;
        return findAndUpdateField(stagingFloorPlanId, "floorPlanConversionHistory", history);
    }

    public StagingFloorPlan updateStatus(String stagingFloorPlanId, EFloorPlanConversionStatus newStatus) {
        return findAndUpdateField(stagingFloorPlanId, "conversionStatus", newStatus.name());
    }

    public StagingFloorPlan addProcessingInformation(String stagingFloorPlanId, String logMessage) {
        String formattedMessage = DateUtil.getFriendlyDateTimeString(new Date()) + " " + logMessage + "\r\n";
        return findAndAppendToList(stagingFloorPlanId, "conversionInformation", formattedMessage);
    }

    public StagingFloorPlan updateUnitOfMeasure(String stagingFloorPlanId, String unitOfMeasure) {
        return findAndUpdateField(stagingFloorPlanId, "unitOfMeasure", unitOfMeasure);
    }

    public StagingFloorPlan addInformationMessage(String stagingFloorPlanId, String message) {
        return findAndAppendToList(stagingFloorPlanId, "information", message);
    }

    public StagingFloorPlan addWarningMessage(String stagingFloorPlanId, String message) {
        return findAndAppendToList(stagingFloorPlanId, "warnings", message);
    }

    public StagingFloorPlan addErrorMessage(String stagingFloorPlanId, String message) {
        return findAndAppendToList(stagingFloorPlanId, "errors", message);
    }

    public StagingFloorPlan addDiagnosticMessage(String stagingFloorPlanId, String message) {
        return findAndAppendToList(stagingFloorPlanId, "diagnostics", message);
    }
}
