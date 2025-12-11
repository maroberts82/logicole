import {MaintenanceActivityComponent} from './maintenance-activity.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceActivityTestModule} from '../../test/maintenance-activity-test.module';
import {TestBed} from '@angular/core/testing';


describe('MaintenanceActivityComponent', () => {
  let test: ComponentTestUtility<MaintenanceActivityComponent>;

  describeComponentTests(MaintenanceActivityComponent, MaintenanceActivityTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.initializeComponent();
  });
});
