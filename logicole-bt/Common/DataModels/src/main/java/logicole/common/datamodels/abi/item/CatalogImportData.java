package logicole.common.datamodels.abi.item;

import com.fasterxml.jackson.annotation.JsonFormat;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.constants.DateAndTime;

import java.util.Date;

public class CatalogImportData extends PersistedEntity {
    public String requestId;
    public String requestName;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_TIME_PATTERN)
    public Date requestDate;
    public Boolean isProcessed;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_TIME_PATTERN)
    public Date processedDate;
    public String processingStatus;

    public String itemSerial;
    public String itemId;
    public String manufacturerName;
    public String manufacturerCatalogNumber;
    public String ndc;
    public String longItemDescription;
    public String shortItemDescription;
    public String commodityClassName;
    public MonetaryValue burdenedPriceAmount;
    public String ipPackCode;
    public Integer ipPackQuantity;
    public String abiPackCode;
    public String supplierName;
    public String enterpriseProductIdentifier;
    public String abiManufacturerName;
    public String abiManufacturerCatalogNumber;
    public String supplierItemIdentifier;
}
