package logicole.common.servers.business;

import logicole.common.general.util.ListUtil;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class RequestWorkflowData {
    private Date customDate;
    private boolean custDateEqualsCurrentStepEntryDate;
    private boolean custDateEqualsNextStepEntryDate;
    private List<String> customInstructions = new ArrayList<>();

    public RequestWorkflowData() {

    }

    public RequestWorkflowData(Date customDate) {
        this(customDate, false, true);
    }

    public RequestWorkflowData(Date customDate,
                               boolean customDateEqualsCurrentStepEntryDate,
                               boolean customDateEqualsNextStepEntryDate) {
        this.setCustomDate(customDate);
        this.setCustomDateEqualsCurrentStepEntryDate(customDateEqualsCurrentStepEntryDate);
        this.setCustomDateEqualsNextStepEntryDate(customDateEqualsNextStepEntryDate);
    }

    public Date getCustomDate() {
        return customDate;
    }

    public List<String> getCustomInstructions() {
        return customInstructions;
    }

    public boolean customDateEqualsCurrentStepEntryDate() {
        return custDateEqualsCurrentStepEntryDate;
    }

    public boolean customDateEqualsNextStepEntryDate() {
        return custDateEqualsNextStepEntryDate;
    }

    public void setCustomDate(Date customDate) {
        this.customDate = customDate;
    }

    public void setCustomInstructions(List<String> customInstructions) {
        this.customInstructions = customInstructions;
    }

    public void addCustomInstruction(String customInstruction) {
        if (ListUtil.isEmpty(this.customInstructions) ||
                !this.customInstructions.contains(customInstruction)) {
            this.customInstructions.add(customInstruction);
        }
    }

    public void setCustomDateEqualsCurrentStepEntryDate(boolean custDateEqualsCurrentStepEntryDate) {
        this.custDateEqualsCurrentStepEntryDate = custDateEqualsCurrentStepEntryDate;
    }

    public void setCustomDateEqualsNextStepEntryDate(boolean custDateEqualsNextStepEntryDate) {
        this.custDateEqualsNextStepEntryDate = custDateEqualsNextStepEntryDate;
    }

}
