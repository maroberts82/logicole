package logicole.servers.abi.business;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.delta.DeltaRecord;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.servers.abi.business.staging.FindRecordManager;
import logicole.servers.abi.dao.ConfigurationDao;
import logicole.servers.abi.dao.item.ItemDao;
import logicole.servers.abi.dao.WordSubstitutionDao;
import logicole.servers.abi.dao.staging.MmcProductIdentifierMapDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PostProcessManagerTest {
    @InjectMocks
    private PostProcessManager mgr;

    @Mock
    private GhxDataManager ghxDataManager;
    @Mock
    private ScriptProDataManager scriptProDataManager;
    @Mock
    private MmcManager mmcManager;
    @Mock
    private MmcProductIdentifierMapDao mmcProductIdentifierMapDao;
    @Mock
    private FindRecordManager findRecordManager;
    @Mock
    private WordSubstitutionDao wordSubstitutionDao;
    @Mock
    private ConfigurationDao abiConfigurationDao;
    @Mock
    private ItemDao itemDao;

    @Test
    public void testPostProcessRecord() {
        DeltaRecord recordToUpdate = mock(DeltaRecord.class);
        recordToUpdate.catalogSource = "GHX";
        recordToUpdate.mmcProductIdentifiers = new ArrayList<Integer>();
        recordToUpdate.mmcProductIdentifiers.add(77777);
        AbiCatalogStaging staging = mock(AbiCatalogStaging.class);
        staging.recordStatus = "Verified";

        String applyCasingRulesValue = "GHX";
        when(abiConfigurationDao.getValue("applyCasingRules")).thenReturn(applyCasingRulesValue);
        Item mmcProduct = generateMockItem();
        setUpSearchAndReplacementLists();

        mgr.postProcessRecord(recordToUpdate);
    }

    @Test
    public void testPostProcessRecord2() {
        DeltaRecord recordToUpdate = mock(DeltaRecord.class);
        recordToUpdate.catalogSource = "ScriptPro";
        recordToUpdate.ndc = "NDC1313";
        recordToUpdate.mmcProductIdentifiers = new ArrayList<Integer>();
        recordToUpdate.mmcProductIdentifiers.add(77777);
        AbiCatalogStaging staging = mock(AbiCatalogStaging.class);
        staging.recordStatus = "Verified";

        String applyCasingRulesValue = "GHX";
        when(abiConfigurationDao.getValue("applyCasingRules")).thenReturn(applyCasingRulesValue);
        Item mmcProduct = generateMockItem();
        setUpSearchAndReplacementLists();

        mgr.postProcessRecord(recordToUpdate);
    }

    @Test
    public void testApplyFormattingForGHXEnabled() {
        AbiCatalogBase recordToUpdate = generateMockAbiCatalogRecord("GHX");

        String applyCasingRulesValue = "GHX";
        when(abiConfigurationDao.getValue("applyCasingRules")).thenReturn(applyCasingRulesValue);

        setUpSearchAndReplacementLists();

        mgr.applyFormatting(recordToUpdate);
        verify(abiConfigurationDao).getValue("applyCasingRules");
        verify(wordSubstitutionDao, atLeastOnce()).getSearchWordList();
        verify(wordSubstitutionDao, atLeastOnce()).getReplacementWordList();

        Assert.assertEquals(recordToUpdate.clinicalDescription, "Clinical Description Needs CAPITALIZED!!!!");
        Assert.assertEquals(recordToUpdate.shortItemDescription, "Short Item Description Needs CAPITALIZED!!!!");
        Assert.assertEquals(recordToUpdate.longItemDescription, "Long Item Description Needs CAPITALIZED!!!!");
        Assert.assertEquals(recordToUpdate.fullDescription, "Full Description Needs CAPITALIZED!!!!");

    }

    @Test
    public void testApplyCasingRulesToDescriptiveAttributes() {
        String lowercaseString = "this is all lowercase with words like usa and us of a and mg/ml and ml";
        String uppercaseString = "This Is All Lowercase With Words Like USA And US Of A And mg/mL And mL";

        DeltaRecord recordToUpdate = generateMockAbiDeltaRecordWithDescriptiveAttributes("GHX", lowercaseString);

        String applyCasingRulesValue = "GHX";
        when(abiConfigurationDao.getValue("applyCasingRules")).thenReturn(applyCasingRulesValue);

        setUpSearchAndReplacementLists();
        mgr.applyFormatting(recordToUpdate);
        verify(abiConfigurationDao).getValue("applyCasingRules");
        verify(wordSubstitutionDao, atLeastOnce()).getSearchWordList();
        verify(wordSubstitutionDao, atLeastOnce()).getReplacementWordList();
        validateMockAbiDeltaRecordDescriptiveAttributesChanged(recordToUpdate, uppercaseString);
    }

    private void validateMockAbiDeltaRecordDescriptiveAttributesChanged(DeltaRecord recordToUpdate, String descriptiveAttrValue) {
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.productNoun);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.productType);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.age);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.gender);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.sizeShape);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.color);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.flavor);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.fragrance);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.sterileNonsterile);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.hazardCode);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.latexCode);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.disposableReusable);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.diameter);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.volume);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.weight);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.lengthWidthHeight);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.lengthWidthHeight2);
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.productComposition.get(0));
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.trademarkBrandnames.get(0));
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.productProperties.get(0));
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.locations.get(0));
        Assert.assertEquals(descriptiveAttrValue, recordToUpdate.miscellaneous.get(0));
    }

    private DeltaRecord generateMockAbiDeltaRecordWithDescriptiveAttributes(String catalogSource, String descriptiveAttrValue) {
        DeltaRecord recordToUpdate = new DeltaRecord();
        recordToUpdate.catalogSource = catalogSource;
        recordToUpdate.productNoun = descriptiveAttrValue;
        recordToUpdate.productType = descriptiveAttrValue;
        recordToUpdate.age = descriptiveAttrValue;
        recordToUpdate.gender = descriptiveAttrValue;
        recordToUpdate.sizeShape = descriptiveAttrValue;
        recordToUpdate.color = descriptiveAttrValue;
        recordToUpdate.flavor = descriptiveAttrValue;
        recordToUpdate.fragrance = descriptiveAttrValue;
        recordToUpdate.sterileNonsterile = descriptiveAttrValue;
        recordToUpdate.hazardCode = descriptiveAttrValue;
        recordToUpdate.latexCode = descriptiveAttrValue;
        recordToUpdate.disposableReusable = descriptiveAttrValue;
        recordToUpdate.diameter = descriptiveAttrValue;
        recordToUpdate.volume = descriptiveAttrValue;
        recordToUpdate.weight = descriptiveAttrValue;
        recordToUpdate.lengthWidthHeight = descriptiveAttrValue;
        recordToUpdate.lengthWidthHeight2 = descriptiveAttrValue;
        recordToUpdate.productComposition.add(descriptiveAttrValue);
        recordToUpdate.trademarkBrandnames.add(descriptiveAttrValue);
        recordToUpdate.productProperties.add(descriptiveAttrValue);
        recordToUpdate.locations.add(descriptiveAttrValue);
        recordToUpdate.miscellaneous.add(descriptiveAttrValue);
        return recordToUpdate;
    }

    @Test
    public void testApplyFormattingForResearchNotEnabled() {
        AbiCatalogBase recordToUpdate = generateMockAbiCatalogRecord("Research");

        String applyCasingRulesValue = "GHX, SCRIPTPRO";
        when(abiConfigurationDao.getValue("applyCasingRules")).thenReturn(applyCasingRulesValue);

//        setUpSearchAndReplacementLists();

        mgr.applyFormatting(recordToUpdate);
        verify(abiConfigurationDao).getValue("applyCasingRules");

        Assert.assertEquals(recordToUpdate.clinicalDescription, "clinical description needs capitalized");
        Assert.assertEquals(recordToUpdate.shortItemDescription, "short item description needs capitalized");
        Assert.assertEquals(recordToUpdate.longItemDescription, "long item description needs capitalized");
        Assert.assertEquals(recordToUpdate.fullDescription, "full description needs capitalized");
    }

    private void setUpSearchAndReplacementLists() {
        List<String> searchWordList = new ArrayList<>();
        searchWordList.add("Capitalized");
        searchWordList.add("Us");
        searchWordList.add("Usa");
        searchWordList.add("ML");
        searchWordList.add("Mg/Ml");
        when(wordSubstitutionDao.getSearchWordList()).thenReturn(searchWordList);

        List<String> replacementWordList = new ArrayList<>();
        replacementWordList.add("CAPITALIZED!!!!");
        replacementWordList.add("US");
        replacementWordList.add("USA");
        replacementWordList.add("mL");
        replacementWordList.add("mg/mL");
        when(wordSubstitutionDao.getReplacementWordList()).thenReturn(replacementWordList);
    }

    private AbiCatalogBase generateMockAbiCatalogRecord(String catalogSource) {
        AbiCatalogBase recordToUpdate = mock(AbiCatalogBase.class);
        recordToUpdate.catalogSource = catalogSource;
        recordToUpdate.clinicalDescription = "clinical description needs capitalized";
        recordToUpdate.shortItemDescription = "short item description needs capitalized";
        recordToUpdate.longItemDescription = "long item description needs capitalized";
        recordToUpdate.fullDescription = "full description needs capitalized";
        return recordToUpdate;
    }

    @Test
    public void testPostProcessItem() {
        Item recordToUpdate = generateMockItem();

        setUpSearchAndReplacementLists();
        Item existingItem = null;

        recordToUpdate = mgr.postProcessItem(recordToUpdate);
        Assert.assertEquals("Short Description", recordToUpdate.shortItemDescription);
        Assert.assertEquals("Long Description", recordToUpdate.longItemDescription);
        Assert.assertEquals("Box of 12 / Bottle [15mL]", recordToUpdate.packagingDescription);
    }

    private Item generateMockItem() {
        Item recordToUpdate = mock(Item.class);
        PackagingDetail packagingDetail = mock(PackagingDetail.class);
        PackagingDetail packagingDetail2 = mock(PackagingDetail.class);
        List<PackagingDetail> packaging = new ArrayList<>();
        recordToUpdate.enterpriseProductIdentifier = "Tinker.EPI";
        recordToUpdate.shortItemDescription = "short description";
        recordToUpdate.longItemDescription = "long description";
        recordToUpdate.manufacturer = "3m";
        recordToUpdate.manufacturerCatalogNumber = "1-2-3";
        recordToUpdate.netContentText = "mL";
        recordToUpdate.netContentQuantity = 15.0;
        packagingDetail2.packageUnitText = "Box";
        packagingDetail2.packageQuantity = 12;
        packaging.add(packagingDetail2);
        packagingDetail.packageUnitText = "Bottle";
        packagingDetail.packageQuantity = 1;
        packaging.add(packagingDetail);
        recordToUpdate.packaging = packaging;
        return recordToUpdate;
    }

    @Test
    public void testPostProcessImport() {
        AbiCatalogBase record = mock(AbiCatalogBase.class);
        record = mgr.postProcessImport(record);
    }

    @Test
    public void testValidateEnterpriseProductIdentifier() {
        Item recordToUpdate = mock(Item.class);
        recordToUpdate.enterpriseProductIdentifier = "foo";
        mgr.validateEnterpriseProductIdentifier(recordToUpdate);
    }
}
