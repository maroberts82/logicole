import {TestBed} from '@angular/core/testing';

import {PriorityGroupComponent} from './priority-group.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {ReferenceDataTestModule} from '../../../test/reference-data-test.module';

describe('PriorityGroupComponent', () => {
  let test: ComponentTestUtility<PriorityGroupComponent>;

  describeComponentTests(PriorityGroupComponent, ReferenceDataTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.component.lookupWrapperComponent.recordCount = 10;
    test.initializeComponent();
  });
});
