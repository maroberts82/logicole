import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FinanceDetailComponent} from './detail.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../pipes/pipes.module';
import {NavigationTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {FinanceAdminService} from '../services/finance-admin.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FinanceAdminServiceMock} from '../services/finance-admin.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {FinanceAdminApiServiceMock} from '../services/finance-admin-api.service.mock';
import {WindowService} from '../../../services/window.service';
import {WindowServiceMock} from '../../../services/window.service.mock';
import {FinanceReferenceDataApiService} from '../services/finance-reference-data-api.service';
import {FinanceReferenceDataApiServiceMock} from '../services/finance-reference-data-api.service.mock';

describe('FinanceDetailComponent', () => {
  let component: FinanceDetailComponent;
  let fixture: ComponentFixture<FinanceDetailComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NavigationTestModule.forRoot(),
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule],
      declarations: [FinanceDetailComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: FinanceReferenceDataApiService, useClass: FinanceReferenceDataApiServiceMock},
        {provide: FinanceAdminApiService, useClass: FinanceAdminApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WindowService, useClass: WindowServiceMock}]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FinanceDetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      component.fundingSourceDisplay = 'Funding Source';
      fixture.detectChanges();

      // TODO: need to investigate why it's failing on landmark-unique, since we are not using it??? axe4.3
      const options: any = {rules: {'landmark-unique': {enabled: false}}};
      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          logger.error(`${error}`);
        });
    }));
  });
});
