import {fakeAsync, flush, TestBed} from '@angular/core/testing';
import {MedicalEquipmentMaintenanceProcedureHeaderComponent} from './medical-equipment-maintenance-procedure-header.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {Metadata} from '../../../../../models/metadata.model';
import {ElementConstants} from '@lc-constants/*';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {LoginService} from '@lc-services/*';
import {OrganizationRef} from '@lc-app-models';
import Spy = jasmine.Spy;

class MedicalEquipmentMaintenanceProcedureHeaderComponentPageObject extends BasePageObject<MedicalEquipmentMaintenanceProcedureHeaderComponent> {
  public readonly PROCEDURE_TITLE: string = 'procedureTitle';
  public readonly PROCEDURE_NUMBER: string = 'procedureNumber';
  public readonly VERSION_NUMBER: string = 'versionNumber';
  public readonly VERSION_DATE: string = 'versionDate';
  public readonly DRAFT: string = 'draft';
  public readonly ACTIVE: string = 'activeIndicator';
  public readonly EDIT_BUTTON: string = 'editMaintenanceProcedureHeader';
  public readonly FINALIZE_BUTTON: string = 'finalizeMaintenanceProcedure';
  public readonly INACTIVATE_BUTTON: string = 'inactivateMaintenanceProcedure';
  public readonly PROMOTE_BUTTON: string = 'promoteMaintenanceProcedure';
  public readonly NEW_VERSION_BUTTON: string = 'newMaintenanceProcedureVersion';
  public readonly CANCEL_BUTTON: string = 'cancelEditMaintenanceProcedureHeader';
  public readonly SAVE_BUTTON: string = 'saveMaintenanceProcedureHeader';
  public readonly CLONE_BUTTON: string = 'cloneAgencyMaintenanceProcedure';
  public readonly PAGE_TITLE: string = 'pageTitle';
}

