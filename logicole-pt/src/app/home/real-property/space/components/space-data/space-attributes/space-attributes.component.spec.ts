import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceAttributesComponent} from './space-attributes.component';
import {SpaceService} from '../../../../services/space.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceServiceMock} from '../../../../services/space.service.mock';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LoggerService} from '@lc-logger-service';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {SpaceApiService} from '../../../../services/space-api.service';
import {NotificationService} from '@lc-services/*';
import {SpaceApiServiceMock} from '../../../../services/space-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {FormsModule} from '@angular/forms';
import {SpaceLookupService} from '../../../../services/space-lookup.service';
import {SpaceLookupApiService} from '../../../../services/space-lookup-api.service';
import {SpaceLookupApiServiceMock} from '../../../../services/space-lookup-api.service.mock';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';
import {SpaceLookupServiceMock} from '../../../../services/space-lookup.service.mock';

describe('SpaceAttributesComponent', () => {
  let component: SpaceAttributesComponent;
  let fixture: ComponentFixture<SpaceAttributesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule,
        FormsModule
      ],
      declarations: [
        SpaceAttributesComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        ArraySortPipePipe,
        {provide: SpaceLookupService, useClass: SpaceLookupServiceMock},
        {provide: SpaceLookupApiService, useClass: SpaceLookupApiServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceAttributesComponent);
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
