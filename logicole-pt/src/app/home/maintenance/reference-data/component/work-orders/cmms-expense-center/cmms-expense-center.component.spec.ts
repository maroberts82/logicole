import {TestBed} from '@angular/core/testing';
import {CmmsExpenseCenterComponent} from './cmms-expense-center.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {ReferenceDataTestModule} from '../../../test/reference-data-test.module';

describe('CmmsExpenseCenterComponent', () => {
  let test: ComponentTestUtility<CmmsExpenseCenterComponent>;

  describeComponentTests(CmmsExpenseCenterComponent, ReferenceDataTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.initializeComponent();
  });
});
