import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AddLotsToExistingProjectComponent} from './add-lots-to-existing-project.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ProjectManagementApiService} from '../../services/project-management-api.service';
import {ProjectManagementApiMockService} from '../../services/project-management-api-mock.service';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {Transition} from '@uirouter/core';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ProjectManagementStateService} from '../../services/project-management-state.service';
import {DatePipe} from '@angular/common';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';

describe('AddLotsToExistingProjectComponent', () => {
  let component: AddLotsToExistingProjectComponent;
  let fixture: ComponentFixture<AddLotsToExistingProjectComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule,
        ReactiveFormsModule,
        NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(),
        ToastrModule.forRoot()
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      declarations: [ AddLotsToExistingProjectComponent ],
      providers: [
        LoggerService, ProjectManagementStateService, DatePipe,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProjectManagementApiService, useClass: ProjectManagementApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: Transition, useValue: { params: function () { return {slepProject: '123'}; }}}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddLotsToExistingProjectComponent);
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
