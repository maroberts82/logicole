import {TestBed} from '@angular/core/testing';

import {ProcedureCalibrationTabContentComponent} from './procedure-calibration-tab-content.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {LoginService} from '@lc-services/*';
import {OrganizationRef} from '@lc-app-models';

class ProcedureCalibrationTabContentPageObject extends BasePageObject<ProcedureCalibrationTabContentComponent> {

}

describe('ProcedureCalibrationTabContentComponent', () => {
  let test: ComponentTestUtility<ProcedureCalibrationTabContentComponent>;
  let pageObject: ProcedureCalibrationTabContentPageObject;

  describeComponentTests(ProcedureCalibrationTabContentComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new ProcedureCalibrationTabContentPageObject();
    test.component.maintenanceProcedure = new MaintenanceProcedure({id: 'testid'} as MaintenanceProcedure);
    test.component.maintenanceProcedure.managedByNodeRef = new OrganizationRef();
    test.component.maintenanceProcedure.managedByNodeRef.id = 'id1';
    spyOn(TestBed.inject(LoginService), 'getCurrentUserProfileNodeRefId').and.returnValue('id1');
    test.initializeComponent();
  });
});
