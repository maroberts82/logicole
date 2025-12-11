import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {FundingSourceSearchComponent} from './funding-source-search.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../pipes/pipes.module';
import {FinanceAdminService} from '../services/finance-admin.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NavigationTestModule} from '@lc-test-modules';
import {FundingSourceSearchPipe} from '../pipes/funding-source-search.pipe';
import {FinanceAdminServiceMock} from '../services/finance-admin.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {ArraySortPipePipe} from '../../../pipes/array-sort-pipe.pipe';
import {DmlesTitleCasePipe} from '../../../pipes/dmles-title-case.pipe';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {FinanceAdminApiServiceMock} from '../services/finance-admin-api.service.mock';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {FinanceReferenceDataApiService} from '../services/finance-reference-data-api.service';
import {FinanceReferenceDataApiServiceMock} from '../services/finance-reference-data-api.service.mock';

describe('FundingSourceSearchComponent', () => {
  let component: FundingSourceSearchComponent;
  let fixture: ComponentFixture<FundingSourceSearchComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NavigationTestModule.forRoot(),
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule],
      declarations: [FundingSourceSearchComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [LoggerService,
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: FinanceReferenceDataApiService, useClass: FinanceReferenceDataApiServiceMock},
        {provide: FinanceAdminApiService, useClass: FinanceAdminApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        FundingSourceSearchPipe, ArraySortPipePipe, DmlesTitleCasePipe]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FundingSourceSearchComponent);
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
