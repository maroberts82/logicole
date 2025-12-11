import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {VerifyProjectComponent} from './verify-project.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcButtonComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ProjectManagementApiService} from '../services/project-management-api.service';
import {ProjectManagementStateService} from '../services/project-management-state.service';
import {DatePipe} from '@angular/common';
import {ProjectManagementApiMockService} from '../services/project-management-api-mock.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {Transition} from '@uirouter/core';
import {PipesModule} from '../../../../pipes/pipes.module';

describe('VerifyProjectComponent', () => {
  let component: VerifyProjectComponent;
  let fixture: ComponentFixture<VerifyProjectComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        LcButtonComponent,
        VerifyProjectComponent
      ],
      providers: [
        DatePipe, LoggerService, ProjectManagementStateService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProjectManagementApiService, useClass: ProjectManagementApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
              return {slepProject: '123'};
            }
          }
        }
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VerifyProjectComponent);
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
