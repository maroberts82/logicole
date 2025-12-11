import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DrawingSpaceRecordsPaneComponent} from './drawing-space-records-pane.component';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-services/*';
import {PipesModule} from 'app/pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {HttpClientModule} from '@angular/common/http';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {ServicesModule} from 'app/services/services.module';
import {FloorService} from 'app/home/real-property/services/floor.service';
import {FloorServiceMock} from 'app/home/real-property/services/floor.service.mock';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../../../services/space-api.service.mock';
import {SpaceService} from '../../../../../services/space.service';
import {SpaceServiceMock} from '../../../../../services/space.service.mock';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('DrawingSpaceRecordsPaneComponent', () => {
  let component: DrawingSpaceRecordsPaneComponent;
  let fixture: ComponentFixture<DrawingSpaceRecordsPaneComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        HttpClientModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot(),
      ],
      declarations: [DrawingSpaceRecordsPaneComponent],
      providers: [
        LoggerService,
        {provide: FloorService, useClass: FloorServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingSpaceRecordsPaneComponent);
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
