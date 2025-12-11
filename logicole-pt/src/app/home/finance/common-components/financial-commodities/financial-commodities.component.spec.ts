import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {FinancialCommoditiesComponent} from './financial-commodities.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommonComponentsModule} from '@lc-common-components';
import {FinanceAdminService} from '../../services/finance-admin.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {FinanceAdminServiceMock} from '../../services/finance-admin.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {FinancePipesModule} from '../../pipes/finance-pipes.module';
import {PipesModule} from '../../../../pipes/pipes.module';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {FinanceValidationService} from '../../services/finance-validation.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {FinanceValidationServiceMock} from '../../services/finance-validation.service.mock';

describe('FinancialCommoditiesComponent', () => {
  let component: FinancialCommoditiesComponent;
  let fixture: ComponentFixture<FinancialCommoditiesComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot(),
        FinancePipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [FinancialCommoditiesComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: FinanceValidationService, useClass: FinanceValidationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        LoggerService]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FinancialCommoditiesComponent);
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
