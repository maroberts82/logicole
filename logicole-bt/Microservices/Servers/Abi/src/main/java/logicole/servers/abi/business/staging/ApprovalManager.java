package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.staging.FieldValidationStatus;
import logicole.common.general.util.DateUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.dataquality.DataQualityValidationsManager;
import logicole.common.general.util.EDateTimeFormat;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class ApprovalManager extends BaseManager {

    private static final String NEWLINE = System.getProperty("line.separator");

    @Inject
    private DateUtil dateUtil;
    @Inject
    private DataQualityValidationsManager dataQualityValidationManager;

    public void prependApprovalNote(AbiCatalogBase record, String note) {
        record.approvalNote = getFormattedNote(note, record.approvalNote);
    }

    private String getFormattedNote(String note, String previousNote) {
        String dateString = getDateString();
        String lineToPrepend = "[" + dateString + "] " + note + "(" + getCurrentUser().fullName + ")";
        if (previousNote == null) {
            previousNote = "";
        }
        return lineToPrepend + NEWLINE + previousNote;
    }

    private String getDateString() {
        return EDateTimeFormat.YYYYMMMDDHHMMSS_FORMAT.format(dateUtil.getCurrentUTCDate());
    }

    public FieldValidationStatus getApprovalStatus(AbiCatalogBase record) {
        FieldValidationStatus status = new FieldValidationStatus();
        status.recordHasValidationErrors = false;

        if (!dataQualityValidationManager.commodityTypeIsSpecified(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Commodity Type must be specified.");
        }
        if (!dataQualityValidationManager.enterpriseProductIdentifierIsSpecified(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Enterprise Product Identifier must be specified.");
        }
        if (!dataQualityValidationManager.deviceCodeIsSpecified(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Device Code must be specified.");
        }
        if (!dataQualityValidationManager.unspscCodeIsSpecified(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("A UNSPSC Code must be specified.");
        }
        if (!dataQualityValidationManager.unspscCodeIsValid(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("The specified UNSPSC Code is invalid.");
        }
        if (!dataQualityValidationManager.packagingDescriptionIsSpecified(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Packaging Description must be specified.");
        }
        if (!dataQualityValidationManager.enterpriseProductIdentifierIsUnique(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Enterprise Product Identifier must be unique.");
        }
        if (!dataQualityValidationManager.enterpriseProductIdentifierTypeIsValid(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Enterprise Product Identifier Type must be one of 'Provisional', 'NDC', 'HIBCC', 'GTIN', 'UPCNDC', or 'ICCBBA'.");
        }
        if (!dataQualityValidationManager.productNounIsSpecified(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Product Noun must be specified.");
        }
        if (!dataQualityValidationManager.productTypeIsSpecified(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Product Type must be specified.");
        }
        if (!dataQualityValidationManager.manufacturerIsSpecified(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Manufacturer must be specified.");
        }
        if (!dataQualityValidationManager.longItemDescriptionIsSpecified(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Long Item Description must be specified.");
        }
        if (!dataQualityValidationManager.shortItemDescriptionIsSpecified(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Short Item Description must be specified.");
        }
        if (!dataQualityValidationManager.ndcIsValidFormat(record)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("The NDC value must be composed of 11 digits.");
        }
        List<PackagingDetail> packaging = record.packaging;
        if (dataQualityValidationManager.hasAtLeastOnePackagingRecord(record)) {
            HashMap<String, Integer> nsnLookup = new HashMap<>();
            for (int i = 0; i < packaging.size(); i++) {
                PackagingDetail detail = packaging.get(i);

                if (!dataQualityValidationManager.enterprisePackageIdentifierIsSpecified(detail)) {
                    status.recordHasValidationErrors = true;
                    status.messageList.add(String.format("Packaging entry %d: Enterprise Package Identifier must be specified.", i + 1));
                }
                if (!dataQualityValidationManager.packageUnitDescriptionIsSpecified(detail)) {
                    status.recordHasValidationErrors = true;
                    status.messageList.add(String.format("Packaging entry %d: Package Unit Description must be specified.", i + 1));
                }
                if (!dataQualityValidationManager.packageUnitIsSpecified(detail)) {
                    status.recordHasValidationErrors = true;
                    status.messageList.add(String.format("Packaging entry %d: A Package Unit must be specified.", i + 1));
                }
                if (!dataQualityValidationManager.packageUnitIsValid(detail)) {
                    status.recordHasValidationErrors = true;
                    status.messageList.add(String.format("Packaging entry %d: The specified Package Unit is invalid.", i + 1));
                }
                if (!dataQualityValidationManager.packageQuantityIsSpecified(detail)) {
                    status.recordHasValidationErrors = true;
                    status.messageList.add(String.format("Packaging entry %d: A Package Quantity must be specified.", i + 1));
                }
                if (!dataQualityValidationManager.gtinIsValidFormat(detail)) {
                    status.recordHasValidationErrors = true;
                    status.messageList.add(String.format("Packaging entry %d: The GTIN value must be composed of 14 digits.", i + 1));
                }
                if (detail.nsn != null) {
                    addNsnListToLookup(nsnLookup, detail.nsn);
                    for (String nsnElement : detail.nsn) {
                        if (!dataQualityValidationManager.nsnIsValidFormat(nsnElement)) {
                            status.recordHasValidationErrors = true;
                            status.messageList.add(String.format("Packaging entry %d: The NSN value '%s' must be composed of 13 digits.", i + 1, nsnElement));
                        }
                    }
                }
                if (!dataQualityValidationManager.enterprisePackageIdentifierIsUnique(record, detail)) {
                    status.recordHasValidationErrors = true;
                    status.messageList.add(String.format("Packaging entry %d: Enterprise Package Identifier '%s' must be unique among all staging records.",
                            i + 1, detail.enterprisePackageIdentifier));
                }
            }
            checkNsnLookupForDuplicates(nsnLookup, status, packaging);
        } else {
            status.recordHasValidationErrors = true;
            status.messageList.add("Packaging details must be specified.");
        }
        return status;
    }

    private void addNsnListToLookup(HashMap<String, Integer> nsnLookup, List<String> nsnList) {
        if ((nsnLookup != null) && (nsnList != null)) {
            for (String nsn : nsnList) {
                if (nsnLookup.containsKey(nsn)) {
                    int count = nsnLookup.get(nsn);
                    count++;
                    nsnLookup.put(nsn, count);
                } else {
                    nsnLookup.put(nsn, 1);
                }
            }
        }
    }

    private void checkNsnLookupForDuplicates(HashMap<String, Integer> nsnLookup, FieldValidationStatus status,
                                             List<PackagingDetail> packaging) {
        if ((nsnLookup != null) && (status != null) && (packaging != null)) {
            for (Map.Entry<String, Integer> entry : nsnLookup.entrySet()) {
                String nsn = entry.getKey();
                int count = nsnLookup.get(nsn);
                if (count > 1) {
                    status.recordHasValidationErrors = true;
                    status.messageList.add("NSN '" + nsn + "' must be unique within the packaging details for this record.  " +
                            "The duplicate NSNs appear on packaging entries: " +
                            findPackagingEntriesWithNsn(nsn, packaging));
                }
            }
        }
    }

    private String findPackagingEntriesWithNsn(String nsn, List<PackagingDetail> packaging) {
        List<String> entryList = new ArrayList<>();
        if ((nsn != null) && (packaging != null)) {
            for (int i = 0; i < packaging.size(); i++) {
                PackagingDetail detail = packaging.get(i);
                if (null != detail.nsn && detail.nsn.contains(nsn)) {
                    entryList.add(String.format("%d", i + 1));
                }
            }
        }
        return String.join(", ", entryList);
    }
}
