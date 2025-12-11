import {fakeAsync, flush, TestBed} from '@angular/core/testing';
import {MedicalEquipmentMaintenanceProcedureDetailsComponent} from './medical-equipment-maintenance-procedure-details.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Transition} from '@uirouter/core';
import {of} from 'rxjs';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {Metadata} from '../../../../../models/metadata.model';
import {LoginService} from '@lc-services/*';
import {OrganizationRef} from '@lc-app-models';

class MedicalEquipmentMaintenanceProcedureDetailsPageObject extends BasePageObject<MedicalEquipmentMaintenanceProcedureDetailsComponent> {
  public readonly DELETE_BUTTON: string = 'deleteMaintenanceProcedure';
  public readonly DETAIL_HEADER: string = 'detailProcedureHeader';
}

describe('MedicalEquipmentMaintenanceProcedureDetailsComponent', () => {
  let test: ComponentTestUtility<MedicalEquipmentMaintenanceProcedureDetailsComponent>;
  let pageObject: MedicalEquipmentMaintenanceProcedureDetailsPageObject;
  let maintenanceProcedureApiService: MaintenanceProcedureApiService;
  let maintenanceProcedure: MaintenanceProcedure;

  describeComponentTests(MedicalEquipmentMaintenanceProcedureDetailsComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);
    pageObject = new MedicalEquipmentMaintenanceProcedureDetailsPageObject();
    test.checkElements.and.returnValue(true);
    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);

    maintenanceProcedure = new MaintenanceProcedure();
    maintenanceProcedure.id = 'testid';
    maintenanceProcedure.procedureTitle = 'Test Title';
    maintenanceProcedure.procedureIdentifier = 'TestID';
    maintenanceProcedure._metadata = new Metadata();
    maintenanceProcedure._metadata.modifiedDate = new Date();
    maintenanceProcedure.managedByNodeRef = new OrganizationRef();
    maintenanceProcedure.managedByNodeRef.id = 'id1';

    const transition: Transition = TestBed.inject(Transition);
    spyOn(transition, 'params').and.returnValue({'id': maintenanceProcedure.id});
    spyOn(maintenanceProcedureApiService, 'findById').withArgs(maintenanceProcedure.id).and.returnValue(of(maintenanceProcedure));
    spyOn(TestBed.inject(LoginService), 'getCurrentUserProfileNodeRefId').and.returnValue('id1');

    test.initializeComponent();
  });

  it('Should contain a procedure detail header', () => {
    expect(pageObject.getElement(pageObject.DETAIL_HEADER)).toBeTruthy();
  });

  describe('Delete Button', () => {
    it('Should be available when allowed to delete and a draft', () => {
      maintenanceProcedure.isDraft = true;
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_DELETE).and.returnValue(true);
      test.reloadComponent();
      test.component.maintenanceProcedure$ = of(maintenanceProcedure);
      test.detectChanges();
      expect(pageObject.getButton(pageObject.DELETE_BUTTON)).toBeTruthy();
    });

    it('Should not be available when not allowed to delete', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_DELETE).and.returnValue(false);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.DELETE_BUTTON)).toBeFalsy();
    });

    it('Should not be available when the procedure is not a draft', () => {
      const maintenanceProcedure: MaintenanceProcedure = new MaintenanceProcedure();
      maintenanceProcedure.isDraft = false;
      test.component.maintenanceProcedure$ = of(maintenanceProcedure);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.DELETE_BUTTON)).toBeFalsy();
    });

    it('Should navigate to the Maintenance Procedure Search page upon successful deletion', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_DELETE).and.returnValue(true);
      spyOn(maintenanceProcedureApiService, 'deleteById').and.returnValue(of(new MaintenanceProcedure()));
      test.reloadComponent();
      test.component.onDelete(maintenanceProcedure.id);
      expect(test.navigateToState).toHaveBeenCalledWith(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES);
    });
  });

  describe('Attachments Tab', () => {
    beforeEach(fakeAsync(() => {
      pageObject.getLcTabs().onTabClicked('attachmentsTab');
      test.detectChanges();
      flush();
    }));

    it('Should exist', () => {
      expect(pageObject.getLcTab('attachmentsTab')).toBeTruthy();
    });

    it('Should be labeled as Attachments', () => {
      expect(pageObject.getLcTab('attachmentsTab').text).toBe('Attachments');
      expect(pageObject.getLcTab('attachmentsTab').ariaLabel).toBe('Attachments');
      expect(pageObject.getLcTab('attachmentsTab').title).toBe('Attachments');
    });
  });
});
