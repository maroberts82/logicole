import {TestBed} from '@angular/core/testing';

import {ProcedureTasksComponent} from './procedure-tasks.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';

class ProcedureTasksPageObject extends BasePageObject<ProcedureTasksComponent> {


}


describe('ProcedureTasksComponent', () => {
  let test: ComponentTestUtility<ProcedureTasksComponent>;
  let pageObject: ProcedureTasksPageObject;

  describeComponentTests(ProcedureTasksComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new ProcedureTasksPageObject();
    test.checkElements.and.returnValue(true);

    test.component.tasks = [];
    test.component.procedureTasksId = 'testId';

    test.initializeComponent();
  });
});
