import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProcedureScheduleDetailComponent} from './procedure-schedule-detail.component';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {MaintenanceScheduleServiceMock} from '../../services/maintenance-schedule.service.mock';
import {MaintenanceScheduleApiService} from '../../services/maintenance-schedule-api.service';
import {MaintenanceScheduleApiServiceMock} from '../../services/maintenance-schedule-api.service.mock';
import {StateNavigationService} from '../../../../../services/core';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {AssetService} from '../../../asset-management/services/asset.service';
import {AssetServiceMock} from '../../../asset-management/services/asset.service.mock';
import {Transition} from '@uirouter/core';
import {DirectivesModule} from '../../../../../directives/directives.module';

describe('ProcedureScheduleDetailComponent', () => {
  let component: ProcedureScheduleDetailComponent;
  let fixture: ComponentFixture<ProcedureScheduleDetailComponent>;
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
        ProcedureScheduleDetailComponent
      ],
      providers: [
        LoggerService,
        {provide: AssetService, useClass: AssetServiceMock},
        {provide: MaintenanceScheduleService, useClass: MaintenanceScheduleServiceMock},
        {provide: MaintenanceScheduleApiService, useClass: MaintenanceScheduleApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcedureScheduleDetailComponent);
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
