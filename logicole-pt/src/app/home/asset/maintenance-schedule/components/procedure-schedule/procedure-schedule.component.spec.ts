import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {CommonComponentsModule} from '@lc-common-components';
import {ProcedureScheduleComponent} from './procedure-schedule.component';
import {FormsModule} from '@angular/forms';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {MaintenanceScheduleServiceMock} from '../../services/maintenance-schedule.service.mock';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {MaintenanceProcedureServiceMock} from '../../../maintenance-procedures/services/maintenance-procedure-service.mock';
import {MaintenanceProcedureService} from '../../../maintenance-procedures/services/maintenance-procedure.service';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {MaintenanceProceduresApiService} from '../../../maintenance-procedures/services/maintenance-procedures-api.service';
import {MaintenanceProceduresApiServiceMock} from '../../../maintenance-procedures/services/maintenance-procedures-api.service.mock';
import {MaintenanceScheduleApiService} from '../../services/maintenance-schedule-api.service';
import {MaintenanceScheduleApiServiceMock} from '../../services/maintenance-schedule-api.service.mock';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {Calendar} from '../../models/calendar.model';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {BusinessContactsApiService} from '../../../../utilities/business-contacts/services/business-contacts-api-service';
import {BusinessContactsApiServiceMock} from '../../../../utilities/business-contacts/services/business-contacts-api-service.mock';

describe('ProcedureScheduleComponent', () => {
  let component: ProcedureScheduleComponent;
  let fixture: ComponentFixture<ProcedureScheduleComponent>;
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
        ProcedureScheduleComponent
      ],
      providers: [
        LoggerService, DatePipe, CurrencyPipe,
        {provide: MaintenanceProcedureService, useClass: MaintenanceProcedureServiceMock},
        {provide: MaintenanceProceduresApiService, useClass: MaintenanceProceduresApiServiceMock},
        {provide: MaintenanceScheduleService, useClass: MaintenanceScheduleServiceMock},
        {provide: MaintenanceScheduleApiService, useClass: MaintenanceScheduleApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: BusinessContactsApiService, useClass: BusinessContactsApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcedureScheduleComponent);
    component = fixture.componentInstance;
    component.calendar = new Calendar();
    component.index = 0;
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
