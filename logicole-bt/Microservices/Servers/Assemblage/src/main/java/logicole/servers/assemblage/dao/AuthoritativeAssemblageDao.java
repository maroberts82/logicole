package logicole.servers.assemblage.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.InsertOneModel;
import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.WriteModel;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageRef;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import org.bson.Document;
import org.bson.conversions.Bson;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class AuthoritativeAssemblageDao extends BaseAssemblageDao<AuthoritativeAssemblage> {

    private static final String COLLECTION_NAME = "AuthoritativeAssemblage";
    private static final String ID_FIELD = "_id";
    private static final String EXTERNAL_REFERENCE_NUMBER = "externalReferenceNumber";
    private static final String DESCRIPTION = "description";
    private static final String AUTHORITATIVE_ASSEMBLAGE_DESCRIPTION = "authoritativeAssemblageDescription";
    private static final String IDENTIFIER = "identifier";
    private static final String INCREMENT = "increment";
    private static final String TYPE = "type";
    private static final String BUILD_CONTROL_NUMBER = "buildControlNumber";
    private static final String STOCK_NUMBER = "stockNumber";
    private static final String SUB_ASSEMBLAGE = "subAssemblage";
    private static final String AUTHORITATIVE_SOURCE_REF_ID = "authoritativeSourceRef.id";
    private static final String ORGANIZATION_REF = "managedByNodeRef";
    private static final String PUBLISHED_DATE ="publishedDate";
    private static final String ASSOCIATED_ORGANIZATION = "associatedOrganization";
    private static final String SOURCE = "source";
    private static final String SET = "$set";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public AuthoritativeAssemblageDao() {
        super(AuthoritativeAssemblage.class, COLLECTION_NAME, AuthoritativeAssemblageRef.class);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public List<AuthoritativeAssemblage> getAuthoritativeAssemblageByIdentifierAndIncrement(String identifier, String increment) {
        Query<AuthoritativeAssemblage> query = this.getQuery();
        query.field(IDENTIFIER).equal(identifier);
        query.field(INCREMENT).equal(increment);
        return query.asList();
    }

    public AuthoritativeAssemblage doesStageAuthoritativeAssemblageExistInProd(AuthoritativeAssemblage authoritativeAssemblage) {
        Query<AuthoritativeAssemblage> queryByKeyData = this.getQuery();

        queryByKeyData.criteria(IDENTIFIER).equalIgnoreCase(authoritativeAssemblage.identifier);
        queryByKeyData.criteria(INCREMENT).equalIgnoreCase(authoritativeAssemblage.increment);
        queryByKeyData.criteria(SUB_ASSEMBLAGE).equalIgnoreCase(authoritativeAssemblage.subAssemblage);


        return queryByKeyData.get();
    }

    public List<AuthoritativeAssemblage> getAuthoritativeAssemblageSearchResultsForAssemblageCreate(SearchInput searchInput, List<String> searchFieldNames, List<String> sort, List<String> projection) {
        List<AuthoritativeAssemblage> uniqueAuthoritativeAssemblages = new ArrayList<>();
        List<Document> pipeline = new ArrayList<>();


        if (!StringUtil.isEmptyOrNull(searchInput.searchText)) {
            String searchText = SearchHelper.buildSearchText(searchInput.searchText, searchFieldNames);
            Document matchStageText = Document.parse(searchText);
            pipeline.add(matchStageText);
        }

        if (!ListUtil.isEmpty(projection)) {
            Document projectStage = Document.parse("{ $project: {" + SearchHelper.buildProjectFields(projection) + "}}");
            pipeline.add(projectStage);
        }


        Document group = Document.parse("{$group: {_id: { identifier: '$identifier', increment: '$increment', associatedOrganization: '$associatedOrganization', authoritativeAssemblageDescription: '$authoritativeAssemblageDescription' } } }");
        pipeline.add(group);

        if (!ListUtil.isEmpty(sort)) {
            Document sortStage = Document.parse("{ $sort: " + SearchHelper.buildSortFields(sort) + " }");
            pipeline.add(sortStage);
        }

        mongoDbDocumentCollection.aggregate(pipeline).allowDiskUse(Boolean.TRUE).into(new ArrayList<>())
                .forEach(aggregationDoc -> {
                    Document sourceDoc = aggregationDoc.get("_id", Document.class);
                    AuthoritativeAssemblage authoritativeAssemblage = new AuthoritativeAssemblage();
                    authoritativeAssemblage.identifier = sourceDoc.get(IDENTIFIER, String.class);
                    authoritativeAssemblage.increment = sourceDoc.get(INCREMENT, String.class);
                    authoritativeAssemblage.associatedOrganization = sourceDoc.get(ASSOCIATED_ORGANIZATION, String.class);
                    authoritativeAssemblage.authoritativeAssemblageDescription = sourceDoc.get(AUTHORITATIVE_ASSEMBLAGE_DESCRIPTION, String.class);
                    uniqueAuthoritativeAssemblages.add(authoritativeAssemblage);
                });

        return uniqueAuthoritativeAssemblages;
    }

    public List<AuthoritativeAssemblage> getAuthoritativeAssemblagesByKeyFields(List<AuthoritativeAssemblage> assemblagesToSearchFor) {
        Query<AuthoritativeAssemblage> singleQuery = this.getQuery();
        Query<AuthoritativeAssemblage> finalQuery = this.getQuery();

        List<Constraint> constraints = new ArrayList<>();

        for (AuthoritativeAssemblage authoritativeAssemblage : assemblagesToSearchFor) {
            constraints.add(singleQuery.and(
                    singleQuery.criteria(IDENTIFIER).equalIgnoreCase(authoritativeAssemblage.identifier),
                    singleQuery.criteria(INCREMENT).equalIgnoreCase(authoritativeAssemblage.increment),
                    singleQuery.criteria(SUB_ASSEMBLAGE).equalIgnoreCase(authoritativeAssemblage.subAssemblage)
            ));
        }

        finalQuery.or(constraints);

        return finalQuery.asList();
    }

    public int addAuthoritativeAssemblages(List< AuthoritativeAssemblage > authoritativeAssemblages) {
        List<WriteModel<AuthoritativeAssemblage>> writes = new ArrayList<>();
        for (AuthoritativeAssemblage authoritativeAssemblage : authoritativeAssemblages) {
            writes.add(new InsertOneModel<>(authoritativeAssemblage));
        }
        return this.bulkUpdate(writes);
    }

    public List<AuthoritativeAssemblage> getAuthoritativeAssemblagesByExternalReferenceNumber(List<Integer> externalReferenceNumbers) {
        Query<AuthoritativeAssemblage> singleQuery = this.getQuery();
        Query<AuthoritativeAssemblage> finalQuery = this.getQuery();

        List<Constraint> constraints = new ArrayList<>();

        for (Integer externalReferenceNumber : externalReferenceNumbers) {
            constraints.add(singleQuery.and(
                    singleQuery.criteria(EXTERNAL_REFERENCE_NUMBER).equal(externalReferenceNumber)
            ));
        }

        finalQuery.or(constraints);

        return finalQuery.asList();
    }

    public void deleteByExternalReferenceNumber(List<Integer> externalReferenceNumbers) {
        Bson filter = Filters.in(EXTERNAL_REFERENCE_NUMBER, externalReferenceNumbers);
        deleteMany(filter);
    }

    public int updateAuthoritativeAssemblages(List<AuthoritativeAssemblage> AuthoritativeAssemblages) {
        List<WriteModel<AuthoritativeAssemblage>> writes = new ArrayList<>();
        List<Document> updates;

        for (AuthoritativeAssemblage authoritativeAssemblage : AuthoritativeAssemblages) {

            updates = new ArrayList<>();
            if(authoritativeAssemblage.associatedOrganization != null) {
                updates.add(new Document(SET, new Document(ASSOCIATED_ORGANIZATION, authoritativeAssemblage.associatedOrganization)));
            }
            if(authoritativeAssemblage.authoritativeAssemblageDescription != null) {
                updates.add(new Document(SET, new Document(AUTHORITATIVE_ASSEMBLAGE_DESCRIPTION, authoritativeAssemblage.authoritativeAssemblageDescription)));
            }
            if(authoritativeAssemblage.buildControlNumber != null) {
                updates.add(new Document(SET, new Document(BUILD_CONTROL_NUMBER, authoritativeAssemblage.buildControlNumber)));
            }
            if(authoritativeAssemblage.publishedDate != null) {
                updates.add(new Document(SET, new Document(PUBLISHED_DATE, authoritativeAssemblage.publishedDate)));
            }
            if(authoritativeAssemblage.stockNumber != null) {
                updates.add(new Document(SET, new Document(STOCK_NUMBER, authoritativeAssemblage.stockNumber)));
            }
            if(authoritativeAssemblage.type != null) {
                updates.add(new Document(SET, new Document(TYPE, authoritativeAssemblage.type)));
            }

            writes.add(
                    new UpdateOneModel<>(
                            new Document(EXTERNAL_REFERENCE_NUMBER, authoritativeAssemblage.externalReferenceNumber),
                            updates
                    )
            );
        }
        return this.bulkUpdate(writes);
    }



}
