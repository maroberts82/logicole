import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {TransactionHistoryShellComponent} from './transaction-history-shell.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {HttpTestModule} from '@lc-test-modules';
import {NotificationService} from '@lc-services/*';
import {LoaderService} from '../../../../../services/loader.service';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {FacetSelectorService} from '../../services/facet-selector.service';
import {TransactionHistoryService} from '../../services/transaction-history.service';
import {TransactionHistoryApiServiceMock} from '../../services/transaction-history-api.service.mock';
import {TransactionHistoryApiService} from '../../services/transaction-history-api.service';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationServiceMock} from '../../../../organization/services/organization.service.mock';
import {SystemApiService} from '../../../../../services/system-api.service';
import {SystemApiServiceMock} from '../../../../../services/system-api.service.mock';
import {LegacyDmlssHistoryService} from '../../services/legacy-dmlss-history.service';
import {LegacyDmlssHistoryServiceMock} from '../../services/legacy-dmlss-history.service.mock';
import {ToastrModule} from 'ngx-toastr';
import {FormsModule} from '@angular/forms';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {TransactionHistoryServiceMock} from '../../services/transaction-history.service.mock';
import {CommonComponentsModule, LcDataWrapperComponent, LcLeftSidePanelComponent} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {LcDropdownComponent} from '../../../../../common-components/form-inputs/lc-dropdown/lc-dropdown.component';
import {LcDateRangeInputComponent} from '../../../../../common-components/form-inputs/lc-date-range-input/lc-date-range-input.component';

describe('TransactionHistoryShellComponent', () => {
  let component: TransactionHistoryShellComponent;
  let fixture: ComponentFixture<TransactionHistoryShellComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        HttpTestModule.forRoot()
      ],
      declarations: [
        TransactionHistoryShellComponent,
        LcDataWrapperComponent,
        LcDateRangeInputComponent,
        LcDropdownComponent,
        LcLeftSidePanelComponent
      ],
      providers: [
        LoggerService,
        SidePanelService,
        LoaderService,
        CurrencyPipe,
        SearchUtilityService,
        FacetSelectorService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LegacyDmlssHistoryService, useClass: LegacyDmlssHistoryServiceMock},
        {provide: TransactionHistoryApiService, useClass: TransactionHistoryApiServiceMock},
        {provide: TransactionHistoryService, useClass: TransactionHistoryServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: SystemApiService, useClass: SystemApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TransactionHistoryShellComponent);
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
