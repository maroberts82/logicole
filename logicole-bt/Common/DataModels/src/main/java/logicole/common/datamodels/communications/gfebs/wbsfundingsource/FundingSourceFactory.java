package logicole.common.datamodels.communications.gfebs.wbsfundingsource;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class FundingSourceFactory {
    public FundingSourceFactory() {

    }

    public FundingSourceDocument createFundingSourceDocument() {
        return new FundingSourceDocument();
    }

    public FundingSourceWbsElement createFundingSourceWbsElement() {
        return new FundingSourceWbsElement();
    }

    public WbsElementHeader createWbsElementHeader() {
        return new WbsElementHeader();
    }

    public ResponsibleCostCenter createResponsibleCostCenter() {
        return new ResponsibleCostCenter();
    }

    public ResponsibleCostCenterHeader createResponsibleCostCenterHeader() {
        return new ResponsibleCostCenterHeader();
    }

    public ResponsibleCostCenterDetail createResponsibleCostCenterDetail() {
        return new ResponsibleCostCenterDetail();
    }
}
