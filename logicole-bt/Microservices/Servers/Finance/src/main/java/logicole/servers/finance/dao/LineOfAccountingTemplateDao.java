package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.LineOfAccountingTemplate;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class LineOfAccountingTemplateDao extends BaseFinanceDao<LineOfAccountingTemplate> {

    private static final String COLLECTION_NAME = "LineOfAccountingTemplate";

    public LineOfAccountingTemplateDao() {
        super(LineOfAccountingTemplate.class, COLLECTION_NAME);
    }

    public List<LineOfAccountingTemplate> findByFinancialSystem(String financialSystemId) {
        Query<LineOfAccountingTemplate> query = getQuery();
        query.field("financialSystemRef.id").equal(financialSystemId);

        return query.asList();
    }

    public List<LineOfAccountingTemplate> findAccountingClassification(String financialSystemId, String fundIdentificationCode, String fiscalYear) {
        Query<LineOfAccountingTemplate> query = getQuery();
        query.field("financialSystemRef.id").equal(financialSystemId);
        query.field("fundIdentificationRef.code").equal(fundIdentificationCode);
        query.field("fiscalYear").equal(fiscalYear);

        return query.asList();
    }

    public List<LineOfAccountingTemplate> getCostCentersFromTemplate(String financialSystemId,
                                                       String fundId, String fiscalYear, String acctClassCode) {

        Query<LineOfAccountingTemplate> query = getQuery();
        query.field("financialSystemRef.id").equal(financialSystemId);
        query.field("fundIdentificationRef.code").equal(fundId);
        query.field("fiscalYear").equal(fiscalYear);
        query.field("accountingClassificationRef.code").equal(acctClassCode);

        return query.asList();
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
