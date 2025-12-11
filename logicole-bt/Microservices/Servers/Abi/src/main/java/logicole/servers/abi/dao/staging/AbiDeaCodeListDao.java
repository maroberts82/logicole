package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.staging.DeaCodeList;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class AbiDeaCodeListDao extends BaseAbiDao<DeaCodeList> {

    public AbiDeaCodeListDao() {
        super(DeaCodeList.class, "deaCodeList");
    }

    public List<String> getDeaCodeList() {
        Query<DeaCodeList> query = this.getQuery();
        List<DeaCodeList> records = query.asList();
        List<String> values = new ArrayList<>();
        for (DeaCodeList record : records
        ) {
            values.add(record.name);
        }
        return values;
    }
}
