package logicole.common.datamodels.communications.iuidregistry;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "acceptanceCode",
        "acceptanceDate",
        "acquisitionCost",
        "clinSlinElin",
        "description",
        "foreignCurrencyCode",
        "shipToCode",
        "unitOfMeasure",
        "uidList"
})
@XmlRootElement(name = "ContractInfo")
public class ContractInfo {

    @XmlElement(name = "AcceptanceCode")
    public String acceptanceCode;
    @XmlElement(name = "AcceptanceDate")
    public EffectiveDateType acceptanceDate;
    @XmlElement(name = "AcquisitionCost")
    public MonetaryValue acquisitionCost;
    @XmlElement(name = "ClinSlinElin")
    public String clinSlinElin;
    @XmlElement(name = "Description", required = true)
    public List<String> description;
    @XmlElement(name = "ForeignCurrencyCode")
    public String foreignCurrencyCode;
    @XmlElement(name = "ShipToCode")
    public String shipToCode;
    @XmlElement(name = "UnitOfMeasure")
    public String unitOfMeasure;
    @XmlElement(name = "UidList", required = true)
    public List<UidList> uidList;
}