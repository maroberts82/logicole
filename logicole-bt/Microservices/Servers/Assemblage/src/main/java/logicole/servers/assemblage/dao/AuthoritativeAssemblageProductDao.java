package logicole.servers.assemblage.dao;

import com.mongodb.client.AggregateIterable;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.InsertOneModel;
import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.WriteModel;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageProduct;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageProductRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import org.apache.commons.lang3.StringUtils;
import org.bson.Document;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Dependent
public class AuthoritativeAssemblageProductDao extends BaseAssemblageDao<AuthoritativeAssemblageProduct>{

    private static final String COLLECTION_NAME = "AuthoritativeAssemblageProduct";
    private static final String PRODUCT_IDENTIFIER = "productIdentifier";
    private static final String AUTHORITATIVE_ASSEMBLAGE_REF_ID = "authoritativeAssemblageRef.id";
    private static final String EXTERNAL_REFERENCE_NUMBER = "externalReferenceNumber";
    private static final String ALLOWANCE_QUANTITY = "allowanceQuantity";
    private static final String ASSOCIATED_SUPPORT_ITEMS_OF_EQUIPMENT_TYPE = "associatedSupportItemsOfEquipmentType";
    private static final String CRITICAL_REF_ID = "criticalRef.id";
    private static final String CRITICAL_REF_CRITICAL_CODE = "criticalRef.criticalCode";
    private static final String CRITICAL_QUANTITY = "criticalQuantity";
    private static final String MEDICAL_UNIT_ASSEMBLAGE_GROUP_CODE = "medicalUnitAssemblageGroupCode";
    private static final String SET = "$set";

    public AuthoritativeAssemblageProductDao() {  super(AuthoritativeAssemblageProduct.class, COLLECTION_NAME, AuthoritativeAssemblageProductRef.class); }

    public List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsById(String assemblageId) {
        Query<AuthoritativeAssemblageProduct> query = this.getQuery();
        query.field(AUTHORITATIVE_ASSEMBLAGE_REF_ID).equal(assemblageId);
        return query.asList();
    }

    public List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsByProductIdentifier(String productIdentifier) {
        Query<AuthoritativeAssemblageProduct> query = this.getQuery();
        query.field(PRODUCT_IDENTIFIER).equal(productIdentifier);
        return query.asList();
    }

    public int addAuthoritativeAssemblageProducts(List<AuthoritativeAssemblageProduct> items) {
        List<WriteModel<AuthoritativeAssemblageProduct>> writes = new ArrayList<>();
        for (AuthoritativeAssemblageProduct item : items) {
            writes.add(new InsertOneModel<>(item));
        }
        return this.bulkUpdate(writes);
    }

    public List<AuthoritativeAssemblageProduct> getProductsByAuthAssemblageRefIdAndProductId(String authAssemblageRefId, String productIdentifier) {
        Query<AuthoritativeAssemblageProduct> query = this.getQuery();
        query.field(AUTHORITATIVE_ASSEMBLAGE_REF_ID).equal(authAssemblageRefId);
        query.field(PRODUCT_IDENTIFIER).equal(productIdentifier);
        return query.asList();
    }

    public void deleteAuthoritativeAssemblageProducts(List<AuthoritativeAssemblageProduct> authoritativeAssemblageProducts) {
        Document filterDocument;
        StringBuilder filterExpression = new StringBuilder();
        filterExpression.append("{\n")
                .append("   $match: \n")
                .append("{      \n")
                .append("    $or: \n")
                .append("    [\n");
        for (AuthoritativeAssemblageProduct authoritativeAssemblageProduct : authoritativeAssemblageProducts) {
            filterExpression.append("      {   \n")
                    .append("       $and: \n")
                    .append("       [\n")
                    .append("           { \"externalReferenceNumber\" : ").append(authoritativeAssemblageProduct.externalReferenceNumber).append("}, \n")
                    .append("           { \"productIdentifier\" : '").append(authoritativeAssemblageProduct.productIdentifier).append("'},   \n")
                    .append("       ] \n")
                    .append("   }\n");
        }
        filterExpression.append("     ] \n")
                .append("}\n")
                .append("}\n");

        filterDocument = Document.parse(filterExpression.toString());
        List<Document> pipeline = Arrays.asList(filterDocument);
        AggregateIterable<Document> aggregation = aggregate(pipeline).allowDiskUse(Boolean.TRUE);
        MongoCursor<Document> rows = aggregation.iterator();
        while (rows.hasNext()) {
            Document row = rows.next();
            deleteById(StringUtils.defaultString(row.get("_id").toString()));
        }

    }



