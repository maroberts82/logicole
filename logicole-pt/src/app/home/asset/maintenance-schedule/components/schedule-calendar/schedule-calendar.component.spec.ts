import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ScheduleCalendarComponent} from './schedule-calendar.component';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {MaintenanceScheduleServiceMock} from '../../services/maintenance-schedule.service.mock';
import {MaintenanceScheduleApiService} from '../../services/maintenance-schedule-api.service';
import {MaintenanceScheduleApiServiceMock} from '../../services/maintenance-schedule-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ScheduleCalendarServiceMock} from '../../services/schedule-calendar.service.mock';
import {ScheduleCalendarService} from '../../services/schedule-calendar.service';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('ScheduleCalendarComponent', () => {
  let component: ScheduleCalendarComponent;
  let fixture: ComponentFixture<ScheduleCalendarComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [
        ScheduleCalendarComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: MaintenanceScheduleService, useClass: MaintenanceScheduleServiceMock},
        {provide: MaintenanceScheduleApiService, useClass: MaintenanceScheduleApiServiceMock},
        {provide: ScheduleCalendarService, useClass: ScheduleCalendarServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ScheduleCalendarComponent);
    component = fixture.componentInstance;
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
