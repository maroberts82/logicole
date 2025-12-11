package logicole.servers.asset.business;

import logicole.common.datamodels.asset.businesscontact.Skill;
import logicole.common.datamodels.asset.classification.AssemblyCategory;
import logicole.common.datamodels.asset.classification.FacilitySubsystem;
import logicole.common.datamodels.asset.classification.FacilitySystem;
import logicole.common.datamodels.asset.maintenance.procedure.DetailSearchCriteria;
import logicole.common.datamodels.asset.maintenance.procedure.RegulatoryComplianceAction;
import logicole.common.datamodels.asset.maintenance.procedure.RegulatoryComplianceCode;

import logicole.servers.asset.dao.*;
import org.bson.types.ObjectId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AssetMaintenanceProcedureManagerTest {

    @Mock
    private MaintenanceProcedureDao maintenanceProcedureDao;
    @Mock
    private AssemblyCategoryDao assemblyCategoryDao;
    @Mock
    private FacilitySystemDao facilitySystemDao;
    @Mock
    private FacilitySubsystemDao facilitySubsystemDao;
    @Mock
    private RegulatoryComplianceActionDao regulatoryComplianceActionDao;
    @Mock
    private RegulatoryComplianceCodeDao regulatoryComplianceCodeDao;
    @Mock
    private SkillDao skillDao;
    @InjectMocks
    private AssetMaintenanceProcedureManager assetMaintenanceProcedureManager;

    @Test
    public void getCountByRegulatoryComplianceActionAndScopeTest() {
        String id = ObjectId.get().toHexString();
        List<String> orgIds = new ArrayList<>();
        long count = 0;
        when(maintenanceProcedureDao.getCountByRegulatoryComplianceActionAndScope(id, orgIds)).thenReturn(count);
        assetMaintenanceProcedureManager.getCountByRegulatoryComplianceActionAndScope(id, orgIds);
        verify(maintenanceProcedureDao).getCountByRegulatoryComplianceActionAndScope(id, orgIds);
    }

    @Test
    public void getCountByRegulatoryComplianceCodeAndScopeTest() {
        String id = ObjectId.get().toHexString();
        List<String> orgIds = new ArrayList<>();
        long count = 0;
        when(maintenanceProcedureDao.getCountByRegulatoryComplianceCodeAndScope(id, orgIds)).thenReturn(count);
        assetMaintenanceProcedureManager.getCountByRegulatoryComplianceCodeAndScope(id, orgIds);
        verify(maintenanceProcedureDao).getCountByRegulatoryComplianceCodeAndScope(id, orgIds);
    }

    @Test
    public void getMaintenanceProcedureDetailsListTest() {
        DetailSearchCriteria detailSearchCriteria = new DetailSearchCriteria();

        assetMaintenanceProcedureManager.getMaintenanceProcedureDetailsList(detailSearchCriteria);
        Mockito.verify(maintenanceProcedureDao).getMaintenanceProcedureDetailsList(detailSearchCriteria);
    }

    @Test
    public void addAssemblyCategoryTest() {
        AssemblyCategory assemblyCategory = new AssemblyCategory();
        assetMaintenanceProcedureManager.addAssemblyCategory(assemblyCategory);
        Mockito.verify(assemblyCategoryDao).insert(assemblyCategory);
    }

    @Test
    public void updateAssemblyCategoryTest() {
        AssemblyCategory assemblyCategory = new AssemblyCategory();
        assetMaintenanceProcedureManager.updateAssemblyCategory(assemblyCategory);
        Mockito.verify(assemblyCategoryDao).update(assemblyCategory);
    }

    @Test
    public void deleteAssemblyCategoryTest() {
        // Set up objects
        AssemblyCategory assemblyCategory = new AssemblyCategory();
        String id = "id";
        // Set up expected mock behavior
        when(assemblyCategoryDao.findById(id)).thenReturn(assemblyCategory);
        doNothing().when(assemblyCategoryDao).delete(any(AssemblyCategory.class));
        // Run the operation
        assetMaintenanceProcedureManager.deleteAssemblyCategory(id);
        // verify expected behavior
        verify(assemblyCategoryDao).findById(id);
        verify(assemblyCategoryDao).delete(assemblyCategory);
    }

    @Test
    public void getAllAssemblyCategoriesTest() {
        List<AssemblyCategory> assemblyCategoryList = new ArrayList<>();
        when(assemblyCategoryDao.findAll()).thenReturn(assemblyCategoryList);
        assetMaintenanceProcedureManager.getAllAssemblyCategories();
        verify(assemblyCategoryDao).findAll();
    }

    @Test
    public void getAssemblyCategoryByIdTest() {
        String id = "id";
        AssemblyCategory assemblyCategory = new AssemblyCategory();
        when(assemblyCategoryDao.findById(id)).thenReturn(assemblyCategory);
        assetMaintenanceProcedureManager.getAssemblyCategoryById(id);
        verify(assemblyCategoryDao).findById(id);
    }

    @Test
    public void getAssemblyCategoryByCodeAndDescriptionTest() {
        String code = "code";
        String description = "description";
        AssemblyCategory assemblyCategory = new AssemblyCategory();
        when(assemblyCategoryDao.findByCodeAndDescriptionIgnoreCase(code, description)).thenReturn(assemblyCategory);
        assetMaintenanceProcedureManager.getAssemblyCategoryByCodeAndDescription(code, description);
        verify(assemblyCategoryDao).findByCodeAndDescriptionIgnoreCase(code, description);
    }

    @Test
    public void addFacilitySystemTest() {
        FacilitySystem facilitySystem = new FacilitySystem();
        assetMaintenanceProcedureManager.addFacilitySystem(facilitySystem);
        Mockito.verify(facilitySystemDao).insert(facilitySystem);
    }

    @Test
    public void updateFacilitySystemTest() {
        FacilitySystem facilitySystem = new FacilitySystem();
        assetMaintenanceProcedureManager.updateFacilitySystem(facilitySystem);
        Mockito.verify(facilitySystemDao).update(facilitySystem);
    }

    @Test
    public void deleteFacilitySystemTest() {
        // Set up objects
        FacilitySystem facilitySystem = new FacilitySystem();
        String id = "id";
        // Set up expected mock behavior
        when(facilitySystemDao.findById(id)).thenReturn(facilitySystem);
        doNothing().when(facilitySystemDao).delete(any(FacilitySystem.class));
        // Run the operation
        assetMaintenanceProcedureManager.deleteFacilitySystem(id);
        // verify expected behavior
        verify(facilitySystemDao).findById(id);
        verify(facilitySystemDao).delete(facilitySystem);
    }

    @Test
    public void getAllFacilitySystemsTest() {
        List<FacilitySystem> facilitySystemList = new ArrayList<>();
        when(facilitySystemDao.findAllActive()).thenReturn(facilitySystemList);
        assetMaintenanceProcedureManager.getAllFacilitySystems();
        verify(facilitySystemDao).findAllActive();
    }

    @Test
    public void getFacilitySystemByIdTest() {
        String id = "id";
        FacilitySystem facilitySystem = new FacilitySystem();
        when(facilitySystemDao.findById(id)).thenReturn(facilitySystem);
        assetMaintenanceProcedureManager.getFacilitySystemById(id);
        verify(facilitySystemDao).findById(id);
    }

    @Test
    public void getFacilitySystemByCodeAndDescriptionTest() {
        String code = "code";
        String description = "description";
        FacilitySystem facilitySystem = new FacilitySystem();
        when(facilitySystemDao.findByCodeAndDescriptionIgnoreCase(code, description)).thenReturn(facilitySystem);
        assetMaintenanceProcedureManager.getFacilitySystemByCodeAndDescription(code, description);
        verify(facilitySystemDao).findByCodeAndDescriptionIgnoreCase(code, description);
    }

    @Test
    public void addFacilitySubsystemTest() {
        FacilitySubsystem facilitySubsystem = new FacilitySubsystem();
        assetMaintenanceProcedureManager.addFacilitySubsystem(facilitySubsystem);
        Mockito.verify(facilitySubsystemDao).insert(facilitySubsystem);
    }

    @Test
    public void updateFacilitySubsystemTest() {
        FacilitySubsystem facilitySubsystem = new FacilitySubsystem();
        assetMaintenanceProcedureManager.updateFacilitySubsystem(facilitySubsystem);
        Mockito.verify(facilitySubsystemDao).update(facilitySubsystem);
    }

    @Test
    public void deleteFacilitySubsystemTest() {
        // Set up objects
        FacilitySubsystem facilitySubsystem = new FacilitySubsystem();
        String id = "id";
        // Set up expected mock behavior
        when(facilitySubsystemDao.findById(id)).thenReturn(facilitySubsystem);
        doNothing().when(facilitySubsystemDao).delete(any(FacilitySubsystem.class));
        // Run the operation
        assetMaintenanceProcedureManager.deleteFacilitySubsystem(id);
        // verify expected behavior
        verify(facilitySubsystemDao).findById(id);
        verify(facilitySubsystemDao).delete(facilitySubsystem);
    }

    @Test
    public void getAllFacilitySubsystemsTest() {
        List<FacilitySubsystem> facilitySubsystemList = new ArrayList<>();
        when(facilitySubsystemDao.findAllActive()).thenReturn(facilitySubsystemList);
        assetMaintenanceProcedureManager.getAllFacilitySubsystems();
        verify(facilitySubsystemDao).findAllActive();
    }

    @Test
    public void getFacilitySubsystemByIdTest() {
        String id = "id";
        FacilitySubsystem facilitySubsystem = new FacilitySubsystem();
        when(facilitySubsystemDao.findById(id)).thenReturn(facilitySubsystem);
        assetMaintenanceProcedureManager.getFacilitySubsystemById(id);
        verify(facilitySubsystemDao).findById(id);
    }

    @Test
    public void getFacilitySubsystemByCodeAndDescriptionTest() {
        String code = "code";
        String description = "description";
        FacilitySubsystem facilitySubsystem = new FacilitySubsystem();
        when(facilitySubsystemDao.findByCodeAndDescriptionIgnoreCase(code, description)).thenReturn(facilitySubsystem);
        assetMaintenanceProcedureManager.getFacilitySubsystemByCodeAndDescription(code, description);
        verify(facilitySubsystemDao).findByCodeAndDescriptionIgnoreCase(code, description);
    }

    @Test
    public void addRegulatoryComplianceActionTest() {
        RegulatoryComplianceAction action = new RegulatoryComplianceAction();
        assetMaintenanceProcedureManager.addRegulatoryComplianceAction(action);
        Mockito.verify(regulatoryComplianceActionDao).insert(action);
    }

    @Test
    public void updateRegulatoryComplianceActionTest() {
        RegulatoryComplianceAction action = new RegulatoryComplianceAction();
        assetMaintenanceProcedureManager.updateRegulatoryComplianceAction(action);
        Mockito.verify(regulatoryComplianceActionDao).update(action);
    }

    @Test
    public void deleteRegulatoryComplianceActionTest() {
        String id = "id";
        doNothing().when(regulatoryComplianceActionDao).deleteById(id);
        assetMaintenanceProcedureManager.deleteRegulatoryComplianceAction(id);

        verify(regulatoryComplianceActionDao).deleteById(id);
    }

    @Test
    public void getRegulatoryComplianceActionsTest() {
        List<RegulatoryComplianceAction> actionList = new ArrayList<>();
        when(regulatoryComplianceActionDao.getRegulatoryComplianceActions()).thenReturn(actionList);
        assetMaintenanceProcedureManager.getRegulatoryComplianceActions();
        verify(regulatoryComplianceActionDao).getRegulatoryComplianceActions();
    }

    @Test
    public void getRegulatoryComplianceActionByIdTest() {
        String id = "id";
        RegulatoryComplianceAction action = new RegulatoryComplianceAction();
        when(regulatoryComplianceActionDao.findById(id)).thenReturn(action);
        assetMaintenanceProcedureManager.getRegulatoryComplianceActionById(id);
        verify(regulatoryComplianceActionDao).findById(id);
    }

    @Test
    public void getRegulatoryComplianceActionByNameTest() {
        String name = "test";
        RegulatoryComplianceAction action = new RegulatoryComplianceAction();
        when(regulatoryComplianceActionDao.findByNameIgnoreCase(name)).thenReturn(action);
        assetMaintenanceProcedureManager.getRegulatoryComplianceActionByName(name);
        verify(regulatoryComplianceActionDao).findByNameIgnoreCase(name);
    }

    @Test
    public void addRegulatoryComplianceCodeTest() {
        RegulatoryComplianceCode code = new RegulatoryComplianceCode();
        assetMaintenanceProcedureManager.addRegulatoryComplianceCode(code);
        Mockito.verify(regulatoryComplianceCodeDao).insert(code);
    }

    @Test
    public void updateRegulatoryComplianceCodeTest() {
        RegulatoryComplianceCode code = new RegulatoryComplianceCode();
        assetMaintenanceProcedureManager.updateRegulatoryComplianceCode(code);
        Mockito.verify(regulatoryComplianceCodeDao).update(code);
    }

    @Test
    public void deleteRegulatoryComplianceCodeTest() {
        String id = "id";
        doNothing().when(regulatoryComplianceCodeDao).deleteById(id);
        assetMaintenanceProcedureManager.deleteRegulatoryComplianceCode(id);

        verify(regulatoryComplianceCodeDao).deleteById(id);
    }

    @Test
    public void getRegulatoryComplianceCodesTest() {
        List<RegulatoryComplianceCode> codeList = new ArrayList<>();
        when(regulatoryComplianceCodeDao.getRegulatoryComplianceCodes()).thenReturn(codeList);
        assetMaintenanceProcedureManager.getRegulatoryComplianceCodes();
        verify(regulatoryComplianceCodeDao).getRegulatoryComplianceCodes();
    }

    @Test
    public void getRegulatoryComplianceCodeByIdTest() {
        String id = "id";
        RegulatoryComplianceCode code = new RegulatoryComplianceCode();
        when(regulatoryComplianceCodeDao.findById(id)).thenReturn(code);
        assetMaintenanceProcedureManager.getRegulatoryComplianceCodeById(id);
        verify(regulatoryComplianceCodeDao).findById(id);
}

    @Test
    public void getRegulatoryComplianceCodeByNameTest() {
        String name = "test";
        RegulatoryComplianceCode code = new RegulatoryComplianceCode();
        when(regulatoryComplianceCodeDao.findByNameIgnoreCase(name)).thenReturn(code);
        assetMaintenanceProcedureManager.getRegulatoryComplianceCodeByName(name);
        verify(regulatoryComplianceCodeDao).findByNameIgnoreCase(name);
    }

    @Test
    public void addSkillTest() {
        Skill skill = new Skill();
        assetMaintenanceProcedureManager.addSkill(skill);
        Mockito.verify(skillDao).insert(skill);
    }

    @Test
    public void updateSkillTest() {
        Skill skill = new Skill();
        assetMaintenanceProcedureManager.updateSkill(skill);
        Mockito.verify(skillDao).update(skill);
    }

    @Test
    public void deleteSkillTest() {
        // Set up objects
        Skill skill = new Skill();
        String id = "id";
        // Set up expected mock behavior
        when(skillDao.findById(id)).thenReturn(skill);
        doNothing().when(skillDao).delete(any(Skill.class));
        // Run the operation
        assetMaintenanceProcedureManager.deleteSkill(id);
        // verify expected behavior
        verify(skillDao).findById(id);
        verify(skillDao).delete(skill);
    }

    @Test
    public void getAllSkillsTest() {
        List<Skill> skillList = new ArrayList<>();
        when(skillDao.findAllWithDefaultSort()).thenReturn(skillList);
        assetMaintenanceProcedureManager.getAllSkills();
        verify(skillDao).findAllWithDefaultSort();
    }

    @Test
    public void getSkillByIdTest() {
        String id = "id";
        Skill skill = new Skill();
        when(skillDao.findById(id)).thenReturn(skill);
        assetMaintenanceProcedureManager.getSkillById(id);
        verify(skillDao).findById(id);
    }

    @Test
    public void getSkillByCodeAndNameTest() {
        String code = "code";
        String name = "name";
        Skill skill = new Skill();
        when(skillDao.findByCodeAndNameIgnoreCase(code, name)).thenReturn(skill);
        assetMaintenanceProcedureManager.getSkillByCodeAndName(code, name);
        verify(skillDao).findByCodeAndNameIgnoreCase(code, name);
    }
}
