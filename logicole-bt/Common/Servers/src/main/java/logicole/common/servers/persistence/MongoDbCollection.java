package logicole.common.servers.persistence;

import com.mongodb.MongoNamespace;
import com.mongodb.ReadConcern;
import com.mongodb.ReadPreference;
import com.mongodb.WriteConcern;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.AggregateIterable;
import com.mongodb.client.ChangeStreamIterable;
import com.mongodb.client.ClientSession;
import com.mongodb.client.DistinctIterable;
import com.mongodb.client.FindIterable;
import com.mongodb.client.ListIndexesIterable;
import com.mongodb.client.MapReduceIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.BulkWriteOptions;
import com.mongodb.client.model.CountOptions;
import com.mongodb.client.model.DeleteOptions;
import com.mongodb.client.model.EstimatedDocumentCountOptions;
import com.mongodb.client.model.FindOneAndDeleteOptions;
import com.mongodb.client.model.FindOneAndReplaceOptions;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.InsertManyOptions;
import com.mongodb.client.model.InsertOneOptions;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.WriteModel;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.mongodb.lang.Nullable;
import org.bson.Document;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.conversions.Bson;

import java.util.List;

public class MongoDbCollection<TDocument> {
    private BaseMongoDao dao;
    private MongoCollection<TDocument> mongoCollection;

    public MongoDbCollection(BaseMongoDao dao, MongoCollection<TDocument> mongoCollection) {
        this.dao = dao;
        this.mongoCollection = mongoCollection;
    }

    public MongoNamespace getNamespace() {
        return mongoCollection.getNamespace();
    }

    public Class<TDocument> getDocumentClass() {
        return mongoCollection.getDocumentClass();
    }

    public CodecRegistry getCodecRegistry() {
        return mongoCollection.getCodecRegistry();
    }

    public ReadPreference getReadPreference() {
        return mongoCollection.getReadPreference();
    }

    public WriteConcern getWriteConcern() {
        return mongoCollection.getWriteConcern();
    }

    public ReadConcern getReadConcern() {
        return mongoCollection.getReadConcern();
    }

    public <NewTDocument> MongoCollection<NewTDocument> withDocumentClass(Class<NewTDocument> clazz) {
        return mongoCollection.withDocumentClass(clazz);
    }

    public MongoCollection<TDocument> withCodecRegistry(CodecRegistry codecRegistry) {
        return mongoCollection.withCodecRegistry(codecRegistry);
    }

    public MongoCollection<TDocument> withReadPreference(ReadPreference readPreference) {
        return mongoCollection.withReadPreference(readPreference);
    }

    public MongoCollection<TDocument> withWriteConcern(WriteConcern writeConcern) {
        return mongoCollection.withWriteConcern(writeConcern);
    }

    public MongoCollection<TDocument> withReadConcern(ReadConcern readConcern) {
        return mongoCollection.withReadConcern(readConcern);
    }

    @Deprecated
    public long count() {
        return mongoCollection.count();
    }

    @Deprecated
    public long count(Bson filter) {
        return mongoCollection.count(filter);
    }

    @Deprecated
    public long count(Bson filter, CountOptions options) {
        return mongoCollection.count(filter, options);
    }

    @Deprecated
    public long count(ClientSession session) {
        return mongoCollection.count(session);
    }

    @Deprecated
    public long count(ClientSession session, Bson filter) {
        return mongoCollection.count(session, filter);
    }

    @Deprecated
    public long count(ClientSession session, Bson filter, CountOptions options) {
        return mongoCollection.count(session, filter, options);
    }

    public long countDocuments() {
        return mongoCollection.countDocuments();
    }

    public long countDocuments(Bson filter) {
        return mongoCollection.countDocuments(filter);
    }

    public long countDocuments(Bson filter, CountOptions options) {
        return mongoCollection.countDocuments(filter, options);
    }

    public long countDocuments(ClientSession session) {
        return mongoCollection.countDocuments(session);
    }

    public long countDocuments(ClientSession session, Bson filter) {
        return mongoCollection.countDocuments(session, filter);
    }

    public long countDocuments(ClientSession session, Bson filter, CountOptions options) {
        return mongoCollection.countDocuments(session, filter, options);
    }

