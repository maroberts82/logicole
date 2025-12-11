import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderCostAssignmentComponent} from './work-order-cost-assignment.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CommonComponentsModule, LcDataWrapperComponent} from '@lc-common-components';

import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../pipes/pipes.module';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {FormsModule} from '@angular/forms';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CurrencyPipe} from '@angular/common';
import {WorkOrderAssignmentComponent} from '../work-order-assignment/work-order-assignment.component';
import {WorkOrderAssignmentActualCostsComponent} from '../work-order-assignment-actual-costs/work-order-assignment-actual-costs.component';
import {WorkOrderAssignmentEstimatedCostsComponent} from '../work-order-assignment-estimated-costs/work-order-assignment-estimated-costs.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {DirectivesModule} from '../../../../directives/directives.module';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {WorkOrder} from '../../models/work-order.model';

describe('WorkOrderCostAssignmentComponent', () => {
  let component: WorkOrderCostAssignmentComponent;
  let fixture: ComponentFixture<WorkOrderCostAssignmentComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule
      ],
      declarations: [
        WorkOrderCostAssignmentComponent,
        WorkOrderAssignmentComponent,
        WorkOrderAssignmentActualCostsComponent,
        WorkOrderAssignmentEstimatedCostsComponent
      ],
      providers: [
        LoggerService,
        CurrencyPipe,
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderCostAssignmentComponent);
    component = fixture.componentInstance;
    component.workOrder = new WorkOrder();
    component.assignmentsDataWrapper = TestBed.createComponent(LcDataWrapperComponent).componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));

});
