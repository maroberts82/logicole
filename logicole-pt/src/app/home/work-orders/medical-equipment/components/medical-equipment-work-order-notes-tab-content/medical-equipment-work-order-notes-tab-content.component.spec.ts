import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MedicalEquipmentWorkOrderNotesTabContentComponent} from './medical-equipment-work-order-notes-tab-content.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {MedicalEquipmentWorkOrderServiceMock} from '../../mocks/medical-equipment-work-order.service.mock';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {WorkOrder} from '../../../models/work-order.model';

describe('MedicalEquipmentWorkOrderNotesTabContentComponent', () => {
  let component: MedicalEquipmentWorkOrderNotesTabContentComponent;
  let fixture: ComponentFixture<MedicalEquipmentWorkOrderNotesTabContentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
      ],
      declarations: [MedicalEquipmentWorkOrderNotesTabContentComponent],
      providers: [
        {provide: MedicalEquipmentWorkOrderService, useClass: MedicalEquipmentWorkOrderServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentWorkOrderNotesTabContentComponent);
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
