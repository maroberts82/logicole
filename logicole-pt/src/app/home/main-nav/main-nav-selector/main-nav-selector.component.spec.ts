import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MainNavSelectorComponent} from './main-nav-selector.component';
import {AuthenticationService, LoggerService, StateNavigationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../services/core/authentication.service.mock';
import {BusinessIntelligenceService} from '../../../services/business-intelligence.service';
import {BusinessIntelligenceApiService} from '../../../services/business-intelligence-api.service';
import {BusinessIntelligenceApiServiceMock} from '../../../services/business-intelligence-api.service.mock';
import {WindowService} from '../../../services/window.service';
import {WindowServiceMock} from '../../../services/window.service.mock';
import {ElementConstants, NavigationConstants, RouteConstants} from '@lc-constants/*';
import {NgxBootstrapModule} from '../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UIRouterModule} from '@uirouter/angular';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';

describe('MainNavSelectorComponent', () => {
  let component: MainNavSelectorComponent;
  let fixture: ComponentFixture<MainNavSelectorComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule,
        UIRouterModule.forRoot()
      ],
      declarations: [MainNavSelectorComponent],
      providers: [
        LoggerService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: BusinessIntelligenceService, useClass: BusinessIntelligenceApiServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: BusinessIntelligenceApiService, useClass: BusinessIntelligenceApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MainNavSelectorComponent);
    component = fixture.componentInstance;
    component.navigationModel = {
      id: 'test',
      active: false,
      tooltip: 'Test tooltip',
      icon: 'fa-search',
      buttonGroup: 'btnGroupTest',
      statesCovered: [
        RouteConstants.ABI_SEARCH
      ],
      navChoices: [
        {
          url: '/abiSearch',
          name: 'home.abiSearch',
          breadcrumb: 'ABi Search',
          parent: RouteConstants.HOME_ROOT,
          navigationId: NavigationConstants.ABI_NAV_ID,
          perm: ElementConstants.ABI,
          selectionText: 'ABi Search'
        }
      ]
    };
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
