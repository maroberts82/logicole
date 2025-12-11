import {TestBed} from '@angular/core/testing';

import {ProcedurePmTabContentComponent} from './procedure-pm-tab-content.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {LoginService} from '@lc-services/*';
import {OrganizationRef} from '@lc-app-models';

class ProcedurePmTabContentPageObject extends BasePageObject<ProcedurePmTabContentComponent> {


}


describe('ProcedurePmTabContentComponent', () => {
  let test: ComponentTestUtility<ProcedurePmTabContentComponent>;
  let pageObject: ProcedurePmTabContentPageObject;

  describeComponentTests(ProcedurePmTabContentComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new ProcedurePmTabContentPageObject();
    test.checkElements.and.returnValue(true);

    test.component.maintenanceProcedure = new MaintenanceProcedure({id: 'testid'} as MaintenanceProcedure);
    test.component.maintenanceProcedure.managedByNodeRef = new OrganizationRef();
    test.component.maintenanceProcedure.managedByNodeRef.id = 'id1';
    spyOn(TestBed.inject(LoginService), 'getCurrentUserProfileNodeRefId').and.returnValue('id1');
    test.initializeComponent();
  });
});
