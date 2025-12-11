import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LotManagementComponent} from './lot-management.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LotManagementStateService} from './services/lot-management-state.service';
import {LotManagementApiMockService} from './services/lot-management-api-mock.service';
import {LotManagementApiService} from './services/lot-management-api.service';
import {SlepApiMockService} from '../services/slep-api-mock.service';
import {SlepApiService} from '../services/slep-api.service';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {PipesModule} from '../../../pipes/pipes.module';

describe('LotManagementComponent', () => {
  let component: LotManagementComponent;
  let fixture: ComponentFixture<LotManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ PipesModule.forRoot() ],
      declarations: [ LotManagementComponent ],
      providers: [
        LoggerService, LotManagementStateService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LotManagementApiService, useClass: LotManagementApiMockService},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SlepApiService, useClass: SlepApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LotManagementComponent);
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
