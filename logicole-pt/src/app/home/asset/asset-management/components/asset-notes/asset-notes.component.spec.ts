import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AssetNotesComponent} from './asset-notes.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {AssetService} from '../../services/asset.service';
import {LoaderService} from '../../../../../services/loader.service';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '../../../../../services/core';
import {AssetApiService} from '../../services/asset-api.service';
import {AssetApiServiceMock} from '../../services/asset-api.service.mock';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {LoginServiceMock} from '../../../../home-components/my-profile.component.spec';
import {NomenclatureDetailsService} from '../../../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../../classification/nomenclature/services/nomenclature-details.service.mock';
import {NomenclatureSearchService} from '../../../classification/nomenclature/services/nomenclature-search.service';
import {NomenclatureSearchServiceMock} from '../../../classification/nomenclature/services/nomenclature-search.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {WorkOrdersApiService} from '../../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../../work-orders/services/work-orders-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('AssetNotesComponent', () => {
  let component: AssetNotesComponent;
  let fixture: ComponentFixture<AssetNotesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule,
        FormsModule,
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        AssetNotesComponent
      ],
      providers: [
        AssetService,
        LoaderService,
        LoggerService,
        LoginService,
        {provide: AssetApiService, useClass: AssetApiServiceMock},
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
    fixture = TestBed.createComponent(AssetNotesComponent);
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