    public long estimatedDocumentCount() {
        return mongoCollection.estimatedDocumentCount();
    }

    public long estimatedDocumentCount(EstimatedDocumentCountOptions options) {
        return mongoCollection.estimatedDocumentCount(options);
    }

    public <TResult> DistinctIterable<TResult> distinct(String fieldName, Class<TResult> resultClass) {
        return mongoCollection.distinct(fieldName, resultClass);
    }

    public <TResult> DistinctIterable<TResult> distinct(String fieldName, Bson filter, Class<TResult> resultClass) {
        return mongoCollection.distinct(fieldName, filter, resultClass);
    }

    public <TResult> DistinctIterable<TResult> distinct(ClientSession session, String fieldName, Class<TResult> resultClass) {
        return mongoCollection.distinct(session, fieldName, resultClass);
    }

    public <TResult> DistinctIterable<TResult> distinct(ClientSession session, String fieldName, Bson filter, Class<TResult> resultClass) {
        return mongoCollection.distinct(session, fieldName, filter, resultClass);
    }

    public FindIterable<TDocument> find() {
        return mongoCollection.find();
    }


    public <TResult> FindIterable<TResult> find(Class<TResult> resultClass) {
        return mongoCollection.find(resultClass);
    }

    public FindIterable<TDocument> find(Bson filter) {
        return mongoCollection.find(filter);
    }

    public <TResult> FindIterable<TResult> find(Bson filter, Class<TResult> resultClass) {
        return mongoCollection.find(filter, resultClass);
    }

    public FindIterable<TDocument> find(ClientSession session) {
        return mongoCollection.find(session);
    }

    public <TResult> FindIterable<TResult> find(ClientSession session, Class<TResult> resultClass) {
        return mongoCollection.find(session, resultClass);
    }

    public FindIterable<TDocument> find(ClientSession session, Bson filter) {
        return mongoCollection.find(session, filter);
    }

    public <TResult> FindIterable<TResult> find(ClientSession session, Bson filter, Class<TResult> resultClass) {
        return mongoCollection.find(session, filter, resultClass);
    }

    public AggregateIterable<TDocument> aggregate(List<? extends Bson> pipeline) {
        return mongoCollection.aggregate(pipeline);
    }

    public <TResult> AggregateIterable<TResult> aggregate(List<? extends Bson> pipeline, Class<TResult> resultClass) {
        return mongoCollection.aggregate(pipeline, resultClass);
    }

    public AggregateIterable<TDocument> aggregate(ClientSession session, List<? extends Bson> pipeline) {
        return mongoCollection.aggregate(session, pipeline);
    }

    public <TResult> AggregateIterable<TResult> aggregate(ClientSession session, List<? extends Bson> pipeline, Class<TResult> resultClass) {
        return mongoCollection.aggregate(session, pipeline, resultClass);
    }

    public ChangeStreamIterable<TDocument> watch() {
        return mongoCollection.watch();
    }

    public <TResult> ChangeStreamIterable<TResult> watch(Class<TResult> resultClass) {
        return mongoCollection.watch(resultClass);
    }

    public ChangeStreamIterable<TDocument> watch(List<? extends Bson> pipeline) {
        return mongoCollection.watch(pipeline);
    }

    public <TResult> ChangeStreamIterable<TResult> watch(List<? extends Bson> pipeline, Class<TResult> resultClass) {
        return mongoCollection.watch(pipeline, resultClass);
    }

    public ChangeStreamIterable<TDocument> watch(ClientSession session) {
        return mongoCollection.watch(session);
    }

    public <TResult> ChangeStreamIterable<TResult> watch(ClientSession session, Class<TResult> resultClass) {
        return mongoCollection.watch(session, resultClass);
    }

    public ChangeStreamIterable<TDocument> watch(ClientSession session, List<? extends Bson> pipeline) {
        return mongoCollection.watch(session, pipeline);
    }

    public <TResult> ChangeStreamIterable<TResult> watch(ClientSession session, List<? extends Bson> pipeline, Class<TResult> resultClass) {
        return mongoCollection.watch(session, pipeline, resultClass);
    }

    public MapReduceIterable<TDocument> mapReduce(String mapFunction, String reduceFunction) {
        return mongoCollection.mapReduce(mapFunction, reduceFunction);
    }

