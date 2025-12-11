import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NomenclatureRequestManagementComponent} from './nomenclature-request-management.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {FormsModule} from '@angular/forms';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {ClassificationRequestApiService} from '../../services/classification-request-api.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {ClassificationRequestApiServiceMock} from '../../services/classification-request-api.service.mock';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {
  LcMessageBoxComponent,
  LcNumberInputComponent,
  LcTextAreaInputComponent,
  LcTextInputComponent
} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {LoginService, NotificationService} from '@lc-services/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ModalModule} from 'ngx-bootstrap/modal';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {AssetService} from '../../../asset-management/services/asset.service';
import {AssetApiService} from '../../../asset-management/services/asset-api.service';
import {AssetApiServiceMock} from '../../../asset-management/services/asset-api.service.mock';
import {NomenclatureDetailsService} from '../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {WorkOrdersApiService} from '../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../work-orders/services/work-orders-api.service.mock';
import {SpaceApiService} from '../../../../real-property/services/space-api.service';
import {SpaceApiServiceMock} from '../../../../real-property/services/space-api.service.mock';

describe('NomenclatureRequestManagementComponent', () => {
  let component: NomenclatureRequestManagementComponent;
  let fixture: ComponentFixture<NomenclatureRequestManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        ModalModule.forRoot()
      ],
      declarations: [
        NomenclatureRequestManagementComponent,
        LcTextInputComponent,
        LcNumberInputComponent,
        LcSwitchComponent,
        LcTextAreaInputComponent,
        LcMessageBoxComponent
      ],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        ClassificationRequestService, LoggerService, CurrencyPipe, DatePipe, AssetService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: ClassificationRequestApiService, useClass: ClassificationRequestApiServiceMock},
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NomenclatureRequestManagementComponent);
    component = fixture.componentInstance;
    component.classificationRequestService.selectedNomenclatureRequest.id = 'Test';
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
