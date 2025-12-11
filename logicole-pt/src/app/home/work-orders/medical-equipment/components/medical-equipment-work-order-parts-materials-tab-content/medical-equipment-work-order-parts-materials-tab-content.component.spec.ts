import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {OrganizationRef} from '@lc-app-models';
import {AssetRef} from '../../../../asset/asset-management/models/asset-ref.model';
import {MedicalEquipmentLocation} from '../../../../asset/medical-equipment/models/medical-equipment-location.model';
import {MedicalEquipmentGeneralInformation} from '../../../../asset/medical-equipment/models/medical-equipment-general-information.model';
import {WorkflowState} from '../../../../../common-components/lc-workflow/models/workflow-state.model';
import {MedicalEquipmentWorkOrderPartsMaterialsTabContentComponent} from './medical-equipment-work-order-parts-materials-tab-content.component';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {MedicalEquipmentWorkOrderServiceMock} from '../../mocks/medical-equipment-work-order.service.mock';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {WorkOrder} from '../../../models/work-order.model';

describe('MedicalEquipmentWorkOrderPartsMaterialsTabContentComponent', () => {
  let component: MedicalEquipmentWorkOrderPartsMaterialsTabContentComponent;
  let fixture: ComponentFixture<MedicalEquipmentWorkOrderPartsMaterialsTabContentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BrowserAnimationsModule,
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        CommonComponentsModule.forRoot()
      ],
      declarations: [MedicalEquipmentWorkOrderPartsMaterialsTabContentComponent],
      providers: [
        {provide: MedicalEquipmentWorkOrderService, useClass: MedicalEquipmentWorkOrderServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentWorkOrderPartsMaterialsTabContentComponent);
    component = fixture.componentInstance;
    component.workOrder = new WorkOrder({
      customerRef: new OrganizationRef(),
      assetRef: new AssetRef(),
      location: new MedicalEquipmentLocation(),
      generalInformation: new MedicalEquipmentGeneralInformation(),
      workflowState: new WorkflowState()
    } as unknown as WorkOrder);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
