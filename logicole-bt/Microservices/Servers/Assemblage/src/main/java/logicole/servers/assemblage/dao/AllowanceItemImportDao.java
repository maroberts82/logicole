package logicole.servers.assemblage.dao;

import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.WriteModel;
import logicole.common.datamodels.assemblage.AllowanceItemImport;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import org.bson.Document;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class AllowanceItemImportDao extends BaseAssemblageDao<AllowanceItemImport> {

    private static final String COLLECTION_NAME = "AllowanceItemImport";

    private static final String FILE_NAME = "fileName";
    private static final String SERIAL_REFERENCE = "serialReference";

    public AllowanceItemImportDao() {  super(AllowanceItemImport.class, COLLECTION_NAME); }

    public List<AllowanceItemImport> getRelatedAllowanceItemImports(String fileName, String serialReference) {

        Query<AllowanceItemImport> query = getQuery();

        if (!StringUtil.isEmptyOrNull(fileName)) {
            query.field(FILE_NAME).equal(fileName);
        }

        if (!StringUtil.isEmptyOrNull(serialReference)) {
            query.field(SERIAL_REFERENCE).equal(serialReference);
        }

        return query.asList();
    }

    public boolean fileNameExists(String fileName) {

        Query<AllowanceItemImport> query = getQuery();

        if (!StringUtil.isEmptyOrNull(fileName)) {
            query.field(FILE_NAME).equal(fileName);
        }

        return !query.asList().isEmpty();
    }

    public int updateAllowanceItemImports(List<AllowanceItemImport> allowanceItemImports) {
        List<WriteModel<AllowanceItemImport>> writes = new ArrayList<>();

        for (AllowanceItemImport allowanceItemImport: allowanceItemImports) {
            writes.add(
                new UpdateOneModel<>(
                    new Document("_id", allowanceItemImport._id),
                    new Document("$set", allowanceItemImport)
                )
            );
        }

        return this.bulkUpdate(writes);
    }
}
