import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderScheduleComponent} from './work-order-schedule.component';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LoggerService} from '@lc-logger-service';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {MaintenanceScheduleServiceMock} from '../../services/maintenance-schedule.service.mock';
import {MaintenanceScheduleApiService} from '../../services/maintenance-schedule-api.service';
import {MaintenanceScheduleApiServiceMock} from '../../services/maintenance-schedule-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationService, StateNavigationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {Calendar} from '../../models/calendar.model';
import {Schedule} from '../../models/schedule.model';
import {ScheduleCalendarService} from '../../services/schedule-calendar.service';
import {ScheduleCalendarServiceMock} from '../../services/schedule-calendar.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {FormsModule} from '@angular/forms';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';

describe('WorkOrderScheduleComponent', () => {
  let component: WorkOrderScheduleComponent;
  let fixture: ComponentFixture<WorkOrderScheduleComponent>;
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
      declarations: [
        WorkOrderScheduleComponent
      ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: MaintenanceScheduleService, useClass: MaintenanceScheduleServiceMock},
        {provide: MaintenanceScheduleApiService, useClass: MaintenanceScheduleApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ScheduleCalendarService, useClass: ScheduleCalendarServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderScheduleComponent);
    component = fixture.componentInstance;
    component.calendar = new Calendar();
    component.schedule = new Schedule();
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
        loggerService.error(`${error}`);
      });
  }));
});
