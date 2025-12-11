import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderDashboardComponent} from './work-order-dashboard.component';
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
import {WorkOrdersService} from '../../../work-orders/services/work-orders.service';
import {WorkOrdersApiService} from '../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../work-orders/services/work-orders-api.service.mock';
import {WorkOrdersServiceMock} from '../../../work-orders/services/work-orders.service.mock';
import {PipesModule} from '../../../../pipes/pipes.module';

describe('WorkOrderDashboardComponent', () => {
  let component: WorkOrderDashboardComponent;
  let fixture: ComponentFixture<WorkOrderDashboardComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule, CommonComponentsModule, ServicesModule, BrowserAnimationsModule,
        PipesModule.forRoot(),
      ],
      declarations: [WorkOrderDashboardComponent],
      providers: [
        LoggerService, DatePipe,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: DashboardService, useClass: DashboardServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderDashboardComponent);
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
