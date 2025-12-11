import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {FundingSearchItemComponent} from './funding-search-item.component';
import {NavigationTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {FinanceAdminService} from '../../services/finance-admin.service';
import {FinanceAdminServiceMock} from '../../services/finance-admin.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DmlesTitleCasePipe} from '../../../../pipes/dmles-title-case.pipe';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';

describe('FundingSearchItemComponent', () => {
  let component: FundingSearchItemComponent;
  let fixture: ComponentFixture<FundingSearchItemComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        NavigationTestModule.forRoot(),
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        FundingSearchItemComponent
      ],
      providers: [LoggerService,
        DmlesTitleCasePipe,
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FundingSearchItemComponent);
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
