import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderTagsComponent} from './work-order-tags.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {LcElementCheckerDirective} from '../../../../directives/lc-element-checker.directive';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {UtilService} from '../../../../services/util.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {TagManagementApiService} from '../../../utilities/tag-management/services/tag-management-api.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {NomenclatureDetailsService} from '../../../asset/classification/nomenclature/services/nomenclature-details.service';
import {TagManagementApiServiceMock} from '../../../utilities/tag-management/services/tag-management-api.service.mock';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {NomenclatureDetailsServiceMock} from '../../../asset/classification/nomenclature/services/nomenclature-details.service.mock';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {WorkOrder} from '../../models/work-order.model';

describe('WorkOrderTagsComponent', () => {
  let component: WorkOrderTagsComponent;
  let fixture: ComponentFixture<WorkOrderTagsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        WorkOrderTagsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        CurrencyPipe,
        DatePipe,
        LoggerService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: TagManagementApiService, useClass: TagManagementApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock}
      ],
      schemas: [
        CUSTOM_ELEMENTS_SCHEMA
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderTagsComponent);
    component = fixture.componentInstance;
    component.workOrder = new WorkOrder();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
