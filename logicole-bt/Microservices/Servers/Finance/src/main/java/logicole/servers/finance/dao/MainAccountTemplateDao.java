package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.MainAccountTemplate;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MainAccountTemplateDao extends BaseFinanceDao<MainAccountTemplate> {

    private static final String COLLECTION_NAME = "MainAccountTemplate";

    public MainAccountTemplateDao() {
        super(MainAccountTemplate.class, COLLECTION_NAME);
    }

    public List<MainAccountTemplate> getMainAccountCodesBySite(String orgId, String financialSystemId) {

        Query<MainAccountTemplate> query = getQuery();
        query.and(query.criteria("billedServiceCodes").contains(orgId.substring(0,1)),
                  query.criteria("financialSystemRef.id").equal(financialSystemId));

        return query.asList();
    }

    public List<MainAccountTemplate> getMacTemplates(String orgId,
                                                         String financialSystemId,
                                                         String mainAccountCode) {
        Query<MainAccountTemplate> query = getQuery();
        query.field("mainAccountCodeRef.code").equal(mainAccountCode);
        query.field("billedServiceCodes").contains(orgId.substring(0, 1));
        query.field("financialSystemRef.id").equal(financialSystemId);

        return query.asList();
    }

    public List<MainAccountTemplate> getMacTemplatesByDuration(String orgId,
                                                                             String financialSystemId,
                                                                             String mainAccountCode,
                                                                             Integer duration) {
        Query<MainAccountTemplate> query = getQuery();
        query.field("mainAccountCodeRef.code").equal(mainAccountCode);
        query.field("billedServiceCodes").contains(orgId.substring(0, 1));
        query.field("financialSystemRef.id").equal(financialSystemId);
        query.field("duration").equal(duration);

        return query.asList();
    }

    public MainAccountTemplate findTemplate(String mainAccountCode,
                                            String financialSytemId,
                                            Integer duration,
                                            String startFiscalYear,
                                            String billedServiceCode,
                                            String limitCode) {
        Query<MainAccountTemplate> query = getQuery();
        query.field("mainAccountRef.code").equal(mainAccountCode);
        query.field("financialSystemRef.id").equal(financialSytemId);
        query.or(
                query.criteria("fiscalYear").equal(startFiscalYear),
                query.criteria("fiscalYear").equal("0")
        );
        query.field("billedServiceCodeRef.code").equal(billedServiceCode);
        query.field("duration").equal(duration);
        query.field("subAllocationHolderRef.limitCode").equal(limitCode);

        return query.get();
    }

    public MainAccountTemplate getMainAccountCodeTemplate(
            String code,
            String financialSystem,
            String fundCode,
            String subAllocationHolder) {

        Query<MainAccountTemplate> query = getQuery();
        query.field("financialSystemRef.id").equal(financialSystem);
        query.field("mainAccountRef.code").equal(code);
        query.field("fundCodeRef.code").equal(fundCode);
        query.field("subAllocationHolderRef.code").equal(subAllocationHolder);

        return query.get();
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
