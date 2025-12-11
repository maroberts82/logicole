import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UserRequestIdentificationComponent} from './user-request-identification.component';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {LcDateInputComponent, LcEmailInputComponent, LcTextInputComponent} from '@lc-common-components';
import {UserRequestManagementService} from '../../services/user-request-management.service';
import {UserRequestManagementServiceMock} from '../../services/user-request-management-service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {BsDatepickerConfig, BsDatepickerModule, BsLocaleService} from 'ngx-bootstrap/datepicker';
import {ComponentLoaderFactory} from 'ngx-bootstrap/component-loader';
import {PositioningService} from 'ngx-bootstrap/positioning';

describe('UserRequestIdentificationComponent', () => {
  let component: UserRequestIdentificationComponent;
  let fixture: ComponentFixture<UserRequestIdentificationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BsDatepickerModule,
      ],
      providers: [
        LoggerService, BsDatepickerConfig, BsLocaleService, ComponentLoaderFactory, PositioningService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      declarations: [
        UserRequestIdentificationComponent,
        LcTextInputComponent,
        LcEmailInputComponent,
        LcDateInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UserRequestIdentificationComponent);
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
