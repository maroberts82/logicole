package logicole.common.datamodels.general;

import logicole.common.datamodels.organization.OrganizationRef;

public class HierDataOverride {
    public String id;
    public OrganizationRef containingNodeRef;
    public String overrideJson;

    public HierDataOverride(){}

    public HierDataOverride(HierData hierData) {
        this.id = hierData.id;
        this.containingNodeRef = hierData.containingNodeRef;
        this.overrideJson = hierData.localJson;
    }

    @Override
    public String toString() {
        return "HierDataOverride{" +
                "id='" + id + '\'' +
                ", containingNodeRef=" + containingNodeRef +
                ", overrideJson='" + overrideJson + '\'' +
                '}';
    }
}
