import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NomenclatureDetailMainCardEditComponent} from './edit.component';
import {LoggerService} from '@lc-logger-service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NomenclatureSearchService} from '../../../services/nomenclature-search.service';
import {NomenclatureDetailsService} from '../../../services/nomenclature-details.service';
import {SidePanelService} from '../../../../../../../services/side-panel.service';
import {NomenclatureDetailsServiceMock} from '../../../services/nomenclature-details.service.mock';
import {NotificationService, StateNavigationService} from '../../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../../services/permission.service.mock';
import {Transition} from '@uirouter/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../../../accessibility';
import {AssetService} from '../../../../../asset-management/services/asset.service';
import {AssetServiceMock} from '../../../../../asset-management/services/asset.service.mock';
import {Accountability} from '../../../../../classification-request/models/accountability.model';
import {RiskLevel} from '../../../../../classification-request/models/risk-level.model';
import {NomenclatureClassNameRef} from '../../../models/nomenclature-class-name-ref.model';
import {NomenclatureSearchServiceMock} from '../../../services/nomenclature-search.service.mock';

describe('NomenclatureDetailMainCardEditComponent', () => {
  let component: NomenclatureDetailMainCardEditComponent;
  let fixture: ComponentFixture<NomenclatureDetailMainCardEditComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        CommonComponentsModule.forRoot()
      ],
      declarations: [
        NomenclatureDetailMainCardEditComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        NomenclatureSearchService,
        NomenclatureDetailsService,
        LoggerService,
        SidePanelService,
        {provide: NomenclatureDetailsService, useClass: NomenclatureDetailsServiceMock},
        {provide: NomenclatureSearchService, useClass: NomenclatureSearchServiceMock},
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
    fixture = TestBed.createComponent(NomenclatureDetailMainCardEditComponent);
    component = fixture.componentInstance;
    component.riskLevelOptions = [new RiskLevel()];
    component.accountabilityOptions = [new Accountability()];
    component.nomenclatureClassNameOptions = [new NomenclatureClassNameRef({code: 'L044', text: 'Positioning Aids'})];
    component.editNomenclature.nomenclatureClassNameRef = new NomenclatureClassNameRef({code: 'L044', text: 'Positioning Aids'});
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
