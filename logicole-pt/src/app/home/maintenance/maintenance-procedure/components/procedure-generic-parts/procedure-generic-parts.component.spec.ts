import {TestBed} from '@angular/core/testing';

import {ProcedureGenericPartsComponent} from './procedure-generic-parts.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {LoginService} from '@lc-services/*';
import {OrganizationRef} from '@lc-app-models';

class ProcedureGenericPartsPageObject extends BasePageObject<ProcedureGenericPartsComponent> {

}


describe('ProcedureGenericPartsComponent', () => {
  let test: ComponentTestUtility<ProcedureGenericPartsComponent>;
  let pageObject: ProcedureGenericPartsPageObject;

  describeComponentTests(ProcedureGenericPartsComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new ProcedureGenericPartsPageObject();
    test.component.maintenanceProcedure = new MaintenanceProcedure({id: 'testid'} as MaintenanceProcedure);
    test.component.maintenanceProcedure.managedByNodeRef = new OrganizationRef();
    test.component.maintenanceProcedure.managedByNodeRef.id = 'id1';
    spyOn(TestBed.inject(LoginService), 'getCurrentUserProfileNodeRefId').and.returnValue('id1');
    test.initializeComponent();
  });
});
