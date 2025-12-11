package logicole.common.datamodels.communications.gfebs.costallocation;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class CostAllocationFactory {

    public CostAllocationDocument createCostAllocationDocumentType() {
        return new CostAllocationDocument();
    }

    public CostAllocationDetailType createCostAllocationDetailType() {
        return new CostAllocationDetailType();
    }

    public CostAllocationHeaderType createCostAllocationHeaderType() {
        return new CostAllocationHeaderType();
    }
}
