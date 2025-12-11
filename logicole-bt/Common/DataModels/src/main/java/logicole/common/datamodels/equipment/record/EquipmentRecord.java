package logicole.common.datamodels.equipment.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.abi.ABiCatalogRecordRef;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentRecord extends PersistedEntity {

    public Integer meId;
    public String eiAccntblCd;
    public String eiMaintReqrCd;
    public Integer devclfExpctnQty;
    public String deviceText;
    public String deviceClassText;
    public String itemId;
    public Double totalAqcCost;
    public String mtfOrgID;
    public String mtfOrgNM;
    public Integer mtfOrgSerial;
    public Integer mtfEMSerial;
    public String custOrgNM;
    public String orgID;
    public Integer custdnPocSer;
    public String custodianName;
    public String custodianPhone;
    public String subCustodianName;
    public String subCustodianPH;
    public String assemblyOrgNM;
    public String assemblyOrgID;
    public Integer assemblyMtfSer;
    public String assmInstDescr;
    public String assmNumDetail;
    public String assmDescrDetail;
    public Integer assemblageCount;
    public Integer assmInstNum;
    public String dmlesModifiedDate;
    public String deviceEcriSynchDtm;
    public String deviceEcriProductTypeCd;
    public String equipItemEcriSynchDtm;
    public String meEcriSynchDtm;
    public String onlnEquipLoanDt;
    public String onlnEquipDayQty;
    public String eqpmtInvMthdTx;
    public String eqptInvReasonTx;
    public String inacctSerial;
    public String equipmentReturnDate;
    public String sos;
    public String duidTypeDesc;
    public String duiiStatusDesc;
    public String meEcnId;
    public Integer maSerial;
    public String eiTmdeInd;
    public String rltDescTx;
    public String maintActivityOrgNm;
    @JsonProperty("ert_readiness_cd_and_text")
    public String ertReadinessCdAndText;
    public String maintAssmntTyTx;
    public Integer workOrderCount;
    public Double mel;
    public Double mrlc;
    public String meGuid;
    public String nameplateModel;
    public Integer systemId;
    public String systemType;
    public String systemEcn;
    public String accessControlNumber;
    public String equipmentRequestId;
    public String networkConnected;
    public String ehrIndicator;
    public Double acquisitionCost;
    public String acquisitionDate;
    public String deleteInd;
    public String sourceDodaac;
    public String equipAccountingStatusCd;
    public String meAtsStatusCd;
    public String meAtsStatusTx;
    public String meMfgSerialId;
    public String meMachineNm;
    public String meDownStatusCd;
    public String ecriProductId;
    public String ecriManufCatNum;
    public Integer itemSerial;
    public String shortItemDescription;
    public String longItemDescription;
    public String nsn;
    public String manufacturer;
    public String commonModel;
    public String deviceCode;
    public String federalSupplyClass;
    public String deviceClassCode;
    public String supplierName;
    public String sosTypeCode;
    public String networkConnectionType;
    public String equipmentManufacturer;
    public String commodityClass;
    public Integer productSeqId;
    public Integer preferredProductSeqId;
    public String productMatch;
    public List<Notes> notes = new ArrayList<>();
    public String siteDodaac;
    public List<Product> product = new ArrayList<>(); // Why array?

    // Populated by LogiCole
    public String enterpriseProductIdentifier;
    public Date ehrAddedDate;
    public Date ehrDeletedDate;
    public Date ehrModifiedDate;
    public String ehrPreviousEnterpriseProductIdentifier;
    public boolean isEhrEnabled = false;
    public String sendToEhr;
    public boolean availableForService; // If equipAccountingStatusCd = "S" availableForService = true
    public ABiCatalogRecordRef abiCatalogRecordRef;

}
