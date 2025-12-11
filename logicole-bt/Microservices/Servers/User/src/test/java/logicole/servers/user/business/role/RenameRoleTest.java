package logicole.servers.user.business.role;

import logicole.common.datamodels.user.Role;
import logicole.common.general.exception.ObjectNotFoundException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class RenameRoleTest extends BaseRoleTest {

    @Test
    public void testValid() throws ObjectNotFoundException {
        String id = "id";
        String newId = "newId";

        Role role = mock(Role.class);

        when(dao.findById(id)).thenReturn(role);
        when(dao.update(any(Role.class))).thenReturn(role);
        doReturn("John Doe").when(manager).getFullName();

        manager.renameRole(id, newId);

        verify(dao).findById(id);
        verify(dao).update(any(Role.class));
    }

}
