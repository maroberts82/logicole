package logicole.common.datamodels.communications.equipmentexport;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MedicalEquipmentRecordType", propOrder = {
        "meid",
        "meContrctrIndCd",
        "manufOrgSerial",
        "mfrDivSerial",
        "deviceCd",
        "meEcnID",
        "deviceClsCode",
        "meMfgSerialID",
        "meSystemID",
        "meManufacturedDt",
        "mewrmPeactmCd",
        "eqpmtOwnerTypCd",
        "ertReadinessCd",
        "meDownStatusCd",
        "meAcqCostQty",
        "meAcqDt",
        "sosSerial",
        "meModificatnCd",
        "meMrlcQty",
        "commodClsSer",
        "itemSerial",
        "meManufModelId",
        "meWarntyBegDt",
        "meWarntyLabrEdt",
        "meWarntyPartEdt",
        "systemTypeCd",
        "supplyCond",
        "maintAssmntTyCd",
        "meAcnId",
        "acqSpecialtyCode",
        "meInstallationDt",
        "meAccumDeprtAmt",
        "meDiscountAmt",
        "meTradeInAmt",
        "meTransportAmt",
        "meInstalltionAmt",
        "meOtherMiscAmt",
        "meUpgradeCstAmt",
        "meLastSvcDt",
        "meFirmwareVerId",
        "acqCommodClsTx",
        "meApprovalRefTx",
        "acqFunctionID",
        "cfoAsstClsTtCd",
        "meiuid",
        "uidTypeCd",
        "meduidTypeCd",
        "duiiStatusCd",
        "dateDUIIStatus",
        "meDepRecoveryMonths",
        "assetTypeCd",
        "entityInd",
        "meiuidAffixedInd",
        "meiuidAffixedDt",
        "meLifeSafetyInd",
        "mePatientDataInd",
        "meClinAlarmInd",
        "rcvdFromDocnum",
        "mfrDivECRICode",
        "itemId",
        "guid",
        "legacyBarcode",
        "dmlssBarcode",
        "medicalEquipmentAdjunctData"
})
public class MedicalEquipmentRecordType {

