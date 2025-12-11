package logicole.servers.spacemanagement.dao;

import logicole.common.datamodels.general.Configuration;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;
import java.util.regex.Pattern;

@Dependent
public class ConfigurationDao extends BaseSpaceDao<Configuration> {
    private static final String COLLECTION_NAME = "Configuration";
    private static final String PROPERTY = "property";

    public ConfigurationDao() {
        super(Configuration.class, COLLECTION_NAME);
    }

    public Configuration getMaxUploadSize() {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal("maxFileUploadSizeInBytes");
        return query.get();
    }

    public Configuration getMaxSpaceAttachmentSize() {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal("maxSpaceAttachmentSizeInBytes");
        return query.get();
    }

    public Configuration getMaxDrawingAttachmentSize() {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal("maxDrawingAttachmentSizeInBytes");
        return query.get();
    }

    public Configuration getConfigProperty(String propertyName ) {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal(propertyName);
        return query.get();
    }

    public List<Configuration> getConfigPropertyStartsWith(String propertyNameStartsWith) {
        Query<Configuration> query = this.getQuery();
        String trimmedFilterData = propertyNameStartsWith.trim();
        String quotedString = StringUtil.escapeRegExSpecialCharacters(trimmedFilterData);
        Pattern startsWith = Pattern.compile("^" + quotedString, Pattern.CASE_INSENSITIVE);
        query.criteria(PROPERTY).regexMatchIgnoreCase(startsWith.pattern());
        return query.asList();
    }

    public Configuration getMaxCOBieImportAttachmentSize() {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal("maxCOBieImportAttachmentSizeInBytes");
        return query.get();
    }
}
