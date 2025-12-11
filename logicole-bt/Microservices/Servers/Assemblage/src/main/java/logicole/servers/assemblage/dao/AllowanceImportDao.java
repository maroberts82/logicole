package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.AllowanceImport;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AllowanceImportDao extends BaseAssemblageDao<AllowanceImport> {

    private static final String COLLECTION_NAME = "AllowanceImport";
    private static final String ASSOCIATED_ORGANIZATION = "associatedOrganization";
    private static final String FILE_NAME = "fileName";

    public AllowanceImportDao() {  super(AllowanceImport.class, COLLECTION_NAME); }

    public List<AllowanceImport> getAllowanceImportByAssociatedOrganization(String associatedOrganization) {

        Query<AllowanceImport> query = getQuery();

        if (associatedOrganization != null) {
            query.or(
                    query.field(ASSOCIATED_ORGANIZATION).equal(associatedOrganization),
                    query.field(ASSOCIATED_ORGANIZATION).doesNotExist()
            );
        }

        return query.asList();
    }

    public boolean fileNameExists(String fileName) {

        Query<AllowanceImport> query = getQuery();

        if (!StringUtil.isEmptyOrNull(fileName)) {
            query.field(FILE_NAME).equal(fileName);
        }

        return !query.asList().isEmpty();
    }
}
