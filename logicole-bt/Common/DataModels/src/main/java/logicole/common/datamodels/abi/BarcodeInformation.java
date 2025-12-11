package logicole.common.datamodels.abi;

import logicole.common.general.annotations.LcJsonFormatDate;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateFormat;

import java.util.*;

public class BarcodeInformation {

    public String originalString;
    public String gtin14;
    public String lotNumber;
    public String version;
    public String quantity;
    public EBarcodeType barcodeType;
    public boolean hasGtin14;
    public boolean hasBarcodes;
    public boolean couldNotParseOriginalString;
    public boolean isCode39Barcode;
    public boolean isUpcBarcode;
    public boolean isEanBarcode;
    public boolean checkDigitVerified;
    public boolean parsedSuccessfully;
    public boolean checksumVerified;

    @LcJsonFormatDate
    public Date productionDate;
    @LcJsonFormatDate
    public Date dueDate;
    @LcJsonFormatDate
    public Date packagingDate;
    @LcJsonFormatDate
    public Date bestBeforeDate;
    @LcJsonFormatDate
    public Date sellByDate;
    @LcJsonFormatDate
    public Date expirationDate;
    public List<String> barcodes;
    public Map<String, String> unprocessed;
    public Map<String, Object> barcodeAttributes;
    public List<String> unhandled;
    public List<String> parseErrors;

    public BarcodeInformation() {
        barcodes = new ArrayList<>();
        unprocessed = new HashMap<>();
        barcodeAttributes = new HashMap<>();
        unhandled = new ArrayList<>();
        parseErrors = new ArrayList<>();
        barcodeType = EBarcodeType.Invalid;
        hasGtin14 = false;
        hasBarcodes = false;
        couldNotParseOriginalString = false;
        isCode39Barcode = false;
        parsedSuccessfully = true;
    }

    public void setValue(String applicationIdentifier, String value) throws ApplicationException {
        switch (applicationIdentifier) {
            case "01":
                this.gtin14 = value;
                break;
            case "10":
                this.lotNumber = value;
                break;
            case "11":
                this.productionDate = this.convertGS1Date(value);
                break;
            case "12":
                this.dueDate = this.convertGS1Date(value);
                break;
            case "13":
                this.packagingDate = this.convertGS1Date(value);
                break;
            case "15":
                this.bestBeforeDate = this.convertGS1Date(value);
                break;
            case "16":
                this.sellByDate = this.convertGS1Date(value);
                break;
            case "17":
                this.expirationDate = this.convertGS1Date(value);
                break;
            case "20":
                this.version = value;
                break;
            case "30":
                this.quantity = value;
                break;
            default:
                this.unprocessed.put(applicationIdentifier, value);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(100);
        EDateFormat dateFormat = EDateFormat.DMLSS;

        sb.append("{ ");
        sb.append(" originalString='");
        sb.append(originalString);
        sb.append("', ");
        sb.append("gtin14='");
        sb.append(gtin14);
        sb.append("', ");
        sb.append("lotNumber='");
        sb.append(lotNumber);
        sb.append("', ");
        sb.append("productionDate='");
        sb.append((productionDate != null) ? dateFormat.format(productionDate) : null);
        sb.append("', ");
        sb.append("dueDate='");
        sb.append((dueDate != null) ? dateFormat.format(dueDate) : null);
        sb.append("', ");
        sb.append("packagingDate='");
        sb.append((packagingDate != null) ? dateFormat.format(packagingDate) : null);
        sb.append("', ");
        sb.append("bestBeforeDate='");
        sb.append((bestBeforeDate != null) ? dateFormat.format(bestBeforeDate) : null);
        sb.append("', ");
        sb.append("sellByDate='");
        sb.append((sellByDate != null) ? dateFormat.format(sellByDate) : null);
        sb.append("', ");
        sb.append("expiredDate='");
        sb.append((expirationDate != null) ? dateFormat.format(expirationDate) : null);
        sb.append("', ");
        sb.append("barcodes='");
        sb.append(barcodes);
        sb.append("', ");
        sb.append("unprocessed='");
        sb.append(unprocessed);
        sb.append("', ");
        sb.append("unhandled='");
        sb.append(unhandled);
        sb.append("', ");
        sb.append("parseErrors='");
        sb.append(parseErrors);
        sb.append("', ");
        sb.append("barcodeType='");
        sb.append(barcodeType);
        sb.append("', ");
        sb.append("parsedSuccessfully='");
        sb.append(parsedSuccessfully);
        sb.append("', ");
        sb.append("barcodeAttributes='");
        for (String key : barcodeAttributes.keySet()) {
            sb.append("      { key='" + key + "', value='" + barcodeAttributes.get(key).toString() + "' },");
            sb.append(System.lineSeparator());
        }
        sb.append("', ");
        sb.append("checksumVerified='");
        sb.append(checksumVerified);
        sb.append("'");
        sb.append("}");
        return sb.toString();
    }

    private Date convertGS1Date(String value) {
        String yearStr = value.substring(0, 2);
        String monthStr = value.substring(2, 4);
        String dayStr = value.substring(4, 6);

        int year = 100 + Integer.parseInt(yearStr);
        int month = Integer.parseInt(monthStr);
        int day = Integer.parseInt(dayStr);

        if (day == 0) {
            day = 1;
        }

        Calendar c = Calendar.getInstance();
        c.set(year, month, day);
        Date date = c.getTime();
        return date;
    }
}
