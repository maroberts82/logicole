import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewNonAssetScheduleComponent} from './new-non-asset-schedule.component';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {MaintenanceScheduleApiService} from '../../services/maintenance-schedule-api.service';
import {MaintenanceScheduleApiServiceMock} from '../../services/maintenance-schedule-api.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {LoggerService, NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {MaintenanceScheduleServiceMock} from '../../services/maintenance-schedule.service.mock';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../../directives/directives.module';

describe('NewNonAssetScheduleComponent', () => {
  let component: NewNonAssetScheduleComponent;
  let fixture: ComponentFixture<NewNonAssetScheduleComponent>;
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
        NewNonAssetScheduleComponent
      ],
      providers: [
        CurrencyPipe, DatePipe,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: MaintenanceScheduleApiService, useClass: MaintenanceScheduleApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: MaintenanceScheduleService, useClass: MaintenanceScheduleServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NewNonAssetScheduleComponent);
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
        logger.error(`${error}`);
      });
  }));
});
