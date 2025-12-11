package logicole.servers.abi.business;

import logicole.common.datamodels.abi.ProductIdentifier;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.general.util.string.StringUtil;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SearchTextValuesManagerTest {
    @InjectMocks
    private SearchTextValuesManager mgr;

    @Test
    public void testUpdateSearchTextListForManufacturerCatalogNumber() {
        Item item = new Item();
        item.manufacturerCatalogNumber = "MC-FAR.DLE#001$222";
        mgr.updateSearchTextValues(item);
        Assert.assertNotNull(item.searchTextValues);
        Assert.assertTrue(item.searchTextValues.contains("MCFARDLE001222"));

        item = new Item();
        item.manufacturerCatalogNumber = "MCFARDLE001222";
        mgr.updateSearchTextValues(item);
        Assert.assertNotNull(item.searchTextValues);
        Assert.assertTrue(item.searchTextValues.size() == 0);

        item = new Item();
        item.manufacturerCatalogNumber = "000111";
        mgr.updateSearchTextValues(item);
        Assert.assertNotNull(item.searchTextValues);
        Assert.assertTrue(item.searchTextValues.contains("111"));

        item = new Item();
        item.manufacturerCatalogNumber = "000111.spanky#6";
        mgr.updateSearchTextValues(item);
        Assert.assertNotNull(item.searchTextValues);
        Assert.assertTrue(item.searchTextValues.contains("111spanky6"));
    }

    @Test
    public void testUpdateSearchTextListForSecondaryProductIdentifiers() {
        Item item = new Item();
        item.secondaryProductIdentifiers.add(createSecondaryProductIdentifier("0000", "TypeA"));
        item.secondaryProductIdentifiers.add(createSecondaryProductIdentifier("SPANKY", "TypeB"));
        item.secondaryProductIdentifiers.add(createSecondaryProductIdentifier("MC.FARD-LE#99", "TypeC"));
        item.secondaryProductIdentifiers.add(createSecondaryProductIdentifier("99", "TypeD"));
        item.secondaryProductIdentifiers.add(createSecondaryProductIdentifier("00001234", "TypeE"));
        mgr.updateSearchTextValues(item);
        Assert.assertNotNull(item.searchTextValues);
        Assert.assertTrue(item.searchTextValues.contains("0"));
        Assert.assertTrue(item.searchTextValues.contains("MCFARDLE99"));
        Assert.assertTrue(item.searchTextValues.contains("1234"));
        Assert.assertTrue(item.searchTextValues.size() == 3);
    }

    @Test
    public void testStripLeadingZeros() {
        String result = StringUtil.stripLeadingZeros("00000");
        Assert.assertEquals("0", result);

        result = StringUtil.stripLeadingZeros("ABC");
        Assert.assertEquals("ABC", result);

        result = StringUtil.stripLeadingZeros("0001234");
        Assert.assertEquals("1234", result);
    }

    @Test
    public void testIsAlphaNumeric() {
        boolean result = StringUtil.isAlphaNumeric("Spanky");
        Assert.assertTrue(result);

        result = StringUtil.isAlphaNumeric("999");
        Assert.assertTrue(result);

        result = StringUtil.isAlphaNumeric("ABC999");
        Assert.assertTrue(result);

        result = StringUtil.isAlphaNumeric("$100.00");
        Assert.assertFalse(result);

        result = StringUtil.isAlphaNumeric("ABC-123.XX");
        Assert.assertFalse(result);

        result = StringUtil.isAlphaNumeric("$#$%^&");
        Assert.assertFalse(result);
    }

    @Test
    public void testStripNonAlphaNumericCharacters() {
        String result = StringUtil.stripNonAlphaNumericCharacters("Spanky");
        Assert.assertEquals("Spanky", result);

        result = StringUtil.stripNonAlphaNumericCharacters("Sp-an#ky");
        Assert.assertEquals("Spanky", result);

        result = StringUtil.stripNonAlphaNumericCharacters("MC-FAR.DLE#001$222");
        Assert.assertEquals("MCFARDLE001222", result);
    }

    private ProductIdentifier createSecondaryProductIdentifier(String str, String type) {
        ProductIdentifier productIdentifier = new ProductIdentifier();
        productIdentifier.identifier = str;
        productIdentifier.identifierType = type;
        return productIdentifier;
    }
}
