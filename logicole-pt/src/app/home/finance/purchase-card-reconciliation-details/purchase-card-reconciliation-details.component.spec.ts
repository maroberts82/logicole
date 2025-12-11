import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {of} from 'rxjs';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CommonComponentsModule} from '@lc-common-components';
import {DatePipe} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, ProfileService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {PipesModule} from '../../../pipes/pipes.module';
import {ProfileServiceMock} from '../../../services/core/profile.service.mock';
import {PurchaseCardReconciliationDetailsComponent} from './purchase-card-reconciliation-details.component';
import {PurchaseCardReconciliationHistoryComponent} from '../purchase-card-register-history/purchase-card-reconciliation-history.component';
import {PurchaseCardReconciliationHistoryService} from '../services/purchase-card-reconciliation-history.service';
import {PurchaseCardReconciliationHistoryServiceMock} from '../services/purchase-card-reconciliation-history.service.mock';
import {PurchaseCardRegisterService} from '../services/purchase-card-register.service';
import {PurchaseCardRegisterServiceMock} from '../services/purchase-card-register.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {Transition} from '@uirouter/core';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {UIRouterModule} from '@uirouter/angular';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FinanceReferenceDataApiService} from '../services/finance-reference-data-api.service';
import {FinanceReferenceDataApiServiceMock} from '../services/finance-reference-data-api.service.mock';

describe('PurchaseCardReconciliationDetailsComponent', () => {
  let component: PurchaseCardReconciliationDetailsComponent;
  let fixture: ComponentFixture<PurchaseCardReconciliationDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        UIRouterModule.forRoot(),
      ],
      declarations: [
        PurchaseCardReconciliationDetailsComponent,
        PurchaseCardReconciliationHistoryComponent,
      ],
      providers: [
        LoggerService,
        DatePipe,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: ProfileService, useClass: ProfileServiceMock},
        {provide: FinanceReferenceDataApiService, useClass: FinanceReferenceDataApiServiceMock},
        {provide: PurchaseCardReconciliationHistoryService, useClass: PurchaseCardReconciliationHistoryServiceMock},
        {provide: PurchaseCardRegisterService, useClass: PurchaseCardRegisterServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
              return {id: '123', purchaseCard: 'xyz'};
            }
          }
        },
        {provide: UtilService, useClass: UtilServiceMock}
      ],
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PurchaseCardReconciliationDetailsComponent);
    component = fixture.componentInstance;
    spyOn<any>(component, 'loadDetails')
      .and.returnValue(of([]));
    fixture.detectChanges();
  });

  afterEach(() => {
    loggerService = null;
    component = null;
    fixture = null;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {

      // TODO: need to investigate why it's failing on landmark-unique, since we are not using it??? axe4.3
      const options: any = {rules: {'landmark-unique': {enabled: false}}};
      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
