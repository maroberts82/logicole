import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderAssignmentProrateActualCostComponent} from './work-order-assignment-prorate-actual-cost.component';
import {LoggerService} from '@lc-logger-service';
import {CurrencyPipe} from '@angular/common';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {NotificationService} from '../../../../services/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../directives/directives.module';
import {ActualCost} from '../../models/actual-cost.model';
import {WorkOrder} from '../../models/work-order.model';

describe('WorkOrderAssignmentProrateActualCostComponent', () => {
  let component: WorkOrderAssignmentProrateActualCostComponent;
  let fixture: ComponentFixture<WorkOrderAssignmentProrateActualCostComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule
      ],
      declarations: [WorkOrderAssignmentProrateActualCostComponent],
      providers: [
        LoggerService,
        CurrencyPipe,
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderAssignmentProrateActualCostComponent);
    component = fixture.componentInstance;
    component.workOrder = new WorkOrder();
    component.assignmentId = '1';
    component.costToProrate = new ActualCost();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));

});
