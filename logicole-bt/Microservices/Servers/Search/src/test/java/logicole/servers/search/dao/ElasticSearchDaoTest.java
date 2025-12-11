package logicole.servers.search.dao;

import logicole.common.datamodels.search.filter.FilterElement;
import logicole.common.datamodels.search.filter.RequestFilter;
import logicole.common.datamodels.search.request.Aggregation;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.datamodels.search.request.SortField;
import logicole.common.datamodels.search.request.ESortOrder;
import logicole.common.datamodels.search.util.QueryStringCleanup;
import logicole.common.general.util.JSONUtil;
import logicole.servers.search.business.ElasticSearch;
import logicole.servers.search.datamodels.SearchResults;
import logicole.servers.search.filter.EConjunctionOperator;
import logicole.servers.search.filter.FieldValue;
import logicole.servers.search.filter.Filter;
import org.elasticsearch.common.xcontent.XContentBuilder;
import org.elasticsearch.common.xcontent.json.JsonXContent;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class ElasticSearchDaoTest {

    @InjectMocks
    private ElasticSearchRestDao elasticSearchRestDao;

    @Mock
    private Logger log;
    @Mock
    private QueryStringCleanup queryStringCleanup;

    @Test
    public void test2() throws IOException {
        ElasticSearch search = new ElasticSearch();
        search.setQueryString("test");
        List<Aggregation> aggs = new ArrayList<>();
        Aggregation agg = new Aggregation();
        agg.order = "asc";
        agg.size = 1;
        agg.field = "field1";
        agg.name = "name1";
        aggs.add(agg);
        Aggregation agg2 = new Aggregation();
        agg2.order = "asc";
        agg2.size = 2;
        agg2.field = "field2";
        agg2.name = "name2";
        aggs.add(agg2);
        search.setAggregations(aggs);

        XContentBuilder source = JsonXContent.contentBuilder();
        source.startObject();
        elasticSearchRestDao.buildAggregations(source, search);

        source.endObject();
        source.close();
        System.out.println(source.string());
    }

    @Test
    public void buildQueryTest() throws IOException {
        XContentBuilder source = JsonXContent.contentBuilder();
        source.startObject();

        ElasticSearch search = new ElasticSearch();
        search.setQueryString("test");

        List<String> fields = new ArrayList<>();
        fields.add("field1");
        search.setFields(fields);

        elasticSearchRestDao.buildQuery(source, search);

        source.endObject();
        source.close();
        System.out.println(source.string());

    }

    @Test
    public void searchWithinQueryTest() throws IOException {
        XContentBuilder source = JsonXContent.contentBuilder();
        source.startObject();


        ElasticSearch search = new ElasticSearch();
        search.setQueryString("test");
        search.getSearchWithinResults().add("t2");
        search.getSearchWithinResults().add("t3");
        ESearchOperator searchOperator = ESearchOperator.AND;
        search.setOperator(searchOperator);

        List<String> fields = new ArrayList<>();
        fields.add("field1");
        search.setFields(fields);

        elasticSearchRestDao.buildQuery(source, search);

        source.endObject();
        source.close();
        System.out.println(source.string());

    }

    @Test
    public void mapTest() throws IOException {
        String val = "{\"took\":1,\"timed_out\":false,\"_shards\":{\"total\":5,\"successful\":5,\"failed\":0},\"hits\":{\"total\":{\"value\":0,\"relation\":\"EQ\"},\"max_score\":null,\"hits\":[]},\"aggregations\":{\"unspscClass.keyword\":{\"doc_count_error_upper_bound\":0,\"sum_other_doc_count\":0,\"buckets\":[]},\"unspscSegment.keyword\":{\"doc_count_error_upper_bound\":0,\"sum_other_doc_count\":0,\"buckets\":[]},\"unspscFamily.keyword\":{\"doc_count_error_upper_bound\":0,\"sum_other_doc_count\":0,\"buckets\":[]},\"unspscCommodity.keyword\":{\"doc_count_error_upper_bound\":0,\"sum_other_doc_count\":0,\"buckets\":[]},\"productNoun.keyword\":{\"doc_count_error_upper_bound\":0,\"sum_other_doc_count\":0,\"buckets\":[]},\"productType.keyword\":{\"doc_count_error_upper_bound\":0,\"sum_other_doc_count\":0,\"buckets\":[]},\"commodityType.keyword\":{\"doc_count_error_upper_bound\":0,\"sum_other_doc_count\":0,\"buckets\":[]}}}";
        System.out.println(val);
        JSONUtil jsonUtil = new JSONUtil();
        SearchResults searchResponse = jsonUtil.deserialize(val, SearchResults.class);

        String val2 = jsonUtil.serialize(searchResponse);
        System.out.println(val2);
    }

    @Test
    public void buildQueryFilterTest() throws IOException {
        XContentBuilder source = JsonXContent.contentBuilder();
        source.startObject();


        ElasticSearch search = new ElasticSearch();
        search.setQueryString("gloves");

        List<Filter> filters = new ArrayList<>();
        Filter filter1 = new Filter(EConjunctionOperator.OR);
        filter1.add(new FieldValue("productType.keyword", "Surgical"));
        filter1.add(new FieldValue("productStatus.keyword", "Active"));
        filters.add(filter1);
        Filter filter2 = new Filter(EConjunctionOperator.AND);
        filter2.add(new FieldValue("productType2.keyword", "Surgical2"));
        filter2.add(new FieldValue("productStatus2.keyword", "Active2"));
        filters.add(filter2);
        search.setFilters(filters);

        List<SortField> sortFields = new ArrayList<>();
        sortFields.add(new SortField("preferredProductIndicator", ESortOrder.DESC));
        sortFields.add(new SortField("siteCount", ESortOrder.DESC));
        search.setSortFields(sortFields);

        List<String> fields = new ArrayList<>();
        fields.add("field1");
        search.setFields(fields);

        elasticSearchRestDao.buildQuery(source, search);

        source.endObject();
        source.close();
        System.out.println(source.string());

    }

    @Test
    public void buildConstantQueryFilterTest() throws IOException {
        XContentBuilder source = JsonXContent.contentBuilder();
        source.startObject();


        ElasticSearch search = new ElasticSearch();
        //search.queryString("gloves");

        List<Filter> filters = new ArrayList<>();
        Filter filter1 = new Filter(EConjunctionOperator.OR);
        filter1.add(new FieldValue("productType.keyword", "Surgical"));
        filter1.add(new FieldValue("productStatus.keyword", "Active"));
        filters.add(filter1);
        Filter filter2 = new Filter(EConjunctionOperator.AND);
        filter2.add(new FieldValue("productType2.keyword", "Surgical2"));
        filter2.add(new FieldValue("productStatus2.keyword", "Active2"));
        filters.add(filter2);
        search.setFilters(filters);

        List<SortField> sortFields = new ArrayList<>();
        sortFields.add(new SortField("preferredProductIndicator", ESortOrder.DESC));
        sortFields.add(new SortField("siteCount", ESortOrder.DESC));
        search.setSortFields(sortFields);

        List<String> fields = new ArrayList<>();
        fields.add("field1");
        search.setFields(fields);

        elasticSearchRestDao.buildQuery(source, search);

        source.endObject();
        source.close();
        System.out.println(source.string());

    }

    @Test
    public void buildNoMatchQueryTest() throws IOException {
        XContentBuilder source = JsonXContent.contentBuilder();
        source.startObject();


        ElasticSearch search = new ElasticSearch();

        List<String> fields = new ArrayList<>();
        fields.add("field1");
        search.setFields(fields);

        elasticSearchRestDao.buildQuery(source, search);

        source.endObject();
        source.close();
        System.out.println(source.string());

    }

    @Test
    public void buildSortTest() throws IOException {
        XContentBuilder source = JsonXContent.contentBuilder();
        source.startObject();


        ElasticSearch search = new ElasticSearch();

        List<SortField> sortFields = new ArrayList<>();
        sortFields.add(new SortField("preferredProductIndicator", ESortOrder.DESC));
        sortFields.add(new SortField("siteCount", ESortOrder.DESC));
        search.setSortFields(sortFields);

        elasticSearchRestDao.buildSort(source, search);

        source.endObject();
        source.close();
        System.out.println(source.string());

    }

    @Test
    public void requestFilterTest() throws IOException {
        RequestFilter rf = new RequestFilter();
        rf.operator = "and";

        rf.fieldValues.add(new FilterElement("productNoun", "Abutment"));
        rf.fieldValues.add(new FilterElement("productType", "Dental"));

        JSONUtil util = new JSONUtil();
        String val = util.serialize(rf);
        System.out.println(val);
    }

    @Test
    public void requestFilterDeserializeTest() throws IOException {

        String filterString = "[{\"operator\":\"and\",\"fieldValues\":[{\"field\":\"productNoun\",\"value\":\"Surgical\"}]}]";

        JSONUtil util = new JSONUtil();

        List<RequestFilter> list = util.deserializeList(filterString, RequestFilter[].class);
        System.out.println(list);
    }

}
