import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DrawingServiceMock} from '../../../services/drawing.service.mock';
import {StateNavigationServiceMock} from 'app/services/state-navigation.service.mock';
import {PermissionServiceMock} from 'app/services/permission.service.mock';
import {DrawingService} from '../../../services/drawing.service';
import {PermissionService} from 'app/services/permission.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {PipesModule} from 'app/pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpClientModule} from '@angular/common/http';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {ServicesModule} from 'app/services/services.module';
import {COBieDetailsComponent} from './cobie-details.component';

describe('COBieDetailsComponent', () => {
  let component: COBieDetailsComponent;
  let fixture: ComponentFixture<COBieDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        HttpClientModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot(),
      ],
      declarations: [COBieDetailsComponent],
      providers: [
        LoggerService,
        {provide: DrawingService, useClass: DrawingServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(COBieDetailsComponent);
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
