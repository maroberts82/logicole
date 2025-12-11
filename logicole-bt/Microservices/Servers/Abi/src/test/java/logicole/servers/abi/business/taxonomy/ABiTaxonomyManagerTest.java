package logicole.servers.abi.business.taxonomy;

import logicole.servers.abi.dao.taxonomy.ABiTaxonomyDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ABiTaxonomyManagerTest {
    @Mock
    private ABiTaxonomyDao abiTaxonomyDao;

    @InjectMocks
    private ABiTaxonomyManager mgr;

    @Test
    public void testGetSegments() {

        mgr.getSegments();

        verify(abiTaxonomyDao).getSegments();
    }

    @Test
    public void testGetFamilies() {
        String segmentId = "";
        mgr.getFamilies(segmentId);

        verify(abiTaxonomyDao).getFamilies(segmentId);
    }

    @Test
    public void testGetClasses() {
        String familyId = "";
        mgr.getClasses(familyId);

        verify(abiTaxonomyDao).getClasses(familyId);
    }

    @Test
    public void testGetCommodities() {
        String classId = "";
        mgr.getCommodities(classId);

        verify(abiTaxonomyDao).getCommodities(classId);
    }

    @Test
    public void testGetSegmentHierarchy() {
        String segmentId = "";
        mgr.getSegmentHierarchy(segmentId);

        verify(abiTaxonomyDao).getSegmentHierarchy(segmentId);
    }

    @Test
    public void testGetTaxonomyLevelDetails() {
        String level = "";
        String levelId = "";
        mgr.getTaxonomyLevelDetails(level, levelId);

        verify(abiTaxonomyDao).getTaxonomyLevelDetails(level, levelId);
    }

    @Test
    public void testGetTaxonomyLevelDetailsByUnspscCode() {
        Integer unspscCode = 1;
        mgr.getTaxonomyLevelDetailsByUnspscCode(unspscCode);

        verify(abiTaxonomyDao).getTaxonomyLevelDetailsByUnspscCode(unspscCode);
    }
}