    public <TResult> MapReduceIterable<TResult> mapReduce(String mapFunction, String reduceFunction, Class<TResult> resultClass) {
        return mongoCollection.mapReduce(mapFunction, reduceFunction, resultClass);
    }

    public MapReduceIterable<TDocument> mapReduce(ClientSession session, String mapFunction, String reduceFunction) {
        return mongoCollection.mapReduce(session, mapFunction, reduceFunction);
    }

    public <TResult> MapReduceIterable<TResult> mapReduce(ClientSession session, String mapFunction, String reduceFunction, Class<TResult> resultClass) {
        return mongoCollection.mapReduce(session, mapFunction, reduceFunction, resultClass);
    }

    public BulkWriteResult bulkWrite(List<? extends WriteModel<? extends TDocument>> requests) {
        return mongoCollection.bulkWrite(requests);
    }

    public BulkWriteResult bulkWrite(List<? extends WriteModel<? extends TDocument>> requests, BulkWriteOptions options) {
        return mongoCollection.bulkWrite(requests, options);
    }

    public BulkWriteResult bulkWrite(ClientSession session, List<? extends WriteModel<? extends TDocument>> requests) {
        return mongoCollection.bulkWrite(session, requests);
    }

    public BulkWriteResult bulkWrite(ClientSession session, List<? extends WriteModel<? extends TDocument>> requests, BulkWriteOptions options) {
        return mongoCollection.bulkWrite(session, requests, options);
    }

    public void insertOne(TDocument document) {
        mongoCollection.insertOne(document);
    }

    public void insertOne(TDocument document, InsertOneOptions options) {
        mongoCollection.insertOne(document, options);
    }

    public void insertOne(ClientSession session, TDocument document) {
        mongoCollection.insertOne(session, document);
    }

    public void insertOne(ClientSession session, TDocument document, InsertOneOptions options) {
        mongoCollection.insertOne(session, document, options);
    }

    public void insertMany(List<? extends TDocument> documents) {
        mongoCollection.insertMany(documents);
    }

    public void insertMany(List<? extends TDocument> documents, InsertManyOptions options) {
        mongoCollection.insertMany(documents, options);
    }

    public void insertMany(ClientSession session, List<? extends TDocument> documents) {
        mongoCollection.insertMany(session, documents);
    }

    public void insertMany(ClientSession session, List<? extends TDocument> documents, InsertManyOptions options) {
        mongoCollection.insertMany(session, documents, options);
    }

    public DeleteResult deleteOne(Bson filter) {
        return mongoCollection.deleteOne(filter);
    }

    public DeleteResult deleteOne(Bson filter, DeleteOptions options) {
        return mongoCollection.deleteOne(filter, options);
    }

    public DeleteResult deleteOne(ClientSession session, Bson filter) {
        return mongoCollection.deleteOne(session, filter);
    }

    public DeleteResult deleteOne(ClientSession session, Bson filter, DeleteOptions options) {
        return mongoCollection.deleteOne(session, filter, options);
    }

    /* Note: additional implementationVersion(s) of deleteMany may become appropriate if we start using MongoDB multi-document
    transactions in the future. See the various versions in the MongoCollection interface. (Dave C Feb 2019).
    */
    public DeleteResult deleteMany(Bson filter) {
        return dao.deleteMany(filter);
    }

    protected DeleteResult deleteManyForce(Bson filter) {
        return mongoCollection.deleteMany(filter);
    }

    public UpdateResult replaceOne(Bson filter, TDocument replacement) {
        return mongoCollection.replaceOne(filter, replacement);
    }

    @Deprecated
    public UpdateResult replaceOne(Bson filter, TDocument replacement, UpdateOptions updateOptions) {
        return mongoCollection.replaceOne(filter, replacement, updateOptions);
    }

    public UpdateResult replaceOne(Bson filter, TDocument replacement, ReplaceOptions replaceOptions) {
        return mongoCollection.replaceOne(filter, replacement, replaceOptions);
    }

    @Deprecated
    public UpdateResult replaceOne(ClientSession session, Bson filter, TDocument replacement, UpdateOptions updateOptions) {
        return mongoCollection.replaceOne(session, filter, replacement, updateOptions);
    }

