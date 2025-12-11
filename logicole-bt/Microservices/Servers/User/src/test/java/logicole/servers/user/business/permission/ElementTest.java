package logicole.servers.user.business.permission;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.user.*;
import org.bson.types.ObjectId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class ElementTest extends BasePermissionTest {

    private static final String ELEMENT_NAME = "elementName";
    private static final String SAVED_ELEMENT_ID = "savedElementId";

    @Test
    public void getAllElements() {
        List<Element> elements = new ArrayList<>();
        Element element = new Element();
        elements.add(element);

        when(elementDao.findByName(ELEMENT_NAME)).thenReturn(elements);
        boolean doesExist = permissionManager.doesElementExistByName(ELEMENT_NAME);
        verify(elementDao, times(1)).findByName(ELEMENT_NAME);
        assertEquals(true, doesExist);
    }

    @Test
    public void crudElementTest() {
        String id = ObjectId.get().toHexString();
        Element element = new Element();
        element.setId(id);

        ElementRef elementRef = new ElementRef();
        elementRef.id = id;

        List<ElementRef> elementRefs = new ArrayList<>();
        elementRefs.add(elementRef);

        Permission permission = new Permission();
        permission.elementRefs = elementRefs;

        List<Permission> elementIds = new ArrayList<>();
        elementIds.add(permission);

        when(elementDao.findById(id)).thenReturn(element);

        Boolean isDeleted = permissionManager.deleteElement(id);

        verify(elementDao, times(1)).findById(id);
        verify(elementDao, times(1)).delete(element);
        assertTrue(isDeleted);
    }
}
