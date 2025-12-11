import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

import {UserRequestParticipantsListComponent} from './user-request-participants-list.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {NavigationTestModule} from '@lc-test-modules';
import {UserRequestManagementService} from '../../services/user-request-management.service';
import {UserRequestApiService} from '../../services/user-request-api.service';
import {UserRequestApiServiceMock} from '../../services/user-request-api.service.mock';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService, ProfileService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {ProfileServiceMock} from '../../../../../services/core/profile.service.mock';
import {UserRequestRequirementsService} from '../../services/user-request-requirements.service';

describe('UserRequestParticipantsListComponent', () => {
  let component: UserRequestParticipantsListComponent;
  let fixture: ComponentFixture<UserRequestParticipantsListComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        NavigationTestModule.forRoot()
      ],
      declarations: [
        UserRequestParticipantsListComponent,
      ],
      providers: [
        LoggerService, UtilService, CurrencyPipe, UserRequestManagementService, DatePipe,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProfileService, useClass: ProfileServiceMock},
        {provide: UserRequestApiService, useClass: UserRequestApiServiceMock},
        UserRequestRequirementsService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(UserRequestParticipantsListComponent);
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
