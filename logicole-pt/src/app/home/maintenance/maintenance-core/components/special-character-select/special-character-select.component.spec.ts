import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {TestBed} from '@angular/core/testing';
import {SpecialCharacterSelectComponent} from './special-character-select.component';
import {MaintenanceCoreTestModule} from '../../test/maintenance-core-test.module';

describe('SpecialCharacterSelectComponent', () => {
  let test: ComponentTestUtility<SpecialCharacterSelectComponent>;

  describeComponentTests(SpecialCharacterSelectComponent, MaintenanceCoreTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.initializeComponent();
  });
});
