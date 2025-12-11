import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderManageComponent} from './work-order-manage.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {WorkOrderCommentsComponent} from '../work-order-comments/work-order-comments.component';
import {WorkOrderImpactsComponent} from '../work-order-impacts/work-order-impacts.component';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../directives/directives.module';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {LoginService, NotificationService, StateNavigationService} from '../../../../services/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {RequirementsService} from '../../../real-property/services/requirements.service';
import {RequirementServiceMock} from '../../../real-property/services/requirements.service.mock';
import {RequirementsApiServiceMock} from '../../../real-property/services/requirements-api.service.mock';
import {RequirementsApiService} from '../../../real-property/services/requirements-api.service';
import {WorkOrder} from '../../models/work-order.model';
import {WorkflowState} from '../../../../common-components/lc-workflow/models/workflow-state.model';
import {WorkflowStep} from '../../../../common-components/lc-workflow/models/workflow-step.model';
import {PriorityGroupRef} from '../../models/priority-group-ref.model';
import {MaximoEventHistory} from '../../models/maximo-event-history.model';

describe('WorkOrderManageComponent', () => {
  let component: WorkOrderManageComponent;
  let fixture: ComponentFixture<WorkOrderManageComponent>;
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
        WorkOrderManageComponent,
        WorkOrderImpactsComponent,
        WorkOrderCommentsComponent
      ],
      providers: [
        LoggerService,
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: RequirementsApiService, useClass: RequirementsApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderManageComponent);
    component = fixture.componentInstance;
    const workOrder = new WorkOrder();
    workOrder.workflowState = new WorkflowState();
    workOrder.workflowState.currentStep = new WorkflowStep();
    workOrder.workflowState.currentStep.stepEntryDate = new Date();
    workOrder.priorityGroupRef = new PriorityGroupRef();
    const maximoHistory = new MaximoEventHistory();
    maximoHistory.process = 'test';
    workOrder.maximoEventHistories = [maximoHistory];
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
