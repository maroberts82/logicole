package logicole.common.datamodels.communications.gfebs.costallocation;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CostAllocationDetailType", propOrder = {
        "documentNumber",
        "sosTypeCode",
        "amount",
        "debitCreditIndicator",
        "costCenterIdentifier",
        "fund",
        "functionalArea",
        "costElementCode",
        "wbsElement",
        "budgetLineItemIdentifier",
        "departmentRegularCode",
        "departmentTransferCode",
        "fundTypeCode",
        "mainAccountCode",
        "ouid",
        "periodOfAvailability"
})
public class CostAllocationDetailType {

    @XmlElement(name = "DocumentNumber", required = true)
    public String documentNumber;
    @XmlElement(name = "SOSTypeCode")
    public String sosTypeCode;
    @XmlElement(name = "Amount", required = true)
    public MonetaryValue amount;
    @XmlElement(name = "DebitCreditIndicator", required = true)
    @XmlSchemaType(name = "token")
    public EDebitCreditIndicatorType debitCreditIndicator;
    @XmlElement(name = "CostCenterIdentifier")
    public String costCenterIdentifier;
    @XmlElement(name = "Fund", required = true)
    public String fund;
    @XmlElement(name = "FunctionalArea", required = true)
    public String functionalArea;
    @XmlElement(name = "CostElementCode", required = true)
    public String costElementCode;
    @XmlElement(name = "WBSElement")
    public String wbsElement;
    @XmlElement(name = "BudgetLineItemIdentifier")
    public String budgetLineItemIdentifier;
    @XmlElement(name = "DepartmentRegularCode")
    public String departmentRegularCode;
    @XmlElement(name = "DepartmentTransferCode")
    public String departmentTransferCode;
    @XmlElement(name = "FundTypeCode")
    public String fundTypeCode;
    @XmlElement(name = "MainAccountCode")
    public String mainAccountCode;
    @XmlElement(name = "OUID")
    public String ouid;
    @XmlElement(name = "PeriodOfAvailability")
    public String periodOfAvailability;
}