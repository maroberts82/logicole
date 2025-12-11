import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MedicalEquipmentWorkOrderDashboardComponent} from './medical-equipment-work-order-dashboard.component';
import {LoggerService} from '@lc-logger-service';
import {CommonModule, DatePipe} from '@angular/common';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../services/services.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {StateNavigationService} from '../../../../services/core';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {DashboardService} from '../../services/dashboard.service';
import {DashboardServiceMock} from '../../services/dashboard.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {PipesModule} from '../../../../pipes/pipes.module';
import {MedicalEquipmentWorkOrderApiService} from '../../../work-orders/medical-equipment/services/medical-equipment-work-order-api.service';
import {MedicalEquipmentWorkOrderApiServiceMock} from '../../../work-orders/medical-equipment/mocks/medical-equipment-work-order-api.service.mock';
import {MedicalEquipmentWorkOrderService} from '../../../work-orders/medical-equipment/services/medical-equipment-work-order.service';
import {MedicalEquipmentWorkOrderServiceMock} from '../../../work-orders/medical-equipment/mocks/medical-equipment-work-order.service.mock';

describe('MedicalEquipmentWorkOrderDashboardComponent', () => {
  let component: MedicalEquipmentWorkOrderDashboardComponent;
  let fixture: ComponentFixture<MedicalEquipmentWorkOrderDashboardComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule, CommonComponentsModule, ServicesModule, BrowserAnimationsModule,
        PipesModule.forRoot(),
      ],
      declarations: [MedicalEquipmentWorkOrderDashboardComponent],
      providers: [
        LoggerService, DatePipe,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: DashboardService, useClass: DashboardServiceMock},
        {provide: MedicalEquipmentWorkOrderApiService, useClass: MedicalEquipmentWorkOrderApiServiceMock},
        {provide: MedicalEquipmentWorkOrderService, useClass: MedicalEquipmentWorkOrderServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentWorkOrderDashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          // Expected to be 1 because we have <ul> here, but <li>s in an inner component
          expect(results.violations.length).toBe(1, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });

});
