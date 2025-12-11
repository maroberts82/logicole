import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EquipmentRecordsSearchComponent} from './equipment-records-search.component';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {AuthenticationService, LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ToastrModule} from 'ngx-toastr';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CurrencyPipe} from '@angular/common';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {NavigationTestModule} from '@lc-test-modules';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {EquipmentRecordPaginationService} from '../../services/equipment-record-pagination.service';
import {EquipmentRecordSearchService} from '../../services/equipment-record-search.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {StorageService} from '../../../../../services/storage.service';
import {UtilService} from '../../../../../services/util.service';
import {WindowService} from '../../../../../services/window.service';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {LoaderService} from '../../../../../services/loader.service';
import {EquipmentRecordSearchServiceMock} from '../../services/equipment-record-search.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {InterceptorServiceMock} from '../../../../../services/interceptor.service.mock';
import {InterceptorService} from '../../../../../services/interceptor.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('EquipmentRecordsSearchComponent', () => {
  let component: EquipmentRecordsSearchComponent;
  let fixture: ComponentFixture<EquipmentRecordsSearchComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NavigationTestModule.forRoot(),
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
        CommonComponentsModule,
        PaginationModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [EquipmentRecordsSearchComponent],
      providers: [
        AuthenticationService,
        CurrencyPipe,
        EquipmentRecordPaginationService,
        {provide: EquipmentRecordSearchService, useClass: EquipmentRecordSearchServiceMock},
        {provide: InterceptorService, useClass: InterceptorServiceMock},
        LoggerService,
        NotificationService,
        SidePanelService,
        StateNavigationService,
        StorageService,
        UtilService,
        WindowService,
        ArraySortPipePipe,
        LoaderService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentRecordsSearchComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
