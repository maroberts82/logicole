package logicole.servers.catalog.business;

import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.general.search.FieldNameValue;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class CatalogSearchTextValuesManagerTest {
    @InjectMocks
    private CatalogSearchTextValuesManager catalogSearchTextValuesManager;

    @Before
    public void before() {
    }

    @Test
    public void testUpdateSearchTextValues() {
        Catalog record = mock(Catalog.class);
        record.sellerProductIdentifier = "foo-123-456";
        record.catalogItemIdentifier = "spanky-789.111";
        record.pricingAgreementIdentifier = "tinker$999#aaa";
        record.additionalCatalogItemIdentifiers = new ArrayList<>();
        record.additionalCatalogItemIdentifiers.add("spanky-789.110");
        record.additionalCatalogItemIdentifiers.add("spanky-789.210");
        record.additionalCatalogItemIdentifiers.add("spanky-789.310");
        catalogSearchTextValuesManager.updateSearchTextValues(record);
    }

    @Test
    public void testGetSearchTextValuesFieldList() {
        List<String> result = catalogSearchTextValuesManager.getSearchTextValuesFieldList();
    }
}
