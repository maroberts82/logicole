package logicole.servers.system.dao;

import com.mongodb.BasicDBObject;
import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import logicole.common.datamodels.EnumField;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.servers.persistence.MongoProvider;
import org.bson.Document;
import org.bson.conversions.Bson;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@ApplicationScoped
public class EnumCollectionsDao {

    private static final String PACKAGE_NAME_PREFIX = "logicole.common.datamodels.";
    protected String databaseName = "dmlesEnum";
    protected MongoDatabase mongoDatabase;
    @Inject
    protected MongoProvider datastore;

    @PostConstruct
    protected void initializeDatabase() {
        datastore.setDatabase(databaseName);
        MongoClient mongoClient = datastore.getMongoClient();
        mongoDatabase = mongoClient.getDatabase(databaseName);
    }

    public <E extends Enum<E>> void updateEnumCollection(Class<E> enumClass) {
        String collectionName = enumClass.getName().replace("$", ".");
        if (collectionName.contains(PACKAGE_NAME_PREFIX)) {
            collectionName = collectionName.split(PACKAGE_NAME_PREFIX)[1];
        }

        if (collectionName.startsWith("system.")){
            collectionName = collectionName.replaceFirst("system.", "lcsystem.");
        }

        collectionName = collectionName.replaceAll(".system.", ".lcsystem.");

        MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);

        if (collection.countDocuments() > 0) {
            BasicDBObject document = new BasicDBObject();
            collection.deleteMany(document);
        }

        List<Document> documentList = Stream.of(enumClass.getEnumConstants())
                                            .filter(this::filterSpecificEnums)
                                            .map(this::getDocumentFromEnumConstant)
                                            .collect(Collectors.toList());

        collection.insertMany(documentList);
    }

    private <E extends Enum<E>> boolean filterSpecificEnums(E e) {
        String enumName = e.name();
        List<String> enumsToIgnore = new ArrayList<>();
        enumsToIgnore.add("iuidregistry");

        Optional<String> first = enumsToIgnore.stream()
                                              .filter(s -> enumName.contains(s))
                                              .findFirst();
        return first.isEmpty();
    }

    private <E extends Enum<E>> Document getDocumentFromEnumConstant(E e) {
        Document document = new Document();
        document.append("constant", e.name());

        PersistedEntity.Metadata metadata = PersistedEntity.Metadata.create();
        document.append("_metadata", metadata);

        Stream.of(e.getClass().getDeclaredFields())
              .filter(this::onlyPublicNonStaticFields)
              .map(f -> processField(f, e))
              .forEach(ef -> appendToDocument(document, ef));

        return document;
    }

    private void appendToDocument(Document document, EnumField enumField) {
        document.append(enumField.fieldName, enumField.object.getClass().cast(enumField.object));
    }


    private boolean onlyPublicNonStaticFields(Field field) {
        int modifiers = field.getModifiers();
        return (Modifier.isStatic(modifiers) == false)
                && (Modifier.isPublic(modifiers) == true);
    }

    private <E extends Enum<E>> EnumField processField(Field field, E e) {
        String fieldName = field.getName();
        Object fieldObject = getField(field, e);

        return new EnumField(fieldName, fieldObject);
    }

    private <E extends Enum<E>> Object getField(Field field, E enumInstance) {
        Object result;
        try {
            result = field.get(enumInstance);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Failed to get enumeration field value", e);
        }
        return result;
    }

}
