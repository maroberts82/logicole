import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {BuyerCodesComponent} from './buyer-codes.component';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {BuyerService} from '../services/buyer.service';
import {BuyerServiceMock} from '../services/buyer.service.mock';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {HttpTestModule} from '@lc-test-modules';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';

describe('BuyerCodesComponent', () => {
  let component: BuyerCodesComponent;
  let fixture: ComponentFixture<BuyerCodesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule.forRoot(), HttpTestModule.forRoot()],
      declarations: [BuyerCodesComponent],
      providers: [LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: BuyerService, useClass: BuyerServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BuyerCodesComponent);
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
