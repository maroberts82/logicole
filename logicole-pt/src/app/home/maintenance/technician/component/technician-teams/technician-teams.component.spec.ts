import {TestBed} from '@angular/core/testing';
import {TechnicianTeamsComponent} from './technician-teams.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {TechnicianTestModule} from '../../test/technician-test.module';
import {Technician} from '@lc-maintenance-technician-models';

describe('TechnicianTeamsComponent', () => {
  let test: ComponentTestUtility<TechnicianTeamsComponent>;

  describeComponentTests(TechnicianTeamsComponent, TechnicianTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.component.technician = new Technician();
    test.component.technician.id = 'testId';
    test.initializeComponent();
  });
});

