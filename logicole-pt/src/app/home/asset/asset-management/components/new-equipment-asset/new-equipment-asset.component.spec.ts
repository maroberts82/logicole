import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NewEquipmentAssetComponent} from './new-equipment-asset.component';
import {ControlContainer, FormsModule, NgForm} from '@angular/forms';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {AssetService} from '../../services/asset.service';
import {LoggerService} from '@lc-logger-service';
import {AssetApiService} from '../../services/asset-api.service';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '../../../../../services/core';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {LoginServiceMock} from '../../../../home-components/my-profile.component.spec';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {NomenclatureDetailsService} from '../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {AssetLocationInformation} from '../../models/asset-location-information.model';
import {NomenclatureRef} from '../../../classification/nomenclature/models/nomenclature-ref.model';
import {AssetConditionAssessment} from '../../models/asset-condition-assessment.model';
import {Asset} from '../../models/asset.model';
import {CommonComponentsModule} from '@lc-common-components';
import {AssetApiServiceMock} from '../../services/asset-api.service.mock';
import {WorkOrdersApiService} from '../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../work-orders/services/work-orders-api.service.mock';

describe('NewEquipmentAssetComponent', () => {
  let component: NewEquipmentAssetComponent;
  let fixture: ComponentFixture<NewEquipmentAssetComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule
      ],
      declarations: [
        NewEquipmentAssetComponent,
        LcElementCheckerDirective
      ],
      providers: [
        ControlContainer,
        NgForm,
        AssetService,
        LoggerService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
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
    fixture = TestBed.createComponent(NewEquipmentAssetComponent);
    component = fixture.componentInstance;
    component.assetService.selectedAsset = new Asset();
    component.assetService.selectedAsset.identifier = 'Test';
    component.assetService.selectedAsset.assetType = 'EQUIPMENT';
    component.assetService.selectedAsset.locationInformation = new AssetLocationInformation();
    component.assetService.selectedAsset.locationInformation.otherLocation = 'loc';
    component.assetService.selectedAsset.conditionAssessmentInformation = new AssetConditionAssessment();
    component.assetService.selectedAsset.nomenclatureRef = new NomenclatureRef();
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
          expect(results.violations.length).toBeLessThanOrEqual(1, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
