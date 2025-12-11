import {TestBed} from '@angular/core/testing';

import {LcMaintenanceProcedureDomainSelectorComponent} from './lc-maintenance-procedure-domain-selector.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenancePlanScheduleSelectorComponent} from '../../home/maintenance/maintenance-plan/component/maintenance-plan-schedule-selector/maintenance-plan-schedule-selector.component';
import {MaintenancePlanTestModule} from '../../home/maintenance/maintenance-plan/test/maintenance-plan-test.module';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import anything = jasmine.anything;

class LcMaintenanceProcedureDomainSelectorComponentPageObject extends BasePageObject<LcMaintenanceProcedureDomainSelectorComponent> {
  public getAssetMaintenanceProceduresButton() {
    return this.fixture.debugElement.nativeElement.querySelector('assetMaintenanceProceduresButton');
  }

  public getMedicalEquipmentMaintenanceProceduresButton() {
    return this.fixture.debugElement.nativeElement.querySelector('medicalEquipmentMaintenanceProceduresButton');
  }
}

describe('LcMaintenanceProcedureDomainSelectorComponent', () => {
  let test: ComponentTestUtility<LcMaintenanceProcedureDomainSelectorComponent>;
  let pageObject: LcMaintenanceProcedureDomainSelectorComponentPageObject;

  describeComponentTests(MaintenancePlanScheduleSelectorComponent, MaintenancePlanTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new LcMaintenanceProcedureDomainSelectorComponentPageObject();

    whenCheckElementReturnsAccess(ElementConstants.ASSET_MAINTENANCE_PROCEDURES, true);
    whenCheckElementReturnsAccess(ElementConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES, true);
  });

  it('Should be displayed When allowed to access asset-related procedures and medical equipment-related procedures', () => {
    test.initializeComponent();
    expect(test.component.isDisplayed).toBe(true);
  });

  it('Should not be displayed When not allowed access to asset-related procedures', () => {
    whenCheckElementReturnsAccess(ElementConstants.ASSET_MAINTENANCE_PROCEDURES, false);
    test.initializeComponent();
    expect(test.component.isDisplayed).toBe(false);
  });

  it('Should not be displayed When not allowed access to medical equipment related procedures', () => {
    whenCheckElementReturnsAccess(ElementConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES, false);
    test.initializeComponent();
    expect(test.component.isDisplayed).toBe(false);
  });

  it('Should navigate to asset related procedures when that option is selected', () => {
    test.initializeComponent();
    pageObject.getAssetMaintenanceProceduresButton().click();
    test.detectChanges();
    expect(test.navigateToStateWithOptions).toHaveBeenCalledWith(RouteConstants.ASSET_MAINTENANCE_PROCEDURES, anything());
  });

  it('Should navigate to medical equipment related procedures when that option is selected', () => {
    whenCheckElementReturnsAccess(ElementConstants.ASSET_MAINTENANCE_PROCEDURES, true);
    whenCheckElementReturnsAccess(ElementConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES, true);
    test.initializeComponent();
    pageObject.getMedicalEquipmentMaintenanceProceduresButton().click();
    test.detectChanges();
    expect(test.navigateToStateWithOptions).toHaveBeenCalledWith(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES, anything());
  });

  function whenCheckElementReturnsAccess(element: string, access: boolean) {
    test.checkElements.withArgs(element).and.returnValue(access);
  }
});
