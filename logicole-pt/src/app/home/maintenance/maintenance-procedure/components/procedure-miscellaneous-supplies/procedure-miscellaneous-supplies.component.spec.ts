import {TestBed} from '@angular/core/testing';

import {ProcedureMiscellaneousSuppliesComponent} from './procedure-miscellaneous-supplies.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {LoginService} from '@lc-services/*';
import {OrganizationRef} from '@lc-app-models';

class ProcedureMiscellaneousSuppliesPageObject extends BasePageObject<ProcedureMiscellaneousSuppliesComponent> {


}


describe('ProcedureMiscellaneousSuppliesComponent', () => {
  let test: ComponentTestUtility<ProcedureMiscellaneousSuppliesComponent>;
  let pageObject: ProcedureMiscellaneousSuppliesPageObject;

  describeComponentTests(ProcedureMiscellaneousSuppliesComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new ProcedureMiscellaneousSuppliesPageObject();
    test.checkElements.and.returnValue(true);

    test.component.maintenanceProcedure = new MaintenanceProcedure({id: 'testid'} as MaintenanceProcedure);
    test.component.maintenanceProcedure.managedByNodeRef = new OrganizationRef();
    test.component.maintenanceProcedure.managedByNodeRef.id = 'id1';
    spyOn(TestBed.inject(LoginService), 'getCurrentUserProfileNodeRefId').and.returnValue('id1');
    test.initializeComponent();
  });
});
