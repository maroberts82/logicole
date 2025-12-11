import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {NavigationTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FinanceAdminService} from '../services/finance-admin.service';
import {FundingSourceContinuationComponent} from './funding-source-continuation.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {FinanceAdminServiceMock} from '../services/finance-admin.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {DmlesTitleCasePipe} from '../../../pipes/dmles-title-case.pipe';
import {FormsModule} from '@angular/forms';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {FinanceAdminApiServiceMock} from '../services/finance-admin-api.service.mock';

describe('FundingSourceContinuationComponent', () => {
  let component: FundingSourceContinuationComponent;
  let fixture: ComponentFixture<FundingSourceContinuationComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BsDatepickerModule.forRoot(),
        NavigationTestModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [FundingSourceContinuationComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: FinanceAdminApiService, useClass: FinanceAdminApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        DmlesTitleCasePipe
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FundingSourceContinuationComponent);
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
