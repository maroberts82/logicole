import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {LoginService, NotificationService, StateNavigationService} from '../../../../../../services/core';
import {NomenclatureSearchService} from '../../services/nomenclature-search.service';
import {NomenclatureDetailsComponent} from './nomenclature-details.component';
import {NomenclatureDetailsService} from '../../services/nomenclature-details.service';
import {Transition} from '@uirouter/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {AssetClassificationService} from '../../../services/asset-classification.service';
import {AssetService} from '../../../../asset-management/services/asset.service';
import {NomenclatureSearchServiceMock} from '../../services/nomenclature-search.service.mock';
import {NomenclatureDetailsServiceMock} from '../../services/nomenclature-details.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {AssetClassificationServiceMock} from '../../../services/asset-classification.service.mock';
import {AssetServiceMock} from '../../../../asset-management/services/asset.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {LoginServiceMock} from '../../../../../home-components/my-profile.component.spec';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AssetManagementBulkUpdateServiceMock} from '../../../../asset-management/services/asset-management-bulk-update.service.mock';
import {AssetManagementBulkUpdateService} from '../../../../asset-management/services/asset-management-bulk-update.service';
import {SidePanelService} from '../../../../../../services/side-panel.service';

describe('NomenclatureDetailsComponent', () => {
  let component: NomenclatureDetailsComponent;
  let fixture: ComponentFixture<NomenclatureDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,

        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        NomenclatureDetailsComponent
      ],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: AssetClassificationService, useClass: AssetClassificationServiceMock},
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: AssetService, useClass: AssetServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NomenclatureSearchService, useClass: NomenclatureSearchServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: Transition, useValue: { params: function () {return {invitationId: '123'}; }}},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NomenclatureDetailsComponent);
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