    @XmlElement(name = "MEID", required = true)
    public Long meid;
    @XmlElement(name = "MEContrctrIndCd")
    public String meContrctrIndCd;
    @XmlElement(name = "ManufOrgSerial")
    public Long manufOrgSerial;
    @XmlElement(name = "MfrDivSerial")
    public Long mfrDivSerial;
    @XmlElement(name = "DeviceCd", required = true)
    public String deviceCd;
    @XmlElement(name = "MEEcnID", required = true)
    public String meEcnID;
    @XmlElement(name = "DeviceClsCode", required = true)
    public String deviceClsCode;
    @XmlElement(name = "MEMfgSerialID")
    public String meMfgSerialID;
    @XmlElement(name = "MESystemID")
    public Long meSystemID;
    @XmlElement(name = "MEManufacturedDt")
    @XmlSchemaType(name = "dateTime")
    public String meManufacturedDt;
    @XmlElement(name = "MEWRMPeactmCd", required = true)
    public String mewrmPeactmCd;
    @XmlElement(name = "EqpmtOwnerTypCd")
    @XmlSchemaType(name = "unsignedInt")
    public Long eqpmtOwnerTypCd;
    @XmlElement(name = "ERTReadinessCd")
    public String ertReadinessCd;
    @XmlElement(name = "MEDownStatusCd", required = true)
    public String meDownStatusCd;
    @XmlElement(name = "MEAcqCostQty", required = true)
    public Float meAcqCostQty;
    @XmlElement(name = "MEAcqDt")
    @XmlSchemaType(name = "dateTime")
    public String meAcqDt;
    @XmlElement(name = "SOSSerial")
    public Long sosSerial;
    @XmlElement(name = "MEModificatnCd")
    @XmlSchemaType(name = "unsignedShort")
    public Integer meModificatnCd;
    @XmlElement(name = "MEMrlcQty")
    public Float meMrlcQty;
    @XmlElement(name = "CommodClsSer")
    public Long commodClsSer;
    @XmlElement(name = "ItemSerial")
    public Long itemSerial;
    @XmlElement(name = "MEManufModelId")
    public String meManufModelId;
    @XmlElement(name = "MEWarntyBegDt")
    @XmlSchemaType(name = "dateTime")
    public String meWarntyBegDt;
    @XmlElement(name = "MEWarntyLabrEdt")
    @XmlSchemaType(name = "dateTime")
    public String meWarntyLabrEdt;
    @XmlElement(name = "MEWarntyPartEdt")
    @XmlSchemaType(name = "dateTime")
    public String meWarntyPartEdt;
    @XmlElement(name = "SystemTypeCd", required = true)
    public String systemTypeCd;
    @XmlElement(name = "SupplyCond")
    public String supplyCond;
    @XmlElement(name = "MaintAssmntTyCd")
    @XmlSchemaType(name = "unsignedShort")
    public Integer maintAssmntTyCd;
    @XmlElement(name = "MEAcnId")
    public String meAcnId;
    @XmlElement(name = "AcqSpecialtyCode")
    public String acqSpecialtyCode;
    @XmlElement(name = "MEInstallationDt")
    @XmlSchemaType(name = "dateTime")
    public String meInstallationDt;
    @XmlElement(name = "MEAccumDeprtAmt", required = true)
    public MonetaryValue meAccumDeprtAmt;
    @XmlElement(name = "MEDiscountAmt", required = true)
    public MonetaryValue meDiscountAmt;
    @XmlElement(name = "METradeInAmt", required = true)
    public MonetaryValue meTradeInAmt;
    @XmlElement(name = "METransportAmt", required = true)
    public MonetaryValue meTransportAmt;
    @XmlElement(name = "MEInstalltionAmt", required = true)
    public MonetaryValue meInstalltionAmt;
    @XmlElement(name = "MEOtherMiscAmt", required = true)
    public MonetaryValue meOtherMiscAmt;
    @XmlElement(name = "MEUpgradeCstAmt", required = true)
    public MonetaryValue meUpgradeCstAmt;
    @XmlElement(name = "MELastSvcDt")
    @XmlSchemaType(name = "dateTime")
    public String meLastSvcDt;
    @XmlElement(name = "MEFirmwareVerId")
    public String meFirmwareVerId;
    @XmlElement(name = "AcqCommodClsTx")
    public String acqCommodClsTx;
    @XmlElement(name = "MEApprovalRefTx")
    public String meApprovalRefTx;
    @XmlElement(name = "AcqFunctionID", required = true)
    public String acqFunctionID;
    @XmlElement(name = "CFOAsstClsTtCd")
    public String cfoAsstClsTtCd;
    @XmlElement(name = "MEIUID")
    public String meiuid;
    @XmlElement(name = "UIDTypeCd")
    public String uidTypeCd;
    @XmlElement(name = "MEDUIDTypeCd")
    public String meduidTypeCd;
    @XmlElement(name = "DUIIStatusCd", required = true)
    public String duiiStatusCd;
    @XmlElement(name = "DateDUIIStatus")
    @XmlSchemaType(name = "dateTime")
    public String dateDUIIStatus;
    @XmlElement(name = "MEDepRecoveryMonths")
    @XmlSchemaType(name = "unsignedShort")
    public Integer meDepRecoveryMonths;
    @XmlElement(name = "AssetTypeCd")
    public String assetTypeCd;
    @XmlElement(name = "EntityInd")
    public String entityInd;
    @XmlElement(name = "MEIUIDAffixedInd")
    public String meiuidAffixedInd;
    @XmlElement(name = "MEIUIDAffixedDt")
    @XmlSchemaType(name = "dateTime")
    public String meiuidAffixedDt;
    @XmlElement(name = "MELifeSafetyInd")
    public String meLifeSafetyInd;
    @XmlElement(name = "MEPatientDataInd")
    public String mePatientDataInd;
    @XmlElement(name = "MEClinAlarmInd")
    public String meClinAlarmInd;
    @XmlElement(name = "RcvdFromDocnum")
    public String rcvdFromDocnum;
    @XmlElement(name = "MfrDivECRICode")
    public String mfrDivECRICode;
    @XmlElement(name = "ItemId", required = true)
    public String itemId;
    @XmlElement(name = "GUID")
    public String guid;
    @XmlElement(name = "LegacyBarcode")
    public String legacyBarcode;
    @XmlElement(name = "DmlssBarcode")
    public String dmlssBarcode;
    @XmlElement(name = "MedicalEquipmentAdjunctData", required = true)
    public MedicalEquipmentAdjunctDataType medicalEquipmentAdjunctData;
}
