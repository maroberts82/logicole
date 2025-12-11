package logicole.common.servers.persistence;

import com.mongodb.BasicDBObject;
import com.mongodb.MongoClient;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.AggregateIterable;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoIterable;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndReplaceOptions;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import com.mongodb.client.model.WriteModel;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import logicole.common.datamodels.HealthCheckResult.EHealthStatus;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.dataref.DataReferenceSubmitter;
import logicole.common.datamodels.general.search.*;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.IntrospectionUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.exists;
import static com.mongodb.client.model.Projections.include;

// TODO: Fix default constructor issue
public abstract class BaseMongoDao<T extends PersistedEntity> {

    protected Class<T> classType;
    protected Class<? extends ReferenceObject> refClassType;
    protected boolean allowDelete;

    protected String databaseName;
    protected String collectionName;
    protected MongoDatabase mongoDatabase;

    protected List<Field> baseClassFields;
    protected List<String> baseClassFieldNames;

    protected String refClassName = null;
    protected List<String> refFieldNames = null;

    protected MongoDbCollection<T> mongoDbCollection;
    protected MongoDbCollection<Document> mongoDbDocumentCollection;

    private static final String METADATA_MODIFIED_DATE = "_metadata.modifiedDate";
    private static final String METADATA_MODIFIED_MILLIS = "_metadata.modifiedMillis";

    @Inject
    protected MongoProvider datastore;
    @Inject
    protected ILogger logger;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private DataReferenceSubmitter dataReferenceSubmitter;
    @Inject
    private SearchHelper searchHelper;

    public BaseMongoDao() {
        this.databaseName = null;
        this.collectionName = null;
        this.allowDelete = false;
        this.classType = null;
        this.refClassType = null;
    }

    public BaseMongoDao(BaseMongoDao dao) {
        this.databaseName = dao.databaseName;
        this.collectionName = dao.collectionName;
        this.classType = dao.classType;
        this.allowDelete = dao.allowDelete;

        if (dao.refClassType != null) {
            this.refClassType = dao.refClassType;
        } else {
            this.refClassType = null;
        }
    }

    public BaseMongoDao(Class<T> classType, String databaseName, String collectionName) {
        this.classType = classType;
        this.databaseName = databaseName;
        this.collectionName = collectionName;
        this.allowDelete = false;
        this.refClassType = null;
    }

    public BaseMongoDao(Class<T> classType, String databaseName, String collectionName, boolean allowDelete) {
        this.classType = classType;
        this.databaseName = databaseName;
        this.collectionName = collectionName;
        this.allowDelete = allowDelete;
        this.refClassType = null;
    }

    public <U extends ReferenceObject> BaseMongoDao(Class<T> classType, String databaseName, String collectionName, Class<U> refClassType) {
        this.classType = classType;
        this.databaseName = databaseName;
        this.collectionName = collectionName;
        this.allowDelete = false;
        this.refClassType = refClassType;
    }

    public <U extends ReferenceObject> BaseMongoDao(Class<T> classType, String databaseName, String collectionName, Class<U> refClassType, boolean allowDelete) {
        this.classType = classType;
        this.databaseName = databaseName;
        this.collectionName = collectionName;
        this.allowDelete = allowDelete;
        this.refClassType = refClassType;
    }

    @PostConstruct
    protected void initializeDatabase() {
        if (this.databaseName != null) {
            this.setDatabase();
            MongoClient mongoClient = datastore.getMongoClient();
            mongoDatabase = mongoClient.getDatabase(databaseName);
            this.mongoDbCollection = new MongoDbCollection<T>(this, mongoDatabase.getCollection(this.collectionName, this.classType));
            this.mongoDbDocumentCollection = new MongoDbCollection(this, mongoDatabase.getCollection(this.collectionName));
            this.setBaseClassFields();

            if (this.refClassType != null) {
                this.refClassName = this.refClassType.getSimpleName();
                this.setRefFieldNames();
            }
        }
    }

    protected void setDatabase() {
        datastore.setDatabase(databaseName);
    }

    protected void setBaseClassFields() {
        this.baseClassFields = Arrays.asList(this.classType.getFields());
        this.baseClassFieldNames = new ArrayList<>();
        for (Object baseClassField : this.baseClassFields) {
            this.baseClassFieldNames.add(((Field) baseClassField).getName());
        }
    }

    protected void setRefFieldNames() {
        List<String> refFieldNamesTemp = new ArrayList<>();
        Field[] fields = this.refClassType.getFields();

        if (fields != null && fields.length > 0) {
            for (Field f : fields) {
                if (!f.getName().equals("id") && !f.getName().equalsIgnoreCase("refHash")) {
                    refFieldNamesTemp.add(f.getName());
                    refFieldNamesTemp.addAll(getRefParentFields(f.getName()));
                }
            }
        }
        if (!ListUtil.isEmpty(refFieldNamesTemp)) {
            this.refFieldNames = refFieldNamesTemp.stream().distinct().collect(Collectors.toList());
        }
    }

