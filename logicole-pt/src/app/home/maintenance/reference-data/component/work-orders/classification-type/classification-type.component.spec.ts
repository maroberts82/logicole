import {TestBed} from '@angular/core/testing';
import {ClassificationTypeComponent} from './classification-type.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {ReferenceDataTestModule} from '../../../test/reference-data-test.module';

describe('ClassificationTypeComponent', () => {
  let test: ComponentTestUtility<ClassificationTypeComponent>;

  describeComponentTests(ClassificationTypeComponent, ReferenceDataTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.component.lookupWrapperComponent.recordCount = 10;
    test.initializeComponent();
  });
});
