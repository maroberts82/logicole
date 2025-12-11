package logicole.servers.organization.dao;

import logicole.common.datamodels.organization.StandardStructureCode;
import logicole.common.datamodels.organization.StandardStructureCodeRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Dependent
public class StandardStructureCodeDao extends BaseOrganizationDao<StandardStructureCode> {

    private static final String COLLECTION_NAME = "StandardStructureCode";

    public StandardStructureCodeDao() {
        super(StandardStructureCode.class, COLLECTION_NAME, StandardStructureCodeRef.class);
    }

    public List<String> findRootNodeNames() {
        List<String> typeNames = new ArrayList<>();
        Query<StandardStructureCode> query = getQuery();
        query.field("parent").equal("");

        List<StandardStructureCode> rootTypes = query.asList();

        rootTypes.forEach(nodes -> typeNames.add(nodes.type));

        return typeNames;
    }

    public List<StandardStructureCode> findByType(String type) {

        Query<StandardStructureCode> query = getQuery();
        query.field("type").equal(type);

        return query.asList();
    }

    public StandardStructureCode findByGuid(String guid) {
        Query<StandardStructureCode> query = getQuery();
        query.field("guid").equalIgnoreCase(guid);
        return query.get();
    }

    public StandardStructureCode findByCode(String type, String code) {
        Query<StandardStructureCode> query = getQuery();
        query.field("type").equal(type);
        query.field("code").equal(code);

        return query.get();
    }

    public Map<String, StandardStructureCode> getStdStructureCodeTreeMap() {
        Map<String, StandardStructureCode> returnMap = new HashMap<>();

        Query<StandardStructureCode> query = this.getQuery();

        List<StandardStructureCode> stdCodes = query.asList();
        for (StandardStructureCode stdCode : stdCodes) {
            returnMap.put(stdCode.guid, stdCode);
        }

        return returnMap;
    }

    public List<String> getChildCodes(String parentGuid) {
        List<String> childGuids = new ArrayList<>();
        Query<StandardStructureCode> query = getQuery();
        query.field("parent").equal(parentGuid);
        query.field("isActive").equal(true);

        List<StandardStructureCode> childCodes = query.asList();
        childCodes.forEach(childCode -> childGuids.add(childCode.guid));

        return childGuids;
    }
}
