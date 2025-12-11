import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../pipes/pipes.module';
import {NotificationService, ProfileService, StateNavigationService} from '../../../services/core';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {ProfileServiceMock} from '../../../services/core/profile.service.mock';
import {FinanceService} from '../services/finance.service';
import {FinanceServiceMock} from '../services/finance.service.mock';
import {FormsModule} from '@angular/forms';
import {PurchaseCardsComponent} from './purchase-cards.component';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {FinanceAdminService} from '../services/finance-admin.service';
import {FinanceAdminServiceMock} from '../services/finance-admin.service.mock';


describe('PurchaseCardsComponent', () => {
  let component: PurchaseCardsComponent;
  let fixture: ComponentFixture<PurchaseCardsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [
        PurchaseCardsComponent
      ],
      providers: [
        {provide: FinanceService, useClass: FinanceServiceMock},
        {provide: ProfileService, useClass: ProfileServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PurchaseCardsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    // this.dataWrapperComponent.populateDataList(this.dataList);
    component.dataWrapperComponent = {
      populateDataList: () => {},
    } as any;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      // Needed to disable the following rule, because setting pagination in LcDataWrapperComponent
      // causes:
      // 	ID: form-field-multiple-labels
      // 	Description: Ensures form field does not have multiple label elements
      // 	Impact: moderate
      //
      const options: any = {rules: {'form-field-multiple-labels': {enabled: false}}};
      runA11yTests(fixture.nativeElement, loggerService, options);
    }));
  });
});

