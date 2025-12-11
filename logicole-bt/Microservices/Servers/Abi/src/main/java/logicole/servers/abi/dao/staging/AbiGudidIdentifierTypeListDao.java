package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.staging.GudidIdentifierTypeList;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class AbiGudidIdentifierTypeListDao extends BaseAbiDao<GudidIdentifierTypeList> {

    public AbiGudidIdentifierTypeListDao() {
        super(GudidIdentifierTypeList.class, "gudidIdentifierTypeList");
    }

    public List<String> getGudidIdentifierTypeList() {
        Query<GudidIdentifierTypeList> query = this.getQuery();
        List<GudidIdentifierTypeList> records = query.asList();
        List<String> values = new ArrayList<>();
        for (GudidIdentifierTypeList record : records
        ) {
            values.add(record.name);
        }
        return values;
    }
}
