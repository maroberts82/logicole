import {MaintenancePlanScheduleSelectorComponent} from './maintenance-plan-schedule-selector.component';
import {MaintenancePlanTestModule} from '../../test/maintenance-plan-test.module';
import {TestBed} from '@angular/core/testing';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import anything = jasmine.anything;

class MaintenancePlanScheduleSelectorComponentPageObject extends BasePageObject<MaintenancePlanScheduleSelectorComponent> {
  public getMaintenancePlansButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#maintenancePlansButton');
  }

  public getMaintenanceSchedulesButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#maintenanceSchedulesButton');
  }
}

describe('MaintenancePlanScheduleSelectorComponent', () => {
  let test: ComponentTestUtility<MaintenancePlanScheduleSelectorComponent>;
  let pageObject: MaintenancePlanScheduleSelectorComponentPageObject;

  describeComponentTests(MaintenancePlanScheduleSelectorComponent, MaintenancePlanTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MaintenancePlanScheduleSelectorComponentPageObject();

    whenCheckElementReturnsAccess(ElementConstants.ASSET_MAINTENANCE_SCHEDULES, true);
    whenCheckElementReturnsAccess(ElementConstants.ASSET_MAINTENANCE_PLANS, true);
  });

  it('Should be displayed When allowed to access schedules and procedures', () => {
    test.initializeComponent();
    expect(test.component.isDisplayed).toBe(true);
  });

  it('Should not be displayed When not allowed access to schedules', () => {
    whenCheckElementReturnsAccess(ElementConstants.ASSET_MAINTENANCE_SCHEDULES, false);
    test.initializeComponent();
    expect(test.component.isDisplayed).toBe(false);
  });

  it('Should not be displayed When not allowed access to plans', () => {
    whenCheckElementReturnsAccess(ElementConstants.ASSET_MAINTENANCE_PLANS, false);
    test.initializeComponent();
    expect(test.component.isDisplayed).toBe(false);
  });

  it('Should navigate to maintenance plans When plans is selected', () => {
    whenCheckElementReturnsAccess(ElementConstants.ASSET_MAINTENANCE_SCHEDULES, true);
    whenCheckElementReturnsAccess(ElementConstants.ASSET_MAINTENANCE_PLANS, true);
    test.initializeComponent();
    pageObject.getMaintenancePlansButton().click();
    test.detectChanges();
    expect(test.navigateToStateWithOptions).toHaveBeenCalledWith(RouteConstants.MAINTENANCE_PLANS, anything());
  });

  it('Should navigate to maintenance schedules When schedules is selected', () => {
    test.initializeComponent();
    pageObject.getMaintenanceSchedulesButton().click();
    test.detectChanges();
    expect(test.navigateToStateWithOptions).toHaveBeenCalledWith(RouteConstants.ASSET_MAINTENANCE_SCHEDULES, anything());
  });

  function whenCheckElementReturnsAccess(element: string, access: boolean) {
    test.checkElements.withArgs(element).and.returnValue(access);
  }
});
