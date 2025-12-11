package logicole.servers.maintenance.business.validator;


import logicole.common.datamodels.maintenance.technician.MasterTrainingRecord;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MasterTrainingRecordValidator extends BaseMaintenanceValidator {

    protected static final String SITE_DOES_NOT_MATCH_MASTER_TRAINING_RECORD_SITE = "Master training record may not be updated for different site";
    protected static final String MASTER_TRAINING_RECORD_REQUIRED = "Master training record is required";

    public void validateAdd(MasterTrainingRecord masterTrainingRecord) {
        throwExceptionIfNull(masterTrainingRecord, MASTER_TRAINING_RECORD_REQUIRED);
    }

    public void validateUpdate(String userSite, MasterTrainingRecord masterTrainingRecord) {
        validateAdd(masterTrainingRecord);
        throwExceptionIfNull(masterTrainingRecord.getId(), MASTER_TRAINING_RECORD_REQUIRED);
        throwExceptionIfSiteDoesNotMatchUserSite(userSite, masterTrainingRecord.managedByNodeRef.id);
    }

    public void validateDelete(String userSite, MasterTrainingRecord masterTrainingRecord) {
        throwExceptionIfNull(masterTrainingRecord, MASTER_TRAINING_RECORD_REQUIRED);
        throwExceptionIfNull(masterTrainingRecord.getId(), MASTER_TRAINING_RECORD_REQUIRED);
        throwExceptionIfSiteDoesNotMatchUserSite(userSite, masterTrainingRecord.managedByNodeRef.id);
    }

    private void throwExceptionIfSiteDoesNotMatchUserSite(String userSite, String masterTrainingRecordSite) {
        throwExceptionIfTrue(!userSite.equals(masterTrainingRecordSite), SITE_DOES_NOT_MATCH_MASTER_TRAINING_RECORD_SITE);
    }
}
