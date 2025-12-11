import {MaintenancePlansAndSchedulesComponent} from './maintenance-plans-and-schedules.component';
import {MaintenancePlanTestModule} from '../../test/maintenance-plan-test.module';
import {TestBed} from '@angular/core/testing';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import anything = jasmine.anything;

describe('MaintenancePlansAndSchedulesComponent', () => {
  let test: ComponentTestUtility<MaintenancePlansAndSchedulesComponent>;

  describeComponentTests(MaintenancePlansAndSchedulesComponent, MaintenancePlanTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
  });

  it('Should navigate to maintenance schedules When allowed to view maintenance schedules', () => {
    test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_SCHEDULES).and.returnValue(true);
    test.initializeComponent();
    expect(test.navigateToStateWithOptions).toHaveBeenCalledWith(RouteConstants.ASSET_MAINTENANCE_SCHEDULES, anything());
  });

  it('Should navigate to maintenance plans When allowed to view maintenance plans', () => {
    test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_SCHEDULES).and.returnValue(false);
    test.initializeComponent();
    expect(test.navigateToStateWithOptions).toHaveBeenCalledWith(RouteConstants.MAINTENANCE_PLANS, anything());
  });
});
