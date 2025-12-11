import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {UnspscCriticalItemCategoryMappingComponent} from './unspsc-critical-item-category-mapping.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcDataWrapperComponent, LcMessageBoxComponent, LcNumberInputComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {of} from 'rxjs';
import {AbiCollectionManagerApiService} from '../../../services/abi-collection-manager-api.service';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {AuthenticationService, NotificationService, StateNavigationService} from '../../../../../../services/core';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../../services/loader.service';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {UnspscCriticalItemCategoryMapDataServiceMock} from '../../../services/unspsc-critical-item-category-map-data.service.mock';
import {UnspscCriticalItemCategoryMapDataService} from '../../../services/unspsc-critical-item-category-map-data.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('UnspscCriticalItemCategoryMappingComponent', () => {
  let component: UnspscCriticalItemCategoryMappingComponent;
  let fixture: ComponentFixture<UnspscCriticalItemCategoryMappingComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientTestingModule,
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        UnspscCriticalItemCategoryMappingComponent,
        LcSelectInputComponent,
        LcTextInputComponent,
        LcNumberInputComponent,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcMessageBoxComponent
      ],
      providers: [
        AbiCollectionManagerApiService, LoggerService,
        LoaderService, ArraySortPipePipe, StringArrayCaseInsensitiveSortPipe,
        {provide: UnspscCriticalItemCategoryMapDataService, useClass: UnspscCriticalItemCategoryMapDataServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const abiCollectionManagerApiService = TestBed.inject(AbiCollectionManagerApiService);
    spyOn(abiCollectionManagerApiService, 'getCollectionList').and.returnValue(of(['test']));
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(UnspscCriticalItemCategoryMappingComponent);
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
