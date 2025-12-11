import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CoreWorkOrdersModule} from '../../../core-work-orders/core-work-orders.module';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {RealPropertyWorkOrderHeaderComponent} from './real-property-work-order-header.component';
import {WorkOrdersApiServiceMock} from '../../../services/work-orders-api.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {WorkOrdersServiceMock} from '../../../services/work-orders.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {PermissionService} from '../../../../../services/permission.service';
import {WorkOrdersService} from '../../../services/work-orders.service';
import {WorkOrdersApiService} from '../../../services/work-orders-api.service';
import {NotificationService} from '../../../../../services/core';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {WorkOrder} from '../../../models/work-order.model';
import {WorkflowStep} from '../../../../../common-components/lc-workflow/models/workflow-step.model';

describe('RealPropertyWorkOrderHeaderComponent', () => {
  let component: RealPropertyWorkOrderHeaderComponent;
  let fixture: ComponentFixture<RealPropertyWorkOrderHeaderComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        CoreWorkOrdersModule,
        PipesModule
      ],
      declarations: [RealPropertyWorkOrderHeaderComponent],
      providers: [
        LoggerService,
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RealPropertyWorkOrderHeaderComponent);
    component = fixture.componentInstance;
    component.workOrder = new WorkOrder();
    component.workOrder.workflowState.workflowStepHistories = [];
    component.workOrder.workflowState.currentStep = new WorkflowStep();
    component.workOrder.workflowState.currentStep.name = 'Test';
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
