import {TestBed} from '@angular/core/testing';

import {TeamPreSearchComponent} from './team-pre-search.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {TechnicianTestModule} from '../../test/technician-test.module';

describe('TeamPreSearchComponent', () => {
  let test: ComponentTestUtility<TeamPreSearchComponent>;

  describeComponentTests(TeamPreSearchComponent, TechnicianTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.initializeComponent();
  });
});
