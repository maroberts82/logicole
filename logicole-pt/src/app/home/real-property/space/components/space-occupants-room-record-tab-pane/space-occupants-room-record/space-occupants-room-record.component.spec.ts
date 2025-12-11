import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {FormsModule} from '@angular/forms';
import {NavigationTestModule} from '@lc-test-modules';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {ToastrModule} from 'ngx-toastr';

import {LoggerService} from '@lc-logger-service';
import {MainNavService} from '../../../../../main-nav/main-nav.service';
import {NotificationService} from '@lc-services/*';
import {SpaceService} from '../../../../services/space.service';
import {SpaceApiService} from '../../../../services/space-api.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../../services/util.service';

import {SpaceOccupantsRoomRecordComponent} from './space-occupants-room-record.component';
import {SpaceServiceMock} from '../../../../services/space.service.mock';
import {SpaceApiServiceMock} from '../../../../services/space-api.service.mock';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../../services/real-property-lookup-api.service.mock';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {RealPropertyLookupServiceMock} from '../../../../services/real-property-lookup.service.mock';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';

describe('SpaceOccupantsRoomRecordComponent', () => {
  let component: SpaceOccupantsRoomRecordComponent;
  let fixture: ComponentFixture<SpaceOccupantsRoomRecordComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        PipesModule
      ],
      declarations: [
        SpaceOccupantsRoomRecordComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        MainNavService,
        NotificationService,
        StateNavigationService,
        DatePipe,
        UtilService,
        CurrencyPipe,
        ArraySortPipePipe,
        StringArrayCaseInsensitiveSortPipe,
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceOccupantsRoomRecordComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options).then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      }).catch((error) => {
        loggerService.error(`${error}`);
      });
    }), 10000);
  });
});
