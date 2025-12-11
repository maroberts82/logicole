package logicole.common.datamodels.communications.finance.gfebs.obligation2128poaward;

import logicole.common.datamodels.MonetaryValue;

import java.util.Date;
import java.util.Objects;

public class ObligationDetailDTO {
    public String documentNumber;
    public String lineItemNumber;
    public String subLineNumber;
    public Integer quantity;
    public MonetaryValue unitCost;
    public String accountingClassificationReferenceNumber;
    public Date deliveryDate;
    public String unitOfMeasure;
    public String vendorPartNumber;
    public String changeTypeIndicator;

    public int hashCode;

    public int generateHashCode() {
        return Objects.hash(documentNumber, lineItemNumber, subLineNumber, quantity, unitCost,
                accountingClassificationReferenceNumber, deliveryDate, unitOfMeasure,
                vendorPartNumber, changeTypeIndicator);
    }
}
