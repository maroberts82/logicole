package logicole.common.datamodels.userRequest;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EUserRequestEmailType {
    USER_REQUEST_SENT_TO_CANDIDATE("UserRequest.html", UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION.displayText),
    USER_REQUEST_WITHDRAWN_FROM_CANDIDATE("UserRequestWithdrawnFromCandidate.html", UserRequest.EState.WITHDRAWN_FROM_CANDIDATE.displayText),
    USER_REQUEST_RETURNED_TO_CANDIDATE("UserRequestReturnedToCandidate.html", UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION.displayText),
    USER_REQUEST_ACTIVATED("UserRequestActivated.html", UserRequest.EState.ACTIVATED.displayText),
    USER_REQUEST_REJECTED("UserRequestRejected.html", UserRequest.EState.ACCESS_MANAGER_REJECTED.displayText),
    USER_REQUEST_CANCELLED("UserRequestCancelled.html", UserRequest.EState.CANCELLED.displayText),
    USER_REQUEST_REQUIREMENT_ADDED("UserRequestRequirementAdded.html", "User Request Requirement Added"),
    USER_REQUEST_REQUIREMENT_UPDATED("UserRequestRequirementUpdated.html", "User Request Requirement Updated"),
    USER_REQUEST_REQUIREMENT_REWORK("UserRequestRequirementRework.html", "User Request Requirement Rework");

    public final String fileName;
    public final String subject;

    EUserRequestEmailType(String fileName, String subject) {
        this.fileName = fileName;
        this.subject = subject;
    }

    public static EUserRequestEmailType getEmailTypeFromTransition(UserRequest.EState fromState, UserRequest.EState toState) {
        if (UserRequest.EState.SENT_TO_ACCESS_MANAGER_FOR_REVIEW.equals(fromState) && UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION.equals(toState)) {
            return USER_REQUEST_SENT_TO_CANDIDATE;
        } else if (UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION.equals(fromState) && UserRequest.EState.WITHDRAWN_FROM_CANDIDATE.equals(toState)) {
            return USER_REQUEST_WITHDRAWN_FROM_CANDIDATE;
        } else if (UserRequest.EState.WITHDRAWN_FROM_CANDIDATE.equals(fromState) && UserRequest.EState.SENT_TO_CANDIDATE_FOR_COMPLETION.equals(toState)) {
            return USER_REQUEST_RETURNED_TO_CANDIDATE;
        } else if (UserRequest.EState.ACCESS_MANAGER_APPROVED.equals(fromState) && UserRequest.EState.ACTIVATED.equals(toState)) {
            return USER_REQUEST_ACTIVATED;
        }  else if (UserRequest.EState.ACCESS_MANAGER_REJECTED.equals(toState)) {
            return USER_REQUEST_REJECTED;
        } else if (UserRequest.EState.CANCELLED.equals(toState)) {
            return USER_REQUEST_CANCELLED;
        } else {
            return null;
        }
    }

    @JsonValue
    public String getJsonValue() {
        return this.fileName;
    }

}
