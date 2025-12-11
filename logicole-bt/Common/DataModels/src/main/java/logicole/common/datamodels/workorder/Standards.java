package logicole.common.datamodels.workorder;

import logicole.common.datamodels.asset.maintenance.procedure.RegulatoryComplianceCodeRef;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Standards {
    public String standardId;
    public RegulatoryComplianceCodeRef regulatoryComplianceCodeRef;
    public String regulatoryComplianceSubject;
    public String paragraphNumber;
    public String paragraphText;
}
