package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.general.Contact;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CmmsBusinessContact {
    public BusinessContact businessContact;
    public Contact contact;
    public MonetaryValue defaultLaborRate;
}
