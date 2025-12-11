import {TestBed} from '@angular/core/testing';

import {ProcedureTaskCopyComponent} from './procedure-task-copy.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {MaintenanceProcedure, TaskType} from '@lc-maintenance-procedure-models';

class ProcedureTaskCopyPageObject extends BasePageObject<ProcedureTaskCopyComponent> {


}


describe('ProcedureTaskCopyComponent', () => {
  let test: ComponentTestUtility<ProcedureTaskCopyComponent>;
  let pageObject: ProcedureTaskCopyPageObject;

  describeComponentTests(ProcedureTaskCopyComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new ProcedureTaskCopyPageObject();
    test.checkElements.and.returnValue(true);

    test.component.procedureTaskId = 'testId';
    test.component.taskType = TaskType.INSPECTION;
    test.component.maintenanceProcedure = new MaintenanceProcedure();

    test.initializeComponent();
  });
});
