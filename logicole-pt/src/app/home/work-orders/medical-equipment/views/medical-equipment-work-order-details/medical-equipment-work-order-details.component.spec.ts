import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MedicalEquipmentWorkOrderDetailsComponent} from './medical-equipment-work-order-details.component';
import {LoggerService} from '@lc-logger-service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {MedicalEquipmentWorkOrderApiServiceMock} from '../../mocks/medical-equipment-work-order-api.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {Transition} from '@uirouter/core';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CoreWorkOrdersModule} from '../../../core-work-orders/core-work-orders.module';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {MedicalEquipmentWorkOrderServiceMock} from '../../mocks/medical-equipment-work-order.service.mock';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {MedicalEquipmentWorkOrderApiService} from '../../services/medical-equipment-work-order-api.service';

describe('MedicalEquipmentWorkOrderDetailsComponent', () => {
  let component: MedicalEquipmentWorkOrderDetailsComponent;
  let fixture: ComponentFixture<MedicalEquipmentWorkOrderDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BrowserAnimationsModule,
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        CoreWorkOrdersModule
      ],
      declarations: [
        MedicalEquipmentWorkOrderDetailsComponent
      ],
      providers: [
        {provide: MedicalEquipmentWorkOrderService, useClass: MedicalEquipmentWorkOrderServiceMock},
        {provide: MedicalEquipmentWorkOrderApiService, useClass: MedicalEquipmentWorkOrderApiServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
              return {
                id: 1
              };
            }
          }
        }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentWorkOrderDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
