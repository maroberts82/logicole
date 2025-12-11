import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {LoggerService} from '@lc-logger-service';
import {MedicalEquipmentWorkOrderAttachmentsTabContentComponent} from './medical-equipment-work-order-attachments-tab-content.component';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {MedicalEquipmentWorkOrderServiceMock} from '../../mocks/medical-equipment-work-order.service.mock';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {WorkOrder} from '../../../models/work-order.model';

describe('MedicalEquipmentWorkOrderAttachmentsTabContentComponent', () => {
  let component: MedicalEquipmentWorkOrderAttachmentsTabContentComponent;
  let fixture: ComponentFixture<MedicalEquipmentWorkOrderAttachmentsTabContentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot()
      ],
      declarations: [MedicalEquipmentWorkOrderAttachmentsTabContentComponent],
      providers: [
        {provide: MedicalEquipmentWorkOrderService, useClass: MedicalEquipmentWorkOrderServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentWorkOrderAttachmentsTabContentComponent);
    component = fixture.componentInstance;
    component.workOrder = new WorkOrder();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