    public UpdateResult replaceOne(ClientSession session, Bson filter, TDocument replacement, ReplaceOptions replaceOptions) {
        return mongoCollection.replaceOne(session, filter, replacement, replaceOptions);
    }

    public UpdateResult replaceOne(ClientSession session, Bson filter, TDocument document) {
        return mongoCollection.replaceOne(session, filter, document);
    }

    public UpdateResult updateOne(Bson filter, Bson update) {
        return mongoCollection.updateOne(filter, update);
    }

    public UpdateResult updateOne(Bson filter, Bson operation, UpdateOptions updateOptions) {
        return mongoCollection.updateOne(filter, operation, updateOptions);
    }

    public UpdateResult updateOne(ClientSession session, Bson filter, Bson update) {
        return mongoCollection.updateOne(session, filter, update);
    }

    public UpdateResult updateOne(ClientSession session, Bson filter, Bson update, UpdateOptions options) {
        return mongoCollection.updateOne(session, filter, update, options);
    }

    /* Note: addditional implementationVersion(s) of updateMany may become appropriate if we start using MongoDB multi-document
    transactions in the future. See the various versions in the MongoCollection interface. (Dave C Feb 2019).
    */

    protected UpdateResult updateManyForce(Bson filter, Bson operation) {
        return mongoCollection.updateMany(filter, operation);
    }

    protected UpdateResult updateManyForce(Bson filter, Bson operation, UpdateOptions options) {
        return mongoCollection.updateMany(filter, operation, options);
    }

    @Nullable
    public TDocument findOneAndDelete(Bson filter) {
        return mongoCollection.findOneAndDelete(filter);
    }

    @Nullable
    public TDocument findOneAndDelete(Bson filter, FindOneAndDeleteOptions options) {
        return mongoCollection.findOneAndDelete(filter, options);
    }

    @Nullable
    public TDocument findOneAndDelete(ClientSession session, Bson filter) {
        return mongoCollection.findOneAndDelete(session, filter);
    }

    @Nullable
    public TDocument findOneAndDelete(ClientSession session, Bson filter, FindOneAndDeleteOptions options) {
        return mongoCollection.findOneAndDelete(session, filter, options);
    }

    @Nullable
    public TDocument findOneAndReplace(Bson filter, TDocument replacement) {
        return mongoCollection.findOneAndReplace(filter, replacement);
    }

    public TDocument findOneAndReplace(Bson filter, TDocument replacement, FindOneAndReplaceOptions options) {
        return mongoCollection.findOneAndReplace(filter, replacement, options);
    }

    @Nullable
    public TDocument findOneAndReplace(ClientSession session, Bson filter, TDocument replacement) {
        return mongoCollection.findOneAndReplace(session, filter, replacement);
    }

    @Nullable
    public TDocument findOneAndReplace(ClientSession session, Bson filter, TDocument replacement, FindOneAndReplaceOptions options) {
        return mongoCollection.findOneAndReplace(session, filter, replacement, options);
    }

    @Nullable
    public TDocument findOneAndUpdate(Bson filter, Bson update) {
        return mongoCollection.findOneAndUpdate(filter, update);
    }

    @Nullable
    public TDocument findOneAndUpdate(Bson filter, Bson update, FindOneAndUpdateOptions options) {
        return mongoCollection.findOneAndUpdate(filter, update, options);
    }

    @Nullable
    public TDocument findOneAndUpdate(ClientSession session, Bson filter, Bson update) {
        return mongoCollection.findOneAndUpdate(session, filter, update);
    }

    @Nullable
    public TDocument findOneAndUpdate(ClientSession session, Bson filter, Bson update, FindOneAndUpdateOptions options) {
        return mongoCollection.findOneAndUpdate(session, filter, update, options);
    }

    public ListIndexesIterable<Document> listIndexes() {
        return mongoCollection.listIndexes();
    }

    public <TResult> ListIndexesIterable<TResult> listIndexes(Class<TResult> resultClass) {
        return mongoCollection.listIndexes(resultClass);
    }

    public ListIndexesIterable<Document> listIndexes(ClientSession session) {
        return mongoCollection.listIndexes(session);
    }

    public <TResult> ListIndexesIterable<TResult> listIndexes(ClientSession session, Class<TResult> resultClass) {
        return mongoCollection.listIndexes(session, resultClass);
    }

}
