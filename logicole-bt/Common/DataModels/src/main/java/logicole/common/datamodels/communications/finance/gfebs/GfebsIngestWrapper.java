package logicole.common.datamodels.communications.finance.gfebs;

import logicole.common.datamodels.communications.finance.gfebs.acknowledgement40xx.AcknowledgementDocumentDTO;
import logicole.common.datamodels.communications.finance.gfebs.fundingsource2494wbs.FundingSourceDocumentDTO;
import logicole.common.datamodels.communications.finance.gfebs.obligation2128poaward.ObligationDocumentDTO;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.datamodels.organization.OrganizationRef;

public class GfebsIngestWrapper {
    public ERequestType requestType;
    public ERequestSubtype requestSubtype;
    public FundingSourceDocumentDTO fundingSourceDocument;
    public ObligationDocumentDTO obligationDocumentType;
    public AcknowledgementDocumentDTO acknowledgementDocument;
    public OrganizationRef organizationRef;
}
