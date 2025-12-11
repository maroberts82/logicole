import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblagesComponent} from './assemblages.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {SidePanelService} from '../../../../services/side-panel.service';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoginService, ProfileService, StateNavigationService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {UtilService} from '../../../../services/util.service';
import {WindowServiceMock} from '../../../../services/window.service.mock';
import {WindowService} from '../../../../services/window.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {ProfileServiceMock} from '../../../../services/core/profile.service.mock';

describe('AssemblageComponent', () => {
  let component: AssemblagesComponent;
  let fixture: ComponentFixture<AssemblagesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [AssemblagesComponent],
      providers: [
        LoggerService, SidePanelService,
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: ProfileService, useClass: ProfileServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WindowService, useClass: WindowServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblagesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
