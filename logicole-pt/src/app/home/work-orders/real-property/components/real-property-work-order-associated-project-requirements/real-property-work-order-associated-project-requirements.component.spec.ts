import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RealPropertyWorkOrderAssociatedProjectRequirementsComponent} from './real-property-work-order-associated-project-requirements.component';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CoreWorkOrdersModule} from '../../../core-work-orders/core-work-orders.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {WorkOrdersApiServiceMock} from '../../../services/work-orders-api.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {WorkOrdersApiService} from '../../../services/work-orders-api.service';
import {WorkOrder} from '../../../models/work-order.model';

describe('RealPropertyWorkOrderAssociatedProjectRequirementsComponent', () => {
  let component: RealPropertyWorkOrderAssociatedProjectRequirementsComponent;
  let fixture: ComponentFixture<RealPropertyWorkOrderAssociatedProjectRequirementsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        CoreWorkOrdersModule
      ],
      declarations: [RealPropertyWorkOrderAssociatedProjectRequirementsComponent],
      providers: [
        LoggerService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RealPropertyWorkOrderAssociatedProjectRequirementsComponent);
    component = fixture.componentInstance;
    component.workOrder = new WorkOrder();
    component.workOrder.id = '1';
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
