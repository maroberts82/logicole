import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {LcButtonComponent, LcDataWrapperComponent, LcLoadingIconComponent, LcReadonlyLabelValueComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';
import {AuthenticationService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ManufacturerSearchService} from '../../services/manufacturer-search.service';
import {ManufacturerSearchServiceMock} from '../../services/manufacturer-search.service.mock';
import {ManufacturerSearchComponent} from './manufacturer-search.component';
import {ManufacturerDetailsService} from '../../services/manufacturer-details.service';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {ManufacturerPaginationService} from '../../services/manufacturer-pagination.service';
import {AssetClassificationService} from '../../../services/asset-classification.service';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {AssetClassificationApiService} from '../../../services/asset-classification-api.service';
import {AssetClassificationApiServiceMock} from '../../../services/asset-classification-api.service.mock';
import {SearchUtilityService} from '../../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../../services/search-utility.service.mock';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {InterceptorService} from '../../../../../../services/interceptor.service';
import {InterceptorServiceMock} from '../../../../../../services/interceptor.service.mock';
import {LoaderService} from '../../../../../../services/loader.service';
import {SidePanelService} from '../../../../../../services/side-panel.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AssetManagementBulkUpdateService} from '../../../../asset-management/services/asset-management-bulk-update.service';
import {AssetManagementBulkUpdateServiceMock} from '../../../../asset-management/services/asset-management-bulk-update.service.mock';
import {AssetClassificationServiceMock} from '../../../services/asset-classification.service.mock';

describe('ManufacturerSearchComponent', () => {
  let component: ManufacturerSearchComponent;
  let fixture: ComponentFixture<ManufacturerSearchComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        ManufacturerSearchComponent,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcReadonlyLabelValueComponent,
        LcLoadingIconComponent,
        LcTextInputComponent,
        LcSwitchComponent,
        LcTextAreaInputComponent
      ],
      providers: [
        ManufacturerDetailsService,
        ManufacturerPaginationService,
        LoggerService,
        LoaderService,
        SidePanelService,
        {provide: AssetClassificationService, useClass: AssetClassificationServiceMock},
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: InterceptorService, useClass: InterceptorServiceMock},
        {provide: ManufacturerSearchService, useClass: ManufacturerSearchServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: AssetClassificationApiService, useClass: AssetClassificationApiServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
      ],
      schemas: [
        CUSTOM_ELEMENTS_SCHEMA

      ]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManufacturerSearchComponent);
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
          loggerService.error(`${error}`);
        });
    }));
  });
});
