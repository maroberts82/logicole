import {TestBed} from '@angular/core/testing';
import {MaintenanceTechnicianAssignmentsComponent} from './maintenance-technician-assignments.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceTeamTestModule} from '../../test/maintenance-team-test.module';

describe('MaintenanceTechnicianAssignmentsComponent', () => {
  let test: ComponentTestUtility<MaintenanceTechnicianAssignmentsComponent>;

  describeComponentTests(MaintenanceTechnicianAssignmentsComponent, MaintenanceTeamTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.initializeComponent();
  });
});

