package logicole.servers.abi.business;

import logicole.common.datamodels.abi.item.Item;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.abi.dao.staging.CommodityTypeDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class TabSeparatedValueToJsonConverter {

    @Inject
    ABiFileManager abiFileManager;

    @Inject
    CommodityTypeDao commodityTypeDao;

    @Inject
    private MmcManager mmcManager;

    public void convert(String inputFile, String outputFile, boolean changeCaseToProperCase) throws IOException {

        int lineIndex = 1;

        try (FileReader reader = new FileReader(inputFile);
             BufferedReader bufferedReader = new BufferedReader(reader);
             FileWriter writer = new FileWriter(outputFile);
             BufferedWriter bufferedWriter = new BufferedWriter(writer)) {

            boolean wroteOneRow = false;
            String[] columns = null;
            String currentLine = null;
            writeLine(bufferedWriter, "[");

            String inputLine = null;
            List<String> lines = new ArrayList<>();
            while ((inputLine = bufferedReader.readLine()) != null) {
                lines.add(inputLine);
            }

            for (String line : lines) {
                if (columns == null) {
                    String headerLine = line;
                    lineIndex++;
                    if (headerLine != null) {
                        columns = getColumns(headerLine);
                    }
                } else {
                    currentLine = line;
                    lineIndex++;
                }
                if (currentLine != null) {
                    if (wroteOneRow) {
                        writeLine(bufferedWriter, ",");
                    }
                    String[] fields = currentLine.split("\t");
                    writeJsonObject(bufferedWriter, columns, fields, changeCaseToProperCase);
                    wroteOneRow = true;
                }
            }
            writeLine(bufferedWriter, "]");
        } catch (Exception ex) {
            throw new IOException("Error converting TSV file '" + inputFile + "' to JSON. Processing stopped at line " + lineIndex + ".", ex);
        }
    }

    public void convertItemResearch(String inputFile, String outputFile, boolean changeCaseToProperCase) throws IOException {
        List<String> uniqueEnterpriseProductIdentifiers = new ArrayList<String>();

        int lineIndex = 1;

        try (FileReader reader = new FileReader(inputFile);
             BufferedReader bufferedReader = new BufferedReader(reader);
             FileWriter writer = new FileWriter(outputFile);
             BufferedWriter bufferedWriter = new BufferedWriter(writer)) {

            boolean wroteOneRow = false;
            String[] columns = null;
            String currentLine = null;
            writeLine(bufferedWriter, "[");

            String inputLine = null;
            List<String> lines = new ArrayList<>();
            while ((inputLine = bufferedReader.readLine()) != null) {
                lines.add(inputLine);
            }

            for (String line : lines) {
                if (columns == null) {
                    String headerLine = line;
                    lineIndex++;
                    if (headerLine != null) {
                        columns = getColumns(headerLine);
                    }
                } else {
                    currentLine = line;
                    lineIndex++;
                }
                if (currentLine != null) {
                    if (wroteOneRow) {
                        writeLine(bufferedWriter, ",");
                    }
                    String[] fields = currentLine.split("\t");
                    writeItemResearchJsonObject(bufferedWriter, columns, fields, changeCaseToProperCase, uniqueEnterpriseProductIdentifiers);
                    wroteOneRow = true;
                }
            }
            writeLine(bufferedWriter, "]");
        } catch (Exception ex) {
            throw new IOException("Error converting TSV file '" + inputFile + "' to JSON. Processing stopped at line " + lineIndex + ".", ex);
        }
    }

    private void writeLine(BufferedWriter writer, String value) throws IOException {
        writer.write(value);
        writer.write("\r\n");
        writer.flush();
    }

    private static final Map<String, String> itemResearchReplacement;

    static {
        itemResearchReplacement = new HashMap<>();
        itemResearchReplacement.put("ENTERPRISEPRODUCTIDENTIFIER", "enterpriseProductIdentifier");
        itemResearchReplacement.put("ENTERPRISEPRODUCTIDENTIFIERTYPE", "enterpriseProductIdentifierType");
        itemResearchReplacement.put("MANUFACTURERNAME", "manufacturer");
        itemResearchReplacement.put("MANUFACTURERCATALOGNUMBER", "manufacturerCatalogNumber");
        itemResearchReplacement.put("LONGITEMDESCRIPTION", "longItemDescription");
        itemResearchReplacement.put("CLINICALDESCRIPTION", "clinicalDescription");
        itemResearchReplacement.put("SHORTITEMDESCRIPTION", "shortItemDescription");
        itemResearchReplacement.put("UNSPSCCODE", "unspscCode");
        itemResearchReplacement.put("UNSPSCSEGMENT", "unspscSegment");
        itemResearchReplacement.put("UNSPSCFAMILY", "unspscFamily");
        itemResearchReplacement.put("UNSPSCCLASS", "unspscClass");
        itemResearchReplacement.put("UNSPSCCOMMODITY", "unspscCommodity");
        itemResearchReplacement.put("NOUN", "productNoun");
        itemResearchReplacement.put("TYPE", "productType");
        itemResearchReplacement.put("TRADEMARK", "trademarkBrandnames"); //??array
        itemResearchReplacement.put("COMPOSITION", "productComposition"); //??array
        itemResearchReplacement.put("AGE", "age");
        itemResearchReplacement.put("GENDER", "gender");
        itemResearchReplacement.put("SIZE", "sizeShape");
        itemResearchReplacement.put("LENGTHWIDTHHEIGHT1", "lengthWidthHeight");
        itemResearchReplacement.put("LENGTHWIDTHHEIGHT2", "lengthWidthHeight2");
        itemResearchReplacement.put("DIAMETER", "diameter");
        itemResearchReplacement.put("VOLUME", "volume");
        itemResearchReplacement.put("WEIGHT", "weight");
        itemResearchReplacement.put("LOCATION", "locations"); //??array
        itemResearchReplacement.put("PROPERTIES", "productProperties"); //??array
        itemResearchReplacement.put("STERILE", "sterileNonsterile");
        itemResearchReplacement.put("LATEX", "latexCode");
        itemResearchReplacement.put("DISPOSABLE", "disposableReusable");
        itemResearchReplacement.put("COLOR", "color");
        itemResearchReplacement.put("FLAVOR", "flavor");
        itemResearchReplacement.put("FRAGRANCE", "fragrance");
        itemResearchReplacement.put("HAZARDOUS", "hazardCode");
        itemResearchReplacement.put("MISCELLANEOUS", "miscellaneous");// ?? array
        itemResearchReplacement.put("HCPCS CODE", "hcpcsCode");
        itemResearchReplacement.put("HCPCS DESCRIPTION", "hcpcsDescription");
        itemResearchReplacement.put("HCPCS STATUS", "hcpcsStatus");
        itemResearchReplacement.put("PRODUCTGROUP", "productGroup");
        itemResearchReplacement.put("MMCPRODUCTIDENTIFIER", "mmcProductIdentifier");
        itemResearchReplacement.put("PREFERREDPRODUCTINDICATOR", "preferredProductIndicator");
        itemResearchReplacement.put("MMCPREFERREDPRODUCTIDENTIFIER", "mmcPreferredProductIdentifier");
    }

    private String[] getColumns(String headerLine) {
        return headerLine.split("\t");
    }

    private static final List<String> numericFields;
    private static final List<String> arrayFields;
    private static final List<String> givenCaseFields;
    private static final List<String> lowerCaseFields;

    static {
        numericFields = new ArrayList<>();
        numericFields.add("GHX_RECORD_ID");
        numericFields.add("GHX_RESITNUM");
        numericFields.add("PROVIDER_ITEM_NUM");
        numericFields.add("UNSPSC_CODE");
        numericFields.add("GHX_UNSPSC_CODE");
        numericFields.add("NUV_APRV_UNSPSC_CODE");
        numericFields.add("GHX_QOE1");
        numericFields.add("GHX_QOE2");
        numericFields.add("GHX_QOE3");
        numericFields.add("GHX_QOE4");
        numericFields.add("GHX_QOE5");
        numericFields.add("UNIT_PRICE");


        arrayFields = new ArrayList<>();
        arrayFields.add("GHX_ATTR_BRAND_NAME");
        arrayFields.add("GHX_ATTR_LOCATION");
        arrayFields.add("GHX_ATTR_PROPERTIES");
        arrayFields.add("GHX_ATTR_COMPOSITION");
        arrayFields.add("GHX_ATTR_OTHER");

        givenCaseFields = new ArrayList<>();
        givenCaseFields.add("ITEM_CREATE_DATE");
        givenCaseFields.add("GHX_ITEM_STATUS");
        givenCaseFields.add("VENDOR_PART_NUM");
        givenCaseFields.add("GHX_VEN_PART_NUM");
        givenCaseFields.add("NUV_APRV_VEN_PART_NUM");
        givenCaseFields.add("GHX_COR_VEN_PART_NUM");
        givenCaseFields.add("GHX_SUB_PART_NUM");
        givenCaseFields.add("MFR_PART_NUM");
        givenCaseFields.add("GHX_MFR_PART_NUM");
        givenCaseFields.add("NUV_APRV_MFR_PART_NUM");
        givenCaseFields.add("GHX_COR_MFR_PART_NUM");
        givenCaseFields.add("PURCHASE_UOM");
        givenCaseFields.add("GHX_UOMALL");
        givenCaseFields.add("GHX_UOM1");
        givenCaseFields.add("GHX_UOM2");
        givenCaseFields.add("GHX_UOM3");
        givenCaseFields.add("GHX_UOM4");
        givenCaseFields.add("GHX_UOM5");
        givenCaseFields.add("PURCHASE_QOE");
        givenCaseFields.add("GHX_QOEALL");
        givenCaseFields.add("CHARGEABLE_FLAG");
        givenCaseFields.add("TAXABLE_FLAG");
        givenCaseFields.add("HAZARD_CODE");
        givenCaseFields.add("GHX_UNSPSC_SEGMENT");
        givenCaseFields.add("GHX_UNSPSC_FAMILY");
        givenCaseFields.add("GHX_UNSPSC_CLASS");
        givenCaseFields.add("GHX_UNSPSC_COMMODITY");
        givenCaseFields.add("GHX_HCPCS_CODE");
        givenCaseFields.add("NUV_APRV_HCPCS_CODE");
        givenCaseFields.add("GHX_HCPCS_STATUS");
        givenCaseFields.add("GHX_ACTION");
        givenCaseFields.add("HCPCS_CODE");

        lowerCaseFields = new ArrayList<>();
        lowerCaseFields.add("PART_DESC");
        lowerCaseFields.add("PART_DESC2");
        lowerCaseFields.add("PART_DESC3");
        lowerCaseFields.add("GHXDESC_4");
        lowerCaseFields.add("GHXDESC_5");
        lowerCaseFields.add("GHXDESC_6");
        lowerCaseFields.add("GHXDESC_7");
        lowerCaseFields.add("GHXDESC_8");
        lowerCaseFields.add("GHXDESC_9");
        lowerCaseFields.add("GHXDESC_10");
        lowerCaseFields.add("NUV_APRV_DESCRIPTION");

        //Item Research Fields
        numericFields.add("UNSPSCCODE");
        numericFields.add("MMCPRODUCTIDENTIFIER");

        arrayFields.add("TRADEMARK");
        arrayFields.add("COMPOSITION");
        arrayFields.add("LOCATION");
        arrayFields.add("PROPERTIES");
        arrayFields.add("MISCELLANEOUS");

        givenCaseFields.add("ENTERPRISEPRODUCTIDENTIFIER");
        givenCaseFields.add("ENTERPRISEPRODUCTIDENTIFIERTYPE");
        givenCaseFields.add("MANUFACTURERCATALOGNUMBER");
        lowerCaseFields.add("UNSPSCFAMILY");
        lowerCaseFields.add("UNSPSCCLASS");
        lowerCaseFields.add("UNSPSCCOMMODITY");
        lowerCaseFields.add("GENDER");
        lowerCaseFields.add("SIZE");
        lowerCaseFields.add("LENGTHWIDTHHEIGHT1");
        lowerCaseFields.add("LENGTHWIDTHHEIGHT2");
        lowerCaseFields.add("DIAMETER");
        lowerCaseFields.add("VOLUME");
        lowerCaseFields.add("WEIGHT");
        lowerCaseFields.add("COLOR");
        lowerCaseFields.add("FLAVOR");
        lowerCaseFields.add("HAZARDOUS");
        givenCaseFields.add("HCPCS CODE");
        givenCaseFields.add("HCPCS DESCRIPTION");
        givenCaseFields.add("PRODUCTGROUP");


    }

    private boolean isNumericField(String fieldName) {
        return numericFields.contains(fieldName);
    }

    private boolean isArrayField(String fieldName) {
        return arrayFields.contains(fieldName);
    }

    private boolean isGivenCaseField(String fieldName) {
        return givenCaseFields.contains(fieldName);
    }

    private boolean isLowerCaseField(String fieldName) {
        return lowerCaseFields.contains(fieldName);
    }

    private void writeJsonObject(BufferedWriter writer, String[] columns, String[] fields, boolean changeCaseToProperCase) throws IOException {
        if ((columns != null) && (fields != null)) {
            StringBuilder elementList = new StringBuilder(100);
            elementList = elementList.append("{");
            for (int i = 0; i < columns.length; i++) {
                if ((i < fields.length)) {
                    String value = fields[i].replace("\"", "\\\""); // Escape double quotes
                    if (!(value == null || value.trim().length() == 0)) {
                        if (isNumericField(columns[i])) {
                            elementList.append(" \"").append(columns[i]).append("\": ").append(StringUtil.trimLeadingNumericZeros(value)).append(",");
                        } else {
                            if (changeCaseToProperCase && !isGivenCaseField(columns[i])) {
                                if (isLowerCaseField(columns[i])) {
                                    value = abiFileManager.getFormattedTextLower(value);
                                } else {
                                    value = abiFileManager.getFormattedTextTitle(value);
                                }
                            }
                            if (isArrayField(columns[i])) {
                                elementList.append(" \"").append(columns[i]).append("\": \"").append(fixDuplicateArrayElements(value)).append("\",");
                            } else {
                                elementList.append(" \"").append(columns[i]).append("\": \"").append(value).append("\",");
                            }
                        }
                    }
                }
            }
            String jsonObject;
            if (elementList.toString().equals("{")) {
                // We were given no valid values, close it out so at least it is valid JSON
                jsonObject = elementList + "}";
            } else {
                // Replace last comma with close bracket (can't just go by columns.length because we skip empty fields)
                jsonObject = elementList.toString().replaceAll(",$", "}");
            }
            writeLine(writer, jsonObject);
        }
    }

    private void writeItemResearchJsonObject(BufferedWriter writer, String[] columns, String[] fields, boolean changeCaseToProperCase, List<String> uniqueEnterpriseProductIdentifiers) throws IOException {

        // verify required fields present
        final String RECORD_STATUS = "recordStatus";
        final String CATALOG_SOURCE = "catalogSource";
        final String PRODUCT_STATUS = "productStatus";
        final String COMMODITY_TYPE = "commodityType";
        final String PREFERRED_PRODUCT_INDICATOR = "preferredProductIndicator";
        final String MMC_PREFERRED_PRODUCT_IDENTIFIER = "mmcPreferredProductIdentifier";
        final String PACKAGING_DESCRIPTION = "packagingDescription";
        final String PACKAGING = "packaging";
        final String PACKAGE_UNIT = "packageUnit";
        final String PACKAGE_QUANTITY = "packageQuantity";
        final String PACKAGE_UNIT_TEXT = "packageUnitText";
        final String PACKAGE_UNIT_DESCRIPTION = "packageUnitDescription";

        final String UNSPSCCODE = "UNSPSCCODE";
        final String MMCPRODUCTIDENTIFIER = "MMCPRODUCTIDENTIFIER";
        final String ENTERPRISEPRODUCTIDENTIFIER = "ENTERPRISEPRODUCTIDENTIFIER";


        final String INCOMPLETE = "Incomplete";
        final String RESEARCH = "Research";
        final String ACTIVE = "Active";
        final String EACH = "Each";
        final String EA = "EA";

        final String Y = "Y";
        final String N = "N";

        final String DUPLICATE = "DUPLICATE";

        int unspscCode = -1;
        int mmcProductIdentifier = -1;
        int mmcPreferredProductIdentifier = -1;
        String preferredProductIndicator = null;


        if ((columns != null) && (fields != null)) {
            StringBuilder elementList = new StringBuilder(100);
            elementList = elementList.append("{");
            for (int i = 0; i < columns.length; i++) {

                if ((i < fields.length)) {
                    String value = fields[i].replace("\"", "\\\""); // Escape double quotes
                    if ((value == null || value.trim().length() == 0) && columns[i].equalsIgnoreCase(ENTERPRISEPRODUCTIDENTIFIER)) {
                        value = "NULL";
                    }


                    if (!(value == null || value.trim().length() == 0)) {
                        if (columns[i].equalsIgnoreCase(UNSPSCCODE) && value != null ) {
                            unspscCode = Integer.parseInt(value.trim());
                        } else if (columns[i].equalsIgnoreCase(MMCPRODUCTIDENTIFIER) && value != null) {
                            mmcProductIdentifier = Integer.parseInt(value.trim());
                        } else if (columns[i].equalsIgnoreCase(ENTERPRISEPRODUCTIDENTIFIER)) {
                            // The EPI should now be overwritten in processItemResearchUploadFile()
                            if (value == "NULL") {
                                value = "";
                            } else if (uniqueEnterpriseProductIdentifiers.contains(value)) {
                                value = DUPLICATE + value;
                            } else {
                                uniqueEnterpriseProductIdentifiers.add(value);
                            }
                        }

                        if (isNumericField(columns[i])) {
                            // replace headers with valid abiCatalogStaging fields - special case for mmcProductIdentifier
                            // which must go into an array
                            if (columns[i].equalsIgnoreCase(MMCPRODUCTIDENTIFIER)) {
                                // need to take individual mmcProductIdentifier and place it into an array field named mmcProductIdentifiers
                                elementList.append(" \"mmcProductIdentifiers\": [ ");
                            } else {
                                elementList.append(" \"").append(itemResearchReplacement.get(columns[i])).append("\": ");
                            }
                            elementList.append(StringUtil.trimLeadingNumericZeros(value.trim()));
                            if (columns[i].equalsIgnoreCase(MMCPRODUCTIDENTIFIER)) {
                                elementList.append(" ]");
                            }
                            elementList.append(",");
                        } else {
                            if (changeCaseToProperCase && !isGivenCaseField(columns[i])) {
                                if (isLowerCaseField(columns[i])) {
                                    value = abiFileManager.getFormattedTextLower(value);
                                } else {
                                    value = abiFileManager.getFormattedTextTitle(value);
                                }
                            }
                            if (isArrayField(columns[i])) {
                                elementList.append(" \"").append(itemResearchReplacement.get(columns[i])).append("\": [").append(generateArrayJson(value)).append("],");
                            } else {
                                elementList.append(" \"").append(itemResearchReplacement.get(columns[i])).append("\": \"").append(value).append("\",");
                            }
                        }
                    }
                }
            }
            elementList.append(" \"").append(RECORD_STATUS).append("\": \"").append(INCOMPLETE).append("\",");                 // recordStatus = "Incomplete"
            elementList.append(" \"").append(CATALOG_SOURCE).append("\": \"").append(RESEARCH).append("\",");                // catalogSource = "Research"
            elementList.append(" \"").append(PRODUCT_STATUS).append("\": \"").append(ACTIVE).append("\",");                  // productStatus = "active"
            elementList.append(" \"").append(COMMODITY_TYPE).append("\": \"").append(commodityTypeDao.getCommodityType(unspscCode)).append("\",");                   // commodityType - lookup by UNSPSC like everwhere

            elementList.append(" \"").append(PACKAGING_DESCRIPTION).append("\": \"").append(EACH).append("\","); //add in default packaging for EHR
            elementList.append(" \"").append(PACKAGING).append("\": [ { ");
            elementList.append(" \"").append(PACKAGE_UNIT).append("\": \"").append(EA).append("\",");
            elementList.append(" \"").append(PACKAGE_QUANTITY).append("\": \"").append(1).append("\",");
            elementList.append(" \"").append(PACKAGE_UNIT_TEXT).append("\": \"").append(EACH).append("\",");
            elementList.append(" \"").append(PACKAGE_UNIT_DESCRIPTION).append("\": \"").append(EACH).append("\"");
            elementList.append(" } ],");

            Item mmcItem = mmcManager.getMmcItem(mmcProductIdentifier);
            if (mmcItem != null && mmcItem.mmcPreferredProductIdentifier != null) {
                mmcPreferredProductIdentifier = mmcItem.mmcPreferredProductIdentifier;

                if (mmcProductIdentifier != -1 && mmcPreferredProductIdentifier != -1 && mmcProductIdentifier == mmcPreferredProductIdentifier) {
                    preferredProductIndicator = Y;
                } else {
                    preferredProductIndicator = N;
                }

                elementList.append(" \"").append(PREFERRED_PRODUCT_INDICATOR).append("\": \"").append(preferredProductIndicator).append("\",");      // preferredProductIndicator - Look up using MMCID
                elementList.append(" \"").append(MMC_PREFERRED_PRODUCT_IDENTIFIER).append("\": \"").append(mmcPreferredProductIdentifier).append("\","); // and mmcPreferredProductIdentifier - Look up using MMCID

            } else {
                preferredProductIndicator = N;
                elementList.append(" \"").append(PREFERRED_PRODUCT_INDICATOR).append("\": \"").append(preferredProductIndicator).append("\",");      // preferredProductIndicator - Look up using MMCID

            }

            String jsonObject;
            if (elementList.toString().equals("{")) {
                // We were given no valid values, close it out so at least it is valid JSON
                jsonObject = elementList + "}";
            } else {
                // Replace last comma with close bracket (can't just go by columns.length because we skip empty fields)
                jsonObject = elementList.toString().replaceAll(",$", "}");
            }
            writeLine(writer, jsonObject);
        }
    }

    private String fixDuplicateArrayElements(String value) {
        String result = value;
        if (value != null) {
            String[] parts = value.split(";");
            List<String> valueList = new ArrayList<>();
            for (String part : parts) {
                if (!valueList.contains(part)) {
                    valueList.add(part);
                }
            }
            result = String.join(";", valueList);
        }
        return result;
    }

    private String generateArrayJson(String value) {
        String result = value;
        if (value != null) {
            String[] parts = value.split(";");
            List<String> valueList = new ArrayList<>();
            for (String part : parts) {
                if (!valueList.contains(part)) {
                    valueList.add("\"" + part.trim() + "\"");
                }
            }
            result = String.join(", ", valueList);
        }
        return result;
    }
}
