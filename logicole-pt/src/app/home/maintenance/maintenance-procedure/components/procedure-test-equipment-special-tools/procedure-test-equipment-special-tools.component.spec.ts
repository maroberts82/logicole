import {TestBed} from '@angular/core/testing';

import {ProcedureTestEquipmentSpecialToolsComponent} from './procedure-test-equipment-special-tools.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {LoginService} from '@lc-services/*';
import {OrganizationRef} from '@lc-app-models';

class ProcedureTestEquipmentSpecialToolsPageObject extends BasePageObject<ProcedureTestEquipmentSpecialToolsComponent> {
  public getAddButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#addNewTestEquipmentSpecialTool');
  }
}

describe('ProcedureTestEquipmentSpecialToolsComponent', () => {
  let test: ComponentTestUtility<ProcedureTestEquipmentSpecialToolsComponent>;
  let pageObject: ProcedureTestEquipmentSpecialToolsPageObject;
  let maintenanceProcedureApiService: MaintenanceProcedureApiService;

  describeComponentTests(ProcedureTestEquipmentSpecialToolsComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new ProcedureTestEquipmentSpecialToolsPageObject();
    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);
    test.checkElements.and.returnValue(true);
    test.component.maintenanceProcedure = new MaintenanceProcedure({id: 'testid'} as MaintenanceProcedure);
    test.component.maintenanceProcedure.managedByNodeRef = new OrganizationRef();
    test.component.maintenanceProcedure.managedByNodeRef.id = 'id1';
    spyOn(TestBed.inject(LoginService), 'getCurrentUserProfileNodeRefId').and.returnValue('id1');
    test.initializeComponent();
  });
});
