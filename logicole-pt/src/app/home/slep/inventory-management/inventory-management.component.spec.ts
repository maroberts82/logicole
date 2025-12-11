import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {InventoryManagementComponent} from './inventory-management.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {SlepPipesModule} from '../pipes/slep-pipes.module';
import {InventoryManagementApiService} from './services/inventory-management-api.service';
import {InventoryManagementApiMockService} from './services/inventory-management-api-mock.service';
import {SlepApiService} from '../services/slep-api.service';
import {InventoryManagementStateService} from './services/inventory-management-state.service';
import {SlepApiMockService} from '../services/slep-api-mock.service';
import {SiteManagementApiService} from '../site-management/services/site-management-api.service';
import {SiteManagementApiMockService} from '../site-management/services/site-management-api-mock.service';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NgxBootstrapModule} from '../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../../pipes/pipes.module';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('InventoryManagementComponent', () => {
  let component: InventoryManagementComponent;
  let fixture: ComponentFixture<InventoryManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        SlepPipesModule,
        BrowserAnimationsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        InventoryManagementComponent
      ],
      providers: [
        InventoryManagementStateService,
        LoggerService,
        {provide: InventoryManagementApiService, useClass: InventoryManagementApiMockService},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SiteManagementApiService, useClass: SiteManagementApiMockService},
        {provide: SlepApiService, useClass: SlepApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InventoryManagementComponent);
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
