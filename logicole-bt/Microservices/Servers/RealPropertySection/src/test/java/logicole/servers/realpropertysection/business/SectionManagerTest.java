package logicole.servers.realpropertysection.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertysection.*;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeHierarchy;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeRef;
import logicole.common.datamodels.realpropertysection.lookupdata.PaintTypeRef;
import logicole.common.datamodels.space.FloorRef;
import logicole.common.datamodels.space.lookupdata.EMeasurementUnit;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.realpropertysection.dao.SectionConfigurationDao;
import logicole.servers.realpropertysection.dao.SectionDao;
import logicole.servers.realpropertysection.dao.sectionlookup.ComponentSubtypeHierarchyDao;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SectionManagerTest {

    @Spy
    @InjectMocks
    private SectionManager managerSpy;

    @Mock
    private SearchHelper searchHelper;

    @Mock
    private SectionDao sectionDao;

    @Mock
    private ComponentSubtypeHierarchyDao subtypeHierarchyDao;

    @Mock
    SectionConfigurationDao configurationDao;

    @Mock
    RequestData requestData;

    @Mock
    private Section section;

    @Mock
    private SectionAudit sectionAudit;

    @Mock
    private SectionComments sectionComments;

    @Mock
    private SectionData sectionData;

    @Mock
    private SectionPaintInformation sectionPaintInformation;

    @Mock
    private FacilityRef facilityRef;

    private String objectId = ObjectId.get().toHexString();
    private String objectCode = "ABCD";
    private String objectType = "Type";

    private String currentUserId = "59723d10c657cd24542a5b5b";
    private String currentUserCurrentOrgId = "currentOrgId";
    private String currentUserFullName = "Test, User";

    private String sectionName = "sectionName";
    private String sectionId = "sectionId";
    private String sectionAuditId = "sectionAuditID";
    private String sectionCommentId = "sectionCommentId";
    private String sectionDataId = "sectionDataId";
    private String sectionPaintId = "sectionPaintId";
    private String sectionHeaderId = "sectionHeaderId";
    private String sectionSystemInfoId = "sectionSystemInfoId";
    private List<Section> sectionList = new ArrayList<>();
    private FloorRef floorRef =  new FloorRef();

    @Before
    public void setUp() throws Exception {
        section = new Section();
        section.systemRef = new FacilitySystemRef();
        section.subsystemRef = new FacilitySubsystemRef();

        sectionAudit = new SectionAudit();
        sectionAudit.sectionId = sectionAuditId;
        sectionAudit.lastAuditDate = new Date();
        sectionAudit.lastAuditBy = "lastAuditBy";

        sectionComments = new SectionComments();
        sectionComments.comments = "comments";
        sectionComments.sectionId = sectionCommentId;

        sectionData = new SectionData();
        sectionData.designLife = 0;
        sectionData.designLifeRemaining = 0;
        sectionData.externalSystemSectionGuid = "externalSystemSectionGuid";
        sectionData.installYear = "";
        sectionData.installYearEstimatedInd = false;
        sectionData.measurementUnit_1 = EMeasurementUnit.CF;
        sectionData.measurementUnit_2 = EMeasurementUnit.CF;
        sectionData.quantity_1 = 0.0d;
        sectionData.quantity_2 = 0.0d;
        sectionData.remainingServiceLife = 0;
        sectionData.renewalYear = "";
        sectionData.sectionAge = 0;
        sectionData.sectionReplacementCost = new MonetaryValue("0.00");
        sectionData.sectionId = sectionDataId;
        sectionData.isLinkedToSMS = false;

        sectionPaintInformation = new SectionPaintInformation();
        sectionPaintInformation.paintedInd = false;
        sectionPaintInformation.paintedYear = "";
        sectionPaintInformation.remainingPaintLife = 0;
        sectionPaintInformation.paintTypeRef = new PaintTypeRef();
        sectionPaintInformation.sectionId = sectionPaintId;
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void getUserNameTest() {
        this.getCurrentUser(false);
        managerSpy.getCurrentUser();
    }

    @Test
    public void getSectionByIdTest() {
        when(sectionDao.findById(any(String.class))).thenReturn(section);

        managerSpy.getSectionById(objectId);
        managerSpy.setBaseDao();

        verify(sectionDao).findById(objectId);
    }

    @Test
    public void getSectionsByIdsTest() {
        List<SectionRef> sectionRefs = new ArrayList<>();
        SectionRef ref = new SectionRef();
        ref.id = "a";
        sectionRefs.add(ref);
        List<String> ids = new ArrayList<>();
        ids.add("a");
        List<Section> sections = new ArrayList<>();
        when(sectionDao.findByIds(ids)).thenReturn(sections);

        managerSpy.getSectionsByIds(sectionRefs);
        managerSpy.setBaseDao();

        verify(sectionDao).findByIds(ids);
    }

    @Test
    public void deleteSectionTest() {
        when(sectionDao.findById(objectId)).thenReturn(section);
        doNothing().when(sectionDao).deleteById(objectId);

        managerSpy.deleteSection(objectId);

        verify(sectionDao).deleteById(objectId);
    }

    @Test
    public void updateSectionAuditTest() {
        when(sectionDao.findById(sectionAuditId)).thenReturn(section);

        managerSpy.updateSectionAudit(sectionAudit);
    }

    @Test
    public void updateSectionCommentsTest() {
        when(sectionDao.findById(sectionCommentId)).thenReturn(section);

        managerSpy.updateSectionComments(sectionComments);
    }

    @Test
    public void updateSectionDataTest() {
        when(sectionDao.findById(sectionDataId)).thenReturn(section);

        managerSpy.updateSectionData(sectionData);
    }

    @Test
    public void updateSectionPaintInformationTest() {
        when(sectionDao.findById(sectionPaintId)).thenReturn(section);

        managerSpy.updateSectionPaintInformation(sectionPaintInformation);
    }

    @Test
    public void getSectionSearchResultsTest() {
        SearchResult<SectionSummary> searchResult = new SearchResult<>();
        this.getCurrentUser(false);
        SearchInput searchInput = new SearchInput();
        Map<String, SearchCategory> criteriaMap = new HashMap<>();
        Map<String, SearchCategory> facetCategoryMap = new HashMap<>();
        List<String> textSearchFields = new ArrayList<>();
        List<String> projection = new ArrayList<>();
        List<String> sort = new ArrayList<>();
        int limit = 0;
        List<Document> returnDocuments = new ArrayList<>();
        Configuration config = new Configuration();
        when(configurationDao.getConfigProperty("sectionTextSearchCriteriaFields")).thenReturn(config);
        when(sectionDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort)).thenReturn(returnDocuments);

        managerSpy.getSectionSearchResults(searchInput);

        verify(configurationDao).getConfigProperty("sectionTextSearchCriteriaFields");
        verify(sectionDao).aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
    }

    @Test
    public void getAssemblyCategoriesBySectionIdTest() {
        when(sectionDao.findById(sectionId)).thenReturn(section);
        List <ComponentSubtypeHierarchy> componentSubtypeHierarchyList = new ArrayList<>();
        ComponentSubtypeHierarchy hierarchy = new ComponentSubtypeHierarchy();
        hierarchy.assemblyCategoryRef = new AssemblyCategoryRef();
        componentSubtypeHierarchyList.add(hierarchy);
        when(subtypeHierarchyDao.getComponentSubtypeHierarchyByFacility(section.systemRef, section.subsystemRef)).thenReturn(componentSubtypeHierarchyList);

        managerSpy.getAssemblyCategoriesBySectionId(sectionId);
    }

    @Test
    public void getComponentSubtypesForSectionAssemblyCategoryTest() {
        when(sectionDao.findById(sectionId)).thenReturn(section);
        AssemblyCategoryRef assemblyCategoryRef = new AssemblyCategoryRef();
        List <ComponentSubtypeRef> componentSubtypeRefs = new ArrayList<>();
        List <ComponentSubtypeHierarchy> componentSubtypeHierarchyList = new ArrayList<>();
        ComponentSubtypeHierarchy hierarchy = new ComponentSubtypeHierarchy();
        hierarchy.assemblyCategoryRef = new AssemblyCategoryRef();
        componentSubtypeHierarchyList.add(hierarchy);
        when(subtypeHierarchyDao.getComponentSubtypesForSectionAssemblyCategory(section.systemRef, section.subsystemRef, assemblyCategoryRef)).thenReturn(componentSubtypeHierarchyList);

        managerSpy.getComponentSubtypesForSectionAssemblyCategory(sectionId, assemblyCategoryRef);
    }

    @Test
    public void updateSectionSystemInformationAndClassificationTest() {
        when(sectionDao.findById(sectionSystemInfoId)).thenReturn(section);
        when(sectionDao.update(section)).thenReturn(section);

        SectionSystemInformationAndClassification sectionSystemInformationAndClassification = new SectionSystemInformationAndClassification();
        sectionSystemInformationAndClassification.sectionId = sectionSystemInfoId;
        managerSpy.updateSectionSystemInformationAndClassification(sectionSystemInformationAndClassification);

        verify(sectionDao).update(section);
    }

    @Test(expected = ApplicationException.class)
    public void bulkSetSectionsActiveEmptyListTest() throws ApplicationException {
        List<String> sectionIds = new ArrayList<>();
        managerSpy.bulkSetSectionsActive(sectionIds);
    }

    @Test(expected = ApplicationException.class)
    public void bulkSetSectionsActiveNoIdsFoundTest() throws ApplicationException {
        List<String> sectionIds = new ArrayList<>();
        sectionIds.add("sectionId");
        List<Section> foundSections = new ArrayList<>();
        when(sectionDao.findByIds(sectionIds)).thenReturn(foundSections);
        managerSpy.bulkSetSectionsActive(sectionIds);
    }

    @Test
    public void bulkSetSectionsActiveSucceededTest() {
        testBulkSectionRecordStatus(1, true);
    }

    @Test
    public void bulkSetSectionsActiveNoneUpdatedTest() {
        BulkUpdateResult result = testBulkSectionRecordStatus(0, true);
        Assert.assertEquals(1, result.failedItems.size());
    }

    @Test(expected = ApplicationException.class)
    public void bulkSetSectionsActiveNotAllUpdatedTest() {
        testBulkSectionRecordStatus(2,true);
    }

    @Test
    public void bulkSetSectionsInactiveSucceededTest() {
        testBulkSectionRecordStatus(1, false);
    }

    private BulkUpdateResult testBulkSectionRecordStatus(int returnCode, boolean active) {
        List<String> sectionIds = new ArrayList<>();
        sectionIds.add("sectionId");
        List<Section> foundSections = new ArrayList<>();
        Section foundSection = new Section();
        foundSections.add(foundSection);
        when(sectionDao.findByIds(sectionIds)).thenReturn(foundSections);
        when(sectionDao.updateSectionsActive(anyList(), anyBoolean())).thenReturn(returnCode);
        if (active) {
            return managerSpy.bulkSetSectionsActive(sectionIds);
        } else {
            return managerSpy.bulkSetSectionsInactive(sectionIds);
        }
    }

    private void getCurrentUser(boolean setNullId) {
        String pkiDn = "SectionManagerTest";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = currentUserFullName;
        if (setNullId) {
            currentUserBtRef.id = null;
        } else {
            currentUserBtRef.id = currentUserId;
        }
        currentUserBtRef.pkiDn = pkiDn;
        currentUserBtRef.currentOrgId = currentUserCurrentOrgId;
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
    }
}
