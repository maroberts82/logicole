package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.staging.NetContentTextList;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class AbiNetContentTextListDao extends BaseAbiDao<NetContentTextList> {

    @Inject
    private ObjectMapper objectMapper;

    public static final String NAME_FIELD = "name";

    public AbiNetContentTextListDao() {
        super(NetContentTextList.class, "PackageNetContent");
    }

    public List<String> getNetContentTextList() {
        Query<NetContentTextList> query = this.getQuery();
        query.order(NAME_FIELD);
        List<NetContentTextList> records = query.asList();
        List<String> values = new ArrayList<>();
        for (NetContentTextList record : records
        ) {
            values.add(record.name);
        }
        return values;
    }

    public NetContentTextList findNetContentText(String netContentText) {
        Query<NetContentTextList> query = this.getQuery();
        query.criteria(NAME_FIELD).equalIgnoreCase(netContentText);
        return query.get();
    }

    public List<NetContentTextList> getData(String collectionQueryObject) {
        Query<NetContentTextList> query = getQuery();
        query.order(NAME_FIELD);
        NetContentTextList queryObject;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(NetContentTextList.class, collectionQueryObject);

            if (!StringUtil.isBlankOrNull(queryObject.name) ) {
                query.criteria("name").equalIgnoreCase(queryObject.name);
            }
        }
        return query.asList();
    }

    public List<NetContentTextList> getAllData() {
        Query<NetContentTextList> query = getQuery();
        query.order(NAME_FIELD);
        return query.asList();
    }
}
