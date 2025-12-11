import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderImpactsComponent} from './work-order-impacts.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {NotificationService, StateNavigationService} from '../../../../services/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../directives/directives.module';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {DatePipe} from '@angular/common';
import {WorkOrder} from '../../models/work-order.model';

describe('WorkOrderImpactsComponent', () => {
  let component: WorkOrderImpactsComponent;
  let fixture: ComponentFixture<WorkOrderImpactsComponent>;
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
        WorkOrderImpactsComponent
      ],
      providers: [
        LoggerService, DmlesDatePipe, DatePipe,
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderImpactsComponent);
    component = fixture.componentInstance;
    component.workOrder = new WorkOrder();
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
