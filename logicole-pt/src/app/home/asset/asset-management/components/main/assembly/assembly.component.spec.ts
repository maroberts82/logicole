import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblyComponent} from './assembly.component';
import {AssetService} from '../../../services/asset.service';
import {LoggerService} from '@lc-logger-service';
import {AssetApiService} from '../../../services/asset-api.service';
import {AssetApiServiceMock} from '../../../services/asset-api.service.mock';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NomenclatureSearchService} from '../../../../classification/nomenclature/services/nomenclature-search.service';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../../services/loader.service';
import {NomenclatureRef} from '../../../../classification/nomenclature/models/nomenclature-ref.model';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {PermissionService} from '../../../../../../services/permission.service';
import {LoginServiceMock} from '../../../../../home-components/my-profile.component.spec';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NomenclatureSearchServiceMock} from '../../../../classification/nomenclature/services/nomenclature-search.service.mock';
import {MaintenanceInformation} from '../../../models/maintenance-information.model';
import {AssetLocationInformation} from '../../../models/asset-location-information.model';
import {NomenclatureDetail} from '../../../../classification/nomenclature/models/nomenclature-detail.model';
import {AssetProduct} from '../../../models/asset-product.model';
import {CommonComponentsModule} from '@lc-common-components';
import {NomenclatureDetailsService} from '../../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {WorkOrdersApiService} from '../../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../../work-orders/services/work-orders-api.service.mock';
import {AssetGroupApiService} from '../../../../asset-groups/services/asset-group-api.service';
import {AssetGroupApiServiceMock} from '../../../../asset-groups/services/asset-group-api.service.mock';

describe('AssemblyComponent', () => {
  let component: AssemblyComponent;
  let fixture: ComponentFixture<AssemblyComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        AssemblyComponent,
        LcElementCheckerDirective
      ],
      providers: [
        AssetService,
        CurrencyPipe,
        DatePipe,
        LoaderService,
        LoggerService,
        LoginService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: AssetGroupApiService, useClass: AssetGroupApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NomenclatureSearchService, useClass: NomenclatureSearchServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblyComponent);
    component = fixture.componentInstance;
    component.assetService.selectedAsset.identifier = 'Test';
    component.assetService.selectedAsset.locationInformation = new AssetLocationInformation();
    component.assetService.selectedAsset.maintenanceInformation = new MaintenanceInformation();
    component.assetService.selectedAsset.nomenclatureRef = new NomenclatureRef();
    component.assetService.nomenclatureInformation = new NomenclatureDetail();
    component.assetService.selectedAsset.assetProduct = new AssetProduct();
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


