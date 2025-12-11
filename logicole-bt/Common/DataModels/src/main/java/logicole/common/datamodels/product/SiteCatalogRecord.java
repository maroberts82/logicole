package logicole.common.datamodels.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SiteCatalogRecord extends PersistedEntity implements IReferencedData {
    public String siteDodaac;
    public String siteName;
    public Integer itemSerial;
    public ABiCatalogRecordRef abiCatalogStagingRecordRef;
    public String enterpriseItemIdentifier;
    public String itemId;
    public String shortItemDesc;
    public String longItemDesc;
    public String manufacturerNm;
    public String manufCatNum;
    public String nsn;
    public String ndc;
    public String enterpriseProductIdentifier;
    public Integer productSeqId; 
    public String natlMotorFreightClassCd;
    public String locField1;
    public String webSite;
    public String hazardousMaterialInd;
    public String coldChainMgmtInd;
    public String greenProductInd;
    public String latexFreeProductInd;
    public String specialHandlingCd;
    public String ciiCd;
    public String standardized;
    public String pocsItemInd;
    public String deleteInd;
    public String locField2;
    public String locField3;
    public String ricc;
    public String demilCd;
    public String acqAdvCd;
    public String matCatStructCd;
    public String cogCd;
    public String preciousMetalCd;
    public Integer tlammCatalogSeqId;
    public String longItemChgInd;
    public String shortItemChgInd;
    public String addedToBsm;
    public String last832Dt;
    public String deferSyncUntilDt;
    public String createDt;
    public String createUserId;
    public String lastUpdateDt;
    public String lastUpdateUserId;
    public Integer logSosSerial;
    public String critItemInd;
    public Integer legacySosSerial;
    public String computationMethod;
    public String commType;
    public String commodityClsNm;
    public String expirationTypeCd;
    public String shelfLifeCd;
    public String dosageFormCd;
    public String drugStrDesc;
    public Double drugStrNum;
    public String drugStrUnit;
    public Double drugStrVolNum;
    public String drugStrVolUnit;
    public String durableItemInd;
    public String genSeqNum;
    public String hospFormularyInd;
    public String slClassificatnCd;
    public String slProductCd;
    public String routeCd;
    public String slRefNum;
    public String deaCd;
    public Integer drugPackQty;
    public String orangeBookCd;
    public String ahfsTherClassCd;
    public String deviceCd;
    public String eiAccntblCd;
    public String eiMaintReqrCd;
    public String systemTypeCd;
    public String eiVoltageRate;
    public String eiHertzRate;
    public String eiPhaseRate;
    public String eiLogsControl_cd;
    public String eiLineItemNum;
    public String eiEqpmtSrc;
    public String endItemCd;
    public String eqpmtCategoryCd;
    public String eqpmtModelNum;
    public String eiTmdeInd;
    public String piExchngItemCd;
    public Integer manufOrgSerial;
    public Integer manufMdlSerId;
    public String piLitrPageNo;
    public String piMmdlLitRefTx;
    public Integer orderingPoints;
    public Integer orderCount;
    public MonetaryValue orderCost;
    public Integer equipmentCount;
    public String deviceClassCode;
    public String deviceClassText;
    public String deviceText;
    public String federalSupplyClass;
    public List<CustomerCatalog> customerCatalogs = new ArrayList<>();
    public List<ItemRestriction> itemRestrictions = new ArrayList<>();
    public List<ItemDestruction> itemDestruction = new ArrayList<>();
    public List<Source> sources = new ArrayList<>();
    @BsonIgnore
    public String supplierNm;
    @BsonIgnore
    public String sosTypeCd;
    @BsonIgnore
    public String burdenedPriceAmt;
    @BsonIgnore
    public Source displayedSosSerialOneSourceInfo;
    @BsonIgnore
    public String displayedSosSerialOnePack;

    @Override
    @BsonIgnore
    @JsonIgnore
    public SiteCatalogRecordRef getRef() {
        SiteCatalogRecordRef ref = new SiteCatalogRecordRef();
        ref.id = getId();
        ref.enterpriseProductIdentifier = enterpriseProductIdentifier;
        ref.abiCatalogStagingRecordRef = abiCatalogStagingRecordRef;
        ref.itemSerial = itemSerial;
        ref.itemId = itemId;
        ref.siteDodaac = siteDodaac;
        ref.shortItemDescription = shortItemDesc;

        return ref;
    }
}
