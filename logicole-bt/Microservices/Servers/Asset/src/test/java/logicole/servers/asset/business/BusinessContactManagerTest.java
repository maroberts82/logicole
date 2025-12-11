package logicole.servers.asset.business;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.businesscontact.EBusinessContactType;
import logicole.common.datamodels.asset.businesscontact.Personnel;
import logicole.common.datamodels.asset.businesscontact.Services;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.asset.dao.BusinessContactDao;
import org.bson.types.ObjectId;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class BusinessContactManagerTest {

    private static final String BusinessContact_ID = ObjectId.get().toHexString();
    @InjectMocks
    @Spy
    private BusinessContactManager businessContactManager;
    @Mock
    private BusinessContactDao businessContactDao;
    @Mock
    private BusinessContact businessContact;
    @Mock
    private StringUtil stringUtil;
    @Mock
    private CurrentUserBT currentUserBT;


    @Before
    public void setUp() throws Exception {
        businessContact = new BusinessContact();
        businessContact.setId(BusinessContact_ID);
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void createNewBusinessContactTest() {
        BusinessContact businessContact = new BusinessContact();
        businessContact.types = new ArrayList<>();
        businessContact.types.add(EBusinessContactType.VENDOR);
        businessContact.services = new ArrayList<>();
        businessContact.services.add(new Services());
        businessContact.services.get(0).personnel = new ArrayList<>();
        Personnel p = new Personnel();
        p.personnelId = "";
        businessContact.services.get(0).personnel.add(p);
        businessContactManager.createNewBusinessContact(businessContact);

        verify(businessContactDao).insert(businessContact);
    }

    @Test
    public void saveBusinessContactTest() {
        BusinessContact businessContact = new BusinessContact();
        businessContact.types = new ArrayList<>();
        businessContact.types.add(EBusinessContactType.CONTRACTOR);
        businessContact.services = new ArrayList<>();
        businessContact.services.add(new Services());
        businessContact.services.get(0).personnel = new ArrayList<>();
        Personnel p = new Personnel();
        p.personnelId = "";
        businessContact.services.get(0).personnel.add(p);
        businessContactManager.saveBusinessContact(businessContact);

        verify(businessContactDao).update(businessContact);
    }

    @Test
    public void deleteBusinessContactTest() {
        String id = "id";
        doNothing().when(businessContactDao).deleteById(id);
        when(businessContactManager.getBusinessContactById(id)).thenReturn(businessContact);
        businessContactManager.deleteBusinessContact(id);
        verify(businessContactDao).deleteById(id);
    }

    @Test
    public void getAllBusinessContactsTest()
    {
        List<BusinessContact> businessContacts = new ArrayList<>();
        String selectedStatus = "ALL";
        when(businessContactDao.getAllBusinessContacts(selectedStatus)).thenReturn(businessContacts);
        businessContactManager.getAllBusinessContacts(selectedStatus);

        verify(businessContactManager).getAllBusinessContacts(selectedStatus);
        verify(businessContactDao).getAllBusinessContacts(selectedStatus);
    }

    @Test
    public void getBusinessContactByIdTest()
    {
        String id = "id";
        BusinessContact businessContacts= new BusinessContact();

        when(businessContactDao.findById(id)).thenReturn(businessContacts);
        businessContactManager.getBusinessContactById(id);

        verify(businessContactManager).getBusinessContactById(id);
        verify(businessContactDao).findById(id);
    }

    @Test
    public void getBusinessContactByNameTest()
    {
        String name = "name";
        List<BusinessContact> businessContacts = new ArrayList<>();

        when(businessContactDao.findByName(name)).thenReturn(businessContacts);
        businessContactManager.getBusinessContactByName(name);

        verify(businessContactManager).getBusinessContactByName(name);
        verify(businessContactDao).findByName(name);
    }


    @Test
    public void getBusinessContactByTypeTest()
    {
        List<String> types = new ArrayList<>();
        types.add("type");
        String skillId = "skillId";
        List<BusinessContact> businessContacts = new ArrayList<>();

        when(businessContactDao.findByTypesAndSkill(types, skillId)).thenReturn(businessContacts);
        businessContactManager.getBusinessContactsByTypesAndSkill(types, skillId);

        verify(businessContactManager).getBusinessContactsByTypesAndSkill(types, skillId);
        verify(businessContactDao).findByTypesAndSkill(types, skillId);
    }

    @Test
    public void getBusinessContactBySkillTest()
    {
        String skill = "skill";
        List<BusinessContact> businessContacts = new ArrayList<>();

        when(businessContactDao.getBusinessContactBySkill(skill)).thenReturn(businessContacts);
        businessContactManager.getBusinessContactBySkill(skill);

        verify(businessContactManager).getBusinessContactBySkill(skill);
        verify(businessContactDao).getBusinessContactBySkill(skill);
    }


    @Test
    public void getBusinessContactBySkillsTest()
    {
        List<String> skills = new ArrayList<>();
        skills.add("skill");
        String skillId = "skillId";
        List<BusinessContact> businessContacts = new ArrayList<>();

        when(businessContactDao.findByTypesAndSkill(skills, skillId)).thenReturn(businessContacts);
        businessContactManager.getBusinessContactsByTypesAndSkill(skills, skillId);

        verify(businessContactManager).getBusinessContactsByTypesAndSkill(skills, skillId);
        verify(businessContactDao).findByTypesAndSkill(skills, skillId);
    }


    @Test
    public void setBusinessContactInActiveTest() {
        String id = "id";
        when(businessContactDao.setBusinessContactInActive(id, true)).thenReturn(businessContact);
        businessContactManager.setBusinessContactInActive(id, true);
        verify(businessContactDao).setBusinessContactInActive(id, true);
    }

    @Test
    public void updateOrgRefsInBusinessContactTest() {
        OrganizationRef organizationRef = new OrganizationRef();
        doNothing().when(businessContactDao).updateOrgRefsInBusinessContact(organizationRef);
        businessContactManager.updateOrgRefsInBusinessContact(organizationRef);
        verify(businessContactDao).updateOrgRefsInBusinessContact(organizationRef);
    }

    @Test
    public void getContactByNameAndDivisionTest()
    {
        String name = "name";
        String division = "division";

        List<BusinessContact> businessContacts = new ArrayList<>();

        when(businessContactDao.findByNameAndDivision(name, division)).thenReturn(businessContacts);
        businessContactManager.getContactByNameAndDivision(name, division);

        verify(businessContactManager).getContactByNameAndDivision(name, division);
        verify(businessContactDao).findByNameAndDivision(name, division);
    }

    @Test
    public void saveNoteTest()
    {
        String id = "id";
        Note note = new Note();

        BusinessContact businessContact = new BusinessContact();

        when(businessContactDao.saveNote(id, note)).thenReturn(businessContact);
        businessContactManager.saveNote(id, note);

        verify(businessContactManager).saveNote(id, note);
        verify(businessContactDao).saveNote(id, note);
    }

    @Test
    public void removeNoteTest()
    {
        String id = "id";
        Note note = new Note();

        BusinessContact businessContact = new BusinessContact();

        when(businessContactDao.removeNote(id, note)).thenReturn(businessContact);
        businessContactManager.removeNote(id, note);

        verify(businessContactManager).removeNote(id, note);
        verify(businessContactDao).removeNote(id, note);
    }

}

