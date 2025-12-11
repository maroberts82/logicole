package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.staging.DosageFormList;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class AbiDosageFormListDao extends BaseAbiDao<DosageFormList> {

    public AbiDosageFormListDao() {
        super(DosageFormList.class, "dosageFormList");
    }

    public List<String> getDosageFormList() {
        Query<DosageFormList> query = this.getQuery();
        List<DosageFormList> records = query.asList();
        List<String> values = new ArrayList<>();
        for (DosageFormList record : records
        ) {
            values.add(record.name);
        }
        return values;
    }
}
