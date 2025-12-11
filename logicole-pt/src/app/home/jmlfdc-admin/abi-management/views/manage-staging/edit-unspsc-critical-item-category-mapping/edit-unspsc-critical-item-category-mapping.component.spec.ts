import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {EditUnspscCriticalItemCategoryMappingComponent} from './edit-unspsc-critical-item-category-mapping.component';
import {LcButtonComponent, LcNumberInputComponent, LcSelectInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {AbiCollectionManagerApiService} from '../../../services/abi-collection-manager-api.service';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {AuthenticationService, NotificationService, StateNavigationService} from '../../../../../../services/core';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../../services/loader.service';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {UnspscCriticalItemCategoryMapRecord} from '../../../models/unspsc-critical-item-category-map-record.model';
import {CriticalItemCategoryRef} from '../../../models/critical-item-category-record.model';
import {UnspscCriticalItemCategoryMapDataServiceMock} from '../../../services/unspsc-critical-item-category-map-data.service.mock';
import {UnspscCriticalItemCategoryMapDataService} from '../../../services/unspsc-critical-item-category-map-data.service';
import {AbiTaxonomyApiService} from '../../../services/abi-taxonomy-api.service';
import {AbiTaxonomyApiServiceMock} from '../../../services/abi-taxonomy-api.service.mock';
import {DropDownListsApiService} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('EditUnspscCriticalItemCategoryMappingComponent', () => {
  let component: EditUnspscCriticalItemCategoryMappingComponent;
  let fixture: ComponentFixture<EditUnspscCriticalItemCategoryMappingComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientTestingModule
      ],
      declarations: [
        EditUnspscCriticalItemCategoryMappingComponent,
        LcButtonComponent,
        LcNumberInputComponent,
        LcSelectInputComponent
      ],
      providers: [
        AbiCollectionManagerApiService, LoggerService,
        LoaderService,
        {provide: UnspscCriticalItemCategoryMapDataService, useClass: UnspscCriticalItemCategoryMapDataServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiTaxonomyApiService, useClass: AbiTaxonomyApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const abiCollectionManagerApiService: AbiCollectionManagerApiService = TestBed.inject(AbiCollectionManagerApiService);
    abiCollectionManagerApiService.addOrEditMode = 'Add';
    abiCollectionManagerApiService.collectionRowBeingEdited = {};
    abiCollectionManagerApiService.selectedCollectionInfo = {
      columns: [{columnName: 'test', dataType: 'string'}],
      collectionName: 'test'
    };
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(EditUnspscCriticalItemCategoryMappingComponent);
    component = fixture.componentInstance;
    component.unspscCriticalItemCategoryMapRecord = new UnspscCriticalItemCategoryMapRecord();
    component.unspscCriticalItemCategoryMapRecord.criticalItemCategoryRef = new CriticalItemCategoryRef();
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
