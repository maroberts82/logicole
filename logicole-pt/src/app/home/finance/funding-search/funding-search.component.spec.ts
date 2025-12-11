import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FinanceAdminService} from '../services/finance-admin.service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {FundingSearchComponent} from './funding-search.component';
import {NavigationTestModule} from '@lc-test-modules';
import {FundingNodeSearchPipe} from '../pipes/funding-node-search.pipe';
import {FundingSourceSearchPipe} from '../pipes/funding-source-search.pipe';
import {FinanceAdminServiceMock} from '../services/finance-admin.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {DmlesTitleCasePipe} from '../../../pipes/dmles-title-case.pipe';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CommonComponentsModule} from '@lc-common-components';
import {FinanceAdminApiServiceMock} from '../services/finance-admin-api.service.mock';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {FinanceReferenceDataApiService} from '../services/finance-reference-data-api.service';
import {FinanceReferenceDataApiServiceMock} from '../services/finance-reference-data-api.service.mock';

describe('FundingSearchComponent', () => {
  let component: FundingSearchComponent;
  let fixture: ComponentFixture<FundingSearchComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NavigationTestModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule],
      declarations: [FundingSearchComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [LoggerService,
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: FinanceReferenceDataApiService, useClass: FinanceReferenceDataApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        FundingNodeSearchPipe, FundingSourceSearchPipe, DmlesTitleCasePipe,
        {provide: FinanceAdminApiService, useClass: FinanceAdminApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FundingSearchComponent);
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
