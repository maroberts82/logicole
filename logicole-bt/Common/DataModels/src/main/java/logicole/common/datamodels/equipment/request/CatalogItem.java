package logicole.common.datamodels.equipment.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import logicole.common.datamodels.PersistedEntity;

// Deprecated
@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogItem extends PersistedEntity {
//    public String id;
    public String acctReqCd;  // n
    public Integer activeEquipRecords; // n
    public Float burdenedPriceAmt; // n
    public String capitalEquip; // n

    public String ciiCd;
    public String cogCd;
    public String commType;
    public String commcClassCentralMgInd;  // n
    public Integer commodClsSerial; // n
    public String commodityClsNm;
    public String contractTypeCd; // n
    public String createDt;
    public String createUserId;
    public String dapaNum;  // n
    public String demilCd;
    public String deviceCd;
    public String deviceCentralMgInd; // n
    public String deviceText;
    public String dispAuthorityCd; // n
    public String dmTypeCd; // n
    public String ecatItemId; // n
    public String eiAccntblCd;
    public String eiEqpmtSrc;
    public String eiHertzRate;
    public String eiLineItemNum;
    public String eiLogsControlCd;
    public String eiMaintReqrCd;
    public String eiTmdeInd;
    public String eiVoltageRate;
    public String endItemCd;
    public Integer eorSerial; // n
    public String eqpmtCategoryCd;
    public String eqpmtModelNum;
    public String freeIssueInd;  // n
    public String hazmatCd;   // n
    public String hibcc;   // n
    public Integer inactiveEquipRecords;  // n
    public String ipPackCd; // n
    public Integer ipPackQty;  // n
    public String itemCatCd;   // n
    public String itemId;
    public Integer itemSerial;
    public String lastUpdateDt;
    public String lastUpdateUserId;
    public String longItemDesc;
    public String manufCatNum;
    public String manufacturerNm;
    public String milServiceId;  // n
    public String naicsSerial;  // n
    public String ndc;
    public String nsn;
    public String orgId;  // n
    public String packCd;   // n
    public Float packPriceAmt; // n
    public String pcPayInd; // n
    public String phaseRate;  // n
    public String productSeqId;  // This should probably be an integer....
    public Integer quantity; // n
    public String shortItemDesc;
    public String sosCd;  // n
    public String sosTypeCd;  // n
    public String standardized;
    public String supplierNm; // n
    public String systemTypeCd;
    public String typeItemId; // n
    public String upCreateDt;  // n
    public String upCreateUserId; // n
    public String upLastUpdateDt; // n
    public String upLastUpdateUserId;  // n
    public String vendItemNum; // n
    public Integer cartQuantity; // n
    public Float cartPrice;  // n
}
