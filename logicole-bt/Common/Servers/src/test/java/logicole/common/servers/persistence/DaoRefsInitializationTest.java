package logicole.common.servers.persistence;

import logicole.common.general.util.ListUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertEquals;

@RunWith(MockitoJUnitRunner.class)
public class DaoRefsInitializationTest {

    private DaoForRefsTesting baseDao;

    private void printRefResults() {
        System.out.println("Class full name.... " + baseDao.classType.getName());
        System.out.println("Class simpleName... " + baseDao.classType.getSimpleName());
        System.out.println("Ref Class name..... " + baseDao.refClassName);
        System.out.println();
        System.out.println("Ref field names (actual)");
        Field[] refFields = baseDao.refClassType.getFields();
        if (refFields != null && refFields.length > 0) {
            for (Field f : refFields) {
                System.out.println("... " + f.getName());
            }
        }
        System.out.println();
        System.out.println("Ref field names (to be considered for update logic)");
        if (!ListUtil.isEmpty(baseDao.refFieldNames)) {
            baseDao.refFieldNames.forEach(fieldName -> {
                System.out.println("... " + fieldName);
            });
        }
    }

    @Test
    public void DaoRefsTest() {
        // This test ensures that the BaseMongoDao, in setting ref field names for the purpose
        // of determining if an "updateOperations"-type update is accounting for all possible fields
        // that affect the Ref, is working correctly in handling edge cases with nested Ref fields.
        this.baseDao = Mockito.spy(new DaoForRefsTesting(ModelClass.class,
                "notApplicable",
                "notApplicable",
                ModelClassRef.class,
                true));
        baseDao.initializeDatabase();
        printRefResults();

        List<String> expectedRefFields = new ArrayList() {{
            // fields that are part of base class
            add("identifier");
            add("modelName");
            add("description");
            // fields from nested objects, 1-level deep
            add("complexNestedObject");
            add("complexNestedNestedObject");
            add("complexNestedObject.complexNestedNestedObject");
            add("complexNestedObject.dangThisIsComplex");
            add("dangThisIsComplex");
            add("complexNestedObject.endpointRef");
            add("endpointRef");
            // fields from nested objects, 2-levels deep
            add("complexNestedObject.complexNestedNestedObject.nestedNestedName");
            add("complexNestedNestedObject.nestedNestedName");
            add("nestedNestedName");
            add("complexNestedObject.complexNestedNestedObject.roleRef");
            add("complexNestedNestedObject.roleRef");
            add("roleRef");
        }};

        assertEquals(16, baseDao.refFieldNames.size());
        assertTrue(baseDao.refFieldNames.containsAll(expectedRefFields));
    }

}
