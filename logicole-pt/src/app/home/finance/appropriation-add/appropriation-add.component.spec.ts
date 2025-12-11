import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AppropriationAddComponent} from './appropriation-add.component';
import {FinanceAdminService} from '../services/finance-admin.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../pipes/pipes.module';
import {FinancePipesModule} from '../pipes/finance-pipes.module';
import {FormsModule} from '@angular/forms';
import {NavigationTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FinanceAdminServiceMock} from '../services/finance-admin.service.mock';
import {CommonModule, CurrencyPipe} from '@angular/common';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {DmlesTitleCasePipe} from '../../../pipes/dmles-title-case.pipe';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {UtilService} from '../../../services/util.service';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {FinanceAdminApiServiceMock} from '../services/finance-admin-api.service.mock';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {FinanceReferenceDataApiService} from '../services/finance-reference-data-api.service';
import {FinanceReferenceDataApiServiceMock} from '../services/finance-reference-data-api.service.mock';

describe('AppropriationAddComponent', () => {
  let component: AppropriationAddComponent;
  let fixture: ComponentFixture<AppropriationAddComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        NavigationTestModule.forRoot(),
        PipesModule.forRoot(),
        FinancePipesModule.forRoot(),
        FormsModule, CommonModule,
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [ AppropriationAddComponent ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService, UtilService,
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: FinanceReferenceDataApiService, useClass: FinanceReferenceDataApiServiceMock},
        {provide: FinanceAdminApiService, useClass: FinanceAdminApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        CurrencyPipe,
        DmlesTitleCasePipe,
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AppropriationAddComponent);
    component = fixture.componentInstance;
    component.isEditing = false;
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
