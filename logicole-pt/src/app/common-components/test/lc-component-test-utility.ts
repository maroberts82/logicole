import {CUSTOM_ELEMENTS_SCHEMA, DebugNode, ModuleWithProviders, Type} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {ControlContainer, FormsModule, NgForm} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {TransitionPromise} from '@uirouter/core';
import {RouteInfo} from '@lc-constants/*';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {RawParams, TransitionOptions, UIRouterModule} from '@uirouter/angular';
import {PermissionService} from '../../services/permission.service';
import {SearchUtilityServiceMock} from '../../services/search-utility.service.mock';
import {DirectivesModule} from '../../directives/directives.module';
import {PipesModule} from '../../pipes/pipes.module';
import {SidePanelService} from '../../services/side-panel.service';
import {runA11yTests} from '../../spec-helper/a11y-tests.spec';
import {SearchUtilityService} from '../../services/search-utility.service';
import {By} from '@angular/platform-browser';
import {LcElementCheckerDirective} from '../../directives/lc-element-checker.directive';
import Spy = jasmine.Spy;

export class ComponentTestUtility<T> {
  public fixture: ComponentFixture<T>;
  public component: T;
  public logger: LoggerService;
  public checkElements: Spy<(elementName: string) => boolean>;
  public navigateToStateWithDataParameters: Spy<(routeInfo: RouteInfo, data: any, reload?: boolean) => TransitionPromise>;
  public navigateBack: Spy;
  public navigateToState: Spy<(routeInfo: RouteInfo, reload?: boolean) => TransitionPromise>;
  public navigateToStateWithOptions: Spy<(routeInfo: RouteInfo, options: any) => TransitionPromise>;
  public navigateToStateWithDataAndOptions: Spy<(routeInfo: RouteInfo, data: RawParams, options: TransitionOptions) => TransitionPromise>;
  public errorMsg: Spy<(msg: string, title?: string, config?: any) => void>;
  public successMsg: Spy<(msg: string, title?: string, config?: any) => void>;
  public warningMsg: Spy<(msg: string, title?: string, config?: any) => void>;
  public errorMsgWithHtml: Spy<(msg: string, title?: string) => void>;

  public load(fixture: ComponentFixture<T>) {
    this.fixture = fixture;
    this.component = this.fixture.componentInstance;
    this.logger = TestBed.inject(LoggerService);

    this.spyOnPermissionServiceMethods();
    this.spyOnNavigationServiceMethods();
    this.spyOnNotificationServiceMethods();
  }

  private spyOnPermissionServiceMethods(): void {
    const permissionService = TestBed.inject(PermissionService);

    this.checkElements = spyOn(permissionService, 'checkElements');
  }

  private spyOnNavigationServiceMethods(): void {
    const navigationService = TestBed.inject(StateNavigationService);

    this.navigateToState = spyOn(navigationService, 'navigateToState');
    this.navigateToStateWithDataParameters = spyOn(navigationService, 'navigateToStateWithDataParameters');
    this.navigateBack = spyOn(navigationService, 'back');
    this.navigateToStateWithOptions = spyOn(navigationService, 'navigateToStateWithOptions');
    this.navigateToStateWithDataAndOptions = spyOn(navigationService, 'navigateToStateWithDataAndOptions');
  }

  private spyOnNotificationServiceMethods(): void {
    const notificationService = TestBed.inject(NotificationService);

    this.errorMsg = spyOn(notificationService, 'errorMsg');
    this.successMsg = spyOn(notificationService, 'successMsg');
    this.warningMsg = spyOn(notificationService, 'warningMsg');
    this.errorMsgWithHtml = spyOn(notificationService, 'errorMsgWithHtml');
  }

  public initializeComponent(): void {
    this.detectChanges();
  }

  public detectChanges(): void {
    this.fixture.detectChanges();
  }

  public reloadComponent(): void {
    if ('ngOnInit' in this.component) {
      this.component['ngOnInit']();
    }

    this.reloadAllInstancesOfLcElementChecker();
    this.detectChanges();
  }

  private reloadAllInstancesOfLcElementChecker(): void {
    const directives: DebugNode[] = this.fixture.debugElement.queryAllNodes(By.directive(LcElementCheckerDirective));
    directives.map(directive => directive.injector.get(LcElementCheckerDirective))
      .forEach(directive => directive.ngOnInit());
  }
}

export function describeComponentTests<T>(componentType: Type<T>, testModule: ModuleWithProviders<T>, setup?: () => void) {
  let test: ComponentTestUtility<T>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        PipesModule,
        BrowserAnimationsModule,
        testModule,
        CommonComponentsModule.forRoot(),
        DirectivesModule,
        FormsModule
      ],
      declarations: [componentType],
      providers: [
        SidePanelService,
        {provide: ComponentTestUtility, use: new ComponentTestUtility<T>()},
        {provide: SearchUtilityService, use: SearchUtilityServiceMock},
        NgForm,
        ControlContainer
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    test = TestBed.inject(ComponentTestUtility);
    test.load(TestBed.createComponent(componentType));

    if (setup) {
      setup();
    }
  }));

  it('should create', () => {
    test.initializeComponent();
    expect(test.component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    test.initializeComponent();
    runA11yTests(test.fixture.nativeElement, test.logger);
  }));
}



