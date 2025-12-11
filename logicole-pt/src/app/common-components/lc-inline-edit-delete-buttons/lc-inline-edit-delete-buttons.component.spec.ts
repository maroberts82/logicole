import {TestBed} from '@angular/core/testing';
import {LcInlineEditDeleteButtonsComponent} from './lc-inline-edit-delete-buttons.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {CommonComponentsTestModule} from '../test/common-components-test.module';

describe('InlineEditDeleteButtonsComponent', () => {
  let test: ComponentTestUtility<LcInlineEditDeleteButtonsComponent>;

  describeComponentTests(LcInlineEditDeleteButtonsComponent, CommonComponentsTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.initializeComponent();
  });
});


