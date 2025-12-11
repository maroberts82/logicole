package logicole.common.datamodels.general;

import logicole.common.datamodels.organization.OrganizationRef;

public class HierSourceData {
    public String id;
    public OrganizationRef containingNodeRef;
    public String sourceJson;

    public HierSourceData(){}

    public HierSourceData(HierData hierData) {
        this.id = hierData.id;
        this.containingNodeRef = hierData.containingNodeRef;
        this.sourceJson = hierData.localJson;
    }

    @Override
    public String toString() {
        return "HierSourceData{" +
                "id='" + id + '\'' +
                ", containingNodeRef=" + containingNodeRef +
                ", sourceJson='" + sourceJson + '\'' +
                '}';
    }
}
