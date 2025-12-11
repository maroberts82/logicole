package logicole.servers.user.dao;

import com.mongodb.BasicDBObject;
import com.mongodb.MongoClient;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoIterable;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.persistence.query.Query;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.annotation.PostConstruct;
import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.mongodb.client.model.Filters.eq;

@Dependent
public class UserBackupDao extends BaseUserDao<UserProfile> {
    private static final String ORIG_COLLECTION_NAME = "AppUserProfile";
    private static final String BACKUP_COLLECTION_NAME = "AppUserProfileBackup";
    private static final boolean IS_ALLOW_DELETES = false;

    public UserBackupDao() {
        super(UserProfile.class, BACKUP_COLLECTION_NAME, UserProfileRef.class, IS_ALLOW_DELETES);
    }

    protected String databaseName = "dmlesUser";
    protected MongoDatabase mongoDatabase;

//    @Inject
//    protected MongoProvider datastore;

//    public UserBackupDao(Class<UserProfile> persistentClass, String collectionName) {
//        super(persistentClass, collectionName);
//    }

    @PostConstruct
    protected void initializeDatabase() {
        datastore.setDatabase(databaseName);
        MongoClient mongoClient = datastore.getMongoClient();
        mongoDatabase = mongoClient.getDatabase(databaseName);
    }

    public void backupAppUserProfileCollection() {
        List<Document> docsToBackup = getDocs(ORIG_COLLECTION_NAME);
        createBackup(docsToBackup);
    }

    private List<Document> getDocs(String collectionName){

        // Seems okay with a smaller collection like AppUserProfile, but will need to use a
        // limit + skip to chunk things if a bigger collection is needed.

        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        FindIterable<Document> docs = collection.find();

        List<Document> docList = new ArrayList<>();
        for (Document doc : docs) {
            docList.add(doc);
        }

        return docList;
    }

    private void dropDocs(String collectionName){
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        BasicDBObject document = new BasicDBObject();
        collection.deleteMany(document);
    }

    private void insertDocs(String collectionName, List<Document> docs){
        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        collection.insertMany(docs);
    }

    private boolean verifyBackupExists() {
        boolean doesBackupExist = false;

        List<String> collectionNames = new ArrayList<>();
        MongoIterable<String> list = mongoDatabase.listCollectionNames();
        for (String name : list) {
            collectionNames.add(name);
        }

        List<String> filteredCollectionNames = collectionNames.stream().filter(str -> str.contains(BACKUP_COLLECTION_NAME)).collect(Collectors.toList());
        if (!filteredCollectionNames.isEmpty()) {
            doesBackupExist = true;
        }

        return doesBackupExist;
    }

    private boolean verifyDataExists(String collectionName) {
        boolean doesDataExist = false;

        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
        long numOfDocs = collection.countDocuments();
        if(numOfDocs > 0){
            doesDataExist = true;
        }

        return doesDataExist;
    }

    private void createBackup(List<Document> docsToBackup) {
        if (!verifyBackupExists()) {
            mongoDatabase.createCollection(BACKUP_COLLECTION_NAME);
        }

        if(!verifyDataExists(BACKUP_COLLECTION_NAME)){
            dropDocs(BACKUP_COLLECTION_NAME);
            insertDocs(BACKUP_COLLECTION_NAME, docsToBackup);
        }
    }

    public void revertAppUserProfileCollection() {
        if (!verifyBackupExists()) {
            throw new ApplicationException("A backup does not exist yet, run cleanup to create a backup.");
        }

        if(!verifyDataExists(BACKUP_COLLECTION_NAME)){
            throw new ApplicationException("The backup does not have data.");
        }

        // Get backup data
        List<Document> backupDocList = getDocs(BACKUP_COLLECTION_NAME);

        // Drop orig docs
        dropDocs(ORIG_COLLECTION_NAME);

        // Reload / Revert Orig Collection with backup docs
        insertDocs(ORIG_COLLECTION_NAME, backupDocList);

        // Drop backup docs
        dropDocs(BACKUP_COLLECTION_NAME);
    }

    public void clearUserBackup() {
        dropDocs(BACKUP_COLLECTION_NAME);
    }

    public UserProfile findBackupById(String id) {

        MongoCollection<Document> collection = mongoDatabase.getCollection(BACKUP_COLLECTION_NAME);

        return collection.find(eq("_id", new ObjectId(id)), classType).first();
    }
}
