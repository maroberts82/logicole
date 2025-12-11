package logicole.common.datamodels.dmlss;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class LegacyDmlssHistory extends PersistedEntity {
    public String DODAAC;
    public String TRANS_CD;
    public String ITEM_ID;
    public String ITEM_DESC;
    public String DOCNUM;
    public String DFAS_DOC_NUM;
    public String DFAS_BLOCK;
    public String QTY;
    public String UOP_CD;
    public String UOP_PRICE;
    public String TOTAL;
    public String REFUND_CD;
    public String REV_TRANS_IND;
    public String REVERSED_QTY;
    public String STRAT_STATE_CD;
    public String STRAT_TYPE_CD;
    public String USER_ID;
    public String FISCAL_YEAR;
    public String FUND_CENTER;
    public String SLOA;
    public String BSM_TRANS_DATE;
    public String FUND_CD;
    public String SOS_CD;
    public String SOS_TYPE_CD;
    public String SUPPLIER_NM;
    public String CLIN;
    public String CONTRACT_NUMBER;
    public String CALL_NUM;
    public String ECAT_CALL_NUM;

    @LcJsonFormatDate
    public Date DT_OCCURRED;
}