    protected List<String> getRefParentFields(String refFieldName) {
        List<String> fieldChainList = new ArrayList<>();

        if (!this.baseClassFieldNames.contains(refFieldName)) {
            for (Object bcf : this.baseClassFields) {
                Field baseClassField = (Field) bcf;
                String baseClassFieldName = baseClassField.getName();
                if (!baseClassFieldName.endsWith("Ref") && fieldIsComplex(baseClassField)) {
                    for (Field innerField : baseClassField.getType().getFields()) {
                        String innerFieldName = innerField.getName();
                        if (innerFieldName.equals(refFieldName)) {
                            fieldChainList.add(baseClassFieldName);
                            fieldChainList.add(baseClassFieldName + "." + innerFieldName);
                            break;
                        } else if (!innerFieldName.endsWith("Ref") && fieldIsComplex(innerField)) {
                            for (Field innerInnerField : innerField.getType().getFields()) {
                                String innerInnerFieldName = innerInnerField.getName();
                                if (innerInnerFieldName.equals(refFieldName)) {
                                    fieldChainList.add(baseClassFieldName);
                                    fieldChainList.add(baseClassFieldName + "." + innerFieldName);
                                    fieldChainList.add(baseClassFieldName + "." + innerFieldName + "." + innerInnerFieldName);
                                    fieldChainList.add(innerFieldName);
                                    fieldChainList.add(innerFieldName + "." + innerInnerFieldName);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
        return fieldChainList;
    }

    protected boolean fieldIsComplex(Field field) {
        boolean retVal = true;
        Class clazz = field.getType();
        String clazzName = clazz.getSimpleName();
        if (clazz.isPrimitive() ||
                clazz.isEnum() ||
                clazzName.equals("Boolean") ||
                clazzName.equals("Byte") ||
                clazzName.equals("Character") ||
                clazzName.equals("String") ||
                clazzName.equals("Short") ||
                clazzName.equals("Integer") ||
                clazzName.equals("Long") ||
                clazzName.equals("Float") ||
                clazzName.equals("Double") ||
                clazzName.equals("BigInteger") ||
                clazzName.equals("BigDecimal") ||
                clazzName.equals("MonetaryValue") ||
                clazz.getFields() == null || clazz.getFields().length == 0) {
            retVal = false;
        }
        return retVal;
    }

    public Class<T> getClassType() {
        return this.classType;
    }

    public void setClassType(Class<T> clazz) {
        this.classType = clazz;
    }

    public Class<? extends ReferenceObject> getRefClassType() {
        return this.refClassType;
    }

    public void setRefClassType(Class<? extends ReferenceObject> refClassType) {
        this.refClassType = refClassType;
    }

    public boolean getAllowDelete() {
        return allowDelete;
    }

    public void setAllowDelete(boolean allowDelete) {
        this.allowDelete = allowDelete;
    }

    public Long getRecordCount() {
        Query<T> query = getQuery();
        return query.count();
    }

    public long count(Bson filter) {
        return getCollection().countDocuments(filter);
    }

    public void deleteById(String id) {
        T obj = findById(id);
        if (obj != null) {
            delete(obj);
        }
    }

    public void deleteByIds(List<ObjectId> ids) {

        if (allowDelete) {
            Bson filter = Filters.in("_id", ids);
            deleteMany(filter);
        } else {
            for (ObjectId id : ids) {
                deleteById(id.toHexString());
            }
        }
    }

    public void delete(T t) {
        delete(t, false);
    }

    public void delete(T t, boolean forceDelete) {

        // Set key fields needed for proper handling of ref and/or case where actual delete not allowed
        t.set_isDeleted(true);
        int previousHash = t.getRefHash();

        if (allowDelete || forceDelete) {
            getCollection().deleteOne(eq("_id", new ObjectId(t.getId())));
            if (t instanceof IReferencedData && this.refClassType != null) { // both must be true for this to be relevant and work correctly
                sendRefUpdate(t, previousHash);
            }
        } else {
            save(t);
        }
    }

    public DeleteResult forceDeleteMany(Bson filter) {
        return deleteMany(filter, true);
    }

    public DeleteResult deleteMany(Bson filter) {
        return deleteMany(filter, false);
    }

    private DeleteResult deleteMany(Bson filter, boolean forceDelete) {
        Date modifiedDate = new Date();
        DeleteResult retval;
        if (this.refClassType != null) {  // Affects Ref, must do one-by-one
            retval = deleteOneByOne(filter, forceDelete);
        } else {
            if (allowDelete || forceDelete) {
                retval = this.getCollection().deleteManyForce(filter);
            } else {
                UpdateResult updateResult = this.getCollection().updateManyForce(filter, Updates.combine(
                        Updates.set("_metadata.isDeleted", true),
                        Updates.set(METADATA_MODIFIED_DATE, modifiedDate),
                        Updates.set(METADATA_MODIFIED_MILLIS, modifiedDate.getTime())));
                retval = new MongoDeleteResult();
                ((MongoDeleteResult) retval).setDeletedCount(updateResult.getModifiedCount());
            }
        }
        return retval;
    }

    public void deleteAll() {
        if (allowDelete) {
            if (this.getCollection().countDocuments() > 0) {
                BasicDBObject document = new BasicDBObject();
                this.getCollection().deleteManyForce(document);
            }
        }
    }

    private DeleteResult deleteOneByOne(Bson filter, boolean forceDelete) {
        MongoDeleteResult mongoDeleteResult = new MongoDeleteResult();
        long totalDeletedCount = 0;

        List<T> objectsToDelete = (List<T>) mongoDbCollection.find(filter, this.classType).into(new ArrayList<>());

        if (objectsToDelete != null && !objectsToDelete.isEmpty()) {
            for (T object : objectsToDelete) {
                delete(object, forceDelete);
                totalDeletedCount++;
            }
        }
        mongoDeleteResult.setDeletedCount(totalDeletedCount);
        return mongoDeleteResult;
    }

    public <C> List<C> distinct(Class<C> classType, String fieldName, BasicDBObject bdo) {
        return getCollection().distinct(fieldName, bdo, classType).into(new ArrayList<>());
    }

    public <C> List<C> distinct(Class<C> classType, String fieldName) {
        return getCollection().distinct(fieldName, classType).into(new ArrayList<>());
    }

    public <C> List<C> distinct(Class<C> classType, Bson filter, String fieldName) {
        return getCollection().distinct(fieldName, filter, classType).into(new ArrayList<>());
    }

    public <C> List<C> distinctWhereExists(Class<C> classType, String fieldName) {
        return getCollection().distinct(fieldName, exists(fieldName), classType).into(new ArrayList<>());
    }

    public T findById(String id) {
        return getCollection().find(eq("_id", new ObjectId(id)), classType).first();
    }

    public List<T> findByIds(List<String> ids) {
        List<ObjectId> objectIdList = ids.stream().map(s -> new ObjectId(s)).collect(Collectors.toList());
        return findAll(Filters.in("_id", objectIdList));
    }

    public FindIterable<T> find(Bson filter) {
        return getCollection().find(filter, classType);
    }

    public <C> FindIterable<C> find(Bson filter, Class<C> clazz) {
        return getCollection().find(filter, clazz);
    }

    public List<T> findAll() {
        Query<T> query = getQuery();
        return query.asList();
    }

    protected List<T> findAll(Document filterExpression, String ascendingSortField) {
        return findAll(filterExpression, Sorts.ascending(ascendingSortField));
    }

    private List<T> findAll(Document filterExpression, Bson sort) {
        return getCollection().find(filterExpression, classType).sort(sort).into(new ArrayList<>());
    }

    private List<T> findAll(Bson filterExpression) {
        FindIterable<T> iterable = getCollection().find(filterExpression, classType);
        return iterable.into(new ArrayList<>());
    }

    public <C> List<C> findAllForType(Bson filterExpression, Bson sort, Bson projections, int limit, Class<C> classType) {
        FindIterable<C> iterable = getCollection().find(filterExpression, classType);
        if (projections != null) {
            iterable.projection(projections);
        }
        if (sort != null) {
            iterable.sort(sort);
        }
        if (limit > 0) {
            iterable.limit(limit);
        }
        return iterable.into(new ArrayList<>());
    }

    public <C> List<C> findAllForType(Bson filterExpression, Bson sort, Bson projections, int limit, int offset, Class<C> classType) {
        logger.debug("Query filter expression - " + filterExpression.toString());
        FindIterable<C> iterable = getCollection().find(filterExpression, classType);
        if (projections != null) {
            iterable.projection(projections);
        }
        if (sort != null) {
            iterable.sort(sort);
        }
        if (offset > 0) {
            iterable.skip(offset);
        }
        if (limit > 0) {
            iterable.limit(limit);
        }
        return iterable.into(new ArrayList<>());
    }

    public T findFirst(Bson filter, Bson sort) {
        return getCollection().find(filter, classType).sort(sort).first();
    }

    public T findFirst(Bson filter, String ascendingSortField) {
        return findFirst(filter, Sorts.ascending(ascendingSortField));
    }

    public T findFirst(Bson filter) {
        return getCollection().find(filter, classType).first();
    }

    private MongoDbCollection<T> getCollection() {
        return this.mongoDbCollection;
    }

    private MongoDbCollection<Document> getDocumentCollection() {
        return this.mongoDbDocumentCollection;
    }

    public AggregateIterable<Document> aggregate(List<Document> pipeline) {
        return getDocumentCollection().aggregate(pipeline);
    }

    public <C> AggregateIterable<C> aggregate(List<Document> pipeline, Class<C> clazz) {
        return getCollection().aggregate(pipeline, clazz);
    }

    public T insert(T t) {
        insert(t, true);
        return t;
    }

    // this will insert with the _id in the object.
    public T insert(T t, boolean generateId) {

        if (generateId) {
            ObjectId id = new ObjectId();
            t.setId(id.toString());
        }

        performPrePersist(t, true);

        getCollection().withDocumentClass(classType).insertOne(t);

        t.get_isDeleted(); // If _isDeleted was set to null prior to insert, set it back to default

        return t;
    }

    void performPrePersist(T t, boolean isInsert) {
        t.setModifiedDate();
        if (isInsert) {
            t.setCreatedDate();
        }

        if (this.allowDelete) {
            t.set_isDeleted(null); // To prevent _isDeleted from being serialized to the DB when it shouldn't be
        }

    }

    T performPostPersist(T t, int previousHash, ERefUpdateOptions refUpdateOptions) {

        if (refUpdateOptions == ERefUpdateOptions.SEND_REF_UPDATES) {
            if (t instanceof IReferencedData && this.refClassType != null) { // Both must be true for Ref to be relevant and for this to work
                sendRefUpdate(t, previousHash);
            }
        }

        return t;
    }

    public T save(T t) {

        T modified;

        if (StringUtil.isEmptyOrNull(t.getId())) {
            modified = this.insert(t);
        } else {
            modified = this.update(t);
        }

        return modified;
    }

    void checkModifiedCount(UpdateResult result) {
        long modCount = result.getModifiedCount();
        if (modCount != 1) {
            String msg = "The database operation failed with " + modCount + " records updated instead of one";
            throw new FatalProcessingException(msg);
        }
    }

    public T update(T t) {
        return update(t, ERefUpdateOptions.SEND_REF_UPDATES);
    }

    public T update(T t, ERefUpdateOptions refUpdateOptions) {
        String tid = t.getId();
        if (tid == null || tid.isEmpty()) {
            throw new FatalProcessingException("A non empty _id field is required when performing an update.");
        }

        T currentDatabaseEntity = findById(tid);
        int previousHash = currentDatabaseEntity == null ? 0 : currentDatabaseEntity.getRefHash();

        performPrePersist(t, false);

        UpdateResult updateResult = getCollection().withDocumentClass(classType).replaceOne(eq("_id", new ObjectId(tid)), t);
        checkModifiedCount(updateResult);

        return performPostPersist(t, previousHash, refUpdateOptions);
    }

    public long updateOne(Bson queryBson, T t) {
        t.setModifiedDate();
        UpdateResult updateResult = getCollection().withDocumentClass(classType).replaceOne(queryBson, t);
        long updateCount = updateResult.getModifiedCount();
        if (updateCount == 1) {
            sendRefUpdate(t, t.getRefHash());
        }
        return updateCount;
    }

    protected void sendRefUpdate(T obj, int previousHash) {
        dataReferenceSubmitter.sendRefUpdate(refClassName, obj, previousHash);
    }

    public long updateMany(Bson filter, UpdateOperations operations) {

        Date modifiedDate = new Date();

        operations.set(METADATA_MODIFIED_DATE, modifiedDate);
        operations.set(METADATA_MODIFIED_MILLIS, modifiedDate.getTime());
        if (updateOperationAffectsRef(operations)) {
            return updateOneByOne(filter, operations);
        } else {
            UpdateResult updateResult = getCollection().updateManyForce(filter, operations.getOperations());
            return updateResult.getModifiedCount();
        }
    }

    public long updateMany(Bson filter, UpdateOperations<T> operation, UpdateOptions options) {
        Date modifiedDate = new Date();

        operation.set(METADATA_MODIFIED_DATE, modifiedDate);
        operation.set(METADATA_MODIFIED_MILLIS, modifiedDate.getTime());
        if (updateOperationAffectsRef(operation)) {
            return updateOneByOne(filter, operation, options);
        } else {
            UpdateResult updateResult = getCollection().updateManyForce(filter, operation.getOperations(), options);
            return updateResult.getModifiedCount();
        }
    }

    public int update(String id, UpdateOperations updateOperations) {
        Query query = getQueryForId(id);
        return update(query, updateOperations);
    }

    public int update(Query query, UpdateOperations operation) {
        return update(query, operation, null);
    }

    public T findOneAndUpdate(String id, UpdateOperations operations) {
        return findOneAndUpdate(getQueryForId(id), operations);
    }

    public T findOneAndUpdate(Query query, UpdateOperations operations) {
        return findOneAndUpdate(query, operations, new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER));
    }

    public T findOneAndUpdate(Query query, UpdateOperations operations, FindOneAndUpdateOptions updateOptions) {
        return findOneAndUpdate(query, operations, updateOptions, true);
    }

    private T findOneAndUpdate(String id, UpdateOperations operation, FindOneAndUpdateOptions updateOptions, boolean needToCheckIfRefIsAffected) {
        return findOneAndUpdate(getQueryForId(id), operation, updateOptions, needToCheckIfRefIsAffected);
    }

    private T findOneAndUpdate(String id, UpdateOperations operations, boolean needToCheckIfRefIsAffected) {
        return findOneAndUpdate(getQueryForId(id), operations, needToCheckIfRefIsAffected);
    }

    private T findOneAndUpdate(Query query, UpdateOperations operation, boolean needToCheckIfRefIsAffected) {
        return findOneAndUpdate(query, operation, new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER), needToCheckIfRefIsAffected);
    }

    private T findOneAndUpdate(Query query,
                               UpdateOperations operations,
                               FindOneAndUpdateOptions updateOptions,
                               boolean needToCheckIfRefIsAffected) {
        MongoDbCollection<T> collection = getCollection();
        Bson filterBson = query.getFilter();
        Bson operationsBson = operations.getOperations();
        T updatedEntity;

        if (needToCheckIfRefIsAffected && updateOperationAffectsRef(operations)) {
            T previousEntity = this.find(filterBson).into(new ArrayList<>()).get(0);

            int previousHash = previousEntity.getRefHash();
            updatedEntity = collection.findOneAndUpdate(filterBson, operationsBson, updateOptions);
            sendRefUpdate(updatedEntity, previousHash);
        } else {
            updatedEntity = collection.findOneAndUpdate(filterBson, operationsBson, updateOptions);
        }
        return updatedEntity;
    }

    public int update(Query query, UpdateOperations operation, UpdateOptions updateOptions) {
        long result = 0;

        if (updateOptions != null) {
            result = updateMany(query.getFilter(), operation, updateOptions);
        } else {
            result = updateMany(query.getFilter(), operation);
        }

        return Math.toIntExact(result);
    }

    public Query<T> getQuery() {
        Query<T> query = new Query(this);
        return query;
    }

    protected Query<T> getQueryForId(String id) {
        Query<T> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        return query;
    }

    public <C> Query<C> getQueryForType() {
        Query<C> query = new Query<C>(this);
        return query;
    }

    public List<T> mapQuery(Map<String, ?> fieldFilter) {
        Query<T> query = this.getQuery();
        fieldFilter.forEach((key, value) -> {
            query.field(key).equal(value);
        });

        return query.asList();
    }

    public UpdateOperations<T> getDatabaseOperation() {
        UpdateOperations<T> ops = new UpdateOperations<T>();
        Date modifiedDate = new Date();
        ops.set(METADATA_MODIFIED_DATE, modifiedDate);
        ops.set(METADATA_MODIFIED_MILLIS, modifiedDate.getTime());
        return ops;
    }

    protected boolean updateOperationAffectsRef(UpdateOperations operation) {

        boolean retval = false;
        if (this.refClassType != null && !ListUtil.isEmpty(this.refFieldNames)) {
            List<String> updatedFields = getNonMetadataAffectedFields(operation);
            for (String updatedField : updatedFields) {
                for (String refField : this.refFieldNames) {
                    if (updatedField.equals(refField) || updatedField.endsWith(refField)) {
                        retval = true;
                        logger.info(String.format("BaseMongoDao.updateOperationAffectsRef() found field '%s', " +
                                "so this operation does affect a ref.", updatedField));
                        break;
                    }
                }
            }
        }
        return retval;
    }

    protected List<String> getNonMetadataAffectedFields(UpdateOperations operation) {
        List<String> filteredFields = new ArrayList<>();
        List<String> fields = operation.getAffectedFields();
        for (String f : fields) {
            if (!f.startsWith("_metadata")) {
                filteredFields.add(f);
            }
        }
        return filteredFields;
    }

    private int updateOneByOne(Bson filter, UpdateOperations<T> operation) {
        return this.updateOneByOne(filter, operation, null);
    }

    private int updateOneByOne(Bson filter, UpdateOperations<T> operation, UpdateOptions options) {
        // we know that this affects the ref
        int totalModifiedCount = 0;

        List<T> idsToUpdate = new ArrayList<>();
        MongoCursor<T> cursor = mongoDbCollection.find(filter).projection(include("_id")).iterator();
        while (cursor.hasNext()) {
            idsToUpdate.add(cursor.next());
        }
        cursor.close();

        if (!idsToUpdate.isEmpty()) {
            for (T idDoc : idsToUpdate) {
                String id = idDoc.getId();

                T previousEntity = findById(id);
                int previousRefHash = previousEntity.getRefHash();

                T updatedEntity;

                if (options != null) {
                    FindOneAndUpdateOptions findOneOptions = new FindOneAndUpdateOptions();
                    findOneOptions.arrayFilters(options.getArrayFilters());
                    updatedEntity = findOneAndUpdate(id, operation, findOneOptions, false);
                } else {
                    updatedEntity = findOneAndUpdate(id, operation, false);
                }

                // Already know Ref is affected, so sending the Ref Update here
                if (updatedEntity != null) {
                    if (updatedEntity instanceof IReferencedData) {
                        sendRefUpdate(updatedEntity, previousRefHash);
                    }
                    totalModifiedCount++;
                }
            }
        }

        return totalModifiedCount;
    }

    public void sendAllRefUpdates() {

        List<T> allNodes = findAll();
        if (allNodes.isEmpty()) return;

        T t = allNodes.get(0);
        if (!(t instanceof IReferencedData)) {
            return;
        }
        IReferencedData iRef = (IReferencedData) t;

        ReferenceObject sampleRef = iRef.getRef();
        String referenceClassName = IntrospectionUtil.getClassName(sampleRef);

        allNodes.stream().forEach(node -> {
            dataReferenceSubmitter.sendRefUpdate(referenceClassName, node, -1);
        });
    }

    public EHealthStatus checkDatabaseConnection() {
        EHealthStatus result = EHealthStatus.Good;
        MongoClient mongoClient = datastore.getMongoClient();
        mongoDatabase = mongoClient.getDatabase(databaseName);

        MongoIterable<String> collectionNames = mongoDatabase.listCollectionNames();
        if (collectionNames != null) {
            result = EHealthStatus.Good;
        } else {
            result = EHealthStatus.Failed;
        }

        return result;
    }

    public String getDatabaseName() {
        return this.databaseName;
    }

    public T findOneAndReplace(T t) {
        T previousEntity = findById(t.getId());
        T updatedEntity = this.findOneAndReplace(t, new FindOneAndReplaceOptions().upsert(true).returnDocument(ReturnDocument.AFTER));

        if (previousEntity != null && updatedEntity != null) {
            performPostPersist(updatedEntity, previousEntity.getRefHash(), ERefUpdateOptions.SEND_REF_UPDATES);
        }

        return updatedEntity;
    }

    private T findOneAndReplace(T t, FindOneAndReplaceOptions findOneAndReplaceOptions) {
        return this.findOneAndReplace(eq("_id", t._id), t, findOneAndReplaceOptions);
    }

    private T findOneAndReplace(Bson id, T t, FindOneAndReplaceOptions returnDocument) {
        return this.getCollection().findOneAndReplace(id, t, returnDocument);
    }

    protected Document findOneAndReplace(Bson filter, Document document, FindOneAndReplaceOptions returnDocument) {
        String id = document.getString("id");
        T previousEntity = findById(id);

        Document updatedDocument = this.getDocumentCollection().findOneAndReplace(filter, document, returnDocument);
        T updatedEntity = findById(id);

        if (previousEntity != null && updatedEntity != null) {
            performPostPersist(updatedEntity, previousEntity.getRefHash(), ERefUpdateOptions.SEND_REF_UPDATES);
        }

        return updatedDocument;
    }

    public enum ERefUpdateOptions {
        SEND_REF_UPDATES,
        DO_NOT_SEND_REF_UPDATES
    }

    protected <R extends ReferenceObject> int updateRefs(String fieldName, R ref) {
        Query<T> query = getQuery();
        query.criteria(fieldName + ".id").equal(ref.id);
        UpdateOperations<T> databaseOperation = getDatabaseOperation();
        databaseOperation.set(fieldName, ref);
        return update(query, databaseOperation);
    }

    protected <R extends ReferenceObject> int deleteRefs(String fieldName, R ref) {
        Query<T> query = getQuery();
        query.criteria(fieldName + ".id").equal(ref.id);
        UpdateOperations<T> databaseOperation = getDatabaseOperation();
        databaseOperation.unset(fieldName);
        return update(query, databaseOperation);
    }

    protected <R extends ReferenceObject> int updateArrayRefs(String fieldName, R ref) {
        Query<T> query = getQuery();
        query.criteria(fieldName + ".id").equal(ref.id);
        UpdateOperations<T> databaseOperation = getDatabaseOperation();
        databaseOperation.set(fieldName + ".$[element]", ref);

        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", ref.id)));

        return update(query, databaseOperation, updateOptions);
    }

    protected <R extends ReferenceObject> int deleteArrayRefs(String fieldName, R ref) {
        Query<T> query = getQuery();
        query.criteria(fieldName + ".id").equal(ref.id);
        UpdateOperations<T> databaseOperation = getDatabaseOperation();
        databaseOperation.unset(fieldName + ".$[element]");

        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", ref.id)));

        return update(query, databaseOperation, updateOptions);
    }


    protected int bulkUpdate(List<WriteModel<T>> writes) {
        BulkWriteResult bulkWriteResult = this.mongoDbCollection.bulkWrite(writes);
        int modifiedCount = bulkWriteResult.getModifiedCount();
        return modifiedCount;
    }

    public List<Document> aggregateSearch(SearchInput searchInput, List<String> searchFieldNames, Map<String, SearchCategory> criteriaMap, Map<String, SearchCategory> facetCategoryMap, List<String> projection, int limit, List<String> sort) {
        return aggregateSearch(searchInput, searchFieldNames, criteriaMap, facetCategoryMap, projection, limit, sort, null);
    }

    public List<Document> aggregateSearch(SearchInput searchInput, List<String> searchFieldNames, Map<String, SearchCategory> criteriaMap, Map<String, SearchCategory> facetCategoryMap, List<String> projection, int limit, List<String> sort, Document addFields) {
        return aggregateSearch(searchInput, searchFieldNames, criteriaMap, facetCategoryMap, projection, limit, sort, addFields, false);
    }

    public List<Document> aggregateSearch(SearchInput searchInput, List<String> searchFieldNames, Map<String, SearchCategory> criteriaMap, Map<String, SearchCategory> facetCategoryMap, List<String> projection, int limit, List<String> sort, Document addFields, boolean skipFacet) {
        return aggregateSearch(searchInput, searchFieldNames, criteriaMap, facetCategoryMap, projection, limit, sort, addFields, skipFacet, null);
    }


    public List<Document> aggregateSearch(SearchInput searchInput, List<String> searchFieldNames, Map<String, SearchCategory> criteriaMap, Map<String, SearchCategory> facetCategoryMap, List<String> projection, int limit, List<String> sort, Document addFields, boolean skipFacet, ISearchTextCallback searchTextCallback) {
        // Build pipeline stages. The order of stages matters.
        List<Document> pipeline = new ArrayList<>();
        if (addFields != null) {
            pipeline.add(addFields);
        }

        String criteria = SearchHelper.getSearchCriteria(searchInput, criteriaMap, logger);
        // force to filter out documents marked as deleted
        criteria = "\"_metadata.isDeleted\":{ $in: [null, false] }, " + criteria;
        Document matchStageCriteria = Document.parse("{ $match: {" + criteria + "}}");
        pipeline.add(matchStageCriteria);

        if (!StringUtil.isEmptyOrNull(searchInput.searchText)) {
            String searchText = SearchHelper.buildSearchText(searchInput.searchText, searchFieldNames, searchTextCallback);
            Document matchStageText = Document.parse(searchText);
            pipeline.add(matchStageText);
        }

        /* Aggregation Pipeline Optimization: $match followed by $sort at the start of the pipeline is equivalent to a single query with a sort, and can use an index.*/
        if (!ListUtil.isEmpty(sort)) {
            Document sortStage = Document.parse("{ $sort: " + SearchHelper.buildSortFields(sort) + " }");
            pipeline.add(sortStage);
        }

        if (!ListUtil.isEmpty(projection)) {
            Document projectStage = Document.parse("{ $project: {" + SearchHelper.buildProjectFields(projection) + "}}");
            pipeline.add(projectStage);
        }

        Document facetStage = Document.parse(
                "{ $facet: {" +
                        (skipFacet ? "" : SearchHelper.buildFacetCategories(facetCategoryMap)) +
                        "\"total\": [{ \"$count\": \"count\" }], " +
                        "\"results\": [ { $match: {} },{ $limit: " + limit + " } ]} }");

        pipeline.add(facetStage);

        if (searchInput.logAggregationQuery) {
            String aggregationQuery = buildAggregationQuery(pipeline);
            this.logger.error("BaseMongoDao.aggregateSearch(): aggregation pipeline is:\r\n" + aggregationQuery);
        }
        return getDocumentCollection().aggregate(pipeline).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
    }

    public SearchResult<T> getSearchResults(AggregateSearch<T> aggregateSearch) {
        List<Document> pipeline = new ArrayList<>();
        pipeline.add(SearchHelper.createSearchCriteriaMatch(aggregateSearch));

        Document searchInputDocument = SearchHelper.createSearchInputDocument(aggregateSearch);

        if (searchInputDocument != null) {
            pipeline.add(searchInputDocument);
        }

        pipeline.addAll(SearchHelper.createProjectionDocuments(aggregateSearch));
        pipeline.add(SearchHelper.createSortDocument(aggregateSearch));
        pipeline.add(SearchHelper.createFacetDocument(aggregateSearch));
        return getSearchResultsForPipeline(pipeline, aggregateSearch);
    }

    private SearchResult<T> getSearchResultsForPipeline(List<Document> pipeline, AggregateSearch<T> aggregateSearch) {
        SearchResult<T> searchResult = new SearchResult<>();
        List<Document> documents = getDocumentCollection().aggregate(pipeline).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
        searchResult.results = searchHelper.getResultsFromDocuments(documents, aggregateSearch.objectType);
        searchResult.total = SearchHelper.getCountFromDocuments(documents);
        searchResult.aggregations = searchHelper.getAggregationsFromDocuments(aggregateSearch, documents);
        return searchResult;
    }

    public EntityUpdater beginUpdate(String id) {
        EntityUpdater entityUpdater = new EntityUpdater(id);
        return entityUpdater;
    }

    public class EntityUpdater {
        private final String id;
        private final UpdateOperations<T> updateOperations;

        private EntityUpdater(String id) {
            this.id = id;
            updateOperations = getDatabaseOperation();
        }

        public EntityUpdater set(String fieldName, Object value) {
            updateOperations.set(fieldName, value);
            return this;
        }

        public EntityUpdater unset(String fieldName) {
            updateOperations.unset(fieldName);
            return this;
        }

        public T commit() {
            return findOneAndUpdate(id, updateOperations);
        }
    }

    protected String buildAggregationQuery(List<Document> pipeline) {
        String result = "";
        try {
            String jsonStr = jsonUtil.serializeWithBeautify(pipeline);
            result = jsonStr
                    .replaceAll("\\s*\"null\" : false,", "")
                    .replaceAll("\\s*\"document\" : false,", "")
                    .replaceAll("\\s*\"string\" : false,", "")
                    .replaceAll("\\s*\"javaScriptWithScope\" : false", "")
                    .replaceAll("\\s*\"boolean\" : false,", "")
                    .replaceAll("\\s*\"decimal128\" : false,", "")
                    .replaceAll("\\s*\"symbol\" : false,", "")
                    .replaceAll("\\s*\"int32\" : false,", "")
                    .replaceAll("\\s*\"dateTime\" : false,", "")
                    .replaceAll("\\s*\"objectId\" : false,", "")
                    .replaceAll("\\s*\"dbpointer\" : false,", "")
                    .replaceAll("\\s*\"number\" : false,", "")
                    .replaceAll("\\s*\"int64\" : false,", "")
                    .replaceAll("\\s*\"double\" : false,", "")
                    .replaceAll("\\s*\"timestamp\" : false,", "")
                    .replaceAll("\\s*\"binary\" : false,", "")
                    .replaceAll("\\s*\"javaScript\" : false,", "")
                    .replaceAll("\\s*\"bsonType\" : \"REGULAR_EXPRESSION\",", "")
                    .replaceAll("\\s*\"array\" : false,", "")
                    .replaceAll("\\s*\"regularExpression\" : true,", "")
                    .replaceAll(",,",",");

            final String regex = "\\s*\\{$\\s*\\\"(.*)\\\"\\s*:\\s*\\{$\\s*\"\\$regex\"\\s*:\\s*\\{$\\s+\"pattern\"\\s*:\\s*\"(.*)\",$\\s*\"options\"\\s:\\s*\"(.*)\",$\\s*\\}$\\s*\\}$\\s*";
            final Pattern pattern = Pattern.compile(regex, Pattern.MULTILINE);
            final Matcher matcher = pattern.matcher(result);
            result = matcher.replaceAll("\n        { \"$1\" : /$2/$3");
            return "db.getCollection('" + mongoDbCollection.getNamespace().getCollectionName() + "').aggregate(\r\n" + result + "\r\n);";
        } catch (IOException ioe) {
            throw new ApplicationException("ERROR deserializing aggregation pipeline to JSON.", ioe);
        }
    }
}