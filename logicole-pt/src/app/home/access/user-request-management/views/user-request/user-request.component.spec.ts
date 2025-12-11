import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NavigationTestModule} from '@lc-test-modules';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {LoggerService} from '@lc-logger-service';
import {UserRequestComponent} from './user-request.component';
import {UserRequestApiService} from '../../services/user-request-api.service';
import {UserRequestApiServiceMock} from '../../services/user-request-api.service.mock';
import {UserRequestManagementService} from '../../services/user-request-management.service';
import {UserRequestManagementServiceMock} from '../../services/user-request-management-service.mock';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {FormsModule} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {LcTextInputComponent} from '@lc-common-components';
import {UserRequestRequirementsService} from '../../services/user-request-requirements.service';
import {ProfileManagementService} from '../../../profile-management/services/profile-management.service';
import {ProfileManagementServiceMock} from '../../../profile-management/services/profile-management-service.mock';
import {OrganizationServiceMock} from '../../../../organization/services/organization.service.mock';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('UserRequestComponent', () => {
  let component: UserRequestComponent;
  let fixture: ComponentFixture<UserRequestComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        NavigationTestModule.forRoot()
      ],
      declarations: [
        UserRequestComponent,
        LcElementCheckerDirective,
        LcTextInputComponent
      ],
      providers: [
        LoggerService, CurrencyPipe, DatePipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: ProfileManagementService, useClass: ProfileManagementServiceMock},
        {provide: UserRequestApiService, useClass: UserRequestApiServiceMock},
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock},
        UserRequestRequirementsService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(UserRequestComponent);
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
