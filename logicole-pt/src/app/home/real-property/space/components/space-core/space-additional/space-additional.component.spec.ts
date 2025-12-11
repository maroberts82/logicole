import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceAdditionalComponent} from './space-additional.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceApiServiceMock} from '../../../../services/space-api.service.mock';
import {ToastrModule} from 'ngx-toastr';
import {NavigationTestModule} from '@lc-test-modules';
import {NotificationService} from '@lc-services/*';
import {SpaceApiService} from '../../../../services/space-api.service';
import {FormsModule} from '@angular/forms';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {SpaceService} from '../../../../services/space.service';
import {SpaceServiceMock} from '../../../../services/space.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PipesModule} from '../../../../../../pipes/pipes.module';

describe('SpaceAdditionalComponent', () => {
  let component: SpaceAdditionalComponent;
  let fixture: ComponentFixture<SpaceAdditionalComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NavigationTestModule.forRoot(),
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
      ],
      declarations: [
        SpaceAdditionalComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceAdditionalComponent);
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
