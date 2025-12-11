package logicole.servers.abi.dao;

import logicole.common.datamodels.abi.UnspscCriticalItemCategoryMap;
import logicole.common.datamodels.abi.WordSubstitution;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

@Dependent
public class WordSubstitutionDao extends BaseAbiDao<WordSubstitution> {

    @Inject
    private ObjectMapper objectMapper;

    public WordSubstitutionDao() {
        super(WordSubstitution.class, "WordSubstitution", true);
    }

    public WordSubstitution getBySearchWord(String searchWord) {
        Query<WordSubstitution> query = this.getQuery();
        query.criteria("searchWord").equalIgnoreCase(StringUtil.safeToUppercase(searchWord));
        return query.findFirst();
    }

    public List<String> getSearchWordList() {
        Query<WordSubstitution> query = this.getQuery();
        query.order("_id");
        List<WordSubstitution> words = query.asList();
        return words.stream().map(word -> word.searchWord).collect(Collectors.toList());
    }

    public List<String> getReplacementWordList() {
        Query<WordSubstitution> query = this.getQuery();
        query.order("_id");
        List<WordSubstitution> words = query.asList();
        return words.stream().map(word -> word.replacementWord).collect(Collectors.toList());
    }

    public List<WordSubstitution> getData(String collectionQueryObject) {
        Query<WordSubstitution> query = getQuery();
        WordSubstitution queryObject;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(WordSubstitution.class, collectionQueryObject);

            if (!StringUtil.isBlankOrNull(queryObject.searchWord) ) {
                query.criteria("searchWord").equalIgnoreCase(queryObject.searchWord);
            }
            if (!StringUtil.isBlankOrNull(queryObject.replacementWord) ) {
                query.criteria("replacementWord").equal(queryObject.replacementWord);
            }
        }
        return query.asList();
    }

    public List<WordSubstitution> getAllData() {
        Query<WordSubstitution> query = getQuery();
        return query.asList();
    }
}
