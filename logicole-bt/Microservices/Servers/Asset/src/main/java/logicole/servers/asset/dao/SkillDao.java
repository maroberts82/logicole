package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.businesscontact.Skill;
import logicole.common.datamodels.asset.businesscontact.SkillRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class SkillDao extends BaseAssetDao<Skill> {

    private static final String COLLECTION_NAME = "Skill";
    private static final boolean ALLOW_DELETE = false;

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public SkillDao() {  super(Skill.class, COLLECTION_NAME, SkillRef.class, ALLOW_DELETE); }
    
    public List<Skill> findByCode(String code) {
        Query<Skill> query = getQuery();
        query.field("authoritativeCode").equal(code);
        return query.asList();
    }

    public List<Skill> findByCodeIgnoreCase(String code) {
        Query<Skill> query = getQuery();
        query.field("authoritativeCode").equalIgnoreCase(code);
        return query.asList();
    }

    public List<Skill> findByNameIgnoreCase(String name) {
        Query<Skill> query = getQuery();
        query.field("name").equalIgnoreCase(name);
        return query.asList();
    }

    public Skill findByCodeAndNameIgnoreCase(String code, String name) {
        Query<Skill> query = getQuery();
        query.field("authoritativeCode").equalIgnoreCase(code);
        query.field("name").equalIgnoreCase(name);
        return query.get();
    }

    public List<Skill> findAllWithDefaultSort() {
        Query<Skill> query = getQuery();
        query.order(Sort.ascending("name"));
        return query.asList();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
