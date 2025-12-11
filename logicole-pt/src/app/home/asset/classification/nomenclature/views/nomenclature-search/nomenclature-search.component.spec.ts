import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NomenclatureSearchComponent} from './nomenclature-search.component';
import {NomenclatureViewFilterComponent} from '../../components/nomenclature-view-filter/nomenclature-view-filter.component';
import {NomenclatureStatusFilterComponent} from '../../components/nomenclature-status-filter/nomenclature-status-filter.component';
import {CommonComponentsModule, LcButtonComponent, LcDataWrapperComponent, LcReadonlyLabelValueComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LoggerService} from '@lc-logger-service';
import {AuthenticationService, NotificationService, StateNavigationService} from '@lc-services/*';
import {StateService, UIRouter} from '@uirouter/core';
import {ManufacturerDetailsService} from '../../../manufacturer/services/manufacturer-details.service';
import {NomenclatureSearchService} from '../../services/nomenclature-search.service';
import {NomenclatureDetailsService} from '../../services/nomenclature-details.service';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {NomenclaturePaginationService} from '../../services/nomenclature-pagination.service';
import {NomenclatureSearchServiceMock} from '../../services/nomenclature-search.service.mock';
import {NomenclatureDetailsServiceMock} from '../../services/nomenclature-details.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {SidePanelService} from '../../../../../../services/side-panel.service';
import {InterceptorService} from '../../../../../../services/interceptor.service';
import {StorageService} from '../../../../../../services/storage.service';
import {WindowService} from '../../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../../services/window.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssetClassificationService} from '../../../services/asset-classification.service';
import {LoaderService} from '../../../../../../services/loader.service';
import {AssetClassificationApiService} from '../../../services/asset-classification-api.service';
import {AssetClassificationApiServiceMock} from '../../../services/asset-classification-api.service.mock';
import {SearchUtilityService} from '../../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../../services/search-utility.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AssetManagementBulkUpdateService} from '../../../../asset-management/services/asset-management-bulk-update.service';
import {AssetManagementBulkUpdateServiceMock} from '../../../../asset-management/services/asset-management-bulk-update.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('NomenclatureSearchComponent', () => {
  let component: NomenclatureSearchComponent;
  let fixture: ComponentFixture<NomenclatureSearchComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot()
        /*BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot()*/
      ],
      declarations: [
        LcButtonComponent,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcReadonlyLabelValueComponent,
        LcTextInputComponent,
        NomenclatureSearchComponent,
        NomenclatureStatusFilterComponent,
        NomenclatureViewFilterComponent
      ],
      providers: [
        AssetClassificationService,
        LoggerService,
        // TODO need mocks
        ManufacturerDetailsService,
        NomenclaturePaginationService,
        SidePanelService,
        InterceptorService,
        StorageService,
        LoaderService,
        LoggerService,
        {provide: AssetClassificationApiService, useClass: AssetClassificationApiServiceMock},
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NomenclatureSearchService, useClass: NomenclatureSearchServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: StateService, useClass: class { public mockStateService = new StateService(new UIRouter()); }},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WindowService, useClass: WindowServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NomenclatureSearchComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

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