    public int updateAuthoritativeAssemblageProducts(List<AuthoritativeAssemblageProduct> authoritativeAssemblageProducts, List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductWithIds) {

        List<WriteModel<AuthoritativeAssemblageProduct>> writes = new ArrayList<>();
        List<Document> updates;

        for (AuthoritativeAssemblageProduct authoritativeAssemblageProduct: authoritativeAssemblageProducts) {
            for (AuthoritativeAssemblageProduct authoritativeAssemblageProductId : authoritativeAssemblageProductWithIds) {
                if (authoritativeAssemblageProduct.externalReferenceNumber.equals(authoritativeAssemblageProductId.externalReferenceNumber) &&
                        StringUtil.safeEqualsIgnoreCase(authoritativeAssemblageProduct.productIdentifier, authoritativeAssemblageProductId.productIdentifier)) {
                    updates = new ArrayList<>();
                    if(authoritativeAssemblageProduct.allowanceQuantity != null) {
                        updates.add(new Document(SET, new Document(ALLOWANCE_QUANTITY, authoritativeAssemblageProduct.allowanceQuantity)));
                    }
                    if(authoritativeAssemblageProduct.associatedSupportItemsOfEquipmentType != null) {
                        updates.add(new Document(SET, new Document(ASSOCIATED_SUPPORT_ITEMS_OF_EQUIPMENT_TYPE, authoritativeAssemblageProduct.associatedSupportItemsOfEquipmentType)));
                    }
                    if(authoritativeAssemblageProduct.criticalQuantity != null) {
                        updates.add(new Document(SET, new Document(CRITICAL_QUANTITY, authoritativeAssemblageProduct.criticalQuantity)));
                    }
                    if(authoritativeAssemblageProduct.criticalRef.id != null) {
                        updates.add(new Document(SET, new Document(CRITICAL_REF_ID, authoritativeAssemblageProduct.criticalRef.id)));
                    }
                    if(authoritativeAssemblageProduct.criticalRef.criticalCode != null) {
                        updates.add(new Document(SET, new Document(CRITICAL_REF_CRITICAL_CODE, authoritativeAssemblageProduct.criticalRef.criticalCode)));
                    }
                    if(authoritativeAssemblageProduct.medicalUnitAssemblageGroupCode != null) {
                        updates.add(new Document(SET, new Document(MEDICAL_UNIT_ASSEMBLAGE_GROUP_CODE, authoritativeAssemblageProduct.medicalUnitAssemblageGroupCode)));
                    }

                    writes.add(
                            new UpdateOneModel<>(
                                    new Document("_id", authoritativeAssemblageProductId._id),
                                    updates
                            )
                    );
                }
            }
        }

        return this.bulkUpdate(writes);
    }



    public  List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsToUpdate(List<AuthoritativeAssemblageProduct> authoritativeAssemblageProducts) {
        Document filterDocument;
        StringBuilder filterExpression = new StringBuilder();
        List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductsToUpdate = new ArrayList<>();

        filterExpression.append("{\n")
                .append("   $match: \n")
                .append("{      \n")
                .append("    $or: \n")
                .append("    [\n");
        for (AuthoritativeAssemblageProduct authoritativeAssemblageProduct : authoritativeAssemblageProducts) {
            filterExpression.append("      {   \n")
                    .append("       $and: \n")
                    .append("       [\n")
                    .append("           { \"externalReferenceNumber\" : ").append(authoritativeAssemblageProduct.externalReferenceNumber).append("}, \n")
                    .append("           { \"productIdentifier\" : '").append(authoritativeAssemblageProduct.productIdentifier).append("'},   \n")
                    .append("       ] \n")
                    .append("   }\n");
        }
        filterExpression.append("     ] \n")
                .append("}\n")
                .append("}\n");

        filterDocument = Document.parse(filterExpression.toString());

        List<Document> pipeline = Arrays.asList(filterDocument);
        AggregateIterable<Document> aggregation = aggregate(pipeline).allowDiskUse(Boolean.TRUE);
        MongoCursor<Document> rows = aggregation.iterator();
        while (rows.hasNext()) {
            Document row = rows.next();
            AuthoritativeAssemblageProduct authoritativeAssemblageProduct = new AuthoritativeAssemblageProduct();
            authoritativeAssemblageProduct.setId(StringUtils.defaultString(row.get("_id").toString()));
            authoritativeAssemblageProduct.externalReferenceNumber = (Integer) row.get(EXTERNAL_REFERENCE_NUMBER);
            authoritativeAssemblageProduct.productIdentifier = row.get(PRODUCT_IDENTIFIER) == null ? "" : row.get(PRODUCT_IDENTIFIER).toString();
            authoritativeAssemblageProductsToUpdate.add(authoritativeAssemblageProduct);
        }
        return authoritativeAssemblageProductsToUpdate;
    }

}
