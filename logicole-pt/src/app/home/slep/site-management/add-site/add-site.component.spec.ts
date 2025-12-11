import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AddSiteComponent} from './add-site.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CurrencyPipe} from '@angular/common';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {LcButtonComponent, LcEmailInputComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {SiteManagementApiService} from '../services/site-management-api.service';
import {SlepApiService} from '../../services/slep-api.service';
import {SiteManagementStateService} from '../services/site-management-state.service';
import {UtilService} from '../../../../services/util.service';
import {SlepApiMockService} from '../../services/slep-api-mock.service';
import {SiteManagementApiMockService} from '../services/site-management-api-mock.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('AddSiteComponent', () => {
  let component: AddSiteComponent;
  let fixture: ComponentFixture<AddSiteComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        AddSiteComponent,
        LcButtonComponent,
        LcEmailInputComponent,
        LcSelectInputComponent,
        LcTextInputComponent
      ],
      providers: [
        CurrencyPipe,
        LoggerService,
        SiteManagementStateService,
        UtilService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SiteManagementApiService, useClass: SiteManagementApiMockService},
        {provide: SlepApiService, useClass: SlepApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddSiteComponent);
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
