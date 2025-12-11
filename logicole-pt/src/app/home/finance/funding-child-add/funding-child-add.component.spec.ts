import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {FundingChildAddComponent} from './funding-child-add.component';
import {NavigationTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FinanceAdminService} from '../services/finance-admin.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FinanceAdminServiceMock} from '../services/finance-admin.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FinanceAdminApiServiceMock} from '../services/finance-admin-api.service.mock';
import {Transition} from '@uirouter/core';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';

describe('FundingChildAddComponent', () => {
  let component: FundingChildAddComponent;
  let fixture: ComponentFixture<FundingChildAddComponent>;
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
      declarations: [FundingChildAddComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: FinanceAdminApiService, useClass: FinanceAdminApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: Transition, useValue: {params: function () {}}},
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FundingChildAddComponent);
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
