package logicole.common.datamodels.equipment.workflow.definition;

public class Rules {
    public Boolean allowReviewBypassOnApprove;
    public Boolean allowReviewSelection;
    public Boolean allowForceUp;
    public Boolean allowAutoApproveAfterReview;
    public Boolean allowModify;
    public Boolean allowReject;
    public Boolean allowHold;
    public Boolean allowRework;
    public Boolean allowRequestCancel;
    public Boolean allowCancel;
    public Boolean allowOwnerOverrideNegativeReviews;
    public Boolean allowRetract;
    public Boolean allowReSendToPrioritization;
    public Boolean allowNoteConcern;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Rules rulesDO = (Rules) o;

        if (allowReviewBypassOnApprove != rulesDO.allowReviewBypassOnApprove) return false;
        if (allowReviewSelection != rulesDO.allowReviewSelection) return false;
        if (allowForceUp != rulesDO.allowForceUp) return false;
        if (allowAutoApproveAfterReview != rulesDO.allowAutoApproveAfterReview) return false;
        if (allowModify != rulesDO.allowModify) return false;
        if (allowReject != rulesDO.allowReject) return false;
        if (allowHold != rulesDO.allowHold) return false;
        if (allowRework != rulesDO.allowRework) return false;
        if (allowRequestCancel != rulesDO.allowRequestCancel) return false;
        if (allowCancel != rulesDO.allowCancel) return false;
        if (allowOwnerOverrideNegativeReviews != rulesDO.allowOwnerOverrideNegativeReviews) return false;
        if (allowRetract != rulesDO.allowRetract) return false;
        if (allowReSendToPrioritization != rulesDO.allowReSendToPrioritization) return false;
        return allowNoteConcern == rulesDO.allowNoteConcern;

    }

    @Override
    public int hashCode() {
        int result = (allowReviewBypassOnApprove ? 1 : 0);
        result = 31 * result + (allowReviewSelection ? 1 : 0);
        result = 31 * result + (allowForceUp ? 1 : 0);
        result = 31 * result + (allowAutoApproveAfterReview ? 1 : 0);
        result = 31 * result + (allowModify ? 1 : 0);
        result = 31 * result + (allowReject ? 1 : 0);
        result = 31 * result + (allowHold ? 1 : 0);
        result = 31 * result + (allowRework ? 1 : 0);
        result = 31 * result + (allowRequestCancel ? 1 : 0);
        result = 31 * result + (allowCancel ? 1 : 0);
        result = 31 * result + (allowOwnerOverrideNegativeReviews ? 1 : 0);
        result = 31 * result + (allowRetract ? 1 : 0);
        result = 31 * result + (allowReSendToPrioritization ? 1 : 0);
        result = 31 * result + (allowNoteConcern ? 1 : 0);
        return result;
    }
}
