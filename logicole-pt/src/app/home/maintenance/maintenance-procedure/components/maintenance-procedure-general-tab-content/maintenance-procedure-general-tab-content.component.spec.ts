import {TestBed} from '@angular/core/testing';
import {MaintenanceProcedureGeneralTabContentComponent} from './maintenance-procedure-general-tab-content.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {ElementConstants} from '@lc-constants/*';
import {OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';

class MaintenanceProcedureGeneralTabContentPageObject extends BasePageObject<MaintenanceProcedureGeneralTabContentComponent> {
  public readonly EDIT_BUTTON: string = 'editGeneralTabButton';
  public readonly INSPECTION_HOURS_REQUIRED: string = 'inspectionHoursRequired';
  public readonly PREVENTIVE_MAINTENANCE_HOURS_REQUIRED: string = 'preventiveMaintenanceHoursRequired';
  public readonly CALIBRATION_HOURS_REQUIRED: string = 'calibrationHoursRequired';
  public readonly SCHEDULED_PARTS_REPLACEMENT_HOURS_REQUIRED: string = 'schedulePartsReplacementHoursRequired';
  public readonly SCOPE: string = 'scope';
  public readonly PRECAUTIONS: string = 'precautions';
  public readonly SPECIAL_TRAINING: string = 'specialTraining';
  public readonly AUTHOR: string = 'author';

}

describe('MaintenanceProcedureGeneralTabContentComponent', () => {
  let test: ComponentTestUtility<MaintenanceProcedureGeneralTabContentComponent>;
  let pageObject: MaintenanceProcedureGeneralTabContentPageObject;

  describeComponentTests(MaintenanceProcedureGeneralTabContentComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MaintenanceProcedureGeneralTabContentPageObject();
    test.component.maintenanceProcedure = new MaintenanceProcedure();
    test.component.maintenanceProcedure.inspectionHoursRequired = 1;
    test.component.maintenanceProcedure.preventativeMaintenanceHoursRequired = 2;
    test.component.maintenanceProcedure.calibrationHoursRequired = 3;
    test.component.maintenanceProcedure.scheduledPartsReplacementHoursRequired = 4;
    test.component.maintenanceProcedure.scope = 'scope';
    test.component.maintenanceProcedure.precautions = 'precautions';
    test.component.maintenanceProcedure.specialTraining = 'special training';
    test.component.maintenanceProcedure.author = 'author';
    test.component.maintenanceProcedure.managedByNodeRef = new OrganizationRef();
    test.component.maintenanceProcedure.managedByNodeRef.id = 'id1';
    test.component.maintenanceProcedure.isActive = true;
    test.checkElements.and.returnValue(true);
    spyOn(TestBed.inject(LoginService), 'getCurrentUserProfileNodeRefId').and.returnValue('id1');
    test.initializeComponent();
  });

  describe('When Read Only', () => {
    it('Should display Inspection Hours Required', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.INSPECTION_HOURS_REQUIRED).label).toEqual('Inspection Hours Required');
      // @ts-ignore
      expect(pageObject.getLcReadonlyLabelValue(pageObject.INSPECTION_HOURS_REQUIRED).value).toEqual(test.component.maintenanceProcedure.inspectionHoursRequired);
    });

    it('Should display Preventive Maintenance Hours Required', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.PREVENTIVE_MAINTENANCE_HOURS_REQUIRED).label).toEqual('Preventive Maintenance Hours Required');
      // @ts-ignore
      expect(pageObject.getLcReadonlyLabelValue(pageObject.PREVENTIVE_MAINTENANCE_HOURS_REQUIRED).value).toEqual(test.component.maintenanceProcedure.preventativeMaintenanceHoursRequired);
    });

    it('Should display Calibration Hours Required', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.CALIBRATION_HOURS_REQUIRED).label).toEqual('Calibration Hours Required');
      // @ts-ignore
      expect(pageObject.getLcReadonlyLabelValue(pageObject.CALIBRATION_HOURS_REQUIRED).value).toEqual(test.component.maintenanceProcedure.calibrationHoursRequired);
    });

    it('Should display Scheduled Parts Replacement Hours Required', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.SCHEDULED_PARTS_REPLACEMENT_HOURS_REQUIRED).label).toEqual('Schedule Parts Replacement Hours Required');
      // @ts-ignore
      expect(pageObject.getLcReadonlyLabelValue(pageObject.SCHEDULED_PARTS_REPLACEMENT_HOURS_REQUIRED).value).toEqual(test.component.maintenanceProcedure.scheduledPartsReplacementHoursRequired);
    });

    it('Should display Scope', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.SCOPE).label).toEqual('Scope');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.SCOPE).value).toEqual(test.component.maintenanceProcedure.scope);
    });

    it('Should display Precautions', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.PRECAUTIONS).label).toEqual('Precautions');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.PRECAUTIONS).value).toEqual(test.component.maintenanceProcedure.precautions);
    });

    it('Should display Special Training', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.SPECIAL_TRAINING).label).toEqual('Special Training');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.SPECIAL_TRAINING).value).toEqual(test.component.maintenanceProcedure.specialTraining);
    });

    it('Should display Author', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.AUTHOR).label).toEqual('Author');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.AUTHOR).value).toEqual(test.component.maintenanceProcedure.author);
    });
  });

  describe('Edit Button', () => {
    it('Should exist When allowed to edit', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_EDIT).and.returnValue(true);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.EDIT_BUTTON)).toBeTruthy();
    });

    it('Should not exist when NOT allowed to edit', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_EDIT).and.returnValue(false);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.EDIT_BUTTON)).toBeFalsy();
    });

    it('Should put form in edit mode when clicked', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_EDIT).and.returnValue(true);
      test.reloadComponent();
      pageObject.getButton(pageObject.EDIT_BUTTON).click();
      test.detectChanges();
      expect(test.component.isInEdit).toBe(true);
    });

    it('Should not exist when in edit mode', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_EDIT).and.returnValue(true);
      test.reloadComponent();
      pageObject.getButton(pageObject.EDIT_BUTTON).click();
      test.detectChanges();
      expect(pageObject.getButton(pageObject.EDIT_BUTTON)).toBeFalsy();
    });
  });

  describe('Maintenance Procedure General Tab Edit', () => {
    beforeEach(() => {
      test.component.onEdit();
      test.detectChanges();
    });

    describe('Inspection Hours Required', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcNumberInput(pageObject.INSPECTION_HOURS_REQUIRED).isReadOnly).toBeFalsy();
      });

      it('Should not be required', () => {
        expect(pageObject.getLcNumberInput(pageObject.INSPECTION_HOURS_REQUIRED).isRequired).toBe(false);
      });

      it('Should have max value of 999.9', () => {
        expect(pageObject.getLcNumberInput(pageObject.INSPECTION_HOURS_REQUIRED).maximumValue).toBe(999.9);
      });

      it('Should have min value of 0', () => {
        expect(pageObject.getLcNumberInput(pageObject.INSPECTION_HOURS_REQUIRED).minimumValue).toBe(0);
      });
    });

    describe('Preventive Maintenance Required', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcNumberInput(pageObject.PREVENTIVE_MAINTENANCE_HOURS_REQUIRED).isReadOnly).toBeFalsy();
      });

      it('Should not be required', () => {
        expect(pageObject.getLcNumberInput(pageObject.PREVENTIVE_MAINTENANCE_HOURS_REQUIRED).isRequired).toBe(false);
      });

      it('Should have max value of 999.9', () => {
        expect(pageObject.getLcNumberInput(pageObject.PREVENTIVE_MAINTENANCE_HOURS_REQUIRED).maximumValue).toBe(999.9);
      });

      it('Should have min value of 0', () => {
        expect(pageObject.getLcNumberInput(pageObject.PREVENTIVE_MAINTENANCE_HOURS_REQUIRED).minimumValue).toBe(0);
      });
    });

    describe('Calibration Hours Required', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcNumberInput(pageObject.CALIBRATION_HOURS_REQUIRED).isReadOnly).toBeFalsy();
      });

      it('Should not be required', () => {
        expect(pageObject.getLcNumberInput(pageObject.CALIBRATION_HOURS_REQUIRED).isRequired).toBe(false);
      });

      it('Should have max value of 999.9', () => {
        expect(pageObject.getLcNumberInput(pageObject.CALIBRATION_HOURS_REQUIRED).maximumValue).toBe(999.9);
      });

      it('Should have min value of 0', () => {
        expect(pageObject.getLcNumberInput(pageObject.CALIBRATION_HOURS_REQUIRED).minimumValue).toBe(0);
      });
    });

    describe('Scheduled Parts Replacement Hours Required', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcNumberInput(pageObject.SCHEDULED_PARTS_REPLACEMENT_HOURS_REQUIRED).isReadOnly).toBeFalsy();
      });

      it('Should not be required', () => {
        expect(pageObject.getLcNumberInput(pageObject.SCHEDULED_PARTS_REPLACEMENT_HOURS_REQUIRED).isRequired).toBe(false);
      });

      it('Should have max value of 999.9', () => {
        expect(pageObject.getLcNumberInput(pageObject.SCHEDULED_PARTS_REPLACEMENT_HOURS_REQUIRED).maximumValue).toBe(999.9);
      });

      it('Should have min value of 0', () => {
        expect(pageObject.getLcNumberInput(pageObject.SCHEDULED_PARTS_REPLACEMENT_HOURS_REQUIRED).minimumValue).toBe(0);
      });
    });

    describe('Scope', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcTextAreaInput(pageObject.SCOPE).isReadOnly).toBeFalsy();
      });

      it('Should not be required', () => {
        expect(pageObject.getLcTextAreaInput(pageObject.SCOPE).isRequired).toBe(false);
      });
    });

    describe('Precautions', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcTextAreaInput(pageObject.PRECAUTIONS).isReadOnly).toBeFalsy();
      });

      it('Should not be required', () => {
        expect(pageObject.getLcTextAreaInput(pageObject.PRECAUTIONS).isRequired).toBe(false);
      });
    });

    describe('Special Training', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcTextAreaInput(pageObject.SPECIAL_TRAINING).isReadOnly).toBeFalsy();
      });

      it('Should not be required', () => {
        expect(pageObject.getLcTextAreaInput(pageObject.SPECIAL_TRAINING).isRequired).toBe(false);
      });
    });

    describe('Author', () => {
      it('Should be read only', () => {
        expect(pageObject.getLcReadonlyLabelValue(pageObject.AUTHOR).label).toEqual('Author');
        expect(pageObject.getLcReadonlyLabelValue(pageObject.AUTHOR).value).toEqual(test.component.maintenanceProcedure.author);
      });
    });
  });
});
