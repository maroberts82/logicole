import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NavigationTestModule} from '@lc-test-modules';
import {LcElementCheckerDirective} from '../../../directives/lc-element-checker.directive';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcDataWrapperComponent} from '@lc-common-components';
import {UserRequestManagementComponent} from './user-request-management.component';
import {UserRequestApiService} from './services/user-request-api.service';
import {UserRequestApiServiceMock} from './services/user-request-api.service.mock';
import {UserRequestManagementService} from './services/user-request-management.service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {UtilService} from '../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {ProfileService} from '../../../services/core';
import {ProfileServiceMock} from '../../../services/core/profile.service.mock';
import {UserRequestManagementServiceMock} from './services/user-request-management-service.mock';

describe('UserRequestManagementComponent', () => {
  let component: UserRequestManagementComponent;
  let fixture: ComponentFixture<UserRequestManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        NavigationTestModule.forRoot()
      ],
      declarations: [
        UserRequestManagementComponent,
        LcElementCheckerDirective,
        LcButtonComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService, UtilService, DatePipe, CurrencyPipe,
        {provide: ProfileService, useClass: ProfileServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UserRequestApiService, useClass: UserRequestApiServiceMock},
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(UserRequestManagementComponent);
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
