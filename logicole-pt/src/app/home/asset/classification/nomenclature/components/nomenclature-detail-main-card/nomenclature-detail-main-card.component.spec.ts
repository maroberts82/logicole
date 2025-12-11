import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NomenclatureDetailMainCardComponent} from './nomenclature-detail-main-card.component';
import {LoggerService} from '@lc-logger-service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SidePanelService} from '../../../../../../services/side-panel.service';
import {NomenclatureDetailsService} from '../../services/nomenclature-details.service';
import {NomenclatureDetailsServiceMock} from '../../services/nomenclature-details.service.mock';
import {NotificationService, StateNavigationService} from '../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {Transition} from '@uirouter/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {NomenclatureSearchService} from '../../services/nomenclature-search.service';
import {AssetService} from '../../../../asset-management/services/asset.service';
import {AssetServiceMock} from '../../../../asset-management/services/asset.service.mock';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';

describe('NomenclatureDetailMainCardComponent', () => {
  let component: NomenclatureDetailMainCardComponent;
  let fixture: ComponentFixture<NomenclatureDetailMainCardComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        CommonComponentsModule.forRoot()
      ],
      declarations: [
        NomenclatureDetailMainCardComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        NomenclatureSearchService,
        NomenclatureDetailsService,
        LoggerService,
        SidePanelService,
        DmlesDatePipe,
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: AssetService, useClass: AssetServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NomenclatureDetailMainCardComponent);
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
