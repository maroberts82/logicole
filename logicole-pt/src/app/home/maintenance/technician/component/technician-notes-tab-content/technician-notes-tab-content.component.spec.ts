import {TestBed} from '@angular/core/testing';
import {TechnicianNotesTabContentComponent} from './technician-notes-tab-content.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {Technician} from '@lc-maintenance-technician-models';
import {TechnicianTestModule} from '../../test/technician-test.module';

describe('TechnicianNotesTabContentComponent', () => {
  let test: ComponentTestUtility<TechnicianNotesTabContentComponent>;

  describeComponentTests(TechnicianNotesTabContentComponent, TechnicianTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.component.technician = new Technician();
    test.initializeComponent();
  });
});
