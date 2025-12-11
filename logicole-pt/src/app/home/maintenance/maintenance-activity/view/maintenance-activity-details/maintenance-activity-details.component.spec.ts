import {MaintenanceActivityDetailsComponent} from './maintenance-activity-details.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceActivityTestModule} from '../../test/maintenance-activity-test.module';
import {TestBed} from '@angular/core/testing';


describe('MaintenanceActivityDetailsComponent', () => {
  let test: ComponentTestUtility<MaintenanceActivityDetailsComponent>;

  describeComponentTests(MaintenanceActivityDetailsComponent, MaintenanceActivityTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.initializeComponent();
  });
});
