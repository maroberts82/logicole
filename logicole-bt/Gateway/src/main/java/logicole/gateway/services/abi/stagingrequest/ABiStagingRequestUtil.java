package logicole.gateway.services.abi.stagingrequest;

import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.delta.*;
import logicole.common.datamodels.abi.staging.StagingRequest;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.datamodels.abi.types.StagingRequestType;
import logicole.common.general.util.DateUtil;
import logicole.common.servers.business.BaseManager;

import java.util.ArrayList;
import java.util.Collections;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ABiStagingRequestUtil extends BaseManager {

    @Inject
    private DateUtil dateUtil;

    private DeltaStagingRecord convertToDeltaStagingObject(ScriptProRecord scriptProRecord) {
        DeltaStagingRecord deltaStagingRecord = new DeltaStagingRecord();

        deltaStagingRecord.spDrugCode = scriptProRecord.SPDrugCode;
        deltaStagingRecord.productGroup = scriptProRecord.SPDrugCode;
        deltaStagingRecord.enterpriseProductIdentifierType = scriptProRecord.productType;
        deltaStagingRecord.enterpriseProductIdentifier = scriptProRecord.packageCode;
        deltaStagingRecord.ndc = scriptProRecord.packageCode;
        deltaStagingRecord.genericId = scriptProRecord.genericID;
        deltaStagingRecord.genericName = scriptProRecord.genericName;
        deltaStagingRecord.clinicalDescription = scriptProRecord.genericName;
        deltaStagingRecord.productNoun = scriptProRecord.genericName;
        deltaStagingRecord.drugStrength = scriptProRecord.strength;
        deltaStagingRecord.drugUnit = scriptProRecord.unit;
        deltaStagingRecord.dosageForm = scriptProRecord.dosageForm;
        deltaStagingRecord.productType = scriptProRecord.dosageForm;
        deltaStagingRecord.manufacturer = scriptProRecord.distributorName;
        deltaStagingRecord.scriptproManufacturer = scriptProRecord.distributorName;
        if (null != scriptProRecord.additionalDesc) {
            String[] arrayOfStrings = scriptProRecord.additionalDesc.split(";");
            Collections.addAll(deltaStagingRecord.productProperties, arrayOfStrings);
        }
        deltaStagingRecord.drugCategory = scriptProRecord.category;

        if (null != scriptProRecord.deaSchedule) {
            setDeaCode(scriptProRecord, deltaStagingRecord);
        }

        deltaStagingRecord.storageType = scriptProRecord.storageType;
        deltaStagingRecord.brandGeneric = scriptProRecord.brandType;
        deltaStagingRecord.offMarket = scriptProRecord.offMarket;
        deltaStagingRecord.labelName = scriptProRecord.labelName;
        deltaStagingRecord.brandName = scriptProRecord.brandName;
        deltaStagingRecord.trademarkBrandnames.add(scriptProRecord.brandName);
        deltaStagingRecord.packageType = scriptProRecord.packageType;

        PackagingDetail packagingDetail = new PackagingDetail();
        packagingDetail.packageUnit = scriptProRecord.packageType;
        packagingDetail.gtin = scriptProRecord.gtin;
        if (null != scriptProRecord.barcode) {
            packagingDetail.barcodes.add(scriptProRecord.barcode);
        }
        if (null != scriptProRecord.barcode2) {
            packagingDetail.barcodes.add(scriptProRecord.barcode2);
        }
        if (null != scriptProRecord.barcode3) {
            packagingDetail.barcodes.add(scriptProRecord.barcode3);
        }
        deltaStagingRecord.packaging.add(packagingDetail);

        deltaStagingRecord.innerQuantity = scriptProRecord.innerQty;

        deltaStagingRecord.metricUnit = scriptProRecord.metricUnit;
        deltaStagingRecord.metricQuantity = scriptProRecord.metricQty;
        deltaStagingRecord.productStatus = scriptProRecord.status;
        deltaStagingRecord.productComposition = new ArrayList<>();
        deltaStagingRecord.productSubstituteGroup = scriptProRecord.productSubstituteGroup;
        deltaStagingRecord.catalogSource = "SCRIPTPRO";

        return deltaStagingRecord;
    }

    private void setDeaCode(ScriptProRecord scriptProRecord, DeltaStagingRecord deltaStagingRecord) {
        switch (scriptProRecord.deaSchedule) {
            case "2":
                deltaStagingRecord.deaCode = "#C-II";
                break;
            case "3":
                deltaStagingRecord.deaCode = "#C-III";
                break;
            case "4":
                deltaStagingRecord.deaCode = "#C-IV";
                break;
            case "5":
                deltaStagingRecord.deaCode = "#C-V";
                break;
            default:
                break;
        }
    }

    private DeltaStagingRecord convertToDeltaStagingObject(GHXRecord ghxRecord) {
        DeltaStagingRecord deltaStagingRecord = new DeltaStagingRecord();

        deltaStagingRecord.ghxProductIdentifier = ghxRecord.GHX_RECORD_ID;
        deltaStagingRecord.clinicalDescription = ghxRecord.GHXDESC_1;
        deltaStagingRecord.shortItemDescription = ghxRecord.GHXDESC_2;
        deltaStagingRecord.shortItemDescription = ghxRecord.GHXDESC_3;
        deltaStagingRecord.fullDescription = ghxRecord.GHXDESC_FULL;
        deltaStagingRecord.ghxManufacturer = ghxRecord.GHX_MFR_NAME;
        deltaStagingRecord.manufacturer = ghxRecord.GHX_MFR_NAME;
        deltaStagingRecord.hazardCode = ghxRecord.GHX_ATTR_HAZARDOUS;
        deltaStagingRecord.latexCode = ghxRecord.LATEX_CODE;
        deltaStagingRecord.disposableReusable = ghxRecord.disposableReusable;
        deltaStagingRecord.productNoun = ghxRecord.GHX_ATTR_NOUN;
        deltaStagingRecord.productType = ghxRecord.GHX_ATTR_TYPE;
        deltaStagingRecord.age = ghxRecord.GHX_ATTR_AGE;
        deltaStagingRecord.gender = ghxRecord.GHX_ATTR_GENDER;
        deltaStagingRecord.diameter = ghxRecord.GHX_ATTR_DIAMETER;
        deltaStagingRecord.volume = ghxRecord.GHX_ATTR_VOLUME;
        deltaStagingRecord.weight = ghxRecord.GHX_ATTR_WEIGHT;
        deltaStagingRecord.lengthWidthHeight = ghxRecord.GHX_ATTR_PRIMARY_LWH;
        deltaStagingRecord.lengthWidthHeight2 = ghxRecord.GHX_ATTR_SECOND_LWH;
        deltaStagingRecord.sterileNonsterile = ghxRecord.GHX_ATTR_STERILITY;
        deltaStagingRecord.flavor = ghxRecord.GHX_ATTR_FLAVOR;
        deltaStagingRecord.fragrance = ghxRecord.GHX_ATTR_FRAGRANCE;
        deltaStagingRecord.unspscCode = ghxRecord.GHX_UNSPSC_CODE;
        deltaStagingRecord.unspscSegment = ghxRecord.GHX_UNSPSC_SEGMENT;
        deltaStagingRecord.unspscFamily = ghxRecord.GHX_UNSPSC_FAMILY;
        deltaStagingRecord.unspscClass = ghxRecord.GHX_UNSPSC_CLASS;
        deltaStagingRecord.unspscCommodity = ghxRecord.GHX_UNSPSC_COMMODITY;
        deltaStagingRecord.hcpcsCode = ghxRecord.GHX_HCPCS_CODE;
        deltaStagingRecord.hcpcsStatus = ghxRecord.GHX_HCPCS_STATUS;

        if (null != ghxRecord.GHX_UOM1) {
            PackagingDetail packagingDetail = new PackagingDetail();
            packagingDetail.packageUnit = ghxRecord.GHX_UOM1;
            if (null != ghxRecord.GHX_QOE1) {
                packagingDetail.packageQuantity = Integer.parseInt(ghxRecord.GHX_QOE1);
            } else {
                packagingDetail.packageQuantity = 1;
            }
            deltaStagingRecord.packaging.add(packagingDetail);
        }
        deltaStagingRecord.catalogSource = "GHX";
        deltaStagingRecord.enterpriseProductIdentifierType = "GHX";
        deltaStagingRecord.enterpriseProductIdentifier = ghxRecord.GHX_RECORD_ID.toString();
        deltaStagingRecord.manufacturerCatalogNumber = ghxRecord.GHX_MFR_PART_NUM;
        deltaStagingRecord.ghxStandardizedCatalogNumber = ghxRecord.GHX_MFR_PART_NUM;
        deltaStagingRecord.sizeShape = ghxRecord.GHX_ATTR_SIZE;
        deltaStagingRecord.color = ghxRecord.GHX_ATTR_COLOR;

        if (null != ghxRecord.GHX_ATTR_PROPERTIES) {
            String[] arrayOfStrings = ghxRecord.GHX_ATTR_PROPERTIES.split(";");
            Collections.addAll(deltaStagingRecord.productProperties, arrayOfStrings);
        }
        if (null != ghxRecord.GHX_ATTR_BRAND_NAME) {
            String[] arrayOfStrings = ghxRecord.GHX_ATTR_BRAND_NAME.split(";");
            Collections.addAll(deltaStagingRecord.trademarkBrandnames, arrayOfStrings);
        }
        if (null != ghxRecord.GHX_ATTR_LOCATION) {
            String[] arrayOfStrings = ghxRecord.GHX_ATTR_LOCATION.split(";");
            Collections.addAll(deltaStagingRecord.locations, arrayOfStrings);
        }
        if (null != ghxRecord.GHX_ATTR_COMPOSITION) {
            String[] arrayOfStrings = ghxRecord.GHX_ATTR_COMPOSITION.split(";");
            Collections.addAll(deltaStagingRecord.productComposition, arrayOfStrings);
        }
        if (null != ghxRecord.GHX_ATTR_OTHER) {
            String[] arrayOfStrings = ghxRecord.GHX_ATTR_OTHER.split(";");
            Collections.addAll(deltaStagingRecord.miscellaneous, arrayOfStrings);
        }
        deltaStagingRecord.inUseIndicator = "Yes";
        deltaStagingRecord.recordStatus = "Unverified";
        deltaStagingRecord.productStatus = "Active";

        return deltaStagingRecord;
    }

    public String getCategoryForRequestType(String requestType) {
        String category = "Unknown";
        switch (requestType) {
            case StagingRequestType.BUILD_GHX_ITEM_MASTER_SPREADSHEET:
                category = "Download GHX Export";
                break;
            case StagingRequestType.PROCESS_PACKAGING_WORKSHEET_UPLOAD:
                category = "ABiProcessPackagingWorksheetUpload";
                break;
            case StagingRequestType.PROCESS_HCPCS_IMPLANT_UPLOAD:
                category = "ABiProcessHcpcsImplantUpload";
                break;
            case StagingRequestType.BUILD_MMC_EXCEPTION_REPORT:
                category = "Download MMC Exceptions";
                break;
            case StagingRequestType.RUN_APPLY_STAGING_CHANGES_TO_PRODUCTION:
                category = "Apply Staging Updates to Production";
                break;
            case StagingRequestType.UPDATE_STAGING_IMPLANT_ATTRIBUTES:
                category = "Apply Implant Attribute Info";
                break;
            case StagingRequestType.BUILD_STAGING_EDITING_SPREADSHEET:
                category = "Download Editable Staging Data";
                break;
            case StagingRequestType.PROCESS_STAGING_FILE_UPLOAD:
                category = "Apply Uploaded Staging Edits";
                break;
            case StagingRequestType.BUILD_SITE_CATALOG_NO_ABI_RECORD_WORKSHEET:
                category = "Build Site Catalog No ABi Record Worksheet";
                break;
            case StagingRequestType.UPDATE_COMMODITY_TYPE_ATTRIBUTES:
                category = "Apply Commodity Type Attribute Info to Staging";
                break;
            case StagingRequestType.UPDATE_GENERIC_ID_UNSPSC_MAP_ATTRIBUTE:
                category = "Apply Generic ID UNSPSC Map Attribute Info to Staging";
                break;
            case StagingRequestType.UPDATE_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP_ATTRIBUTE:
                category = "Apply UNSPSC Critical Item Category Map Attribute Info to Staging";
                break;
            case StagingRequestType.PROCESS_ECRI_UPLOAD:
                category = "Process ECRI Upload File";
                break;
            case StagingRequestType.PROCESS_MMC_NSN_MAP_UPLOAD:
                category = "ABiProcessMmcNsnMapUpload";
                break;
            case StagingRequestType.APPLY_NSNS_TO_PACKAGING_RECORDS:
                category = "Apply NSNs to Packaging Records";
                break;
            case StagingRequestType.PROCESS_ITEM_RESEARCH_UPLOAD:
                category = "Process Item Research File";
            default:
                break;
        }
        return category;
    }

    public StagingRequestQueueRecord createQueueRecord(StagingRequest stagingRequest) {
        StagingRequestQueueRecord requestRecord = new StagingRequestQueueRecord();

        // 1. Put record in queue - status queued
        requestRecord.requestDate = dateUtil.getCurrentUTCDate();
        requestRecord.requestType = stagingRequest.requestType;
        requestRecord.status = StagingRequestStatusType.QUEUED;
        requestRecord.requestId = stagingRequest.requestId;
        requestRecord.parentRequestId = stagingRequest.parentRequestId;
        requestRecord.argumentList = stagingRequest.argumentList;

        return requestRecord;
    }

//    public void logError(String category, String requestId, String message, Exception ex) {
//        aBiTaskHistoryManager.error(category, requestId, message, ex);
//    }
}
