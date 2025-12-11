import {TestBed} from '@angular/core/testing';

import {SpecialCharactersComponent} from './special-characters.component';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureApiService} from '../../../../maintenance-procedure/services/maintenance-procedure-api.service';
import {ReferenceDataTestModule} from '../../../test/reference-data-test.module';

describe('SpecialCharactersComponent', () => {
  let test: ComponentTestUtility<SpecialCharactersComponent>;
  let maintenanceProcedureApiService: MaintenanceProcedureApiService;

  describeComponentTests(SpecialCharactersComponent, ReferenceDataTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);
    test.checkElements.and.returnValue(true);
    test.initializeComponent();
  });
});
