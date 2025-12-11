import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {BulkUpdateProjectLotsComponent} from './bulk-update-project-lots.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {Transition} from '@uirouter/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {ProjectManagementApiService} from '../services/project-management-api.service';
import {DatePipe} from '@angular/common';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {ProjectManagementApiMockService} from '../services/project-management-api-mock.service';
import {ProjectManagementStateService} from '../services/project-management-state.service';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('BulkUpdateProjectLotsComponent', () => {
  let component: BulkUpdateProjectLotsComponent;
  let fixture: ComponentFixture<BulkUpdateProjectLotsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ PipesModule ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      declarations: [ BulkUpdateProjectLotsComponent ],
      providers: [
        LoggerService, ProjectManagementStateService, DatePipe, ProjectManagementApiService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProjectManagementApiService, useClass: ProjectManagementApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: Transition, useValue: { params: function () { return {slepProject: '123'}; }}}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BulkUpdateProjectLotsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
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
});
