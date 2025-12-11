import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ManufacturerCreateComponent} from './manufacturer-create.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssetClassificationService} from '../../../services/asset-classification.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {LoaderService} from '../../../../../../services/loader.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {AssetManagementBulkUpdateService} from '../../../../asset-management/services/asset-management-bulk-update.service';
import {AssetManagementBulkUpdateServiceMock} from '../../../../asset-management/services/asset-management-bulk-update.service.mock';
import {ManufacturerDetailsService} from '../../services/manufacturer-details.service';
import {ManufacturerDetailsServiceMock} from '../../services/manufacturer-details.service.mock';
import {ManufacturerSearchService} from '../../services/manufacturer-search.service';
import {ManufacturerSearchServiceMock} from '../../services/manufacturer-search.service.mock';
import {AuthenticationService, LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {StateService, Transition, UIRouter} from '@uirouter/core';
import {AssetApiService} from '../../../../asset-management/services/asset-api.service';
import {AssetApiServiceMock} from '../../../../asset-management/services/asset-api.service.mock';
import {LoginServiceMock} from '../../../../../home-components/my-profile.component.spec';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {ManufacturerDetail} from '../../models/manufacturer-detail.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssetClassificationApiService} from '../../../services/asset-classification-api.service';
import {AssetClassificationApiServiceMock} from '../../../services/asset-classification-api.service.mock';

describe('ManufacturerCreateComponent', () => {
  let component: ManufacturerCreateComponent;
  let fixture: ComponentFixture<ManufacturerCreateComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        ManufacturerCreateComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        AssetClassificationService,
        CurrencyPipe,
        DatePipe,
        LoaderService,
        LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: AssetClassificationApiService, useClass: AssetClassificationApiServiceMock},
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: ManufacturerDetailsService, useClass: ManufacturerDetailsServiceMock},
        {provide: ManufacturerSearchService, useClass: ManufacturerSearchServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: StateService, useClass: class { public mockStateService = new StateService(new UIRouter()); }},
        {provide: Transition, useValue: { params: function () {return {invitationId: '123'}; }}},
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManufacturerCreateComponent);
    component = fixture.componentInstance;
    component.manufacturer = new ManufacturerDetail();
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
          expect(results.violations.length).toBeLessThanOrEqual(2, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
