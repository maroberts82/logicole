import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderDetailHeaderComponent} from './work-order-detail-header.component';
import {LoggerService} from '@lc-logger-service';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {LoginService, NotificationService, StateNavigationService} from '../../../../services/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {DirectivesModule} from '../../../../directives/directives.module';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {WorkOrder} from '../../models/work-order.model';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {WorkflowState} from '../../../../common-components/lc-workflow/models/workflow-state.model';
import {WorkflowStep} from '../../../../common-components/lc-workflow/models/workflow-step.model';
import {PriorityGroupRef} from '../../models/priority-group-ref.model';

describe('WorkOrderDetailHeaderComponent', () => {
  let component: WorkOrderDetailHeaderComponent;
  let fixture: ComponentFixture<WorkOrderDetailHeaderComponent>;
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
      declarations: [WorkOrderDetailHeaderComponent],
      providers: [
        LoggerService,
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderDetailHeaderComponent);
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
    runA11yTests(fixture.nativeElement, logger);
  }));
});
