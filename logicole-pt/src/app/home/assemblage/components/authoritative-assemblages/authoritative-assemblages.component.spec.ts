import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {LoggerService} from '@lc-logger-service';
import {AuthoritativeAssemblagesComponent} from './authoritative-assemblages.component';
import {SidePanelService} from '../../../../services/side-panel.service';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {UtilService} from '../../../../services/util.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssemblageLookupApiServiceMock} from '../../services/assemblage-lookup-api.service.mock';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';

describe('AuthoritativeAssemblagesComponent', () => {
  let component: AuthoritativeAssemblagesComponent;
  let fixture: ComponentFixture<AuthoritativeAssemblagesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [AuthoritativeAssemblagesComponent],
      providers: [
        LoggerService, SidePanelService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageLookupApiService, useClass: AssemblageLookupApiServiceMock  },
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AuthoritativeAssemblagesComponent);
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
