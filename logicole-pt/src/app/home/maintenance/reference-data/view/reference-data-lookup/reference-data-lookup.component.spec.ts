import {TestBed} from '@angular/core/testing';

import {ReferenceDataLookupComponent} from './reference-data-lookup.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {ReferenceDataTestModule} from '../../test/reference-data-test.module';

describe('ReferenceDataLookupComponent', () => {
  let test: ComponentTestUtility<ReferenceDataLookupComponent>;

  describeComponentTests(ReferenceDataLookupComponent, ReferenceDataTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.initializeComponent();
  });
});
