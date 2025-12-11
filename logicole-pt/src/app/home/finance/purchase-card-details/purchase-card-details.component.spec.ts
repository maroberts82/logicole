import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {PurchaseCardDetailsComponent} from './purchase-card-details.component';
import {FinanceService} from '../services/finance.service';
import {FinanceServiceMock} from '../services/finance.service.mock';
import {NotificationService, StateNavigationService} from '../../../services/core';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {Transition} from '@uirouter/core';
import {PipesModule} from '../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PurchaseCard} from '../models/purchase-card.model';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {FinanceAdminService} from '../services/finance-admin.service';
import {FinanceAdminServiceMock} from '../services/finance-admin.service.mock';
import {WorkflowState} from '../../../common-components/lc-workflow/models/workflow-state.model';
import {PurchaseCardApiService} from '../services/purchase-card-api.service';
import {PurchaseCardApiServiceMock} from '../services/puchase-card-api.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FileManagerService} from '../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../services/file-manager.service.mock';

describe('PurchaseCardDetailsComponent', () => {
  let component: PurchaseCardDetailsComponent;
  let fixture: ComponentFixture<PurchaseCardDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        FormsModule,
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        PurchaseCardDetailsComponent,
      ],
      providers: [
        {provide: FinanceService, useClass: FinanceServiceMock},
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {
          provide: Transition, useValue: {
            params: function ()  {
              return {
                id: null,
                purchaseCard: new PurchaseCard({
                  id: 'xyz',
                  name: 'some card',
                  workflowState: new WorkflowState({
                    workflowStepHistories: []
                  } as any)
                } as any)
              };
            }
          }
        },
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PurchaseCardApiService, useClass: PurchaseCardApiServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PurchaseCardDetailsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
