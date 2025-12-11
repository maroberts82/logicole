import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewNomenclatureComponent} from './new-nomenclature.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {AssetService} from '../../../../asset-management/services/asset.service';
import {NomenclatureDetailsService} from '../../services/nomenclature-details.service';
import {LoaderService} from '../../../../../../services/loader.service';
import {AssetClassificationService} from '../../../services/asset-classification.service';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {NomenclatureDetailsServiceMock} from '../../services/nomenclature-details.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {ClassificationRequestApiService} from '../../../../classification-request/services/classification-request-api.service';
import {ClassificationRequestApiServiceMock} from '../../../../classification-request/services/classification-request-api.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {AssetApiService} from '../../../../asset-management/services/asset-api.service';
import {AssetApiServiceMock} from '../../../../asset-management/services/asset-api.service.mock';
import {WorkOrdersApiService} from '../../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../../work-orders/services/work-orders-api.service.mock';
import {SpaceApiService} from '../../../../../real-property/services/space-api.service';
import {SpaceApiServiceMock} from '../../../../../real-property/services/space-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('NewNomenclatureComponent', () => {
  let component: NewNomenclatureComponent;
  let fixture: ComponentFixture<NewNomenclatureComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule
      ],
      declarations: [
        NewNomenclatureComponent
      ],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        LoggerService, UtilService, CurrencyPipe, DatePipe, AssetService,
        NomenclatureDetailsService, LoaderService, AssetClassificationService,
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
    fixture = TestBed.createComponent(NewNomenclatureComponent);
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
          expect(results.violations.length).toBeLessThanOrEqual(1, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
