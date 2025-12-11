package logicole.common.servers.business;

import logicole.common.datamodels.user.CurrentUserBtRef;

import javax.enterprise.context.RequestScoped;

@RequestScoped
public class RequestData {

    private CurrentUserBtRef currentUserRef = null;
    private RequestWorkflowData requestWorkflowData = null;
    private FinanceRequestData financeRequestData = null;

    public CurrentUserBtRef getCurrentUserRef() {
        return currentUserRef;
    }

    public void setCurrentUserRef(CurrentUserBtRef currentUserRef) {
        this.currentUserRef = currentUserRef;
    }

    public boolean hasCurrentUserRef() {
        return currentUserRef != null;
    }

    public RequestWorkflowData getRequestWorkflowData() {
        return requestWorkflowData;
    }

    public void setRequestWorkflowData(RequestWorkflowData requestWorkflowData) {
        this.requestWorkflowData = requestWorkflowData;
    }

    public boolean hasRequestWorkflowData() {
        return requestWorkflowData != null;
    }

    public boolean hasRequestWorkflowCustomDate() {
        return requestWorkflowData != null && requestWorkflowData.getCustomDate() != null;
    }

    public FinanceRequestData getFinanceRequestData() {
        if (financeRequestData == null) {
            financeRequestData = new FinanceRequestData();
        }
        return financeRequestData;
    }

}
