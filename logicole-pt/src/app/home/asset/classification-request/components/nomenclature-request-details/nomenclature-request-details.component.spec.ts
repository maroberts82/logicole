import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NomenclatureRequestDetailsComponent} from './nomenclature-request-details.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {FormsModule} from '@angular/forms';
import {NO_ERRORS_SCHEMA, QueryList} from '@angular/core';
import {ClassificationRequestApiService} from '../../services/classification-request-api.service';
import {ClassificationRequestApiServiceMock} from '../../services/classification-request-api.service.mock';
import {LcNumberInputComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {LoaderService} from '../../../../../services/loader.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NomenclatureDetailsService} from '../../../classification/nomenclature/services/nomenclature-details.service';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {AssetClassificationService} from '../../../classification/services/asset-classification.service';
import {LcDualListboxComponent} from '../../../../../common-components/lc-dual-listbox/lc-dual-listbox.component';
import {AssetApiService} from '../../../asset-management/services/asset-api.service';
import {AssetApiServiceMock} from '../../../asset-management/services/asset-api.service.mock';
import {AssetService} from '../../../asset-management/services/asset.service';
import {NomenclatureDetailsServiceMock} from '../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {WorkOrdersApiService} from '../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../work-orders/services/work-orders-api.service.mock';
import {SpaceApiService} from '../../../../real-property/services/space-api.service';
import {SpaceApiServiceMock} from '../../../../real-property/services/space-api.service.mock';

describe('NomenclatureRequestDetailsComponent', () => {
  let component: NomenclatureRequestDetailsComponent;
  let fixture: ComponentFixture<NomenclatureRequestDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        NomenclatureRequestDetailsComponent,
        LcTextInputComponent,
        LcNumberInputComponent,
        LcSwitchComponent,
        LcTextAreaInputComponent
      ],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        ClassificationRequestService, LoggerService, UtilService, CurrencyPipe, DatePipe, AssetService,
        LoaderService, AssetClassificationService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ClassificationRequestApiService, useClass: ClassificationRequestApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NomenclatureRequestDetailsComponent);
    component = fixture.componentInstance;
    component.classificationRequestService.selectedNomenclatureRequest.id = 'test';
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
