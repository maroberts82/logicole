import {TestBed} from '@angular/core/testing';

import {ProcedureCalibrationTasksComponent} from './procedure-calibration-tasks.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';

class ProcedureCalibrationTasksPageObject extends BasePageObject<ProcedureCalibrationTasksComponent> {

}

describe('ProcedureCalibrationTasksComponent', () => {
  let test: ComponentTestUtility<ProcedureCalibrationTasksComponent>;
  let pageObject: ProcedureCalibrationTasksPageObject;

  describeComponentTests(ProcedureCalibrationTasksComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new ProcedureCalibrationTasksPageObject();
    test.checkElements.and.returnValue(true);

    test.component.tasks = [];
    test.component.procedureTasksId = 'testId';

    test.initializeComponent();
  });
});
