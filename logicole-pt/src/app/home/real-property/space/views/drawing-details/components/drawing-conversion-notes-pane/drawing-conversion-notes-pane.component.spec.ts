import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DrawingConversionNotesPaneComponent} from './drawing-conversion-notes-pane.component';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../../../services/space-api.service.mock';
import {LcDataWrapperComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {FloorService} from '../../../../../services/floor.service';
import {FloorServiceMock} from '../../../../../services/floor.service.mock';
import {PermissionService} from '../../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../../services/permission.service.mock';
import {SpaceService} from '../../../../../services/space.service';
import {SpaceServiceMock} from '../../../../../services/space.service.mock';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('DrawingConversionNotesPaneComponent', () => {
  let component: DrawingConversionNotesPaneComponent;
  let fixture: ComponentFixture<DrawingConversionNotesPaneComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        DrawingConversionNotesPaneComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService,
        {provide: FloorService, useClass: FloorServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingConversionNotesPaneComponent);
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
