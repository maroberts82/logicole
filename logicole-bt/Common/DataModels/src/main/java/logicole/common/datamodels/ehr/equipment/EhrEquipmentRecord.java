package logicole.common.datamodels.ehr.equipment;

import java.util.ArrayList;
import java.util.List;

public class EhrEquipmentRecord {
    public String id;
    public String itemId;
    public String siteDoDDAC;
    public String mtfOrgID;
    public String orgID;
    public String deviceText;
    public String meMfgSerialId;
    public String meDownStatusCd;
    public String equipAccountingStatusCd;
    public String meAtsStatusCd;
    public String meAtsStatusTx;
    public String meEcnId;
    public String meGuid;

    public List<EhrEquipmentProduct> product = new ArrayList<>();
}