describe('MedicalEquipmentMaintenanceProcedureHeaderComponent', () => {
  let test: ComponentTestUtility<MedicalEquipmentMaintenanceProcedureHeaderComponent>;
  let pageObject: MedicalEquipmentMaintenanceProcedureHeaderComponentPageObject;
  let maintenanceProcedureApiService: MaintenanceProcedureApiService;
  let datePipe: DmlesDatePipe;
  let loginService: LoginService;
  let getCurrentUserProfileNodeRefId: Spy;

  describeComponentTests(MedicalEquipmentMaintenanceProcedureHeaderComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);
    pageObject = new MedicalEquipmentMaintenanceProcedureHeaderComponentPageObject();
    datePipe = TestBed.inject(DmlesDatePipe);
    loginService = TestBed.inject(LoginService);
    test.checkElements.and.returnValue(true);
    test.component.maintenanceProcedure = new MaintenanceProcedure();
    test.component.maintenanceProcedure.managedByNodeRef = new OrganizationRef();
    test.component.maintenanceProcedure.managedByNodeRef.id = 'id1';
    getCurrentUserProfileNodeRefId = spyOn(loginService, 'getCurrentUserProfileNodeRefId');
    getCurrentUserProfileNodeRefId.and.returnValue(test.component.maintenanceProcedure.managedByNodeRef.id);
    test.initializeComponent();
  });

  it('Should have card title \'Maintenance Procedure Details\'', () => {
    expect(pageObject.getElement(pageObject.PAGE_TITLE).textContent).toBe(test.component.pageTitle);
  });

  describe('When Readonly', () => {
    let maintenanceProcedure: MaintenanceProcedure;

    beforeEach(() => {
      maintenanceProcedure = new MaintenanceProcedure();
      maintenanceProcedure.procedureTitle = 'testProcedureTitle';
      maintenanceProcedure.procedureIdentifier = 'testProcedureIdentifier';
      maintenanceProcedure.versionNumber = 1;
      maintenanceProcedure._metadata = new Metadata();
      maintenanceProcedure._metadata.modifiedDate = new Date();
      maintenanceProcedure.isDraft = true;
      maintenanceProcedure.isActive = true;
      maintenanceProcedure.managedByNodeRef = new OrganizationRef();
      maintenanceProcedure.managedByNodeRef.id = 'id1';
      test.component.maintenanceProcedure = maintenanceProcedure;
      test.reloadComponent();
    });

    it('Procedure Title should be displayed as readonly', () => {
      const procedureTitle = pageObject.getLcReadonlyLabelValue(pageObject.PROCEDURE_TITLE);
      expect(procedureTitle).toBeTruthy();
      expect(procedureTitle.label).toBe('Procedure Title');
      expect(procedureTitle.value).toBe(maintenanceProcedure.procedureTitle);
    });

    it('Procedure  should be displayed as readonly', () => {
      const procedureNumber = pageObject.getLcReadonlyLabelValue(pageObject.PROCEDURE_NUMBER);
      expect(procedureNumber).toBeTruthy();
      expect(procedureNumber.label).toBe('Procedure Number');
      expect(procedureNumber.value).toBe(maintenanceProcedure.procedureIdentifier);
    });

    it('Version Number should be displayed as readonly', () => {
      const versionNumber = pageObject.getLcReadonlyLabelValue(pageObject.VERSION_NUMBER);
      expect(versionNumber).toBeTruthy();
      expect(versionNumber.label).toBe('Version Number');
      expect('' + versionNumber.value).toBe('' + maintenanceProcedure.versionNumber);
    });

    it('Version Date should be displayed as readonly', () => {
      const versionDate = pageObject.getLcReadonlyLabelValue(pageObject.VERSION_DATE);
      expect(versionDate).toBeTruthy();
      expect(versionDate.label).toBe('Version Date');
      expect(versionDate.value).toBe(datePipe.transform(maintenanceProcedure._metadata.modifiedDate));
    });

    it('Draft should be displayed as readonly', () => {
      const draft = pageObject.getLcReadonlyLabelValue(pageObject.DRAFT);
      expect(draft).toBeTruthy();
      expect(draft.label).toBe('Draft');
      expect(draft.value).toBe('Yes');
    });

    it('Active should be displayed as readonly', () => {
      const active = pageObject.getLcReadonlyLabelValue(pageObject.ACTIVE);
      expect(active).toBeTruthy();
      expect(active.label).toBe('Active');
      expect(active.value).toBe('Yes');
    });

    it('Edit Button should be available if allowed to edit and a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_HEADER_EDIT).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = true;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.EDIT_BUTTON)).toBeTruthy();
    });

    it('Edit Button should NOT be available if NOT allowed to edit', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_HEADER_EDIT).and.returnValue(false);
      test.component.maintenanceProcedure.isDraft = true;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.EDIT_BUTTON)).toBeFalsy();
    });

    it('Edit Button should NOT be available if NOT a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_HEADER_EDIT).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = false;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.EDIT_BUTTON)).toBeFalsy();
    });

    it('Finalize Button should be available if allowed and a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_FINALIZE).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = true;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.FINALIZE_BUTTON)).toBeTruthy();
    });

    it('Finalize Button should NOT be available if NOT allowed and a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_FINALIZE).and.returnValue(false);
      test.component.maintenanceProcedure.isDraft = true;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.FINALIZE_BUTTON)).toBeFalsy();
    });

    it('Finalize Button should NOT be available if allowed, but NOT a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_FINALIZE).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = false;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.FINALIZE_BUTTON)).toBeFalsy();
    });

    it('Promote Button should NOT be available if NOT allowed and procedure is a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_PROMOTE).and.returnValue(false);
      test.component.maintenanceProcedure.isDraft = true;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.PROMOTE_BUTTON)).toBeFalsy();
    });

    it('Promote Button should NOT be available if allowed but procedure is a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_PROMOTE).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = true;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.PROMOTE_BUTTON)).toBeFalsy();
    });

    it('New Version Button should be available if allowed to edit and not a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_HEADER_EDIT).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = false;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.NEW_VERSION_BUTTON)).toBeTruthy();
    });

    it('New Version Button should NOT be available if NOT allowed to edit and NOT a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_HEADER_EDIT).and.returnValue(false);
      test.component.maintenanceProcedure.isDraft = false;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.NEW_VERSION_BUTTON)).toBeFalsy();
    });

    it('New Version Button should NOT be available if allowed to edit and a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_HEADER_EDIT).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = true;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.NEW_VERSION_BUTTON)).toBeFalsy();
    });

    it('Inactivate Button should be available if allowed and NOT a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_INACTIVATE).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = false;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.INACTIVATE_BUTTON)).toBeTruthy();
    });

    it('Inactivate Button should NOT be available if NOT allowed and NOT a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_INACTIVATE).and.returnValue(false);
      test.component.maintenanceProcedure.isDraft = false;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.INACTIVATE_BUTTON)).toBeFalsy();
    });

    it('Inactivate Button should NOT be available if allowed, but a draft', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_INACTIVATE).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = true;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.INACTIVATE_BUTTON)).toBeFalsy();
    });
  });

  describe('When Editing', () => {
    const originalProcedureTitle: string = 'originalProcedureTitle';

    beforeEach(fakeAsync(() => {
      test.component.maintenanceProcedure.procedureTitle = originalProcedureTitle;
      test.component.maintenanceProcedure.isDraft = true;
      test.component.maintenanceProcedure.isActive = true;
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_HEADER_EDIT).and.returnValue(true);
      test.reloadComponent();
      pageObject.getButton(pageObject.EDIT_BUTTON).click();
      test.detectChanges();
      flush();
    }));

    it('Procedure Title should be editable and required', () => {
      const procedureTitle = pageObject.getLcTextInput(pageObject.PROCEDURE_TITLE);
      expect(procedureTitle).toBeTruthy();
      expect(procedureTitle.label).toEqual('Procedure Title');
      expect(procedureTitle.isReadOnly).toBeFalsy();
      expect(procedureTitle.isRequired).toBeTruthy();
    });

    it('Other fields should be readonly', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.PROCEDURE_NUMBER)).toBeTruthy();
      expect(pageObject.getLcReadonlyLabelValue(pageObject.VERSION_NUMBER)).toBeTruthy();
      expect(pageObject.getLcReadonlyLabelValue(pageObject.VERSION_DATE)).toBeTruthy();
      expect(pageObject.getLcReadonlyLabelValue(pageObject.DRAFT)).toBeTruthy();
      expect(pageObject.getLcReadonlyLabelValue(pageObject.ACTIVE)).toBeTruthy();
    });

    describe('Cancel Button', () => {
      it('Should be available', () => {
        expect(pageObject.getButton(pageObject.CANCEL_BUTTON)).toBeTruthy();
      });

      it('Should set the header to readonly when clicked', () => {
        pageObject.getButton(pageObject.CANCEL_BUTTON).click();
        test.detectChanges();
        expect(test.component.isInEdit).toBe(false);
      });
    });

    describe('Save Button', () => {
      it('Should be available', () => {
        expect(pageObject.getButton(pageObject.SAVE_BUTTON)).toBeTruthy();
      });

      it('Should call the endpoint to save with detail header updates', () => {
        const saveMaintenanceProcedureHeaderInformation = spyOn(maintenanceProcedureApiService, 'saveMaintenanceProcedureHeaderInformation');
        spyOnProperty(test.component.maintenanceProcedureForm, 'valid').and.returnValue(true);
        pageObject.getButton(pageObject.SAVE_BUTTON).click();
        expect(saveMaintenanceProcedureHeaderInformation).toHaveBeenCalledWith(test.component.maintenanceProcedure);
      });

      it('Should set the header to readonly when successfully saved', () => {
        pageObject.getButton(pageObject.SAVE_BUTTON).click();
        test.detectChanges();
        expect(test.component.isInEdit).toBe(false);
      });
    });
  });

  describe('Clone', () => {
    it('Should exist when allowed to clone, agency level procedure, final procedure', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_CLONE_AGENCY).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = false;
      getCurrentUserProfileNodeRefId.and.returnValue('other');
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.CLONE_BUTTON)).toBeTruthy();
    });

    it('Should not exist when not allowed to clone', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_CLONE_AGENCY).and.returnValue(false);
      test.component.maintenanceProcedure.isDraft = false;
      getCurrentUserProfileNodeRefId.and.returnValue('other');
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.CLONE_BUTTON)).toBeFalsy();
    });

    it('Should not exist when site level procedure', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_CLONE_AGENCY).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = true;
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.CLONE_BUTTON)).toBeFalsy();
    });

    it('Should not exist when draft procedure', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_CLONE_AGENCY).and.returnValue(true);
      test.component.maintenanceProcedure.isDraft = true;
      getCurrentUserProfileNodeRefId.and.returnValue('other');
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.CLONE_BUTTON)).toBeFalsy();
    });
  });
});
