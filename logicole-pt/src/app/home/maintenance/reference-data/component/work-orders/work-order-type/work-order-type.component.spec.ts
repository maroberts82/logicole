import {TestBed} from '@angular/core/testing';
import {WorkOrderTypeComponent} from './work-order-type.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {ReferenceDataTestModule} from '../../../test/reference-data-test.module';

describe('WorkOrderTypeComponent', () => {
  let test: ComponentTestUtility<WorkOrderTypeComponent>;

  describeComponentTests(WorkOrderTypeComponent, ReferenceDataTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.component.lookupWrapperComponent.recordCount = 10;
    test.initializeComponent();
  });
});
