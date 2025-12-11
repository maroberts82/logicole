import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {FundingNodeAddEditComponent} from './funding-node-add-edit.component';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FinanceAdminService} from '../services/finance-admin.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NavigationTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {FinanceAdminServiceMock} from '../services/finance-admin.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {Transition} from '@uirouter/core';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {UtilService} from '../../../services/util.service';
import {FinanceAdminApiServiceMock} from '../services/finance-admin-api.service.mock';

describe('FundingNodeAddEditComponent', () => {
  let component: FundingNodeAddEditComponent;
  let fixture: ComponentFixture<FundingNodeAddEditComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        NavigationTestModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [FundingNodeAddEditComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: FinanceAdminApiService, useClass: FinanceAdminApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: Transition, useValue: {params: function () {}}},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FundingNodeAddEditComponent);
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
          logger.error(`${error}`);
        });
    }));
  });
});
