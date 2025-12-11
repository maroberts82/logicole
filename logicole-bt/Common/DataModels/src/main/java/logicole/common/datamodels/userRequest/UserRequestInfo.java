package logicole.common.datamodels.userRequest;

public class UserRequestInfo {
    public long preSubmittalRequests;
    public long sentToSupervisorForReworkRequests;
    public long withdrawnFromAccessManagerRequests;
    public long sentToAccessManagerForReviewRequests;
    public long withdrawnFromCandidateRequests;
    public long sentToCandidateForCompletionRequests;
    public long requirementVerificationRequests;
    public long approvedRequests;
    public long rejectedRequests;
    public long activatedRequests;
    public long cancelledRequests;
    public long userDeclinedRequests;
    public long totalRequests;

    public void calculateTotal() {
        this.totalRequests = preSubmittalRequests
                + sentToSupervisorForReworkRequests
                + withdrawnFromAccessManagerRequests
                + sentToAccessManagerForReviewRequests
                + withdrawnFromCandidateRequests
                + sentToCandidateForCompletionRequests
                + requirementVerificationRequests
                + approvedRequests
                + rejectedRequests
                + activatedRequests
                + cancelledRequests
                + userDeclinedRequests;
    }

}
