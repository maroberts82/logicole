import {TestBed} from '@angular/core/testing';

import {MedicalEquipmentMaintenanceProcedureNewComponent} from './medical-equipment-maintenance-procedure-new.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {RouteConstants} from '@lc-constants/*';
import anything = jasmine.anything;

class MedicalEquipmentMaintenanceProcedureNewPageObject extends BasePageObject<MedicalEquipmentMaintenanceProcedureNewComponent> {
  public readonly PROCEDURE_TITLE = 'procedureTitle';

  public getPageTitle(): DebugElement {
    return this.fixture.debugElement.query(By.css('#pageTitle'));
  }

  public getCancelButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#cancelButton'));
  }

  public getSaveButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#saveButton'));
  }
}


describe('MedicalEquipmentMaintenanceProcedureNewComponent', () => {
  let test: ComponentTestUtility<MedicalEquipmentMaintenanceProcedureNewComponent>;
  let pageObject: MedicalEquipmentMaintenanceProcedureNewPageObject;

  describeComponentTests(MedicalEquipmentMaintenanceProcedureNewComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MedicalEquipmentMaintenanceProcedureNewPageObject();
    test.checkElements.and.returnValue(true);
    test.initializeComponent();
  });

  it('Should have card title \'New Maintenance Procedure\'', () => {
    expect(pageObject.getPageTitle().nativeElement.textContent).toBe(test.component.pageTitle);
  });

  it('Should navigate back When clicking Cancel button', () => {
    pageObject.getCancelButton().nativeElement.click();
    expect(test.navigateBack).toHaveBeenCalled();
  });

  it('Should navigate to details page After clicking Save button for valid form', () => {
    spyOnProperty(test.component.maintenanceProcedureForm, 'valid').and.returnValue(true);
    pageObject.getSaveButton().nativeElement.click();
    expect(test.navigateToStateWithDataAndOptions).toHaveBeenCalledWith(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS, anything(), anything());
  });

  describe('Procedure Title', () => {
    it('Should be editable', () => {
      expect(pageObject.getLcTextInput(pageObject.PROCEDURE_TITLE).isReadOnly).toBe(false);
    });

    it('Should be required', () => {
      expect(pageObject.getLcTextInput(pageObject.PROCEDURE_TITLE).isRequired).toBe(true);
    });
  });
});
