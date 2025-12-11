import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {InvAuditComponent} from './inv-audit.component';
import {InvAuditsService} from './services/inv-audits.service';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvAuditApiService} from './services/inv-audit-api.service';
import {InventoryService} from '../services/inventory.service';
import {InventoryApiService} from '../services/inventory-api.service';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {InventoryApiServiceMock} from '../services/inventory-api.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {InvAuditApiServiceMock} from './services/inv-audit-api.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HttpTestModule} from '@lc-test-modules';

describe('InvAuditComponent', () => {
  let component: InvAuditComponent;
  let fixture: ComponentFixture<InvAuditComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [PipesModule, CommonComponentsModule, HttpTestModule.forRoot(), BrowserAnimationsModule],
      declarations: [InvAuditComponent],
      providers: [LoggerService, InvAuditsService,
        InventoryService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: InvAuditApiService, useClass: InvAuditApiServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditComponent);
    component = fixture.componentInstance;
    component.inventoryAuditWrapperComponent.recordCount = 10;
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
          logger.error(`${error}`);
        });
    }));
  });

});
