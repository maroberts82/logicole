import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {TestBed} from '@angular/core/testing';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {ProcedureInspectionTabContentComponent} from './procedure-inspection-tab-content.component';
import {LoginService} from '@lc-services/*';
import {OrganizationRef} from '@lc-app-models';

class ProcedureInspectionTasksPageObject extends BasePageObject<ProcedureInspectionTabContentComponent> {

}


describe('ProcedureInspectionTabContentComponent', () => {
  let test: ComponentTestUtility<ProcedureInspectionTabContentComponent>;
  let pageObject: ProcedureInspectionTasksPageObject;

  describeComponentTests(ProcedureInspectionTabContentComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new ProcedureInspectionTasksPageObject();
    test.component.maintenanceProcedure = new MaintenanceProcedure({id: 'testid'} as MaintenanceProcedure);
    test.component.maintenanceProcedure.managedByNodeRef = new OrganizationRef();
    test.component.maintenanceProcedure.managedByNodeRef.id = 'id1';
    spyOn(TestBed.inject(LoginService), 'getCurrentUserProfileNodeRefId').and.returnValue('id1');
    test.initializeComponent();
  });
});
