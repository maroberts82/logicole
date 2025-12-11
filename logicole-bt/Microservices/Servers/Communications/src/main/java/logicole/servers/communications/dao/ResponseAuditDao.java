package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Dependent
public class ResponseAuditDao extends BaseCommunicationsDao<ResponseAudit> {
    private static final String COLLECTION_NAME = "ResponseAudit";
    private static final String OWNING_ORG_REF_ID = "owningOrgRef.id";
    private static final String OWNING_ORG_REF = "owningOrgRef";
    private static final String OWNING_ORG_REF_ANCESTRY_FIELD = "owningOrgRef.ancestry";
    private static final String AUDIT_DATE_FIELD = "auditDate";
    private static final String RESPONSE_TYPE_FIELD = "responseType";
    private static final String RESPONSE_SUBTYPE_FIELD = "responseSubtype";
    private static final String REQUEST_UUID_FIELD = "requestUuid";

    @Inject
    private DateUtil dateUtil;

    public ResponseAuditDao() {
        super(ResponseAudit.class, COLLECTION_NAME);
    }

    public ResponseAudit getResponseAuditById(String id) {
        return findById(id);
    }

    public List<ResponseAudit> getResponseAuditListByNodeId(String nodeId) {
        Query<ResponseAudit> query = getQuery();

        query.and(
                query.criteria(OWNING_ORG_REF_ID).equal(nodeId)
        );

        query.order(Sort.ascending(AUDIT_DATE_FIELD));

        return query.asList();
    }

    public ResponseAudit getResponseAuditByRequestUuid(String requestUuid) {
        Query<ResponseAudit> query = getQuery();

        query.and(
                query.criteria(REQUEST_UUID_FIELD).equal(requestUuid)
        );

        return query.get();
    }

    public ResponseAudit saveResponseAudit(ResponseAudit responseAudit) {
        ResponseAudit returnResponseAudit;

        if (StringUtil.isBlankOrNull(responseAudit.getId())) {
            returnResponseAudit = save(responseAudit);
        } else {
            returnResponseAudit = update(responseAudit);
        }

        return returnResponseAudit;
    }

    public List<ResponseAudit> getResponseListForDisplay(Date startDate,
                                                         Date endDate,
                                                         String type,
                                                         String subtype,
                                                         String orgId) {
        Query<ResponseAudit> query = this.getQuery();

        query.and(
                query.field(RESPONSE_TYPE_FIELD).exists(),
                query.field(RESPONSE_SUBTYPE_FIELD).exists()
        );

        if (Objects.nonNull(startDate) && Objects.nonNull(endDate)) {
            query.and(
                    query.field(AUDIT_DATE_FIELD).greaterThanOrEq(startDate),
                    query.field(AUDIT_DATE_FIELD).lessThanOrEqual(endDate)
            );
        } else {
            if (Objects.nonNull(startDate)) {
                query.field(AUDIT_DATE_FIELD).greaterThanOrEq(startDate);
            }
            if (Objects.nonNull(endDate)) {
                query.field(AUDIT_DATE_FIELD).lessThanOrEqual(endDate);
            }
        }
        if (!StringUtil.isEmptyOrNull(type)) {
            query.field(RESPONSE_TYPE_FIELD).equal(type);
        }
        if (!StringUtil.isEmptyOrNull(subtype)) {
            query.field(RESPONSE_SUBTYPE_FIELD).contains(subtype);
        }
        if (!StringUtil.isBlankOrNull(orgId) && !StringUtil.safeEqualsIgnoreCase(orgId, OrganizationConstants.DEV_ORG_ID)) {
            query.field(OWNING_ORG_REF_ANCESTRY_FIELD).contains(orgId);
        }


        return query.asList();
    }

    public void updateResponseAuditNodeRef(OrganizationRef organizationRef) {
        Query<ResponseAudit> organizationRefQuery = getQuery();
        organizationRefQuery.criteria(OWNING_ORG_REF_ID).equal(organizationRef.id);

        UpdateOperations<ResponseAudit> organizationRefOps = getDatabaseOperation();
        organizationRefOps.set(OWNING_ORG_REF, organizationRef);

        update(organizationRefQuery, organizationRefOps);
    }
}
