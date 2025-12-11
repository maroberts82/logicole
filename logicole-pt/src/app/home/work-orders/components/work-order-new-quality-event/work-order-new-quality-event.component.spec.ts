import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderNewQualityEventComponent} from './work-order-new-quality-event.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule, NgForm} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../directives/directives.module';
import {CurrencyPipe} from '@angular/common';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {LoginService} from '../../../../services/core';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {WorkOrder} from '../../models/work-order.model';
import {WorkflowState} from '../../../../common-components/lc-workflow/models/workflow-state.model';
import {WorkflowStep} from '../../../../common-components/lc-workflow/models/workflow-step.model';
import {PriorityGroupRef} from '../../models/priority-group-ref.model';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {UtilService} from '../../../../services/util.service';

describe('WorkOrderNewQualityEventComponent', () => {
  let component: WorkOrderNewQualityEventComponent;
  let fixture: ComponentFixture<WorkOrderNewQualityEventComponent>;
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
      declarations: [WorkOrderNewQualityEventComponent],
      providers: [
        NgForm,
        LoggerService,
        CurrencyPipe,
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderNewQualityEventComponent);
    component = fixture.componentInstance;
    const workOrder = new WorkOrder();
    workOrder.workflowState = new WorkflowState();
    workOrder.workflowState.currentStep = new WorkflowStep();
    workOrder.workflowState.currentStep.stepEntryDate = new Date();
    workOrder.priorityGroupRef = new PriorityGroupRef();
    component.workOrder = workOrder;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));

});
