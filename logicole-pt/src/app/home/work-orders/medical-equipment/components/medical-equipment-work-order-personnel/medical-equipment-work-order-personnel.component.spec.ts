import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MedicalEquipmentWorkOrderPersonnelComponent} from './medical-equipment-work-order-personnel.component';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {MedicalEquipmentWorkOrderServiceMock} from '../../mocks/medical-equipment-work-order.service.mock';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {MedicalEquipmentWorkOrderApiServiceMock} from '../../mocks/medical-equipment-work-order-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';

describe('MedicalEquipmentWorkOrderPersonnelComponent', () => {
  let component: MedicalEquipmentWorkOrderPersonnelComponent;
  let fixture: ComponentFixture<MedicalEquipmentWorkOrderPersonnelComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        DirectivesModule,
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [MedicalEquipmentWorkOrderPersonnelComponent],
      providers: [
        {provide: MedicalEquipmentWorkOrderService, useClass: MedicalEquipmentWorkOrderServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentWorkOrderPersonnelComponent);
    component = fixture.componentInstance;
    component.workOrder = MedicalEquipmentWorkOrderApiServiceMock.mockWorkOrders[0];
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
